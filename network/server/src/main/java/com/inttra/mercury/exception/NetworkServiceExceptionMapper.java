package com.inttra.mercury.exception;

import io.dropwizard.jersey.validation.JerseyViolationException;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class NetworkServiceExceptionMapper {

    private static final int ERROR_CODE_ILLEGAL_ARGS = 70001;
    private static final int ERROR_CODE_BEAN_VALIDATION_INTERNAL = 70002;
    private static final int ERROR_CODE_BEAN_VALIDATION_JERSEY = 70003;


    public static List<ExceptionMapper> getExceptionMappers() {
        List<ExceptionMapper> exceptionMapperList = new ArrayList<>();
        exceptionMapperList.add(new InputValidationExceptionMapper());
        exceptionMapperList.add(new ServiceExceptionMapper<IllegalArgumentException>(Response.Status.BAD_REQUEST, ERROR_CODE_ILLEGAL_ARGS) {
            @Override
            public Response toResponse(IllegalArgumentException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<ValidationException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_VALIDATION_INTERNAL) {
            @Override
            public Response toResponse(ValidationException exception) {
                return genericToResponse(exception);
            }
        });
        exceptionMapperList.add(new ServiceExceptionMapper<JerseyViolationException>(Response.Status.BAD_REQUEST, ERROR_CODE_BEAN_VALIDATION_JERSEY) {
            @Override
            public Response toResponse(JerseyViolationException exception) {
                return genericToResponse(exception);
            }
        });
        return exceptionMapperList;
    }
}
