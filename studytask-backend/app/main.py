from fastapi import FastAPI

from .database import Base, engine
from .routers import auth, projects, tasks, users


Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="StudyTask API",
    description="Backend FastAPI dla aplikacji Android/Kotlin do zarzadzania zadaniami studenta.",
    version="1.0.0",
)

app.include_router(auth.router)
app.include_router(users.router)
app.include_router(projects.router)
app.include_router(tasks.router)


@app.get("/")
def health_check() -> dict[str, str]:
    return {"status": "ok", "name": "StudyTask API"}

