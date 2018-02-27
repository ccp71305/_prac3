package com.inttra.mercury.booking;

import java.util.ArrayList;
import java.util.List;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.CreateTables;
import com.inttra.mercury.booking.dao.DeleteTables;
import com.inttra.mercury.booking.elasticsearch.CreateIndex;
import com.inttra.mercury.booking.elasticsearch.DeleteIndex;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.resources.BookingExceptionMapper;
import com.inttra.mercury.booking.resources.BookingResource;
import com.inttra.mercury.booking.resources.ConfigurationResource;
import com.inttra.mercury.util.CollectionSupport;

public class BookingApplication {

    @SuppressWarnings("rawtypes")
    static List<ExceptionMapper> getExceptionMappers() {
        List<ExceptionMapper> exceptionMappers = new ArrayList<ExceptionMapper>();
        exceptionMappers.add(
            new BookingExceptionMapper<NotFoundException>() {
                @Override
                public Response toResponse(NotFoundException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.NOT_FOUND);
                }
            });
        exceptionMappers.add(
            new BookingExceptionMapper<JsonProcessingException>() {
                @Override
                public Response toResponse(JsonProcessingException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.BAD_REQUEST);
                }
            });
        exceptionMappers.add(
            new BookingExceptionMapper<IllegalStateException>() {
                @Override
                public Response toResponse(IllegalStateException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.CONFLICT);
                }
            });
        exceptionMappers.add(
            new BookingExceptionMapper<IllegalArgumentException>() {
                @Override
                public Response toResponse(IllegalArgumentException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.BAD_REQUEST);
                }
            });
        exceptionMappers.add(
            new BookingExceptionMapper<ForbiddenException>() {
                @Override
                public Response toResponse(ForbiddenException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.FORBIDDEN);
                }
            });
        exceptionMappers.add(
            new BookingExceptionMapper<AuthorizationException>() {
                @Override
                public Response toResponse(AuthorizationException e) {
                    return genericToResponse(e, javax.ws.rs.core.Response.Status.FORBIDDEN);
                }
            });
        return exceptionMappers;
    }

    public static InttraServer<BookingConfig> newServer() {
        return InttraServer.<BookingConfig>builder()
            .moduleGenerator(BookingApplicationInjector::generator)
            .command(new CreateTables()) // Custom Commands
            .command(new DeleteTables())
            .command(new CreateIndex())
            .command(new DeleteIndex())
            // .tasks() // Custom Tasks.
            // .bundle(Assets) // Include Asset Bundle
            .exceptionMappers(getExceptionMappers()) // Custom Exception Mappers
            .configurationClass(BookingConfig.class) // App Config
            .resources(CollectionSupport.list(BookingResource.class, ConfigurationResource.class)) // Jersey Resources
            .build();
    }

    public static void main(final String[] args) throws Exception {
        newServer().run(args);
    }
}
