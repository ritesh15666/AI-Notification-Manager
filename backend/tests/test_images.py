import pytest
from fastapi.testclient import TestClient
from PIL import Image
import io
import os

from app.main import app
from app.utils.db import Base, engine

client = TestClient(app)

@pytest.fixture(autouse=True)
def setup_db():
    Base.metadata.create_all(bind=engine)
    yield
    Base.metadata.drop_all(bind=engine)

def create_test_image_bytes(color="blue") -> bytes:
    img = Image.new("RGB", (150, 150), color=color)
    buf = io.BytesIO()
    img.save(buf, format="JPEG")
    return buf.getvalue()

def test_root():
    response = client.get("/")
    assert response.status_code == 200
    assert response.json()["status"] == "online"

def test_protect_and_verify_normal_image():
    img_bytes = create_test_image_bytes()
    response = client.post(
        "/api/v1/images/protect",
        files={"file": ("normal.jpg", img_bytes, "image/jpeg")},
        data={
            "invisible_watermark": "true",
            "ownership_fingerprint": "true",
            "remove_metadata": "true",
            "protection_strength": "standard"
        }
    )
    assert response.status_code == 201
    data = response.json()
    prot_id = data["protection_id"]
    assert "protection_id" in data
    assert data["sha256_hash"] is not None

    # Verify image
    res_verify = client.post(f"/api/v1/images/{prot_id}/verify")
    assert res_verify.status_code == 200
    assert res_verify.json()["valid"] is True

def test_invalid_mime_upload():
    response = client.post(
        "/api/v1/images/protect",
        files={"file": ("test.txt", b"some text content", "text/plain")}
    )
    assert response.status_code == 400
    assert "Invalid file type" in response.json()["detail"]

def test_oversized_file_upload():
    # Simulate oversized file (>15MB)
    large_bytes = b"0" * (16 * 1024 * 1024)
    response = client.post(
        "/api/v1/images/protect",
        files={"file": ("large.jpg", large_bytes, "image/jpeg")}
    )
    assert response.status_code == 400
    assert "File size exceeds" in response.json()["detail"]

def test_not_found_image():
    response = client.get("/api/v1/images/non-existent-id")
    assert response.status_code == 404

    response_verify = client.post("/api/v1/images/non-existent-id/verify")
    assert response_verify.status_code == 404

    response_delete = client.delete("/api/v1/images/non-existent-id")
    assert response_delete.status_code == 404

def test_image_listing_and_deletion():
    img_bytes = create_test_image_bytes("red")
    response = client.post(
        "/api/v1/images/protect",
        files={"file": ("red.jpg", img_bytes, "image/jpeg")}
    )
    assert response.status_code == 201
    prot_id = response.json()["protection_id"]

    # List images
    res_list = client.get("/api/v1/images")
    assert res_list.status_code == 200
    assert len(res_list.json()) == 1

    # Delete image
    res_del = client.delete(f"/api/v1/images/{prot_id}")
    assert res_del.status_code == 204

    # List again
    res_list_after = client.get("/api/v1/images")
    assert res_list_after.status_code == 200
    assert len(res_list_after.json()) == 0
