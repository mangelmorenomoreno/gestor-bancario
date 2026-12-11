package com.gestorbancario.cuentas.infrastructure.exception;

import com.gestorbancario.cuentas.crosscutting.domain.common.ErrorDetail;
import com.gestorbancario.cuentas.crosscutting.messages.ErrorMessage;
import com.gestorbancario.cuentas.domain.exception.ConflictException;
import com.gestorbancario.cuentas.domain.exception.DomainException;
import com.gestorbancario.cuentas.domain.exception.NotFoundException;
import com.gestorbancario.cuentas.domain.exception.MovimientoInvalidoException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetail> handleDomain(DomainException exception) {

        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;

        if (exception instanceof NotFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else if (exception instanceof ConflictException) {
            status = HttpStatus.CONFLICT;
        } else if (exception instanceof MovimientoInvalidoException) {
            status = HttpStatus.BAD_REQUEST;
        }

        return ResponseEntity.status(status)
                .body(problem(status, exception.getCode(), exception.getMessage()));

    }

    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    public ResponseEntity<ProblemDetail> handleInvalidRequest(Exception exception) {

        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, ErrorMessage.INVALID_REQUEST));

    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleConflict(DataIntegrityViolationException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(problem(HttpStatus.CONFLICT, ErrorMessage.CONFLICT));

    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<ErrorDetail> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorDetail(error.getField(), "Valor inválido"))
                .distinct()
                .toList();

        ProblemDetail detail = problem(status, ErrorMessage.VALIDATION_ERROR);
        detail.setProperty("errors", errors);

        return super.handleExceptionInternal(exception, detail, headers, status, request);

    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ErrorMessage message = ErrorMessage.HTTP_ERROR;

        if (status.is5xxServerError()) {
            message = ErrorMessage.INTERNAL_ERROR;
        } else if (status.value() == HttpStatus.BAD_REQUEST.value()) {
            message = ErrorMessage.INVALID_REQUEST;
        } else if (status.value() == HttpStatus.NOT_FOUND.value()) {
            message = ErrorMessage.NOT_FOUND;
        }

        return super.handleExceptionInternal(exception, problem(status, message), headers, status, request);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {

        log.error("Error no controlado: {}", exception.getClass().getSimpleName());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problem(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.INTERNAL_ERROR));

    }

    private ProblemDetail problem(HttpStatusCode status, ErrorMessage message) {

        return problem(status, message.getCode(), message.getMessage());

    }

    private ProblemDetail problem(HttpStatusCode status, String code, String message) {

        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, message);
        detail.setProperty("code", code);

        return detail;

    }

}
