package com.rbih.loanservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.rbih.loanservice.domain.enums.ApplicationStatus;
import com.rbih.loanservice.domain.enums.EmploymentType;
import com.rbih.loanservice.domain.enums.LoanPurpose;
import com.rbih.loanservice.domain.enums.RiskBand;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loan_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {

	    @Id
	    @Column(name = "application_id")
	    private String applicationId;

	    @Column(nullable = false)
	    private String applicantName;

	    @Column(nullable = false)
	    private int applicantAge;

	    @Column(nullable = false, precision = 15, scale = 2)
	    private BigDecimal monthlyIncome;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private EmploymentType employmentType;

	    @Column(nullable = false)
	    private int creditScore;

	    @Column(nullable = false, precision = 15, scale = 2)
	    private BigDecimal loanAmount;

	    @Column(nullable = false)
	    private int tenureMonths;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private LoanPurpose loanPurpose;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private ApplicationStatus status;

	    @Enumerated(EnumType.STRING)
	    @Column
	    private RiskBand riskBand;

	    @Column(precision = 5, scale = 2)
	    private BigDecimal offeredInterestRate;

	    @Column
	    private Integer offeredTenureMonths;

	    @Column(precision = 15, scale = 2)
	    private BigDecimal offeredEmi;

	    @Column(precision = 15, scale = 2)
	    private BigDecimal offeredTotalPayable;

	    @Column(length = 512)
	    private String rejectionReasons;

	    @Column(nullable = false)
	    private LocalDateTime createdAt;

	    @PrePersist
	    public void prePersist() {
	        if (createdAt == null) {
	            createdAt = LocalDateTime.now();
	        }
	    }
}
