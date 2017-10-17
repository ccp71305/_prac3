package com.inttra.mercury.booking;


import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;

import java.util.ArrayList;
import java.util.List;

public class BookingApplication {

    public static void main(final String[] args) throws Exception {

        /** Add Resources **/
        List<Class<?>> resourceList = new ArrayList<>();
        //resourceList.add(Resource.class);

        InttraServer<BookingConfig> server = InttraServer.<BookingConfig>builder()
                //.moduleGenerator(GuiceModule::generator) //Custom Modules
                //.command() // Custom Commands
                //.tasks() // Custom Tasks.
                //.bundle(Assets) // Include Asset Bundle
                //.exceptionMappers(List<ExceptionMappers) //Custom Exception Mappers
                .configurationClass(BookingConfig.class) // App Config
                .resources(resourceList) // Jersey Resources
                .build();

        server.run(args);
    }
}
