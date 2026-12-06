from fastapi.testclient import TestClient

from main import app

client = TestClient(app)


def test_health_check():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok"}


def test_recommendations_for_non_positive_user_use_default_order():
    body = client.get("/recommendations/0").json()
    assert [m["movie_id"] for m in body["recommendations"]] == ["M001", "M002", "M003"]


def test_recommendations_rotate_deterministically_with_user_id():
    first = client.get("/recommendations/1").json()
    again = client.get("/recommendations/1").json()
    assert first == again
    assert [m["movie_id"] for m in first["recommendations"]] == ["M002", "M003", "M004"]


def test_recommendation_payload_matches_java_adapter_contract():
    body = client.get("/recommendations/7").json()
    assert body["user_id"] == 7
    assert len(body["recommendations"]) == 3
    for movie in body["recommendations"]:
        assert set(movie) == {"movie_id", "title", "genre", "match_score"}


def test_recommendations_reject_non_numeric_user_id():
    assert client.get("/recommendations/abc").status_code == 422


def test_surge_factor_thresholds():
    def multiplier(rate):
        response = client.post("/pricing/surge-factor", json={"showtime_id": "ST1", "occupancy_rate": rate})
        assert response.status_code == 200
        return response.json()["surge_multiplier"]

    assert multiplier(0.50) == 1.00
    assert multiplier(0.75) == 1.15
    assert multiplier(0.90) == 1.25


def test_surge_factor_rejects_out_of_range_occupancy():
    response = client.post("/pricing/surge-factor", json={"showtime_id": "ST1", "occupancy_rate": 1.5})
    assert response.status_code == 422
