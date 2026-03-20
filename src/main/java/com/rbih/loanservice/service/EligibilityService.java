package com.rbih.loanservice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.rbih.loanservice.domain.enums.RejectionReason;
import com.rbih.loanservice.domain.enums.RiskBand;
import com.rbih.loanservice.domain.model.EligibilityResult;
import com.rbih.loanservice.dto.request.LoanApplicationRequest;

@Service
public class EligibilityService {

	    private static final int MIN_CREDIT_SCORE = 600;
	    private static final int MAX_AGE_PLUS_TENURE = 65;
	    private static final BigDecimal SIXTY_PERCENT = 
	            new BigDecimal("0.60");
	    private static final int MONTHS_IN_YEAR = 12;

	    private final RiskClassificationService 
	            riskClassificationService;
	    private final EmiCalculatorService emiCalculatorService;
	    private final InterestRateService interestRateService;

	    public EligibilityService(
	            RiskClassificationService riskClassificationService,
	            EmiCalculatorService emiCalculatorService,
	            InterestRateService interestRateService) {
	        this.riskClassificationService = 
	                riskClassificationService;
	        this.emiCalculatorService = emiCalculatorService;
	        this.interestRateService = interestRateService;
	    }

	    public EligibilityResult evaluate(
	            LoanApplicationRequest request) {

	        int creditScore = 
	                request.getApplicant().getCreditScore();
	        int age = request.getApplicant().getAge();
	        int tenureMonths = 
	                request.getLoan().getTenureMonths();
	        BigDecimal income = 
	                request.getApplicant().getMonthlyIncome();
	        BigDecimal amount = request.getLoan().getAmount();

	        List<RejectionReason> reasons = new ArrayList<>();

	        // Rule 1: Credit score >= 600
	        if (creditScore < MIN_CREDIT_SCORE) {
	            reasons.add(RejectionReason.LOW_CREDIT_SCORE);
	        }

	        // Rule 2: age + tenure years <= 65
	        double tenureYears = 
	                (double) tenureMonths / MONTHS_IN_YEAR;
	        if (age + tenureYears > MAX_AGE_PLUS_TENURE) {
	            reasons.add(
	                RejectionReason.AGE_TENURE_LIMIT_EXCEEDED);
	        }

	        // Rule 3: EMI <= 60% of income
	        RiskBand tentativeRiskBand = 
	                creditScore >= MIN_CREDIT_SCORE
	                ? riskClassificationService.classify(
	                        creditScore)
	                : RiskBand.HIGH;

	        BigDecimal annualRate = interestRateService.calculate(
	                tentativeRiskBand,
	                request.getApplicant().getEmploymentType(),
	                amount);

	        BigDecimal emi = emiCalculatorService.calculateEmi(
	                amount, annualRate, tenureMonths);

	        BigDecimal sixtyPercentOfIncome = 
	                income.multiply(SIXTY_PERCENT);

	        if (emi.compareTo(sixtyPercentOfIncome) > 0) {
	            reasons.add(
	                RejectionReason.EMI_EXCEEDS_60_PERCENT);
	        }

	        if (!reasons.isEmpty()) {
	            return EligibilityResult.builder()
	                    .eligible(false)
	                    .riskBand(null)
	                    .rejectionReasons(reasons)
	                    .build();
	        }

	        RiskBand riskBand = 
	                riskClassificationService.classify(
	                        creditScore);
	        return EligibilityResult.builder()
	                .eligible(true)
	                .riskBand(riskBand)
	                .rejectionReasons(List.of())
	                .build();
	    }
	
}
