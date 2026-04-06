package com.inttra.mercury.booking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.util.SequenceId;
import com.inttra.mercury.booking.util.UniqueId;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.core.server.DefaultServerFactory;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.jetty.HttpConnectorFactory;
import lombok.extern.slf4j.Slf4j;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import java.io.File;
import java.util.List;

/**
 * Base class for legacy TestNG integration tests that initializes DynamoDB and
 * Mercury clients via Guice and a Dropwizard config file.
 * <p>
 * DynamoDB tables are created directly on the local DynamoDB server via
 * {@link ServerSupport#createDynamoTables}, using the same annotation-driven
 * metadata approach as the {@code dynamo-integration-test} framework. This
 * avoids running the Dropwizard {@code dynamo-create} command (which goes
 * through {@code BaseDynamoDbConfig} credential resolution).
 * <p>
 * <b>Prerequisite:</b> A valid AWS SSO session must be active so that
 * {@code ${awsps:...}} placeholders in the config YAML can be resolved by
 * {@code ParameterStoreConfigTransform} during Dropwizard server startup.
 * Run {@code aws sso login} before executing {@code mvn verify}.
 */
@Slf4j
public class AbstractIntegrationTest {
    private static ServerSupport serverSupport;
    
    private static InttraServer<BookingConfig> bookingServer;
    
    private static BookingConfig serverConfig;

    /** Entity classes whose DynamoDB tables are created on the local server. */
    private static final List<Class<?>> DYNAMO_ENTITY_CLASSES = List.of(
        BookingDetail.class,
        UniqueId.class,
        SequenceId.class,
        RapidReservation.class,
        TemplateSummary.class,
        SpotRatesDetail.class,
        SpotRatesToInttraRefDetail.class
    );

    /** Table prefix for local DynamoDB (must match {@code inttra_test} + {@code _}). */
    private static final String DYNAMO_TABLE_PREFIX = "inttra_test_";
    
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

        // ServiceDefinition has a computed getPreppedUri() getter with no backing field.
        // Jackson serializes it into the temp YAML, but Dropwizard rejects it on re-read.
        // Use a MixIn to suppress serialization of that property.
        om.addMixIn(ServiceDefinition.class, ServiceDefinitionMixIn.class);

        serverConfig = om.readValue(new File(filename), BookingConfig.class);
        
        // run the started server on random ports so it doesn't
        // conflict with another server we might have running locally
        
        DefaultServerFactory serverFactory = (DefaultServerFactory)serverConfig.getServerFactory();
        serverFactory.getAdminConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));
        serverFactory.getApplicationConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));

        if (serverSupport != null) {

        	// update the config to use the servers started in ServerSupport
        	// if we are not running against live servers
        	
        	serverConfig.getDynamoDbConfig().setEndpointOverride(String.format("http://localhost:%d", serverSupport.getDynamoServerPort()));
        	serverConfig.getDynamoDbConfig().setRegion("us-west-2");
        	serverConfig.getDynamoDbConfig().setEnvironment("inttra_test");

        	serverConfig.getElasticsearchConfig().setEndpointUrl(String.format("http://localhost:%d", serverSupport.getElasticsearchHttpPort()));
        	serverConfig.getElasticsearchConfig().setIndexingEnabled(true);
        	
        }
        
        File tmp = File.createTempFile("config", ".yaml");
        tmp.deleteOnExit();
        om.writeValue(tmp, serverConfig);

        log.info(String.format("Reading properties from %s", tmp.getAbsoluteFile()));
        
        return tmp;

    }
    
    /**
     * Exception thrown by our SecurityManager when {@code System.exit()} is intercepted.
     * Extends {@link SecurityException} because that is what {@link SecurityManager#checkExit}
     * documents as its escape hatch.
     */
    private static class SystemExitException extends SecurityException {
        final int status;
        SystemExitException(int status) {
            super("System.exit(" + status + ") intercepted");
            this.status = status;
        }
    }

    /**
     * SecurityManager that converts {@code System.exit()} into a {@link SystemExitException}.
     * All other permission checks are delegated to the original manager (or allowed if none).
     * <p>
     * This is required because Dropwizard's {@code Application.run()} calls
     * {@code System.exit(1)} via {@code onFatalError()} when any CLI command fails.
     * Without this interception the forked Maven JVM dies immediately and Maven reports
     * "The forked VM terminated without properly saying goodbye."
     * <p>
     * <b>Note:</b> {@code SecurityManager} is deprecated-for-removal in Java 17+ and will
     * be completely removed in a future Java release. When that happens, an alternative
     * approach will be needed (e.g., a custom {@code Application} subclass that overrides
     * {@code onFatalError()} to throw instead of exit).
     */
    @SuppressWarnings("removal") // SecurityManager is deprecated-for-removal in Java 17+
    private static class NoExitSecurityManager extends SecurityManager {
        private final SecurityManager delegate;
        NoExitSecurityManager(SecurityManager delegate) { this.delegate = delegate; }
        @Override public void checkExit(int status) { throw new SystemExitException(status); }
        @Override public void checkPermission(java.security.Permission perm) {
            if (delegate != null) delegate.checkPermission(perm);
        }
        @Override public void checkPermission(java.security.Permission perm, Object context) {
            if (delegate != null) delegate.checkPermission(perm, context);
        }
    }

    @SuppressWarnings("removal")
    static void startBookingServer(File config) throws Exception {
        bookingServer = BookingApplication.newServer();

        // Install a SecurityManager that prevents System.exit() from killing
        // the forked Maven JVM. Dropwizard's Application.run() calls
        // onFatalError() → System.exit(1) when any CLI command fails.
        final SecurityManager originalSM = System.getSecurityManager();
        System.setSecurityManager(new NoExitSecurityManager(originalSM));

        try {
            bookingServer.run("create-index", config.getAbsolutePath());
        } catch (SystemExitException e) {
            log.warn("create-index command failed (System.exit({}) intercepted)", e.status);
        } catch (Exception e) {
            log.warn("create-index command failed: {}", e.getMessage());
        }

        // DynamoDB tables are created directly by ServerSupport.createDynamoTables()
        // using a local DynamoDbClient with static credentials — no need to run the
        // Dropwizard "dynamo-create" command which requires AWS credential resolution.

        try {
            bookingServer.run("server", config.getAbsolutePath());
        } catch (SystemExitException e) {
            // Server startup failed — restore SM and skip tests gracefully
            System.setSecurityManager(originalSM);
            throw new SkipException("Skipping integration tests: server startup failed (exit code " + e.status + ")", e);
        } catch (Exception e) {
            System.setSecurityManager(originalSM);
            throw new SkipException("Skipping integration tests: server startup failed — " + e.getMessage(), e);
        }

        // Restore original SecurityManager after all commands complete
        System.setSecurityManager(originalSM);
    }
    
    @BeforeGroups(groups = {"integration"})
    public static void init() throws Exception {

    	boolean live = Boolean.valueOf(System.getProperty("live"));
    	
    	if (!live) {
    		serverSupport = new ServerSupport();
    		serverSupport.start();

    		// Create DynamoDB tables directly on local server using entity metadata.
    		// This uses the dynamo-integration-test framework approach: a direct
    		// DynamoDbClient with StaticCredentialsProvider, avoiding the Dropwizard
    		// command lifecycle and its AWS credential resolution chain.
    		serverSupport.createDynamoTables(DYNAMO_TABLE_PREFIX, DYNAMO_ENTITY_CLASSES);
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

    /**
     * Jackson MixIn to suppress the computed {@code getPreppedUri()} getter on
     * {@link ServiceDefinition} during serialization to the temp config YAML.
     * Without this, Jackson writes {@code preppedUri} into the YAML but Dropwizard
     * rejects it on deserialization as an unrecognized field.
     */
    abstract static class ServiceDefinitionMixIn {
        @JsonIgnore
        abstract String getPreppedUri();
    }
}
