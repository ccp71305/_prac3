package com.inttra.mercury.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;
import io.dropwizard.core.server.DefaultServerFactory;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.jetty.HttpConnectorFactory;
import lombok.extern.slf4j.Slf4j;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import java.io.File;

/**
 * Base class for tests that initializes DynamoDB and Mercury clients via Guice and a Dropwizard
 * config file.
 */

@Slf4j
public class AbstractIntegrationTest {
    private static ServerSupport serverSupport;
    
    private static InttraServer<BookingConfig> bookingServer;
    
    private static BookingConfig serverConfig;
    
    protected static <T> T getInstance(Class<T> clazz) {
        return bookingServer.getInjector().getInstance(clazz);
    }
    
    static File getBookingServerConfigFile(ServerSupport serverSupport) throws Exception {

    	// tweak the supplied DropWizard config to point at the in-memory
    	// server that we started here
    	
    	String filename = System.getProperty("bookingConfig");

        if (filename == null || "".equals(filename) || !new File(filename).exists()) {
            log.info("Skipping integration tests");
            throw new SkipException("Skipping integration tests");
        }
        
        YAMLFactory f = new YAMLFactory();
        f.disable(YAMLGenerator.Feature.USE_NATIVE_TYPE_ID);
        
        ObjectMapper om = io.dropwizard.jackson.Jackson.newObjectMapper(f);

        serverConfig = om.readValue(new File(filename), BookingConfig.class);
        
        // run the started server on random ports so it doesn't
        // conflict with another server we might have running locally
        
        DefaultServerFactory serverFactory = (DefaultServerFactory)serverConfig.getServerFactory();
        serverFactory.getAdminConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));
        serverFactory.getApplicationConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));

        if (serverSupport != null) {

        	// update the config to use the servers started in ServerSupport
        	// if we are not running against live servers
        	
        	serverConfig.getDynamoDbConfig().setRegionEndpoint(String.format("http://localhost:%d", serverSupport.getDynamoServerPort()));
        	serverConfig.getDynamoDbConfig().setSigningRegion("us-west-2");
        	serverConfig.getDynamoDbConfig().setEnvironment("AbstractIntegrationTest");

        	serverConfig.getElasticsearchConfig().setEndpointUrl(String.format("http://localhost:%d", serverSupport.getElasticsearchHttpPort()));
        	serverConfig.getElasticsearchConfig().setIndexingEnabled(true);
        	
        }
        
        File tmp = File.createTempFile("config", ".yaml");
        tmp.deleteOnExit();
        om.writeValue(tmp, serverConfig);

        log.info(String.format("Reading properties from %s", tmp.getAbsoluteFile()));
        
        return tmp;

    }
    
    static void startBookingServer(File config) throws Exception {
        bookingServer = BookingApplication.newServer();
        bookingServer.run("create-tables", config.getAbsolutePath());
        bookingServer.run("create-index", config.getAbsolutePath());
        bookingServer.run("server", config.getAbsolutePath());
    }
    
    @BeforeGroups(groups = {"integration"})
    public static void init() throws Exception {

    	boolean live = Boolean.valueOf(System.getProperty("live"));
    	
    	if (!live) {
    		serverSupport = new ServerSupport();
    		serverSupport.start();
    	}
    	else {
            log.info("Not starting in-memory servers");
    	}
    	
    	File config = getBookingServerConfigFile(serverSupport);
    	startBookingServer(config);
    	
    }

    @AfterGroups(groups = {"integration"})
    public static void destroy() throws Exception {
    	if (serverSupport != null) {
    		try {
    			if (bookingServer != null) {
    				bookingServer.getEnvironment().getApplicationContext().stop();
    			}
    		}
    		finally {
    			if (serverSupport != null) {
    				serverSupport.stop();
    			}
    		}
    	}
    }
    
    public static BookingConfig getServerConfig() {
    	return bookingServer.getConfiguration(); // get the config from InttraServer so it will be processed for ${awsps} substitutions
    }
    
    public static Environment getServerEnvironment() {
    	return bookingServer.getEnvironment();
    }
}
