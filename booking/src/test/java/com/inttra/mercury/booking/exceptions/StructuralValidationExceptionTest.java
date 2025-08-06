package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.UncheckedIOException;
import java.util.List;

public class StructuralValidationExceptionTest {

    @Test
    public void parseErrors_returnsEmptyMapWhenAnnotationsAndValidationErrorsAreNull() {
        StructuralValidationException exception = new StructuralValidationException(
                "Error message", null, null, null
        );

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void parseErrors_parsesErrorsFromAnnotationsSuccessfully() {
        String annotations = """
        {
            "Annotations": [
                {"code": "ERR001", "value": "Invalid data"},
                {"code": "ERR002", "value": "Missing field"}
            ]
        }
    """;

        StructuralValidationException exception = new StructuralValidationException(
                "Error message", annotations, null, null
        );

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Invalid data", result.get("ERR001").get(0).getMessage());
        Assertions.assertEquals("Missing field", result.get("ERR002").get(0).getMessage());
    }

    @Test
    public void parseErrors_parsesErrorsFromValidationErrorsSuccessfully() {
        ValidationError error1 = ValidationError.builder().message("Invalid data").key("ERR001").code("123").messages(Mockito.mock(MessageSupport.class)).build();
        ValidationError error2 = ValidationError.builder().message("Missing field").key("ERR002").code("456").messages(Mockito.mock(MessageSupport.class)).build();

        StructuralValidationException exception = new StructuralValidationException(
                "Error message", null, List.of(error1, error2), null
        );

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Invalid data", result.get("123").get(0).getMessage());
        Assertions.assertEquals("Missing field", result.get("456").get(0).getMessage());
    }

    @Test
    public void parseErrors_combinesAnnotationsAndValidationErrors() {
        String annotations = """
        {
            "Annotations": [
                {"code": "123", "value": "Invalid data"}
            ]
        }
    """;

        ValidationError error = ValidationError.builder().message("Missing field").key("ERR002").code("456").messages(Mockito.mock(MessageSupport.class)).build();

        StructuralValidationException exception = new StructuralValidationException(
                "Error message", annotations, List.of(error), null
        );

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Invalid data", result.get("123").get(0).getMessage());
        Assertions.assertEquals("Missing field", result.get("456").get(0).getMessage());
    }

    @Test
    public void parseErrors_throwsUncheckedIOExceptionWhenAnnotationsAreInvalid() {
        String invalidAnnotations = "{ invalid json }";

        StructuralValidationException exception = new StructuralValidationException(
                "Error message", invalidAnnotations, null, null
        );

        Assertions.assertThrows(UncheckedIOException.class, exception::parseErrors);
    }
}
