package com.mtnrs.loanprediction.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record MlLoanRequestDto(

        @NotNull
        @PositiveOrZero
        @JsonProperty("applicant_income")
        Double applicantIncome,

        @NotNull
        @PositiveOrZero
        @JsonProperty("coapplicant_income")
        Double coapplicantIncome,

        @NotNull
        @Min(0)
        @Max(1)
        @JsonProperty("credit_history")
        Integer creditHistory,

        @NotNull
        @Pattern(regexp = "0|1|2|3\\+")
        @JsonProperty("dependents")
        String dependents,

        @NotNull
        @JsonProperty("education")
        String education, // "Graduate" / "Not Graduate"

        @NotNull
        @JsonProperty("gender")
        String gender, // "Male" / "Female"

        @NotNull
        @Positive
        @JsonProperty("loan_amount")
        Double loanAmount,

        @NotNull
        @Positive
        @JsonProperty("loan_amount_term")
        Integer loanAmountTerm,

        @NotNull
        @JsonProperty("married")
        String married, // "Yes" / "No"

        @NotNull
        @JsonProperty("property_area")
        String propertyArea, // "Urban" / "Semiurban" / "Rural"

        @NotNull
        @JsonProperty("self_employed")
        String selfEmployed // "Yes" / "No"
) {
}
