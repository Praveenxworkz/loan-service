package com.rbih.loanservice.exception;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.rbih.loanservice.dto.response.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	    @ExceptionHandler(
	        MethodArgumentNotValidException.class)
	    public ResponseEntity<ErrorResponse> 
	            handleValidationErrors(
	            MethodArgumentNotValidException ex) {

	        List<String> fieldErrors = ex.getBindingResult()
	                .getFieldErrors()
	                .stream()
	                .map(fe -> fe.getField() 
	                        + ": " + fe.getDefaultMessage())
	                .sorted()
	                .collect(Collectors.toList());

	        ErrorResponse error = ErrorResponse.builder()
	                .status(HttpStatus.BAD_REQUEST.value())
	                .error("Validation Failed")
	                .message("One or more fields failed validation")
	                .fieldErrors(fieldErrors)
	                .timestamp(LocalDateTime.now())
	                .build();

	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body(error);
	    }

	    @ExceptionHandler(
	        HttpMessageNotReadableException.class)
	    public ResponseEntity<ErrorResponse> 
	            handleUnreadableMessage(
	            HttpMessageNotReadableException ex) {

	        ErrorResponse error = ErrorResponse.builder()
	                .status(HttpStatus.BAD_REQUEST.value())
	                .error("Malformed Request")
	                .message("Request body is malformed or "
	                    + "contains an invalid value")
	                .timestamp(LocalDateTime.now())
	                .build();

	        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                .body(error);
	    }

	    @ExceptionHandler(Exception.class)
	    public ResponseEntity<ErrorResponse> 
	            handleGenericException(Exception ex) {

	        ErrorResponse error = ErrorResponse.builder()
	                .status(HttpStatus
	                    .INTERNAL_SERVER_ERROR.value())
	                .error("Internal Server Error")
	                .message("An unexpected error occurred")
	                .timestamp(LocalDateTime.now())
	                .build();

	        return ResponseEntity
	                .status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(error);
	    }
	
}
