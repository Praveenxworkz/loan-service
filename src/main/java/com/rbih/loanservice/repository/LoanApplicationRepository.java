package com.rbih.loanservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.rbih.loanservice.domain.model.LoanApplication;

@Repository
public interface LoanApplicationRepository extends 
         JpaRepository<LoanApplication, String>{
	
}
