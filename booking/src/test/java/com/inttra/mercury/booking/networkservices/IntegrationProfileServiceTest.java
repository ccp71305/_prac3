package com.inttra.mercury.booking.networkservices;

import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileList;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileRequestParams;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IntegrationProfileServiceTest {


    ServiceDefinition serviceDefinition;
    NetworkServiceClient client;

    IntegrationProfileService integrationProfileService;

    @BeforeEach
    public void setUp() {
        serviceDefinition = mock(ServiceDefinition.class);
        client = mock(NetworkServiceClient.class);
        when(serviceDefinition.getUri()).thenReturn("testUrl");
        integrationProfileService = new IntegrationProfileService(serviceDefinition, client);
    }

    @Test
    public void testGetIntegrationProfile() {


        IntegrationProfileList integrationProfileList = new IntegrationProfileList();
        integrationProfileList.setIntegrationProfiles(Collections
                .singletonList(IntegrationProfile.builder().integrationProfileId(1).build()));
        when(client.get(anyString(),any(),eq(IntegrationProfileList.class))).thenReturn(Optional.of(integrationProfileList));

        Optional<IntegrationProfile> result =
                integrationProfileService.getIntegrationProfile(IntegrationProfileRequestParams.builder()
                .ediId("CU2100").mtfId("TEST").status(Status.Active).build());

        Assertions.assertTrue(result.isPresent());
        Assertions.assertTrue(result.get().getIntegrationProfileId()==1);
    }

}
