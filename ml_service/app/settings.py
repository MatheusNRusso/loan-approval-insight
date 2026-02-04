from pydantic import BaseModel
from pathlib import Path

class Settings(BaseModel):
    artifact_path: Path = Path("./artifacts/loan_model_production.joblib")
    default_model_version: str = "loan-approval-lr-v1"

settings = Settings()
