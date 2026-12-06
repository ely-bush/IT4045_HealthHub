package com.healthhub.healthhub;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    // Only here so we can build a real MethodParameter for the exception
    @SuppressWarnings("unused")
    void dummyEndpoint(Object body) {
    }

    private MethodArgumentNotValidException validationException(FieldError... errors) throws Exception {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "userDto");
        for (FieldError error : errors) {
            bindingResult.addError(error);
        }
        MethodParameter parameter = new MethodParameter(
                getClass().getDeclaredMethod("dummyEndpoint", Object.class), 0);
        return new MethodArgumentNotValidException(parameter, bindingResult);
    }

    @Test
    void handleValidation_returns400WithOneMessagePerField() throws Exception {
        MethodArgumentNotValidException ex = validationException(
                new FieldError("userDto", "name", "Name is required"),
                new FieldError("userDto", "email", "Email is required"));

        ResponseEntity<Map<String, String>> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("name", "Name is required")
                .containsEntry("email", "Email is required")
                .hasSize(2);
    }

    @Test
    void handleValidation_returnsEmptyBodyWhenThereAreNoFieldErrors() throws Exception {
        ResponseEntity<Map<String, String>> response = handler.handleValidation(validationException());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void handleConflict_returns409WithErrorMessage() {
        ResponseEntity<Map<String, String>> response =
                handler.handleConflict(new DataIntegrityViolationException("duplicate key"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsKey("error");
        assertThat(response.getBody().get("error")).contains("conflicts with existing data");
    }
}