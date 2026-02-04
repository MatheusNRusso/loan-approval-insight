package com.mtnrs.loanprediction.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record LoanMlRequestDto(
        @NotNull
        @JsonProperty("features")
        MlLoanRequestDto features
) {}
