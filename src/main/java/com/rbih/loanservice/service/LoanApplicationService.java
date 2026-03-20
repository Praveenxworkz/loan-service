package com.rbih.loanservice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.rbih.loanservice.domain.enums.ApplicationStatus;
import com.rbih.loanservice.domain.enums.RejectionReason;
import com.rbih.loanservice.domain.model.EligibilityResult;
import com.rbih.loanservice.domain.model.LoanApplication;
import com.rbih.loanservice.dto.request.LoanApplicationRequest;
import com.rbih.loanservice.dto.response.LoanApplicationResponse;
import com.rbih.loanservice.dto.response.LoanOfferResponse;
import com.rbih.loanservice.repository.LoanApplicationRepository;

import jakarta.transaction.Transactional;

@Service
public class LoanApplicationService {
	
	    private static final BigDecimal FIFTY_PERCENT =
	            new BigDecimal("0.50");

	    private final EligibilityService eligibilityService;
	    private final InterestRateService interestRateService;
	    private final EmiCalculatorService emiCalculatorService;
	    private final LoanApplicationRepository repository;

	    public LoanApplicationService(
	            EligibilityService eligibilityService,
	            InterestRateService interestRateService,
	            EmiCalculatorService emiCalculatorService,
	            LoanApplicationRepository repository) {
	        this.eligibilityService = eligibilityService;
	        this.interestRateService = interestRateService;
	        this.emiCalculatorService = emiCalculatorService;
	        this.repository = repository;
	    }

	    @Transactional
	    public LoanApplicationResponse process(
	            LoanApplicationRequest request) {

	        String applicationId = 
	                UUID.randomUUID().toString();

	        EligibilityResult eligibility = 
	                eligibilityService.evaluate(request);

	        if (eligibility.isRejected()) {
	            return persistAndBuildRejectedResponse(
	                    applicationId, request,
	                    eligibility.getRejectionReasons());
	        }

	        BigDecimal annualRate = 
	                interestRateService.calculate(
	                    eligibility.getRiskBand(),
	                    request.getApplicant().getEmploymentType(),
	                    request.getLoan().getAmount());

	        int tenureMonths = 
	                request.getLoan().getTenureMonths();
	        BigDecimal emi = emiCalculatorService.calculateEmi(
	                request.getLoan().getAmount(),
	                annualRate, tenureMonths);
	        BigDecimal totalPayable = 
	                emiCalculatorService.calculateTotalPayable(
	                        emi, tenureMonths);

	        BigDecimal fiftyPercentOfIncome = request
	                .getApplicant().getMonthlyIncome()
	                .multiply(FIFTY_PERCENT);

	        if (emi.compareTo(fiftyPercentOfIncome) > 0) {
	            return persistAndBuildRejectedResponse(
	                    applicationId, request,
	                    List.of(RejectionReason
	                        .EMI_EXCEEDS_50_PERCENT_OF_INCOME));
	        }

	        LoanOfferResponse offer = LoanOfferResponse.builder()
	                .interestRate(annualRate)
	                .tenureMonths(tenureMonths)
	                .emi(emi)
	                .totalPayable(totalPayable)
	                .build();

	        LoanApplication entity = buildEntity(
	                applicationId, request,
	                ApplicationStatus.APPROVED,
	                eligibility, annualRate, emi,
	                totalPayable, tenureMonths, null);
	        repository.save(entity);

	        return LoanApplicationResponse.builder()
	                .applicationId(applicationId)
	                .status(ApplicationStatus.APPROVED)
	                .riskBand(eligibility.getRiskBand())
	                .offer(offer)
	                .build();
	    }

	    private LoanApplicationResponse 
	            persistAndBuildRejectedResponse(
	                    String applicationId,
	                    LoanApplicationRequest request,
	                    List<RejectionReason> reasons) {

	        LoanApplication entity = buildEntity(
	                applicationId, request,
	                ApplicationStatus.REJECTED,
	                null, null, null, null, null, reasons);
	        repository.save(entity);

	        List<String> reasonStrings = reasons.stream()
	                .map(RejectionReason::name)
	                .collect(Collectors.toList());

	        return LoanApplicationResponse.builder()
	                .applicationId(applicationId)
	                .status(ApplicationStatus.REJECTED)
	                .riskBand(null)
	                .rejectionReasons(reasonStrings)
	                .build();
	    }

	    private LoanApplication buildEntity(
	            String applicationId,
	            LoanApplicationRequest request,
	            ApplicationStatus status,
	            EligibilityResult eligibility,
	            BigDecimal annualRate,
	            BigDecimal emi,
	            BigDecimal totalPayable,
	            Integer tenureMonths,
	            List<RejectionReason> rejectionReasons) {

	        String rejectionStr = 
	                (rejectionReasons != null && 
	                !rejectionReasons.isEmpty())
	                ? rejectionReasons.stream()
	                    .map(RejectionReason::name)
	                    .collect(Collectors.joining(","))
	                : null;

	        return LoanApplication.builder()
	                .applicationId(applicationId)
	                .applicantName(
	                    request.getApplicant().getName())
	                .applicantAge(
	                    request.getApplicant().getAge())
	                .monthlyIncome(
	                    request.getApplicant().getMonthlyIncome())
	                .employmentType(
	                    request.getApplicant().getEmploymentType())
	                .creditScore(
	                    request.getApplicant().getCreditScore())
	                .loanAmount(request.getLoan().getAmount())
	                .tenureMonths(
	                    request.getLoan().getTenureMonths())
	                .loanPurpose(request.getLoan().getPurpose())
	                .status(status)
	                .riskBand(eligibility != null 
	                    ? eligibility.getRiskBand() : null)
	                .offeredInterestRate(annualRate)
	                .offeredTenureMonths(tenureMonths)
	                .offeredEmi(emi)
	                .offeredTotalPayable(totalPayable)
	                .rejectionReasons(rejectionStr)
	                .build();
	    }
	
}
