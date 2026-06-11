# StudyTask API

Backend FastAPI do aplikacji Android/Kotlin, ktora pozwala studentowi zarzadzac projektami i zadaniami.

## Funkcje

- rejestracja i logowanie uzytkownikow,
- haszowanie hasel przez bcrypt,
- tokeny JWT,
- role `user` i `admin`,
- CRUD projektow,
- CRUD zadan,
- relacje `User -> Project -> Task`,
- filtrowanie i paginacja zadan,
- testy automatyczne,
- konteneryzacja w Dockerze.

## Mapa wymagan

| Poziom | Zagadnienie | Implementacja |
| --- | --- | --- |
| Podstawowy | Konfiguracja FastAPI | `app/main.py`, `requirements.txt` |
| Podstawowy | Modele danych | `app/models.py`, `app/schemas.py` |
| Podstawowy | CRUD zasobu Task | `app/routers/tasks.py` |
| Podstawowy | Baza SQLite przez SQLAlchemy | `app/database.py` |
| Sredni | Relacje miedzy modelami | `User`, `Project`, `Task` w `app/models.py` |
| Sredni | Filtrowanie i paginacja | `GET /tasks?status=&priority=&project_id=&page=&limit=` |
| Sredni | Uwierzytelnianie | `app/routers/auth.py`, `app/auth.py` |
| Zaawansowany | Role i autoryzacja | `app/dependencies.py`, endpointy admina w `app/routers/users.py` |
| Zaawansowany | Testy automatyczne | `tests/test_api.py` |
| Zaawansowany | Konteneryzacja | `Dockerfile`, `docker-compose.yml` |

## Uruchomienie lokalne

```bash
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

API bedzie dostepne pod adresem:

- `http://127.0.0.1:8000`
- dokumentacja Swagger: `http://127.0.0.1:8000/docs`

Pierwszy zarejestrowany uzytkownik automatycznie dostaje role `admin`.

## Uruchomienie przez Docker

```bash
copy .env.example .env
docker compose up --build
```

## Testy

```bash
pytest
```

## Przykladowy przebieg

1. `POST /auth/register`
2. `POST /auth/login`
3. Skopiuj `access_token`.
4. W Swaggerze kliknij `Authorize` i wpisz `Bearer <token>`.
5. Utworz projekt przez `POST /projects`.
6. Utworz zadanie przez `POST /tasks`.
7. Filtruj zadania przez `GET /tasks?status=todo&page=1&limit=10`.

