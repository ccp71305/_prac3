package com.inttra.pi.booking;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.Injector;
import com.inttra.listener.BridgeListener;
import com.inttra.listener.Listener;
import com.inttra.mercury.InttraServer;
import com.inttra.mq.MQService;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class BookingPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(BookingPIApplication.class);

    public static InttraServer<BookingPIApplicationConfig> newServer() {
        return InttraServer.<BookingPIApplicationConfig>builder()
                .configurationClass(BookingPIApplicationConfig.class)
                .moduleGenerator(BookingPIApplicationInjector::generator)
                .postSetupHook(BookingPIApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting BookingPIApplication...");
        InttraServer<BookingPIApplicationConfig> server = newServer();
        server.run(args);

    }

    private static void startListener(BookingPIApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
