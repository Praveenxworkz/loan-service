package com.rbih.loanservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rbih.loanservice.dto.request.LoanApplicationRequest;
import com.rbih.loanservice.dto.response.LoanApplicationResponse;
import com.rbih.loanservice.service.LoanApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/applications")
public class LoanApplicationController {

	    private final LoanApplicationService 
	            loanApplicationService;

	    public LoanApplicationController(
	            LoanApplicationService loanApplicationService) {
	        this.loanApplicationService = loanApplicationService;
	    }

	    @PostMapping
	    public ResponseEntity<LoanApplicationResponse> 
	            createApplication(
	            @Valid @RequestBody 
	            LoanApplicationRequest request) {

	        LoanApplicationResponse response = 
	                loanApplicationService.process(request);

	        HttpStatus httpStatus = 
	                switch (response.getStatus()) {
	                    case APPROVED -> HttpStatus.CREATED;
	                    case REJECTED -> HttpStatus.OK;
	                };

	        return ResponseEntity.status(httpStatus)
	                .body(response);
	    }
	
}
