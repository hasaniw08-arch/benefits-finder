from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_anonymous_user_and_preferences_round_trip():
    create_response = client.post("/v1/users/anonymous")
    assert create_response.status_code == 200
    user_id = create_response.json()["user_id"]
    assert user_id

    payload = {
        "zip_code": "90210",
        "category": "medical",
        "veteran": True,
        "disabled": False,
        "low_income": True,
        "unemployed": False,
        "favorite_program_ids": ["snap", "section-8"],
    }
    headers = {"X-User-Id": user_id}

    put_response = client.put("/v1/users/me/preferences", json=payload, headers=headers)
    assert put_response.status_code == 200
    saved = put_response.json()
    assert saved["zip_code"] == "90210"
    assert saved["category"] == "medical"
    assert saved["favorite_program_ids"] == ["snap", "section-8"]

    get_response = client.get("/v1/users/me/preferences", headers=headers)
    assert get_response.status_code == 200
    assert get_response.json()["zip_code"] == "90210"


def test_preferences_requires_user_header():
    response = client.get("/v1/users/me/preferences")
    assert response.status_code == 401
