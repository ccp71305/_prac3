package com.inttra.pi.booking;

import com.inttra.mercury.InttraServer;
import org.eclipse.jetty.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.*;

public class BookingPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(BookingPIApplication.class);

    public static InttraServer<BookingPIApplicationConfig> newServer() {
        return InttraServer.<BookingPIApplicationConfig>builder()
                .configurationClass(BookingPIApplicationConfig.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting BookingPIApplication...");
        InttraServer<BookingPIApplicationConfig> server = newServer();
        server.run(args);
    }
}
