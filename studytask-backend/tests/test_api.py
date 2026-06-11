import os
import sys
from pathlib import Path

import pytest
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

ROOT_DIR = Path(__file__).resolve().parents[1]
sys.path.append(str(ROOT_DIR))
os.environ["SECRET_KEY"] = "test-secret"

from app.database import Base, get_db  # noqa: E402
from app.main import app  # noqa: E402


engine = create_engine(
    "sqlite://",
    connect_args={"check_same_thread": False},
    poolclass=StaticPool,
)
TestingSessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)


def override_get_db():
    db = TestingSessionLocal()
    try:
        yield db
    finally:
        db.close()


@pytest.fixture(autouse=True)
def reset_database():
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)
    app.dependency_overrides[get_db] = override_get_db
    yield
    app.dependency_overrides.clear()


@pytest.fixture()
def client():
    return TestClient(app)


def auth_headers(client: TestClient, email: str = "student@example.com") -> dict[str, str]:
    client.post("/auth/register", json={"email": email, "password": "secret123"})
    response = client.post(
        "/auth/login",
        data={"username": email, "password": "secret123"},
    )
    token = response.json()["access_token"]
    return {"Authorization": f"Bearer {token}"}


def create_project(client: TestClient, headers: dict[str, str]) -> int:
    response = client.post(
        "/projects",
        json={"name": "Programowanie mobilne", "description": "Projekt semestralny"},
        headers=headers,
    )
    assert response.status_code == 201
    return response.json()["id"]


def test_register_and_login_user(client: TestClient):
    register_response = client.post(
        "/auth/register",
        json={"email": "student@example.com", "password": "secret123"},
    )
    assert register_response.status_code == 201
    assert register_response.json()["role"] == "admin"

    login_response = client.post(
        "/auth/login",
        data={"username": "student@example.com", "password": "secret123"},
    )
    assert login_response.status_code == 200
    assert login_response.json()["token_type"] == "bearer"


def test_create_and_list_project(client: TestClient):
    headers = auth_headers(client)
    project_id = create_project(client, headers)

    response = client.get("/projects", headers=headers)
    assert response.status_code == 200
    assert response.json()[0]["id"] == project_id


def test_create_and_read_task(client: TestClient):
    headers = auth_headers(client)
    project_id = create_project(client, headers)

    create_response = client.post(
        "/tasks",
        json={
            "title": "Zrobic backend FastAPI",
            "description": "Modele, auth i CRUD",
            "status": "todo",
            "priority": "high",
            "project_id": project_id,
        },
        headers=headers,
    )
    assert create_response.status_code == 201

    task_id = create_response.json()["id"]
    read_response = client.get(f"/tasks/{task_id}", headers=headers)
    assert read_response.status_code == 200
    assert read_response.json()["title"] == "Zrobic backend FastAPI"


def test_filter_and_paginate_tasks(client: TestClient):
    headers = auth_headers(client)
    project_id = create_project(client, headers)

    for index in range(3):
        client.post(
            "/tasks",
            json={
                "title": f"Zadanie {index}",
                "status": "done" if index == 0 else "todo",
                "priority": "high",
                "project_id": project_id,
            },
            headers=headers,
        )

    response = client.get("/tasks?status=todo&page=1&limit=2", headers=headers)
    assert response.status_code == 200
    assert len(response.json()) == 2
    assert all(task["status"] == "todo" for task in response.json())


def test_update_and_delete_task(client: TestClient):
    headers = auth_headers(client)
    project_id = create_project(client, headers)
    create_response = client.post(
        "/tasks",
        json={"title": "Stare zadanie", "project_id": project_id},
        headers=headers,
    )
    task_id = create_response.json()["id"]

    update_response = client.put(
        f"/tasks/{task_id}",
        json={"title": "Nowe zadanie", "status": "done"},
        headers=headers,
    )
    assert update_response.status_code == 200
    assert update_response.json()["title"] == "Nowe zadanie"

    delete_response = client.delete(f"/tasks/{task_id}", headers=headers)
    assert delete_response.status_code == 204
    missing_response = client.get(f"/tasks/{task_id}", headers=headers)
    assert missing_response.status_code == 404


def test_regular_user_cannot_list_users(client: TestClient):
    auth_headers(client, "admin@example.com")
    headers = auth_headers(client, "student@example.com")

    response = client.get("/users", headers=headers)
    assert response.status_code == 403

