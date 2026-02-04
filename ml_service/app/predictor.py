from typing import Any, Dict, List, Tuple
import pandas as pd
from .model_loader import LoadedModel
from .normalizer import normalize_features

APPROVED_LABEL = "APPROVED"
REJECTED_LABEL = "REJECTED"

def _build_X(model: LoadedModel, raw_features: Dict[str, Any]) -> pd.DataFrame:
    row = normalize_features(raw_features)
    X = pd.DataFrame([row])

    # completa colunas faltantes
    for col in model.feature_names:
        if col not in X.columns:
            X[col] = None

    # mantém somente as colunas esperadas e na ordem do treino
    X = X[model.feature_names]
    return X

def predict_one(model: LoadedModel, raw_features: Dict[str, Any]) -> Tuple[float, bool, str]:
    X = _build_X(model, raw_features)

    p = float(model.pipeline.predict_proba(X)[:, 1][0])
    approved = p >= model.threshold
    label = APPROVED_LABEL if approved else REJECTED_LABEL

    return p, approved, label

def predict_batch(model: LoadedModel, items: List[Dict[str, Any]]) -> List[Tuple[float, bool, str]]:
    # build DataFrame “vectorizado”
    rows = [normalize_features(it) for it in items]
    X = pd.DataFrame(rows)

    for col in model.feature_names:
        if col not in X.columns:
            X[col] = None

    X = X[model.feature_names]

    probas = model.pipeline.predict_proba(X)[:, 1]
    out: List[Tuple[float, bool, str]] = []
    for p in probas:
        p = float(p)
        approved = p >= model.threshold
        label = APPROVED_LABEL if approved else REJECTED_LABEL
        out.append((p, approved, label))
    return out
