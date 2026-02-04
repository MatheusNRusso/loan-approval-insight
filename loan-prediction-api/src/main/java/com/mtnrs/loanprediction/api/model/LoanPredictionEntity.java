package com.mtnrs.loanprediction.api.model;

import com.mtnrs.loanprediction.api.model.enums.PredictionSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@Table(name = "loan_predictions")
@NoArgsConstructor
public class LoanPredictionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant createdAt;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String inputJson;

    private double probability;
    private String label;
    private boolean approved;

    private String modelVersion;
    private double threshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PredictionSource source;

    private LoanPredictionEntity(
            String inputJson,
            double probability,
            String label,
            boolean approved,
            String modelVersion,
            double threshold,
            PredictionSource source
    ) {
        this.inputJson = inputJson;
        this.probability = probability;
        this.label = label;
        this.approved = approved;
        this.modelVersion = modelVersion;
        this.threshold = threshold;
        this.source = source;
    }

    public static LoanPredictionEntity of(
            String inputJson,
            double probability,
            String label,
            boolean approved,
            String modelVersion,
            double threshold,
            PredictionSource source
    ) {
        return new LoanPredictionEntity(
                inputJson,
                probability,
                label,
                approved,
                modelVersion,
                threshold,
                source
        );
    }

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }
}
