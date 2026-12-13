import os
import re
import pytest


@pytest.fixture(scope="session")
def app_base_url() -> str:
    return os.environ.get("APP_BASE_URL", "http://localhost:8081/application").rstrip("/")


@pytest.fixture
def block_external_assets():
    external_pattern = re.compile(r"^https://")

    def _attach(context):
        context.route(external_pattern, lambda route: route.abort())
        return context

    return _attach
