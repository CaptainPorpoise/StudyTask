# StudyTask

Projekt sklada sie z dwoch czesci:

- `studytask-backend` - backend FastAPI z CRUD, SQLite/SQLAlchemy, JWT, rolami, testami i Dockerem.
- `studytask-android` - klient Android/Kotlin z Retrofit i ekranem Compose.

Najpierw należy uruchomić backend, a potem otworzyć projekt Android w Android Studio.

## Backend

```bash
cd studytask-backend
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Swagger: `http://127.0.0.1:8000/docs`


