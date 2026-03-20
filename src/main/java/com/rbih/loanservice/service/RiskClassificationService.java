package com.rbih.loanservice.service;

import org.springframework.stereotype.Service;

import com.rbih.loanservice.domain.enums.RiskBand;

@Service
public class RiskClassificationService {

	public RiskBand classify(int creditScore) {
        if (creditScore >= 750) {
            return RiskBand.LOW;
        } else if (creditScore >= 650) {
            return RiskBand.MEDIUM;
        } else {
            return RiskBand.HIGH;
        }
    }
	
}
