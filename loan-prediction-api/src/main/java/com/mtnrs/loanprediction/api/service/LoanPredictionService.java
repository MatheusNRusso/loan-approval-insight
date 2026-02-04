package com.mtnrs.loanprediction.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtnrs.loanprediction.api.client.MlClient;
import com.mtnrs.loanprediction.api.dto.*;
import com.mtnrs.loanprediction.api.mapper.LoanPredictionMapper;
import com.mtnrs.loanprediction.api.model.LoanPredictionEntity;
import com.mtnrs.loanprediction.api.model.enums.PredictionSource;
import com.mtnrs.loanprediction.api.repository.LoanPredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanPredictionService {

    private final MlClient mlClient;
    private final LoanPredictionRepository loanPredictionRepository;
    private final LoanPredictionMapper loanMapper;
    private final ObjectMapper objectMapper;

    public MlLoanResponseDto predict(LoanApiRequestDto input) {

        var mlRequest = loanMapper.toMlRequest(input);

        var inputJson = toJson(mlRequest);

        var ml = mlClient.predict(mlRequest);

        var entityFraud = LoanPredictionEntity.of(
                inputJson,
                ml.probability(),
                ml.label(),
                ml.approved(),
                ml.modelVersion(),
                ml.threshold(),
                PredictionSource.API_SINGLE
        );

        loanPredictionRepository.save(entityFraud);
        return new MlLoanResponseDto(
                ml.probability(),
                ml.label(),
                ml.approved(),
                ml.modelVersion(),
                ml.threshold()
        );
    }

    public MlBatchResponseDto predictBatch(List<LoanApiRequestDto> items) {

        List<LoanMlRequestDto> mlFeatures = items.stream()
                .map(loanMapper::toMlRequest)
                .toList();

        var body = new LoanBatchRequestDto(mlFeatures);

        return mlClient.predictBatchJson(body);

    }

    public MlBatchResponseDto predictBatchCsv(MultipartFile file) throws IOException {
        return mlClient.predictBatchCsv(file.getBytes(), file.getOriginalFilename());
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize input to JSON", e);
        }
    }
}
