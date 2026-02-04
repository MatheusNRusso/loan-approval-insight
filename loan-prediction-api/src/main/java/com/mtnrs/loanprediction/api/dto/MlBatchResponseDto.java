package com.mtnrs.loanprediction.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record MlBatchResponseDto(
        BatchMeta meta,
        List<LoanApprovalItemDto> results
) {
    public record BatchMeta(
            @JsonProperty("model_version") String modelVersion,
            int total,
            Double threshold
    ) {}

    public record LoanApprovalItemDto(
            double probability,
            String label,
            boolean approved
    ) {}
}
