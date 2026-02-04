from pydantic import BaseModel, Field, ConfigDict
from typing import Dict, Any, List, Optional


class LoanApprovalInput(BaseModel):
    features: Dict[str, Any] = Field(
        ...,
        description="Loan features in snake_case or camelCase",
        examples=[
            {
                "gender": "Male",
                "married": "Yes",
                "dependents": "0",
                "education": "Graduate",
                "self_employed": "No",
                "applicant_income": 5849,
                "coapplicant_income": 0,
                "loan_amount": 128,
                "loan_amount_term": 360,
                "credit_history": 1,
                "property_area": "Urban",
            }
        ],
    )


class LoanApprovalBatchInput(BaseModel):
    model_config = ConfigDict(
        json_schema_extra={
            "examples": [
                {
                    "items": [
                        {
                            "features": {
                                "gender": "Male",
                                "married": "Yes",
                                "dependents": "0",
                                "education": "Graduate",
                                "self_employed": "No",
                                "applicant_income": 5849,
                                "coapplicant_income": 0,
                                "loan_amount": 128,
                                "loan_amount_term": 360,
                                "credit_history": 1,
                                "property_area": "Urban",
                            }
                        },
                        {
                            "features": {
                                "gender": "Female",
                                "married": "No",
                                "dependents": "2",
                                "education": "Not Graduate",
                                "self_employed": "Yes",
                                "applicant_income": 2500,
                                "coapplicant_income": 0,
                                "loan_amount": 180,
                                "loan_amount_term": 360,
                                "credit_history": 0,
                                "property_area": "Rural",
                            }
                        },
                    ]
                }
            ]
        }
    )

    items: List[LoanApprovalInput] = Field(
        ...,
        min_length=1,
        description="List of loan approval requests",
    )


class LoanApprovalResponse(BaseModel):
    probability: float = Field(..., ge=0, le=1, examples=[0.814977])
    label: str = Field(..., examples=["APPROVED"])
    approved: bool = Field(..., examples=[True])
    model_version: str = Field(..., examples=["loan-approval-lr-v1"])
    threshold: float = Field(..., ge=0, le=1, examples=[0.5])


class LoanApprovalItem(BaseModel):
    probability: float = Field(..., ge=0, le=1, examples=[0.214233])
    label: str = Field(..., examples=["REJECTED"])
    approved: bool = Field(..., examples=[False])


class BatchMeta(BaseModel):
    model_version: str = Field(..., examples=["loan-approval-lr-v1"])
    total: int = Field(..., ge=1, examples=[2])
    threshold: float = Field(..., ge=0, le=1, examples=[0.5])


class LoanApprovalBatchResponse(BaseModel):
    meta: BatchMeta
    results: List[LoanApprovalItem]


class HealthResponse(BaseModel):
    status: str = Field(..., examples=["ok"])
    model_version: Optional[str] = Field(default=None, examples=["loan-approval-lr-v1"])
    threshold: Optional[float] = Field(default=None, ge=0, le=1, examples=[0.5])
