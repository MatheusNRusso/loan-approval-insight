# ml_service/app/tools/csv_tools.py

from __future__ import annotations

import io
from typing import List

import pandas as pd


def read_csv_bytes(content: bytes) -> pd.DataFrame:
    try:
        return pd.read_csv(io.BytesIO(content))
    except Exception as e:
        raise ValueError(f"Failed to read CSV: {e}") from e


def ensure_columns(df: pd.DataFrame, expected_cols: List[str]) -> None:

    got = list(df.columns)
    if got != list(expected_cols):
        raise ValueError(
            "CSV columns mismatch.\n"
            f"Expected (order matters): {expected_cols}\n"
            f"Got: {got}"
        )


def df_to_inputs(df: pd.DataFrame, expected_cols: List[str]) -> List[dict]:

    df2 = df.copy()

    # pandas usa NaN; para JSON, melhor None
    df2 = df2.where(pd.notnull(df2), None)

    # garante ordem/seleção
    df2 = df2[expected_cols]

    return df2.to_dict(orient="records")
# def ensure_columns(df, expected):
#     got = list(df.columns)
#
#     missing = [c for c in expected if c not in got]
#     extra = [c for c in got if c not in expected]
#
#     if missing or extra:
#         raise ValueError(
#             "CSV columns mismatch.\n"
#             f"Missing: {missing}\n"
#             f"Extra: {extra}\n"
#             f"Expected set: {expected}\n"
#             f"Got: {got}"
#         )
#
# def df_to_inputs(df, expected):
#     df = df[expected]  # 🔥 reordena
#     return df.to_dict(orient="records")
