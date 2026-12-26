package com.shopsphere.product.exception;

import com.shopsphere.product.util.ApiResponse;
import com.shopsphere.product.util.ProductApiResponseMessages;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
            ResourceNotFoundException exception) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ProductApiResponseMessages.RESOURCE_NOT_FOUND_CODE,
                exception.getMessage(),
                null
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResource(
            DuplicateResourceException exception) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ProductApiResponseMessages.DUPLICATE_RESOURCE_CODE,
                exception.getMessage(),
                null
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(
            BusinessException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.BUSINESS_ERROR_CODE,
                exception.getMessage(),
                null
        );
    }

    @ExceptionHandler(InvalidProductStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidProductStatus(
            InvalidProductStatusException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.INVALID_STATUS_CODE,
                exception.getMessage(),
                null
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.VALIDATION_ERROR_CODE,
                ProductApiResponseMessages.VALIDATION_ERROR_MESSAGE,
                errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getConstraintViolations().forEach(violation ->
                errors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.VALIDATION_ERROR_CODE,
                ProductApiResponseMessages.VALIDATION_ERROR_MESSAGE,
                errors
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableMessage(
            HttpMessageNotReadableException exception) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.INVALID_REQUEST_CODE,
                ProductApiResponseMessages.INVALID_REQUEST_MESSAGE,
                null
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
            MissingServletRequestParameterException exception) {

        Map<String, String> errors = Map.of(
                exception.getParameterName(),
                "Required request parameter is missing."
        );

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.INVALID_REQUEST_CODE,
                ProductApiResponseMessages.INVALID_REQUEST_MESSAGE,
                errors
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        Map<String, String> errors = Map.of(
                exception.getName(),
                "Invalid value provided."
        );

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ProductApiResponseMessages.INVALID_REQUEST_CODE,
                ProductApiResponseMessages.INVALID_REQUEST_MESSAGE,
                errors
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception) {

        return buildErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                ProductApiResponseMessages.INVALID_REQUEST_CODE,
                "HTTP method not supported for this endpoint.",
                null
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ProductApiResponseMessages.DUPLICATE_RESOURCE_CODE,
                "Database constraint violation. Check duplicate or related records.",
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGlobalException(
            Exception exception) {

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ProductApiResponseMessages.INTERNAL_SERVER_ERROR_CODE,
                ProductApiResponseMessages.INTERNAL_SERVER_ERROR_MESSAGE,
                null
        );
    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(
            HttpStatus httpStatus,
            int code,
            String message,
            Map<String, String> errors) {

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .code(code)
                .message(message)
                .data(null)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(httpStatus).body(response);
    }
}