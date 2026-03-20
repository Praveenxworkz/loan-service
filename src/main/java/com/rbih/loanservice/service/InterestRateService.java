package com.rbih.loanservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import com.rbih.loanservice.domain.enums.EmploymentType;
import com.rbih.loanservice.domain.enums.RiskBand;

@Service
public class InterestRateService {

	    private static final BigDecimal BASE_RATE = 
	            new BigDecimal("12.0");
	    private static final BigDecimal RISK_PREMIUM_MEDIUM = 
	            new BigDecimal("1.5");
	    private static final BigDecimal RISK_PREMIUM_HIGH = 
	            new BigDecimal("3.0");
	    private static final BigDecimal EMP_PREMIUM_SELF_EMP = 
	            new BigDecimal("1.0");
	    private static final BigDecimal SIZE_PREMIUM = 
	            new BigDecimal("0.5");
	    private static final BigDecimal LARGE_LOAN_THRESHOLD = 
	            new BigDecimal("1000000");

	    public BigDecimal calculate(RiskBand riskBand,
	            EmploymentType employmentType,
	            BigDecimal loanAmount) {

	        BigDecimal rate = BASE_RATE
	                .add(riskPremium(riskBand))
	                .add(employmentPremium(employmentType))
	                .add(loanSizePremium(loanAmount));

	        return rate.setScale(2, RoundingMode.HALF_UP);
	    }

	    private BigDecimal riskPremium(RiskBand riskBand) {
	        return switch (riskBand) {
	            case LOW    -> BigDecimal.ZERO;
	            case MEDIUM -> RISK_PREMIUM_MEDIUM;
	            case HIGH   -> RISK_PREMIUM_HIGH;
	        };
	    }

	    private BigDecimal employmentPremium(
	            EmploymentType employmentType) {
	        return switch (employmentType) {
	            case SALARIED      -> BigDecimal.ZERO;
	            case SELF_EMPLOYED -> EMP_PREMIUM_SELF_EMP;
	        };
	    }

	    private BigDecimal loanSizePremium(BigDecimal loanAmount) {
	        return loanAmount.compareTo(LARGE_LOAN_THRESHOLD) > 0
	                ? SIZE_PREMIUM : BigDecimal.ZERO;
	    }
}
