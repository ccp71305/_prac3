package com.inttra.mercury.booking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import com.google.common.base.Strings;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.booking.networkservices.auth.Token;
import com.inttra.mercury.booking.util.Json;
import io.dropwizard.core.server.DefaultServerFactory;
import io.dropwizard.jetty.HttpConnectorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import java.io.File;
import java.util.Date;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

public class NetworkServiceIntegrationTest {

    private static final Logger logger = LoggerFactory.getLogger(NetworkServiceIntegrationTest.class);
    private static WireMockServerSupport wireMockServerSupport;
    private static InttraServer<BookingConfig> bookingServer;
    private static final String networkServiceRegex = "https:\\/\\/api-(alpha|beta)\\.inttra\\.com";

    protected static <T> T getInstance(Class<T> clazz) {
        return bookingServer.getInjector().getInstance(clazz);
    }

    @BeforeGroups(groups = {"networkservicestub", "networkservicestub2"})
    public static void init() throws Exception {

    	wireMockServerSupport = new WireMockServerSupport();
    	wireMockServerSupport.start();

        File config = getBookingServerConfigFile(wireMockServerSupport);
        startBookingServer(config);

    }

    static void startBookingServer(File config) throws Exception {
        bookingServer = BookingApplication.newServer();
        bookingServer.run("server", config.getAbsolutePath());
    }

    @AfterGroups(groups = {"networkservicestub", "networkservicestub2"})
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

        // ServiceDefinition has a computed getPreppedUri() getter with no backing field.
        // Jackson serializes it into the temp YAML, but Dropwizard rejects it on re-read.
        om.addMixIn(ServiceDefinition.class, ServiceDefinitionMixIn.class);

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

    abstract static class ServiceDefinitionMixIn {
        @JsonIgnore
        abstract String getPreppedUri();
    }

    public void resetWireMockStubs() {
        wireMockServerSupport.resetStubs();
    }

    protected void stubFor401AuthResponse() {
        resetWireMockStubs();
        String responseMsg =
            "{\n"
                + "    \"uuid\": \"27a7d2e3-f3e4-4ce9-baf7-43153bfe4457\",\n"
                + "    \"errorCode\": 0,\n"
                + "    \"errorMessages\": [\n"
                + "        \"HTTP 401 Unauthorized\"\n"
                + "    ]\n"
                + "}";

        stubFor(
            get(urlEqualTo("/auth"))
                .withHeader("grant_type", equalTo("client_credentials"))
                .withHeader("client_id", equalTo("booking_app"))
                .withHeader("client_secret", equalTo("UltraSecretKey"))
                .willReturn(
                    aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseMsg)));
    }

    protected void stubForPositiveAuthResponse() {
        resetWireMockStubs();
        stubFor(
            get(urlEqualTo("/auth"))
                .withHeader("grant_type", equalTo("client_credentials"))
                .withHeader("client_id", equalTo("booking_app"))
                .withHeader("client_secret", equalTo("UltraSecretKey"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(Json.toJsonString(getValidToken()))));
    }

    private Token getValidToken() {
        return Token.builder()
            .accessToken(UUID.randomUUID().toString())
            .clientId("booking_app").grantType("client_credentials")
            .tokenExpiryType("InactivityTimeout")
            .scope("OBO_ADMIN CONNECTION_EDIT NETWORK_ADMIN ContainerAllocationManagement Network Shipment Booking OceanSchedule")
            .tokenGeneratedUtc(new Date()).tokenLastAccessUtc(new Date()).tokenTtl(3600)
            .tokenType("Bearer").build();
    }
}
