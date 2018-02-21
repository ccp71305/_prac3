package com.inttra.mercury.booking;

import java.io.File;
import java.net.ServerSocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import com.amazonaws.services.dynamodbv2.local.main.ServerRunner;
import com.amazonaws.services.dynamodbv2.local.server.DynamoDBProxyServer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;

import io.dropwizard.jetty.HttpConnectorFactory;
import io.dropwizard.server.DefaultServerFactory;

/**
 * Base class for tests that initializes DynamoDB and Mercury clients via Guice and a Dropwizard
 * config file.
 */
public class AbstractIntegrationTest {

    private static final Logger logger = LoggerFactory.getLogger(AbstractIntegrationTest.class);
    
    private static DynamoDBProxyServer dynamoServer;
    
    private static InttraServer<BookingConfig> bookingServer;
    
    protected static <T> T getInstance(Class<T> clazz) {
        return bookingServer.getInjector().getInstance(clazz);
    }
    
    static void startDynamoServer(int dynamoServerPort) throws Exception {
    	// see https://stackoverflow.com/questions/26901613/easier-dynamodb-local-testing
    	System.setProperty("sqlite4java.library.path", "native-libs");
    	dynamoServer = ServerRunner.createServerFromCommandLineArgs(new String[] { "-inMemory", "-port", String.valueOf(dynamoServerPort) });
    	dynamoServer.start();
    }
    
    static File getBookingServerConfigFile(int dynamoServerPort) throws Exception {

    	// tweak the supplied DropWizard config to point at the in-memory
    	// server that we started here
    	
    	String filename = System.getProperty("bookingConfig");

        if (filename == null || "".equals(filename) || !new File(filename).exists()) {
            logger.info("Skipping integration tests");
            throw new SkipException("Skipping integration tests");
        }
        
        YAMLFactory f = new YAMLFactory();
        f.disable(YAMLGenerator.Feature.USE_NATIVE_TYPE_ID);
        
        ObjectMapper om = io.dropwizard.jackson.Jackson.newObjectMapper(f);

        BookingConfig config = om.readValue(new File(filename), BookingConfig.class);
        
        // run the started server on random ports so it doesn't
        // conflict with another server we might have running locally
        
        DefaultServerFactory serverFactory = (DefaultServerFactory)config.getServerFactory();
        serverFactory.getAdminConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(getAvailablePort()));
        serverFactory.getApplicationConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(getAvailablePort()));

        config.getDynamoDbConfig().setRegionEndpoint(String.format("http://localhost:%d", dynamoServerPort));
        config.getDynamoDbConfig().setSigningRegion("us-west-2");
        config.getDynamoDbConfig().setEnvironment("AbstractIntegrationTest");
        
        File tmp = File.createTempFile("config", ".yaml");
        tmp.deleteOnExit();
        om.writeValue(tmp, config);
        
        logger.info(String.format("Reading properties from %s", tmp.getAbsoluteFile()));
        
        return tmp;

    }
    
    static int getAvailablePort() {
        try (final ServerSocket serverSocket = new ServerSocket(0)) {
            return serverSocket.getLocalPort();
        }
    	catch (Exception e) {
    		throw new RuntimeException(e);
    	}
    }
    
    static void startBookingServer(File config) throws Exception {
        bookingServer = BookingApplication.newServer();
        bookingServer.run("server", config.getAbsolutePath());
        bookingServer.run("create-tables", config.getAbsolutePath());
    }
    
    @BeforeGroups(groups = {"integration"})
    public static void initClient() throws Exception {
    	int dynamoServerPort = getAvailablePort();
    	try {
    		startDynamoServer(dynamoServerPort);
    	}
    	finally {
    		File config = getBookingServerConfigFile(dynamoServerPort);
    		startBookingServer(config);
    	}
    }

    @AfterGroups(groups = {"integration"})
    public static void destroyClient() throws Exception {
    	try {
    		if (bookingServer != null) {
    			bookingServer.getEnvironment().getApplicationContext().stop();
    		}
    	}
    	finally {
    		if (dynamoServer != null) {
    			dynamoServer.stop();
    		}
    	}
    }
}
