import re
from typing import Any, Dict

def to_snake(name: str) -> str:
    name = name.strip()
    name = re.sub(r"[\s\-]+", "_", name)
    name = re.sub(r"(.)([A-Z][a-z]+)", r"\1_\2", name)
    name = re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", name)
    name = name.lower()
    name = re.sub(r"_+", "_", name)
    return name

def normalize_features(payload: Dict[str, Any]) -> Dict[str, Any]:
    return {to_snake(k): v for k, v in payload.items()}
