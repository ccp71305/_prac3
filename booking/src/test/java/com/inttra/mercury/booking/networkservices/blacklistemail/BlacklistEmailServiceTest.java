package com.inttra.mercury.booking.networkservices.blacklistemail;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BlacklistEmailServiceTest {

    NetworkServiceClient client;
    ServiceDefinition serviceDefinition;
    BlacklistEmailService blacklistEmailService;

    @BeforeEach
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("testUrl");
        blacklistEmailService = new BlacklistEmailService(serviceDefinition,client);
    }


    @Test
    public void testBlacklistEmailValidate() {
        doReturn(Optional.ofNullable(Collections.singletonList("invalidEmail@invalid.com")))
                .when(client).post(any(),any(),any(GenericType.class));
        List<String> invalidEmails =
                blacklistEmailService.validate(Collections.singletonList("invalidEmail@invalid.com"));

        Assertions.assertFalse(invalidEmails.isEmpty());

    }


}
