package com.inttra.mercury.booking.networkservices.geography;

import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.inttra.mercury.booking.NetworkServiceIntegrationTest;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.externalwrapper.exception.ExternalCallExecutionException;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.util.Json;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.testng.Assert;
import org.testng.annotations.Test;

import jakarta.ws.rs.NotAuthorizedException;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getAllScenarios;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.okForContentType;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.unauthorized;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

public class GeographyServiceStubTest extends NetworkServiceIntegrationTest {

    @Test(groups = {"networkservicestub"})
    public void testGeographyServiceStub() throws Exception {

        stubForPositiveAuthResponse();
        Geography geography = Geography.builder().locationId(206161)
            .unLocode("ADSCO")
            .countryId(1844)
            .countryName("ANDORRA")
            .locationName("Santa Coloma")
            .build();


        // stub for geography ADSCO
        stubFor(
            get(urlEqualTo("/network/reference/geography/ADSCO"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(Json.toJsonString(Arrays.asList(geography)))));

        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO");
        Assert.assertNotNull(geographyResult);
        Assert.assertTrue(geographyResult.isPresent());
        Assert.assertEquals(geographyResult.get().getLocationId().intValue(), 206161);
    }

    @Test(groups = {"networkservicestub"})
    public void testGeographyService_401ExceptionFromAuthRetry() throws Exception {

        stubForPositiveAuthResponse();
        Geography geography = Geography.builder().locationId(206161)
            .unLocode("ADSCO1")
            .countryId(1844)
            .countryName("ANDORRA")
            .locationName("Santa Coloma")
            .build();

        stubFor(get(urlEqualTo("/network/reference/geography/ADSCO1"))
                .inScenario("retry-success")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(unauthorized())
                .willSetStateTo("success"));

        // stub for geography ADSCO
        stubFor(get(urlEqualTo("/network/reference/geography/ADSCO1"))
                .inScenario("retry-success")
                .whenScenarioStateIs("success")
                .willReturn(okJson(Json.toJsonString(Collections.singleton(geography))))
                .willSetStateTo("end"));

        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO1");
        
        verify(2, getRequestedFor(urlEqualTo("/network/reference/geography/ADSCO1")));
    }

    @Test(groups = {"networkservicestub"})
    public void testGeographyServiceStub_404ResponseNoRetry() throws Exception {

        stubForPositiveAuthResponse();
        Geography geography = Geography.builder().locationId(206161)
            .unLocode("ADSCO2")
            .countryId(1844)
            .countryName("ANDORRA")
            .locationName("Santa Coloma")
            .build();


        // stub for geography ADSCO
        stubFor(
            get(urlEqualTo("/network/reference/geography/ADSCO2"))
                .willReturn(
                    aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")));

        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO2");

        verify(1, getRequestedFor(urlEqualTo("/network/reference/geography/ADSCO2")));
        Assert.assertNotNull(geographyResult);
        Assert.assertFalse(geographyResult.isPresent());
    }

    @Test(groups = {"networkservicestub"})
    public void testGeographyServiceStub_ServerErrorRetry() throws Exception {

        stubForPositiveAuthResponse();
        Geography geography = Geography.builder().locationId(206161)
                .unLocode("ADSCO3")
                .countryId(1844)
                .countryName("ANDORRA")
                .locationName("Santa Coloma")
                .build();


        // stub for geography ADSCO
        stubFor(
                get(urlEqualTo("/network/reference/geography/ADSCO3"))
                        .inScenario("retry")
                        .whenScenarioStateIs(Scenario.STARTED)
                        .willReturn(serverError())
                        .willSetStateTo("fail"));

        stubFor(get(urlEqualTo("/network/reference/geography/ADSCO3"))
                .inScenario("retry")
                .whenScenarioStateIs("fail")
                .willReturn(okJson(Json.toJsonString(Arrays.asList(geography))))
                .willSetStateTo("success"));
        
        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO3");
        Assert.assertNotNull(geographyResult);
        Assert.assertTrue(geographyResult.isPresent());
        Assert.assertEquals(geographyResult.get().getLocationId().intValue(), 206161);
    }
}
