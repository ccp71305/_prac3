package com.inttra.mercury.booking;


import java.util.List;

import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Response.Status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.CreateTables;
import com.inttra.mercury.booking.dao.DeleteTables;
import com.inttra.mercury.booking.resources.BookingExceptionMapper;
import com.inttra.mercury.booking.resources.BookingResource;
import com.inttra.mercury.util.CollectionSupport;

import io.dropwizard.setup.Environment;

public class BookingApplication {

	List<BookingExceptionMapper<?>> getExceptionMappers(Environment environment) {
		return CollectionSupport.list(
				new BookingExceptionMapper<NotFoundException>(environment.metrics(), Status.NOT_FOUND),
				new BookingExceptionMapper<JsonProcessingException>(environment.metrics(), Status.BAD_REQUEST),
				new BookingExceptionMapper<IllegalStateException>(environment.metrics(), Status.CONFLICT),
				new BookingExceptionMapper<IllegalArgumentException>(environment.metrics(), Status.BAD_REQUEST),
				new BookingExceptionMapper<ForbiddenException>(environment.metrics(), Status.FORBIDDEN));
	}
	
	public static InttraServer<BookingConfig> newServer() {
		return InttraServer.<BookingConfig>builder()
                .moduleGenerator(BookingApplicationInjector::generator)
                .command(new CreateTables()) // Custom Commands
                .command(new DeleteTables())
                //.tasks() // Custom Tasks.
                //.bundle(Assets) // Include Asset Bundle
                //.exceptionMappers(getExceptionMappers()) //Custom Exception Mappers
                .configurationClass(BookingConfig.class) // App Config
                .resources(CollectionSupport.list(BookingResource.class)) // Jersey Resources
                .build();
	}
	
    public static void main(final String[] args) throws Exception {
    	newServer().run(args);
    }
}
