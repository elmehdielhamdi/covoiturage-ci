import itertools
import logging
import os
import re
import uuid
from urllib.parse import urlparse

from locust import HttpUser, between, events, task
from locust.exception import StopUser

BASE = "/application"
CSRF_RE = re.compile(r'name="csrfToken"\s+value="([^"]+)"')
CANCEL_ID_RE = re.compile(r'/requests/cancel"[^>]*>\s*<input[^>]*name="id"\s+value="(\d+)"')

LOAD_TEST_PASSWORD = os.environ.get("LOAD_TEST_PASSWORD", "")
if len(LOAD_TEST_PASSWORD) < 6:
    raise SystemExit("LOAD_TEST_PASSWORD must be set (at least 6 characters)")

MAX_FAILURE_RATIO = float(os.environ.get("LOAD_TEST_MAX_FAILURE_RATIO", "0.01"))
MAX_P95_MS = float(os.environ.get("LOAD_TEST_MAX_P95_MS", "1500"))

COUNTERS = {
    "PASSENGER": itertools.count(1),
    "DRIVER": itertools.count(1),
}
setup_failures = 0


def fail_setup():
    global setup_failures
    setup_failures += 1
    raise StopUser()


def extract_csrf(html: str) -> str | None:
    match = CSRF_RE.search(html)
    return match.group(1) if match else None


def path_of(response) -> str:
    return urlparse(response.url).path if response.url else ""


def check_response(response, expected_path: str, expected_text: str | None = None) -> bool:
    if response.status_code != 200:
        response.failure(f"HTTP {response.status_code}")
        return False
    if path_of(response) != expected_path:
        response.failure(f"expected {expected_path}, got {path_of(response)}")
        return False
    if expected_text and expected_text not in response.text:
        response.failure(f"'{expected_text}' not found on {expected_path}")
        return False
    response.success()
    return True


@events.quitting.add_listener
def check_thresholds(environment, **_kwargs):
    total = environment.stats.total
    p95 = total.get_response_time_percentile(0.95) or 0

    if total.num_requests == 0:
        logging.error("Load test FAILED: no requests sent")
        environment.process_exit_code = 1
    elif setup_failures > 0:
        logging.error("Load test FAILED: %d user(s) failed setup", setup_failures)
        environment.process_exit_code = 1
    elif environment.runner.exceptions:
        logging.error("Load test FAILED: %d unhandled exception(s) in test code", len(environment.runner.exceptions))
        environment.process_exit_code = 1
    elif total.fail_ratio > MAX_FAILURE_RATIO:
        logging.error(
            "Load test FAILED: %.2f%% failures (limit %.2f%%)",
            total.fail_ratio * 100, MAX_FAILURE_RATIO * 100,
        )
        environment.process_exit_code = 1
    elif p95 > MAX_P95_MS:
        logging.error("Load test FAILED: p95=%dms (limit %dms)", p95, MAX_P95_MS)
        environment.process_exit_code = 1
    else:
        logging.info(
            "Load test PASSED: %d requests, %.2f%% failures, p95=%dms",
            total.num_requests, total.fail_ratio * 100, p95,
        )
        environment.process_exit_code = 0


class AnonymousVisitor(HttpUser):
    weight = 1
    wait_time = between(0.5, 1.5)

    @task(3)
    def view_login(self):
        self.client.get(f"{BASE}/login", name=f"{BASE}/login")

    @task(2)
    def view_register(self):
        self.client.get(f"{BASE}/register", name=f"{BASE}/register")

    @task(2)
    def load_stylesheet(self):
        self.client.get(f"{BASE}/assets/css/app.css", name=f"{BASE}/assets/css/app.css")


class LoadTestUser(HttpUser):
    abstract = True
    wait_time = between(0.5, 2.0)
    mode = "PASSENGER"

    def get_page(self, path: str, name: str):
        with self.client.get(f"{BASE}{path}", name=name, catch_response=True) as response:
            check_response(response, f"{BASE}{path}")
            return response

    def post_form(self, path: str, data: dict, expected_path: str, name: str, expected_text: str | None = None):
        with self.client.post(f"{BASE}{path}", data=data, name=name, catch_response=True) as response:
            ok = check_response(response, f"{BASE}{expected_path}", expected_text)
            return ok, response

    def on_start(self):
        number = next(COUNTERS[self.mode])
        self.email = f"load.{self.mode.lower()}.{number}@example.com"
        self.full_name = f"Load {self.mode.capitalize()} {number}"

        mode_html = self.log_in() or self.register()
        token = extract_csrf(mode_html) or ""
        ok, _ = self.post_form("/mode", {"csrfToken": token, "mode": self.mode}, "/home", f"{BASE}/mode [{self.mode}]")
        if not ok:
            fail_setup()
        self.prepare()

    def prepare(self):
        pass

    def log_in(self) -> str | None:
        token = extract_csrf(self.client.get(f"{BASE}/login", name=f"{BASE}/login [GET]").text) or ""
        with self.client.post(
            f"{BASE}/login",
            data={"csrfToken": token, "email": self.email, "password": LOAD_TEST_PASSWORD},
            name=f"{BASE}/login [POST]",
            catch_response=True,
        ) as response:
            if response.status_code == 200 and path_of(response) == f"{BASE}/mode":
                response.success()
                return response.text
            if response.status_code == 200 and path_of(response) == f"{BASE}/login":
                response.success()
                return None
            response.failure(f"HTTP {response.status_code} on {path_of(response)}")
            fail_setup()

    def register(self) -> str:
        token = extract_csrf(self.client.get(f"{BASE}/register", name=f"{BASE}/register [GET]").text) or ""
        ok, response = self.post_form(
            "/register",
            {"csrfToken": token, "fullName": self.full_name, "email": self.email, "password": LOAD_TEST_PASSWORD},
            "/mode",
            f"{BASE}/register [POST]",
        )
        if not ok:
            fail_setup()
        return response.text


class PassengerUser(LoadTestUser):
    weight = 2
    mode = "PASSENGER"

    def prepare(self):
        self.cancel_open_request(self.get_page("/requests", f"{BASE}/requests").text)

    def cancel_open_request(self, html: str):
        match = CANCEL_ID_RE.search(html)
        token = extract_csrf(html)
        if match and token:
            self.post_form(
                "/requests/cancel",
                {"csrfToken": token, "id": match.group(1)},
                "/requests",
                f"{BASE}/requests/cancel [POST]",
                "Demande annulée.",
            )

    @task(3)
    def view_home(self):
        self.get_page("/home", f"{BASE}/home")

    @task(4)
    def view_my_requests(self):
        self.get_page("/requests", f"{BASE}/requests")

    @task(2)
    def view_my_trips(self):
        self.get_page("/trips", f"{BASE}/trips")

    @task(2)
    def view_profile(self):
        self.get_page("/profile", f"{BASE}/profile")

    @task(2)
    def create_and_cancel_request(self):
        token = extract_csrf(self.get_page("/requests/new", f"{BASE}/requests/new [GET]").text)
        if not token:
            return

        tag = uuid.uuid4().hex[:6]
        ok, response = self.post_form(
            "/requests/new",
            {
                "csrfToken": token,
                "pickupLocation": f"Campus Load {tag}",
                "destination": f"Station Load {tag}",
                "requestedSeats": "1",
            },
            "/requests",
            f"{BASE}/requests/new [POST]",
            "Demande créée.",
        )
        if ok:
            self.cancel_open_request(response.text)


class DriverUser(LoadTestUser):
    weight = 2
    mode = "DRIVER"

    def prepare(self):
        token = extract_csrf(self.get_page("/profile", f"{BASE}/profile [GET]").text) or ""
        ok, _ = self.post_form(
            "/profile",
            {"csrfToken": token, "availableSeats": "4"},
            "/profile",
            f"{BASE}/profile [POST seats]",
            "Profil mis à jour.",
        )
        if not ok:
            fail_setup()

    @task(5)
    def poll_available_requests(self):
        self.get_page("/driver/requests", f"{BASE}/driver/requests")

    @task(3)
    def view_driver_trips(self):
        self.get_page("/trips", f"{BASE}/trips [driver]")

    @task(2)
    def view_driver_home(self):
        self.get_page("/home", f"{BASE}/home [driver]")

    @task(2)
    def view_driver_profile(self):
        self.get_page("/profile", f"{BASE}/profile [driver]")
