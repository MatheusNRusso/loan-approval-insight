from dataclasses import dataclass
from pathlib import Path
import joblib

@dataclass
class LoadedModel:
    pipeline: object
    threshold: float
    feature_names: list[str]
    target: str
    model_version: str

def load_model(artifact_path: Path, default_model_version: str) -> LoadedModel:
    art = joblib.load(artifact_path)

    return LoadedModel(
        pipeline=art["pipeline"],
        threshold=float(art.get("threshold", 0.5)),
        feature_names=list(art["feature_names"]),
        target=str(art.get("target", "loan_status")),
        model_version=str(art.get("model_version", default_model_version)),
    )
