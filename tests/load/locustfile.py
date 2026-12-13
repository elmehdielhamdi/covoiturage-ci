import re
import uuid
from locust import HttpUser, between, task

CSRF_RE = re.compile(r'name="csrfToken"\s+value="([^"]+)"')
CANCEL_ID_RE = re.compile(r'/requests/cancel"[^>]*>\s*<input[^>]*name="id"\s+value="(\d+)"')


def extract_csrf(html: str) -> str | None:
    match = CSRF_RE.search(html)
    return match.group(1) if match else None


class AnonymousVisitor(HttpUser):
    weight = 1
    wait_time = between(0.5, 1.5)

    @task(3)
    def view_login(self):
        self.client.get("/application/login", name="/application/login")

    @task(2)
    def view_register(self):
        self.client.get("/application/register", name="/application/register")

    @task(2)
    def load_stylesheet(self):
        self.client.get("/application/assets/css/app.css", name="/application/assets/css/app.css")


class BaseAuthenticatedUser(HttpUser):
    abstract = True
    wait_time = between(0.5, 2.0)
    mode = "PASSENGER"

    def on_start(self):
        self.csrf_token = None
        email = f"load.{self.mode.lower()}.{uuid.uuid4().hex[:10]}@example.com"

        resp = self.client.get("/application/register", name="/application/register [GET]")
        token = extract_csrf(resp.text)
        if not token:
            return

        reg_resp = self.client.post(
            "/application/register",
            data={
                "csrfToken": token,
                "fullName": f"Load {self.mode.capitalize()}",
                "email": email,
                "password": "loadpassword123",
            },
            name="/application/register [POST]",
            allow_redirects=True,
        )

        self.csrf_token = extract_csrf(reg_resp.text)
        if not self.csrf_token:
            mode_page = self.client.get("/application/mode", name="/application/mode [GET]")
            self.csrf_token = extract_csrf(mode_page.text)

        if self.csrf_token:
            mode_resp = self.client.post(
                "/application/mode",
                data={"csrfToken": self.csrf_token, "mode": self.mode},
                name=f"/application/mode [{self.mode}]",
                allow_redirects=True,
            )
            refreshed = extract_csrf(mode_resp.text)
            if refreshed:
                self.csrf_token = refreshed


class PassengerUser(BaseAuthenticatedUser):
    weight = 2
    mode = "PASSENGER"

    @task(3)
    def view_home(self):
        self.client.get("/application/home", name="/application/home")

    @task(4)
    def view_my_requests(self):
        self.client.get("/application/requests", name="/application/requests")

    @task(2)
    def view_my_trips(self):
        self.client.get("/application/trips", name="/application/trips")

    @task(2)
    def view_profile(self):
        self.client.get("/application/profile", name="/application/profile")

    @task(2)
    def create_and_cancel_request(self):
        form_resp = self.client.get("/application/requests/new", name="/application/requests/new [GET]")
        token = extract_csrf(form_resp.text) or self.csrf_token
        if not token or "/requests/new" not in form_resp.url:
            return

        tag = uuid.uuid4().hex[:6]
        list_resp = self.client.post(
            "/application/requests/new",
            data={
                "csrfToken": token,
                "pickupLocation": f"Campus Load {tag}",
                "destination": f"Station Load {tag}",
                "requestedSeats": "1",
            },
            name="/application/requests/new [POST]",
            allow_redirects=True,
        )

        cancel_match = CANCEL_ID_RE.search(list_resp.text)
        cancel_token = extract_csrf(list_resp.text) or token
        if cancel_match and cancel_token:
            self.client.post(
                "/application/requests/cancel",
                data={
                    "csrfToken": cancel_token,
                    "id": cancel_match.group(1),
                },
                name="/application/requests/cancel [POST]",
                allow_redirects=True,
            )


class DriverUser(BaseAuthenticatedUser):
    weight = 2
    mode = "DRIVER"

    def on_start(self):
        super().on_start()
        profile_resp = self.client.get("/application/profile", name="/application/profile [GET]")
        token = extract_csrf(profile_resp.text) or self.csrf_token
        if token:
            self.client.post(
                "/application/profile",
                data={"csrfToken": token, "availableSeats": "4"},
                name="/application/profile [POST seats]",
                allow_redirects=True,
            )

    @task(5)
    def poll_available_requests(self):
        self.client.get("/application/driver/requests", name="/application/driver/requests")

    @task(3)
    def view_driver_trips(self):
        self.client.get("/application/trips", name="/application/trips [driver]")

    @task(2)
    def view_driver_home(self):
        self.client.get("/application/home", name="/application/home [driver]")

    @task(2)
    def view_driver_profile(self):
        self.client.get("/application/profile", name="/application/profile [driver]")
