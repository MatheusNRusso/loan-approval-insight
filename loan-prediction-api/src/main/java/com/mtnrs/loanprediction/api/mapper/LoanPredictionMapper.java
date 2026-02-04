package com.mtnrs.loanprediction.api.mapper;

import com.mtnrs.loanprediction.api.dto.LoanApiRequestDto;
import com.mtnrs.loanprediction.api.dto.MlLoanRequestDto;
import com.mtnrs.loanprediction.api.dto.LoanMlRequestDto;
import com.mtnrs.loanprediction.api.model.enums.Education;
import com.mtnrs.loanprediction.api.model.enums.Gender;
import com.mtnrs.loanprediction.api.model.enums.PropertyArea;
import com.mtnrs.loanprediction.api.model.enums.YesNo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoanPredictionMapper {
    MlLoanRequestDto toMlDto(LoanApiRequestDto loanApiRequestDto);

    default LoanMlRequestDto toMlRequest(LoanApiRequestDto apiDto) {
        return new LoanMlRequestDto(toMlDto(apiDto));
    }

    default String toMlYesNo(YesNo v) {
        return v == YesNo.YES ? "Yes" : "No";
    }

    default String toMlGender(Gender v) {
        return v == Gender.MALE ? "Male" : "Female";
    }

    default String toMlEducation(Education v) {
        return v == Education.GRADUATE ? "Graduate" : "Not Graduate";
    }

    default String toMlPropertyArea(PropertyArea v) {
        return switch (v) {
            case URBAN -> "Urban";
            case SEMIURBAN -> "Semiurban";
            case RURAL -> "Rural";
        };
    }
}
