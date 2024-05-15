package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StatusEventCodeServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition serviceDefinition;
    private StatusEventCodeServiceImpl statusEventCodeServiceImpl;

    @Before
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("se");
        serviceDefinition.setName("se");
        statusEventCodeServiceImpl = new StatusEventCodeServiceImpl(serviceDefinition, client);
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

        new Expectations() {{
            client.get(anyString, null, (GenericType<List<StatusEventCode>>)any);
            result = statusEventCodeList;
        }};
        assertTrue(statusEventCodeServiceImpl.isStatusEventCodeFound(eventCode));
    }

    @Test
    public void isNotFound() {
        String eventCode = "123";
        new Expectations() {{
            client.get(anyString, null, (GenericType<List<StatusEventCode>>)any);
            result = Optional.of(Collections.emptyList());
        }};
        assertFalse(statusEventCodeServiceImpl.isStatusEventCodeFound(eventCode));
    }

    @Test
    public void getStatus() {
        String eventCode = "123";
        StatusEventCode statusEventCode = StatusEventCode.builder()
                .eventCode(eventCode)
                .classifier("class")
                .active(true)
                .description("test")
                .build();
        Optional<List<StatusEventCode>> statusEventCodeList = Optional.of(
                List.of(
                        statusEventCode
                )
        );
        new Expectations() {{
            client.get(anyString, null, (GenericType<List<StatusEventCode>>)any);
            result = statusEventCodeList;
        }};
        assertEquals(statusEventCodeServiceImpl.getStatusEventCode(eventCode).get(), statusEventCode);
    }

}