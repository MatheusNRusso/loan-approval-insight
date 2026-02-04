package com.mtnrs.loanprediction.api.controller;

import com.mtnrs.loanprediction.api.dto.*;
import com.mtnrs.loanprediction.api.service.LoanPredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/loan")
@RequiredArgsConstructor
public class LoanPredictionController {

    private final LoanPredictionService loanPredictionService;

    @PostMapping("/predict")
    public MlLoanResponseDto predict(@Valid @RequestBody LoanApiRequestDto input) {
        return loanPredictionService.predict(input);
    }

    @PostMapping("/predict/batch")
    public MlBatchResponseDto predictBatch(@Valid @RequestBody List<LoanApiRequestDto> items) {
        return loanPredictionService.predictBatch(items);
    }

    @PostMapping(value = "/predict/batch/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MlBatchResponseDto predictBatchCsv(@RequestPart("file") MultipartFile file) throws IOException {
        return loanPredictionService.predictBatchCsv(file);
    }
}
