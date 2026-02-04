package com.mtnrs.loanprediction.api.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mtnrs.loanprediction.api.dto.LoanBatchRequestDto;
import com.mtnrs.loanprediction.api.dto.LoanMlRequestDto;
import com.mtnrs.loanprediction.api.dto.MlBatchResponseDto;
import com.mtnrs.loanprediction.api.dto.MlLoanResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class MlClient {

    private final WebClient mlWebClient;
    private final ObjectMapper objectMapper;

    public MlLoanResponseDto predict(LoanMlRequestDto loanInputDto) {
        try {
            System.out.println("JSON enviado para python:");
            System.out.println(objectMapper.writeValueAsString(loanInputDto));

            return mlWebClient.post()
                    .uri("/predict")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(loanInputDto)
                    .retrieve()
                    .bodyToMono(MlLoanResponseDto.class)
                    .block();

        } catch (WebClientResponseException e) {

            System.out.println("ML STATUS: " + e.getStatusCode());
            System.out.println("ML BODY: " + e.getResponseBodyAsString());
            throw e;

        } catch (WebClientRequestException e) {
            System.out.println("ML REQUEST ERROR: " + e.getMessage());
            throw e;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public MlBatchResponseDto predictBatchJson(LoanBatchRequestDto items) {
        try {
            System.out.println("JSON BATCH enviado para python:");
            System.out.println(objectMapper.writeValueAsString(items));

            return mlWebClient.post()
                    .uri("/predict/batch")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(items)
                    .retrieve()
                    .bodyToMono(MlBatchResponseDto.class)
                    .block();

        } catch (WebClientResponseException e) {
            System.out.println("ML STATUS: " + e.getStatusCode());
            System.out.println("ML BODY: " + e.getResponseBodyAsString());
            throw e;

        } catch (WebClientRequestException e) {
            System.out.println("ML REQUEST ERROR: " + e.getMessage());
            throw e;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public MlBatchResponseDto predictBatchCsv(byte[] csvBytes, String filename) {
        try {
            MultipartBodyBuilder builder = new MultipartBodyBuilder();

            builder.part("file", new ByteArrayResource(csvBytes) {
                        @Override
                        public String getFilename() {
                            return filename;
                        }
                    })
                    .contentType(MediaType.valueOf("text/csv"));

            return mlWebClient.post()
                    .uri("/predict/batch/csv")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(MlBatchResponseDto.class)
                    .block();

        } catch (WebClientResponseException e) {
            System.out.println("ML STATUS: " + e.getStatusCode());
            System.out.println("ML BODY: " + e.getResponseBodyAsString());
            throw e;

        } catch (WebClientRequestException e) {
            System.out.println("ML REQUEST ERROR: " + e.getMessage());
            throw e;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
