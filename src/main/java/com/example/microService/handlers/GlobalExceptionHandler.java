package com.example.microService.handlers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import com.example.microService.dto.global.ErrorResponse;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex
    ) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(400, ex.getMessage()));
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> handleInput(
            ServerWebInputException ex
    ) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(400, "Некорректные данные"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException ex
    ) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(
                        new ErrorResponse(
                                ex.getStatusCode().value(),
                                ex.getReason()
                        )
                );
    }

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<ErrorResponse> handleWebClient(
            WebClientResponseException ex
    ) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(
                        new ErrorResponse(
                                ex.getStatusCode().value(),
                                ex.getResponseBodyAsString()
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(
            Exception ex
    ) {
        log.error("Unexpected error", ex);

        return ResponseEntity.internalServerError()
                .body(
                        new ErrorResponse(
                                500,
                                "Internal server error"
                        )
                );
    }
}