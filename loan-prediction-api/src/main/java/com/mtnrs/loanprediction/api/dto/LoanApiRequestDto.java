package com.mtnrs.loanprediction.api.dto;

import jakarta.validation.constraints.*;

import com.mtnrs.loanprediction.api.model.enums.*;

public record LoanApiRequestDto(

        @NotNull
        Gender gender,

        @NotNull
        YesNo married,

        @NotNull
        @Pattern(regexp = "0|1|2|3\\+", message = "dependents must be one of: 0,1,2,3+")
        String dependents,

        @NotNull
        Education education,

        @NotNull
        YesNo selfEmployed,

        @NotNull
        @PositiveOrZero
        Double applicantIncome,

        @NotNull
        @PositiveOrZero
        Double coapplicantIncome,

        @NotNull
        @Positive
        Double loanAmount,

        @NotNull
        @Positive
        Integer loanAmountTerm,

        @NotNull
        @Min(0) @Max(1)
        Integer creditHistory,

        @NotNull
        PropertyArea propertyArea
) {}
