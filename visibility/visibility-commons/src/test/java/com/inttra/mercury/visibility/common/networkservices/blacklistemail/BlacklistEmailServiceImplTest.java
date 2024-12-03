package com.inttra.mercury.visibility.common.networkservices.blacklistemail;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BlacklistEmailServiceImplTest {

    BlacklistEmailServiceImpl blacklistEmailService;
    @Mock
    NetworkServiceClient client;

    ServiceDefinition serviceDefinition;
    String validateUrl;

    @BeforeEach
    public void setUp() {
        validateUrl = "http://localhost:8080/";
        serviceDefinition = new ServiceDefinition("blacklist-email", validateUrl);
        blacklistEmailService = new BlacklistEmailServiceImpl(serviceDefinition, client);
    }

    @Test
    void validate() {
        assertThat(blacklistEmailService.validate(null)).isEmpty();
        assertThat(blacklistEmailService.validate(Collections.EMPTY_LIST)).isEmpty();
        Collection<String> input = new HashSet<>();
        input.add("test@e2open.com");
        String inputString = JsonSupport.toJsonString(input);
        doReturn(Collections.singleton("valid")).when(client).post(eq(validateUrl + "/validate"), eq(inputString), eq(new GenericType<Set<String>>() {
        }));
        assertThat(blacklistEmailService.validate(input)).isNotNull().isNotEmpty();
        verify(client).post(eq(validateUrl + "/validate"), eq(inputString), eq(new GenericType<Set<String>>() {
        }));

        doThrow(new RuntimeException()).when(client).post(eq(validateUrl + "/validate"), eq(inputString), eq(new GenericType<Set<String>>() {
        }));
        assertThat(blacklistEmailService.validate(input)).isNotNull().isNotEmpty().contains("test@e2open.com");
    }
}