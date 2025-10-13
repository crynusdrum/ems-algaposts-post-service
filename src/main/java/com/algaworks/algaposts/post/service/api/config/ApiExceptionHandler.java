package com.algaworks.algaposts.post.service.api.config;


import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//@RestControllerAdvice
//public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
//
//
//    @ExceptionHandler(ResponseStatusException.class)
//    public ProblemDetail handle(ResponseStatusException exception) {
//        ProblemDetail problemDetail = ProblemDetail.forStatus(exception.getStatusCode());
//
//        problemDetail.setTitle(getErrorName(exception.getStatusCode().value()));
//        problemDetail.setDetail(exception.getReason());
//        problemDetail.setType(URI.create("/errors/" + exception.getStatusCode().value()));
//
//        return problemDetail;
//    }
//
//    private String getErrorName(int status) {
//        return switch (status) {
//            case 400 -> "Bad Request";
//            case 404 -> "Not Found";
//            case 422 -> "Unprocessable Entity";
//            case 500 -> "Internal Server Error";
//            default -> "Error";
//        };
//    }
//
//}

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
                    String field = error instanceof FieldError
                            ? ((FieldError) error).getField()
                            : error.getObjectName();
                    String message = error.getDefaultMessage();
                    return Map.of("field", field, "message", message);
                })
                .collect(Collectors.toList());

        // Create a built-in ProblemDetail
        ProblemDetail problemDetail = ProblemDetail.forStatus(httpStatus);
        //problemDetail.setType(URI.create("/errors/" + ex.getStatusCode().value()));
        problemDetail.setTitle("Validation Error");
        problemDetail.setDetail("One or more fields are invalid.Please, fix it, and try again.");
        problemDetail.setProperty("timestamp", OffsetDateTime.now());
        problemDetail.setProperty("violations", violations);
       // problemDetail.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));

        return handleExceptionInternal(ex, problemDetail, headers, httpStatus, request);
    }
}
