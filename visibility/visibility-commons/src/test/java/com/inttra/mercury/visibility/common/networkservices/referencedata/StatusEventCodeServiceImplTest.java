package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StatusEventCodeServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private StatusEventCodeServiceImpl statusEventCodeServiceImpl;

    @BeforeEach
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("se");
        serviceDefinition.setName("se");
        statusEventCodeServiceImpl = new StatusEventCodeServiceImpl(serviceDefinition, client);
        clearInvocations(client);
    }

    @Test
    public void isFound() {
        String eventCode = "123";
        Optional<List<StatusEventCode>> statusEventCodeList = Optional.of(
                List.of(
                        StatusEventCode.builder().eventCode("A").build(),
                        StatusEventCode.builder().eventCode("C").build(),
                        StatusEventCode.builder().eventCode("123").build()
                )
        );
        when(client.get(anyString(), any(), eq(new GenericType<List<StatusEventCode>>(){}))).thenReturn(statusEventCodeList);
        assertTrue(statusEventCodeServiceImpl.isStatusEventCodeFound(eventCode));
    }

    @Test
    public void isNotFound() {
        String eventCode = "123";
        when(client.get(anyString(), any(), eq(new GenericType<List<StatusEventCode>>(){}))).thenReturn(Optional.of(Collections.emptyList()));
        assertFalse(statusEventCodeServiceImpl.isStatusEventCodeFound(eventCode));
    }

    @Test
    public void getStatus() {
        assertThat(statusEventCodeServiceImpl.getStatusEventCode(null)).isNotNull().isEmpty();
        Optional<List<StatusEventCode>> statusEventCodeList = populateEvents();
        when(client.get(anyString(), any(), eq(new GenericType<List<StatusEventCode>>(){}))).thenReturn(statusEventCodeList);
        assertEquals(statusEventCodeServiceImpl.getStatusEventCode("123").get().getEventCode(), "123");
    }

    private Optional<List<StatusEventCode>> populateEvents() {
        String eventCode = "123";
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode(eventCode)
                .classifier("class")
                .active(true)
                .description("test")
                .build();
        return Optional.of(List.of(statusEventCode));
    }

    @Test
    public void testGetAllStatusEventCodes() {
        doReturn(populateEvents()).when(client).get(anyString(), eq(null), eq(new GenericType<List<StatusEventCode>>(){}));
        assertThat(statusEventCodeServiceImpl.getAllStatusEventCodes()).isNotNull().containsExactly("123");
    }
}