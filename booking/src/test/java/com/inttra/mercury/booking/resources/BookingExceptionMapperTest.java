package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BookingExceptionMapperTest {

    private static class TestException extends Exception {
        public TestException(String message) {
            super(message);
        }
    }

    private static class TestBookingExceptionMapper extends BookingExceptionMapper<TestException> {
        @Override
        public Response toResponse(TestException exception) {
            return genericToResponse(exception, CODE_000200, Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
        }
    }

    private final TestBookingExceptionMapper exceptionMapper = new TestBookingExceptionMapper();

    @Test
    void genericToResponse_returnsResponseWithCorrectStatusAndEntity() {
        TestException exception = new TestException("Test exception message");
        Response response = exceptionMapper.genericToResponse(exception, "TEST_CODE", 400);

        assertNotNull(response);
        assertEquals(400, response.getStatus());
        assertNotNull(response.getEntity());
        List<?> entity = (List<?>) response.getEntity();
        assertEquals(1, entity.size());
    }

    @Test
    void validationErrorsToResponse_returnsResponseWithValidationErrors() {
        ValidationError error1 =  ValidationError.builder().code("CODE1").messages(new MessageSupport("CarrierValidations")).key("12345").build();
        ValidationError error2 =  ValidationError.builder().code("CODE2").messages(new MessageSupport("CarrierValidations")).key("23455").build();
        List<ValidationError> validationErrors = List.of(error1, error2);

        Response response = exceptionMapper.validationErrorsToResponse(validationErrors, 422);

        assertNotNull(response);
        assertEquals(422, response.getStatus());
        assertNotNull(response.getEntity());
        List<?> entity = (List<?>) response.getEntity();
        assertEquals(2, entity.size());
    }
}