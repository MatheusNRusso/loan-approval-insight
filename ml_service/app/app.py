from fastapi import FastAPI, HTTPException, UploadFile, File
from typing import Union, List

from .settings import settings
from .schemas import (
    LoanApprovalInput,
    LoanApprovalResponse,
    LoanApprovalBatchInput,
    LoanApprovalBatchResponse,
    LoanApprovalItem,
    BatchMeta,
    HealthResponse,
)
from .model_loader import load_model, LoadedModel
from .predictor import predict_one, predict_batch
from .tools.csv_tools import read_csv_bytes, ensure_columns, df_to_inputs


app = FastAPI(title="Loan Approval ML Service", version="1.0.0")

model: LoadedModel | None = None


@app.on_event("startup")
def startup():
    global model
    model = load_model(settings.artifact_path, settings.default_model_version)


@app.get("/health", response_model=HealthResponse)
def health():
    if model is None:
        return HealthResponse(status="down")
    return HealthResponse(status="ok", model_version=model.model_version, threshold=model.threshold)


@app.post("/predict", response_model=LoanApprovalResponse)
def predict(dto: LoanApprovalInput):
    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    p, approved, label = predict_one(model, dto.features)

    return LoanApprovalResponse(
        probability=round(p, 6),
        label=label,
        approved=approved,
        model_version=model.model_version,
        threshold=model.threshold,
    )

@app.post("/predict/batch", response_model=LoanApprovalBatchResponse)
def predict_batch_endpoint(dto: Union[LoanApprovalBatchInput, List[LoanApprovalInput]]):
    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    if isinstance(dto, list):
        inputs = [it.features for it in dto]
    else:
        inputs = [it.features for it in dto.items]

    preds = predict_batch(model, inputs)

    results = [
        LoanApprovalItem(probability=round(p, 6), label=label, approved=approved)
        for (p, approved, label) in preds
    ]

    meta = BatchMeta(
        model_version=model.model_version,
        total=len(results),
        threshold=model.threshold,
    )

    return LoanApprovalBatchResponse(meta=meta, results=results)

@app.post("/predict/batch/csv", response_model=LoanApprovalBatchResponse)
async def predict_batch_csv(file: UploadFile = File(...)) -> LoanApprovalBatchResponse:
    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")

    try:
        content = await file.read()
        df = read_csv_bytes(content)

        ensure_columns(df, model.feature_names)

        inputs = df_to_inputs(df, model.feature_names)

        preds = predict_batch(model, inputs)

        results = [
            LoanApprovalItem(probability=round(p, 6), label=label, approved=approved)
            for (p, approved, label) in preds
        ]

        meta = BatchMeta(
            model_version=model.model_version,
            total=len(results),
            threshold=model.threshold,
        )

        return LoanApprovalBatchResponse(meta=meta, results=results)

    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))
