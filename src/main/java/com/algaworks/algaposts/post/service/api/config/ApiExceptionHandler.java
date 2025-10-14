package com.algaworks.algaposts.post.service.api.config;


import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;


@ControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;

        // Collect validation errors
        List<Map<String, String>> violations = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    String field = (error instanceof FieldError fieldError)
                            ? fieldError.getField()
                            : error.getObjectName();
                    String message = error.getDefaultMessage();
                    return Map.of("field", field, "message", message);
                })
                .toList();


        ProblemDetail problemDetail = ProblemDetail.forStatus(httpStatus);
        problemDetail.setTitle("Validation Error");
        problemDetail.setDetail("One or more fields are invalid.Please, fix it, and try again.");
        problemDetail.setProperty("timestamp", OffsetDateTime.now());
        problemDetail.setProperty("violations", violations);
        problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return handleExceptionInternal(ex, problemDetail, headers, httpStatus, request);
    }
}
