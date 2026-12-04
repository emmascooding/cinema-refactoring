from fastapi import FastAPI
from pydantic import BaseModel, Field
from typing import List

app = FastAPI(
    title="Cinema-Java Recommendation & Surge Pricing API",
    description="External microservice providing personalized movie recommendations and dynamic demand surge factors.",
    version="1.0.0"
)

# --- Pydantic Schemas (Contract with Java Adapter) ---

class RecommendedMovie(BaseModel):
    movie_id: str = Field(..., example="M001")
    title: str = Field(..., example="Dune: Part Two")
    genre: str = Field(..., example="Sci-Fi")
    match_score: float = Field(..., ge=0.0, le=1.0, example=0.94)

class RecommendationResponse(BaseModel):
    user_id: int
    recommendations: List[RecommendedMovie]

class SurgeRequest(BaseModel):
    showtime_id: str
    occupancy_rate: float = Field(..., ge=0.0, le=1.0)

class SurgeResponse(BaseModel):
    showtime_id: str
    surge_multiplier: float

# --- Catalog Seed for Deterministic Recommendations ---

CATALOG = [
    RecommendedMovie(movie_id="M001", title="Dune: Part Two", genre="Sci-Fi", match_score=0.95),
    RecommendedMovie(movie_id="M002", title="Oppenheimer", genre="Drama", match_score=0.91),
    RecommendedMovie(movie_id="M003", title="Spider-Man: Across the Spider-Verse", genre="Animation", match_score=0.88),
    RecommendedMovie(movie_id="M004", title="Interstellar", genre="Sci-Fi", match_score=0.86),
]

# --- REST Endpoints ---

@app.get("/health")
def health_check():
    return {"status": "ok"}

@app.get("/recommendations/{user_id}", response_model=RecommendationResponse)
def get_recommendations(user_id: int):
    # Rotate top 3 recommendations deterministically based on user_id
    if user_id <= 0:
        selected = CATALOG[:3]
    else:
        offset = user_id % len(CATALOG)
        rotated = CATALOG[offset:] + CATALOG[:offset]
        selected = rotated[:3]

    return RecommendationResponse(user_id=user_id, recommendations=selected)

@app.post("/pricing/surge-factor", response_model=SurgeResponse)
def calculate_surge_factor(payload: SurgeRequest):
    # Apply demand surge when theater occupancy exceeds 75%
    if payload.occupancy_rate >= 0.90:
        multiplier = 1.25
    elif payload.occupancy_rate >= 0.75:
        multiplier = 1.15
    else:
        multiplier = 1.00

    return SurgeResponse(showtime_id=payload.showtime_id, surge_multiplier=multiplier)