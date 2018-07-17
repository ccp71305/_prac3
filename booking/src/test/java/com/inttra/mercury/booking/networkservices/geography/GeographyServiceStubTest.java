package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.NetworkServiceIntegrationTest;
import com.inttra.mercury.booking.externalwrapper.exception.ExternalCallExecutionException;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.util.Json;
import java.util.Arrays;
import java.util.Optional;
import org.testng.Assert;
import org.testng.annotations.Test;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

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

    @Test(groups = {"networkservicestub"}, expectedExceptions = ExternalCallExecutionException.class)
    public void testGeographyService_401ExceptionFromAuth() throws Exception {

        stubFor401AuthResponse();
        Geography geography = Geography.builder().locationId(206161)
            .unLocode("ADSCO")
            .countryId(1844)
            .countryName("ANDORRA")
            .locationName("Santa Coloma")
            .build();


        // stub for geography ADSCO
        stubFor(
            get(urlEqualTo("//network/reference/geography/ADSCO"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(Json.toJsonString(geography))));

        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO");
    }

    @Test(groups = {"networkservicestub"})
    public void testGeographyServiceStub_404Response() throws Exception {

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
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")));


        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO");
        Assert.assertNotNull(geographyResult);
        Assert.assertFalse(geographyResult.isPresent());
    }
}
