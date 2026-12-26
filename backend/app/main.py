from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from app.utils.db import engine, Base
from app.api import images, auth, safety, monitoring

# Create database tables
Base.metadata.create_all(bind=engine)

app = FastAPI(
    title="SafeHer AI Backend",
    description="Backend API for SafeHer AI Image Protection & Personal Safety Platform",
    version="2.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(images.router)
app.include_router(auth.router)
app.include_router(safety.router)
app.include_router(monitoring.router)

@app.get("/")
def read_root():
    return {"status": "online", "service": "SafeHer AI Protection & Safety Engine"}
