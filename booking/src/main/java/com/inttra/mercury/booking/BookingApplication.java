package com.inttra.mercury.booking;


import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.CreateTables;
import com.inttra.mercury.booking.dao.DeleteTables;
import com.inttra.mercury.booking.resources.BookingResource;
import com.inttra.mercury.util.CollectionSupport;

public class BookingApplication {

	public static InttraServer<BookingConfig> newServer() {
		return InttraServer.<BookingConfig>builder()
                .moduleGenerator(BookingApplicationInjector::generator)
                .command(new CreateTables()) // Custom Commands
                .command(new DeleteTables())
                //.tasks() // Custom Tasks.
                //.bundle(Assets) // Include Asset Bundle
                //.exceptionMappers(List<ExceptionMappers) //Custom Exception Mappers
                .configurationClass(BookingConfig.class) // App Config
                .resources(CollectionSupport.list(BookingResource.class)) // Jersey Resources
                .build();
	}
	
    public static void main(final String[] args) throws Exception {
    	newServer().run(args);
    }
}
