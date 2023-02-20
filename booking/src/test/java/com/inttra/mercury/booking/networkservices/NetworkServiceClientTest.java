package com.inttra.mercury.booking.networkservices;

import com.google.common.util.concurrent.UncheckedExecutionException;
import com.inttra.mercury.booking.NetworkServiceIntegrationTest;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;

import org.testng.annotations.Test;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.testng.Assert.fail;

public class NetworkServiceClientTest extends NetworkServiceIntegrationTest {


    @Test(enabled = false, groups = {"networkservicestub"}, expectedExceptions = UncheckedExecutionException.class)
    public void retryTest_with_cache_networkAPI_504(){
        stubForPositiveAuthResponse();
        Geography geography = Geography.builder().locationId(206161)
                .unLocode("ADSCO3")
                .countryId(1844)
                .countryName("ANDORRA")
                .locationName("Santa Coloma")
                .build();

        stubFor(
                get(urlEqualTo("/network/reference/geography/ADSCO3"))
                        .willReturn(aResponse().withStatus(504)));

        GeographyService geographyService = getInstance(GeographyService.class);
        
        Optional<Geography> geographyResult = geographyService.getByLocationCode("ADSCO3");
        
        verify(3, getRequestedFor(urlEqualTo("/network/reference/geography/ADSCO3")));
    }

    @Test(groups = {"networkservicestub"}, expectedExceptions = InternalException.class)
    public void retryTest_with_no_cache_networkAPI_504(){
        stubForPositiveAuthResponse();

        NetworkParticipant participant = NetworkParticipant.builder()
                .id(123)
                .build();

        stubFor(
                get(urlEqualTo("/network/reference/participants/123"))
                        .willReturn(aResponse().withStatus(504)));

        NetworkParticipantService networkParticipantService = getInstance(NetworkParticipantService.class);

        try {
            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByNetworkParticipantId(123);
        }catch (UncheckedExecutionException ue) {            
            fail("UncheckedExecutionException will not happed as Guava cache was not invoked"); 
        }        

        verify(3, getRequestedFor(urlEqualTo("/network/reference/geography/ADSCO3")));
    }    
}