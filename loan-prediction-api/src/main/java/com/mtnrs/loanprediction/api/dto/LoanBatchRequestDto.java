// LoanBatchRequestDto.java
package com.mtnrs.loanprediction.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record LoanBatchRequestDto(
        @NotEmpty
        List<@Valid LoanMlRequestDto> items
) {}
