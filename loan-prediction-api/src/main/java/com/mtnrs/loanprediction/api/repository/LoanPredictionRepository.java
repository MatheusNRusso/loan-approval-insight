package com.mtnrs.loanprediction.api.repository;

import com.mtnrs.loanprediction.api.model.LoanPredictionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanPredictionRepository extends JpaRepository<LoanPredictionEntity, Long> {
}
