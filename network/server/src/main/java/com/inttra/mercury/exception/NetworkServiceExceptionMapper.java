package com.inttra.mercury.exception;

import io.dropwizard.jersey.validation.JerseyViolationException;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class NetworkServiceExceptionMapper {

    private static final int ERROR_CODE_ILLEGAL_ARGS = 70001;
    private static final int ERROR_CODE_BEAN_VALIDATION_EXCEPTION = 70002;
    private static final int ERROR_CODE_BEAN_VALIDATION_JERSEY = 70003;
    private static final int ERROR_CODE_BEAN_CONSTRAINT_VIOLATION = 70004;
    private static final int ERROR_CODE_BEAN_CONSTRAINT_PROCESSING_EXCEPTION = 70005;
    private static final int ERROR_CODE_NOT_FOUND_EXCEPTION = 70006;

    private static final String CONSTRAINT_VIOLATION_MESSAGE_PATTERN = "%s : %s";


    public static List<ExceptionMapper> getExceptionMappers() {
        List<ExceptionMapper> exceptionMapperList = new ArrayList<>();
        exceptionMapperList.add(new InputValidationExceptionMapper());
        exceptionMapperList.add(new ServiceExceptionMapper<NotFoundException>(Response.Status.NOT_FOUND, ERROR_CODE_NOT_FOUND_EXCEPTION) {
            @Override
            public Response toResponse(NotFoundException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<IllegalArgumentException>(Response.Status.BAD_REQUEST, ERROR_CODE_ILLEGAL_ARGS) {
            @Override
            public Response toResponse(IllegalArgumentException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<ValidationException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_VALIDATION_EXCEPTION) {
            @Override
            public Response toResponse(ValidationException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<ProcessingException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_CONSTRAINT_PROCESSING_EXCEPTION) {
            @Override
            public Response toResponse(ProcessingException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<JerseyViolationException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_VALIDATION_JERSEY) {
            @Override
            public Response toResponse(JerseyViolationException exception) {
                if(exception.getConstraintViolations() != null) {
                    Set<String> errorMessages = exception.getConstraintViolations().stream()
                            .map(constraintViolation -> constraintViolation.getMessage())
                            .collect(Collectors.toSet());
                    return genericToResponse(errorMessages);
                }
                return genericToResponse();
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<ConstraintViolationException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_CONSTRAINT_VIOLATION) {
            @Override
            public Response toResponse(ConstraintViolationException exception) {
                if(exception.getConstraintViolations() != null) {
                    Set<String> errorMessages = exception.getConstraintViolations().stream()
                            .map(constraintViolation -> String.format(CONSTRAINT_VIOLATION_MESSAGE_PATTERN,
                                    constraintViolation.getPropertyPath(),
                                    constraintViolation.getMessage()))
                            .collect(Collectors.toSet());
                    return genericToResponse(errorMessages);
                }
                return genericToResponse();
            }
        });
        return exceptionMapperList;
    }
}
