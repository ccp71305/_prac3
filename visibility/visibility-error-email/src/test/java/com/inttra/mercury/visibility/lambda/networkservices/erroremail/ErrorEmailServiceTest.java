package com.inttra.mercury.visibility.lambda.networkservices.erroremail;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ErrorEmailServiceTest {

    ErrorEmailService errorEmailService;

    @Mock
    NetworkServiceClient client;

    @BeforeEach
    public void setUp() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("http://example.com");
        serviceDefinition.setName("service");
        errorEmailService = new ErrorEmailService(serviceDefinition, client);
    }

    @Test
    void sendEmailByCompanyId() {
        Map<String, Object> emails = new HashMap<>();
        emails.put("email", "test@example.com");
        doReturn(emails).when(client).post(anyString(), eq(null), any(GenericType.class));
        assertEquals(errorEmailService.sendEmailByCompanyId("802435"), emails);
        verify(client).post(anyString(), eq(null), any(GenericType.class));
    }

    @Test
    void sendEmailByEdiId() {
        Map<String, Object> emails = new HashMap<>();
        emails.put("email", "test@example.com");
        doReturn(emails).when(client).post(anyString(), eq(null), any(GenericType.class));
        assertEquals(errorEmailService.sendEmailByEdiId("802435"), emails);
        verify(client).post(anyString(), eq(null), any(GenericType.class));
    }
}