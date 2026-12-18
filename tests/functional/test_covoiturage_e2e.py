import re
import uuid
from playwright.sync_api import Browser, Page, expect


def unique_email(prefix: str) -> str:
    return f"{prefix}.{uuid.uuid4().hex[:8]}@example.com"


def register_user(page: Page, base_url: str, full_name: str, email: str, password: str = "secret123") -> None:
    page.goto(f"{base_url}/register", wait_until="domcontentloaded")
    page.fill("#fullName", full_name)
    page.fill("#email", email)
    page.fill("#password", password)
    page.click("button[type='submit']")
    expect(page).to_have_url(re.compile(r".*/mode$"))


def select_mode(page: Page, mode: str) -> None:
    label = "Passager" if mode == "PASSENGER" else "Conducteur"
    page.get_by_role("button", name=label).click()
    expect(page).to_have_url(re.compile(r".*/home$"))


def set_driver_seats(page: Page, base_url: str, seats: int) -> None:
    page.goto(f"{base_url}/profile", wait_until="domcontentloaded")
    page.select_option("#availableSeats", str(seats))
    page.get_by_role("button", name="Enregistrer").click()
    expect(page.locator(".message--success")).not_to_be_empty()


def test_auth_protection_register_logout_login(browser: Browser, app_base_url: str, block_external_assets):
    context = block_external_assets(browser.new_context())
    page = context.new_page()
    try:
        page.goto(f"{app_base_url}/requests", wait_until="domcontentloaded")
        expect(page).to_have_url(re.compile(r".*/login$"))

        email = unique_email("auth")
        register_user(page, app_base_url, "Alice Martin", email, "password123")
        expect(page.locator("h1.page-title")).to_have_text("Choisir un mode")

        page.get_by_role("button", name="Déconnexion").click()
        expect(page).to_have_url(re.compile(r".*/login$"))

        page.fill("#email", email)
        page.fill("#password", "wrongpass")
        page.click("button[type='submit']")
        expect(page.locator(".message--error")).to_contain_text("Email ou mot de passe incorrect.")

        page.fill("#email", email)
        page.fill("#password", "password123")
        page.click("button[type='submit']")
        expect(page).to_have_url(re.compile(r".*/mode$"))
    finally:
        context.close()


def test_passenger_create_and_cancel_request(browser: Browser, app_base_url: str, block_external_assets):
    context = block_external_assets(browser.new_context())
    page = context.new_page()
    try:
        email = unique_email("passenger")
        register_user(page, app_base_url, "Bob Dupont", email)
        select_mode(page, "PASSENGER")

        page.goto(f"{app_base_url}/requests/new", wait_until="domcontentloaded")
        tag = uuid.uuid4().hex[:6]
        pickup = f"Gare du Nord {tag}"
        destination = f"La Defense {tag}"

        page.fill("#pickupLocation", pickup)
        page.fill("#destination", destination)
        page.fill("#requestedSeats", "2")
        page.get_by_role("button", name="Envoyer la demande").click()

        expect(page).to_have_url(re.compile(r".*/requests$"))
        expect(page.locator(".message--success")).to_contain_text("Demande créée.")
        expect(page.locator(".active-request-card")).to_contain_text(pickup)
        expect(page.locator(".active-request-card")).to_contain_text(destination)
        expect(page.locator(".active-request-card")).to_contain_text("2 places demandées")
        expect(page.locator(".active-request-card")).to_contain_text("En attente")

        page.locator(".active-request-card").get_by_role("button", name="Annuler").click()
        expect(page).to_have_url(re.compile(r".*/requests$"))
        expect(page.locator(".request-empty-card")).to_contain_text("Aucune demande active")
    finally:
        context.close()


def test_full_carpooling_lifecycle_and_mutual_rating(browser: Browser, app_base_url: str, block_external_assets):
    passenger_ctx = block_external_assets(browser.new_context())
    driver_ctx = block_external_assets(browser.new_context())
    passenger_page = passenger_ctx.new_page()
    driver_page = driver_ctx.new_page()

    try:
        tag = uuid.uuid4().hex[:6]
        pickup = f"Campus Sciences {tag}"
        destination = f"Gare TGV {tag}"

        register_user(passenger_page, app_base_url, "Claire Leroy", unique_email("claire"))
        select_mode(passenger_page, "PASSENGER")

        passenger_page.goto(f"{app_base_url}/requests/new", wait_until="domcontentloaded")
        passenger_page.fill("#pickupLocation", pickup)
        passenger_page.fill("#destination", destination)
        passenger_page.fill("#requestedSeats", "2")
        passenger_page.get_by_role("button", name="Envoyer la demande").click()
        expect(passenger_page.locator(".active-request-card")).to_contain_text(pickup)

        register_user(driver_page, app_base_url, "David Bernard", unique_email("david"))
        select_mode(driver_page, "DRIVER")
        set_driver_seats(driver_page, app_base_url, 3)

        driver_page.goto(f"{app_base_url}/driver/requests", wait_until="domcontentloaded")
        target_card = driver_page.locator("article.ride-card--available", has_text=pickup)
        expect(target_card).to_be_visible()
        target_card.get_by_role("button", name="Accepter").click()
        expect(driver_page.locator(".message--success")).to_contain_text("Demande acceptée.")

        passenger_page.goto(f"{app_base_url}/requests", wait_until="domcontentloaded")
        expect(passenger_page.locator(".active-request-card--trip")).to_contain_text("Trajet en cours")

        driver_page.goto(f"{app_base_url}/trips", wait_until="domcontentloaded")
        driver_trip_card = driver_page.locator("article.ride-card--trip", has_text=pickup)
        expect(driver_trip_card).to_contain_text("En cours")
        driver_trip_card.get_by_role("button", name="Marquer comme terminé").click()

        driver_trip_card = driver_page.locator("article.ride-card--trip", has_text=pickup)
        expect(driver_trip_card).to_contain_text("Terminé")

        driver_trip_card.get_by_role("link", name="Voir").click()
        expect(driver_page).to_have_url(re.compile(r".*/trips/detail\?id=\d+$"))
        driver_page.get_by_role("link", name="Noter le trajet").click()
        expect(driver_page).to_have_url(re.compile(r".*/ratings/new\?tripId=\d+$"))
        driver_page.locator("label[for='score5']").dispatch_event("click")
        driver_page.fill("#comment", "Passager ponctuel et sympathique")
        driver_page.get_by_role("button", name="Envoyer la note").click()
        expect(driver_page.locator(".trip-rating-score")).to_have_text("5/5")

        passenger_page.goto(f"{app_base_url}/trips", wait_until="domcontentloaded")
        passenger_trip_card = passenger_page.locator("article.ride-card--trip", has_text=pickup)
        expect(passenger_trip_card).to_contain_text("Terminé")
        passenger_trip_card.get_by_role("link", name="Voir").click()
        passenger_page.get_by_role("link", name="Noter le trajet").click()
        passenger_page.locator("label[for='score4']").dispatch_event("click")
        passenger_page.fill("#comment", "Trajet confortable")
        passenger_page.get_by_role("button", name="Envoyer la note").click()
        expect(passenger_page.locator(".trip-rating-score")).to_have_text("4/5")

        driver_page.goto(f"{app_base_url}/profile", wait_until="domcontentloaded")
        stat_cards = driver_page.locator(".profile-stat-card")
        expect(stat_cards.filter(has_text="Trajets réalisés").locator("strong")).to_have_text("1")
        expect(stat_cards.filter(has_text="Note moyenne reçue").locator("strong")).to_have_text("4,0")
        expect(stat_cards.filter(has_text="Trajets en tant que conducteur").locator("strong")).to_have_text("1")
        expect(stat_cards.filter(has_text="Trajets en tant que passager").locator("strong")).to_have_text("0")
    finally:
        passenger_ctx.close()
        driver_ctx.close()


def test_driver_seat_filtering_and_request_refusal(browser: Browser, app_base_url: str, block_external_assets):
    passenger_ctx = block_external_assets(browser.new_context())
    driver_ctx = block_external_assets(browser.new_context())
    passenger_page = passenger_ctx.new_page()
    driver_page = driver_ctx.new_page()

    try:
        tag = uuid.uuid4().hex[:6]
        pickup = f"Place Bellecour {tag}"
        destination = f"Aeroport {tag}"

        register_user(passenger_page, app_base_url, "Emma Petit", unique_email("emma"))
        select_mode(passenger_page, "PASSENGER")
        passenger_page.goto(f"{app_base_url}/requests/new", wait_until="domcontentloaded")
        passenger_page.fill("#pickupLocation", pickup)
        passenger_page.fill("#destination", destination)
        passenger_page.fill("#requestedSeats", "3")
        passenger_page.get_by_role("button", name="Envoyer la demande").click()

        register_user(driver_page, app_base_url, "Lucas Moreau", unique_email("lucas"))
        select_mode(driver_page, "DRIVER")
        set_driver_seats(driver_page, app_base_url, 2)
        driver_page.goto(f"{app_base_url}/driver/requests", wait_until="domcontentloaded")
        expect(driver_page.locator("article.ride-card--available", has_text=pickup)).to_have_count(0)

        set_driver_seats(driver_page, app_base_url, 4)
        driver_page.goto(f"{app_base_url}/driver/requests", wait_until="domcontentloaded")
        card = driver_page.locator("article.ride-card--available", has_text=pickup)
        expect(card).to_have_count(1)

        card.get_by_role("button", name="Refuser").click()
        expect(driver_page.locator("article.ride-card--available", has_text=pickup)).to_have_count(0)

        passenger_page.goto(f"{app_base_url}/requests", wait_until="domcontentloaded")
        expect(passenger_page.locator(".active-request-card")).to_contain_text("En attente")
    finally:
        passenger_ctx.close()
        driver_ctx.close()
