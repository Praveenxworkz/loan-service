package com.rbih.loanservice.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

@Service
public class EmiCalculatorService {

	    private static final RoundingMode ROUNDING = 
	            RoundingMode.HALF_UP;
	    private static final MathContext MC = 
	            new MathContext(20, ROUNDING);
	    private static final BigDecimal MONTHS_IN_YEAR = 
	            new BigDecimal("12");
	    private static final BigDecimal HUNDRED = 
	            new BigDecimal("100");

	    public BigDecimal calculateEmi(BigDecimal principal,
	            BigDecimal annualRatePercent,
	            int tenureMonths) {

	        BigDecimal monthlyRate = annualRatePercent
	                .divide(MONTHS_IN_YEAR, MC)
	                .divide(HUNDRED, MC);

	        BigDecimal onePlusR = 
	                BigDecimal.ONE.add(monthlyRate, MC);
	        BigDecimal onePlusRPowN = 
	                onePlusR.pow(tenureMonths, MC);

	        BigDecimal numerator = principal
	                .multiply(monthlyRate, MC)
	                .multiply(onePlusRPowN, MC);

	        BigDecimal denominator = 
	                onePlusRPowN.subtract(BigDecimal.ONE, MC);

	        return numerator.divide(denominator, 2, ROUNDING);
	    }

	    public BigDecimal calculateTotalPayable(
	            BigDecimal emi, int tenureMonths) {
	        return emi.multiply(new BigDecimal(tenureMonths))
	                .setScale(2, ROUNDING);
	    }
	
}
