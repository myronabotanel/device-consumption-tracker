package org.example.handlers;

import org.example.handlers.exceptions.CustomException;
import org.example.handlers.exceptions.ExceptionHandlerResponseDTO;
import org.example.handlers.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice(annotations = RestController.class)
public class RestExceptionHandler {

    /**
     * Handler pentru CustomException (inclusiv ResourceNotFoundException)
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ExceptionHandlerResponseDTO> handleCustomException(
            CustomException ex, WebRequest request) {

        ExceptionHandlerResponseDTO response = new ExceptionHandlerResponseDTO(
                ex.getResource(),
                ex.getStatus().getReasonPhrase(),
                ex.getStatus().value(),
                ex.getMessage(),
                ex.getValidationErrors(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(response, ex.getStatus());
    }

    /**
     * Handler pentru RuntimeException generic (Username already exists, etc.)
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ExceptionHandlerResponseDTO> handleRuntimeException(
            RuntimeException ex, WebRequest request) {

        ExceptionHandlerResponseDTO response = new ExceptionHandlerResponseDTO(
                "User",
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                new ArrayList<>(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handler pentru erori de validare (@Valid în controller)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionHandlerResponseDTO> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {

        List<String> errors = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(error.getField() + ": " + error.getDefaultMessage());
        }

        ExceptionHandlerResponseDTO response = new ExceptionHandlerResponseDTO(
                "Validation",
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed",
                errors,
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handler pentru orice alte excepții neprevăzute
     */
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ExceptionHandlerResponseDTO> handleGlobalException(
            Exception ex, WebRequest request) {

        ExceptionHandlerResponseDTO response = new ExceptionHandlerResponseDTO(
                "Server",
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred: " + ex.getMessage(),
                new ArrayList<>(),
                request.getDescription(false).replace("uri=", "")
        );

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}