
package com.teenpatti.config;

import com.teenpatti.user.DuplicateAccountException;
import com.teenpatti.wallet.IdempotencyConflictException;
import com.teenpatti.wallet.InsufficientBalanceException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void illegalArgumentShouldReturnBadRequest() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleIllegalArgument(
                        new IllegalArgumentException("Invalid room code")
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid room code", response.getBody().get("error"));
    }

    @Test
    void illegalStateShouldReturnConflict() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleBusinessConflict(
                        new IllegalStateException("Room is full")
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Room is full", response.getBody().get("error"));
    }

    @Test
    void duplicateAccountShouldReturnConflict() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleDuplicateAccount(
                        new DuplicateAccountException(
                                "Username already exists"
                        )
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Username already exists",
                response.getBody().get("error")
        );
    }

    @Test
    void idempotencyConflictShouldReturnConflict() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleBusinessConflict(
                        new IdempotencyConflictException(
                                "Idempotency key conflict"
                        )
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Idempotency key conflict",
                response.getBody().get("error")
        );
    }

    @Test
    void insufficientBalanceShouldReturnConflict() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleBusinessConflict(
                        new InsufficientBalanceException(
                                "Insufficient wallet balance"
                        )
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Insufficient wallet balance",
                response.getBody().get("error")
        );
    }

    @Test
    void authenticationFailureShouldReturnUnauthorized() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleAuthenticationException(
                        new BadCredentialsException("Invalid credentials")
                );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(
                "Invalid username or password",
                response.getBody().get("error")
        );
    }

    @Test
    void dataIntegrityViolationShouldReturnGenericConflict() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleDataIntegrityViolation(
                        new DataIntegrityViolationException("Database error")
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Request conflicts with existing data",
                response.getBody().get("error")
        );
    }

    @Test
    void resourceNotFoundShouldReturnNotFound() {

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleResourceNotFound(
                        new ResourceNotFoundException("Room not found")
                );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Room not found", response.getBody().get("error"));
    }

    @Test
    void validationFailureShouldReturnFieldErrors() throws Exception {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(
                        new Object(),
                        "request"
                );

        bindingResult.addError(
                new FieldError(
                        "request",
                        "name",
                        "Room name is required"
                )
        );

        Method method = GlobalExceptionHandlerTest.class
                .getDeclaredMethod("sampleMethod", String.class);

        MethodParameter parameter = new MethodParameter(method, 0);

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        parameter,
                        bindingResult
                );

        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleValidationErrors(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Room name is required",
                response.getBody().get("name")
        );
    }

    private void sampleMethod(String value) {
    }
}
