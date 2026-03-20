package com.rbih.loanservice.domain.model;

import java.util.List;

import com.rbih.loanservice.domain.enums.RejectionReason;
import com.rbih.loanservice.domain.enums.RiskBand;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EligibilityResult {

	private final boolean eligible;
    private final RiskBand riskBand;
    private final List<RejectionReason> rejectionReasons;

    public boolean isRejected() {
        return !eligible;
    }
	
}
