package com.rbih.loanservice.dto.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rbih.loanservice.domain.enums.ApplicationStatus;
import com.rbih.loanservice.domain.enums.RiskBand;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoanApplicationResponse {

	private String applicationId;
    private ApplicationStatus status;
    private RiskBand riskBand;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LoanOfferResponse offer;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<String> rejectionReasons;
	
}
