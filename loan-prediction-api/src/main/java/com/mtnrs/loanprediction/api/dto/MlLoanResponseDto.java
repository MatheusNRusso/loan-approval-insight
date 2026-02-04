package com.mtnrs.loanprediction.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MlLoanResponseDto(
        double probability,
        String label,
        boolean approved,
        @JsonProperty("model_version")
        String modelVersion,
        double threshold
) {}
