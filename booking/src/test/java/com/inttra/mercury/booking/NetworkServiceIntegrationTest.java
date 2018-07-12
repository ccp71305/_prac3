package com.inttra.mercury.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.google.common.base.Strings;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;
import io.dropwizard.jetty.HttpConnectorFactory;
import io.dropwizard.server.DefaultServerFactory;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

public class NetworkServiceIntegrationTest {

    private static final Logger logger = LoggerFactory.getLogger(NetworkServiceIntegrationTest.class);
    private static WireMockServerSupport wireMockServerSupport;
    private static InttraServer<BookingConfig> bookingServer;
    private static final String networkServiceRegex = "https:\\/\\/api-(alpha|beta|gamma|test)\\.inttra\\.com";

    protected static <T> T getInstance(Class<T> clazz) {
        return bookingServer.getInjector().getInstance(clazz);
    }

    @BeforeGroups(groups = {"networkservicestub"})
    public static void init() throws Exception {

        boolean live = Boolean.valueOf(System.getProperty("live"));

        if (!live) {
            wireMockServerSupport = new WireMockServerSupport();
            wireMockServerSupport.start();
        }
        else {
            logger.info("Not starting in-memory servers");
        }

        File config = getBookingServerConfigFile(wireMockServerSupport);
        startBookingServer(config);

    }

    static void startBookingServer(File config) throws Exception {
        bookingServer = BookingApplication.newServer();
        bookingServer.run("server", config.getAbsolutePath());
    }

    @AfterGroups(groups = {"networkservicestub"})
    public static void destroy() throws Exception {
        if (wireMockServerSupport != null) {
            try {
                if (bookingServer != null) {
                    bookingServer.getEnvironment().getApplicationContext().stop();
                }
            }
            finally {
                if (wireMockServerSupport != null) {
                    wireMockServerSupport.stop();
                }
            }
        }
    }


    static File getBookingServerConfigFile(WireMockServerSupport wireMockServerSupport) throws Exception {
        String filename = System.getProperty("bookingConfig");

        if (filename == null || "".equals(filename) || !new File(filename).exists()) {
            logger.info("Skipping integration tests");
            throw new SkipException("Skipping integration tests");
        }

        YAMLFactory f = new YAMLFactory();
        f.disable(YAMLGenerator.Feature.USE_NATIVE_TYPE_ID);

        ObjectMapper om = io.dropwizard.jackson.Jackson.newObjectMapper(f);

        BookingConfig config = om.readValue(new File(filename), BookingConfig.class);

        DefaultServerFactory serverFactory = (DefaultServerFactory)config.getServerFactory();
        serverFactory.getAdminConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));
        serverFactory.getApplicationConnectors().forEach(x -> ((HttpConnectorFactory)x).setPort(ServerSupport.getAvailablePort()));

        if (wireMockServerSupport != null) {

            String wiremockServiceUrl = String.format("http://localhost:%d", wireMockServerSupport.getHttpPort());

            config.getServiceDefinitions().forEach(serviceDefinition -> {
                if(!Strings.isNullOrEmpty(serviceDefinition.getUri())) {
                    serviceDefinition.setUri(serviceDefinition.getUri().replaceAll(networkServiceRegex, wiremockServiceUrl));
                }
            });
        }

        File tmp = File.createTempFile("config", ".yaml");
        tmp.deleteOnExit();
        om.writeValue(tmp, config);

        logger.info(String.format("Reading properties from %s", tmp.getAbsoluteFile()));

        return tmp;
    }

    public void resetWireMockStubs() {
        wireMockServerSupport.resetStubs();
    }
}
