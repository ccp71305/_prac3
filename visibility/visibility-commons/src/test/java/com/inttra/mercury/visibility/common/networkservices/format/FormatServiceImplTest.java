package com.inttra.mercury.visibility.common.networkservices.format;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FormatServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private ServiceDefinition formatDef;
    private FormatServiceImpl formatService;

    @BeforeEach
    public void setup() {
        formatDef = new ServiceDefinition();
        formatDef.setName("format");
        formatDef.setUri("some url");
        formatService = new FormatServiceImpl(formatDef, client);
    }

    @Test
    public void notFound() {
        when(client.get(anyString(), any(), eq(Format.class))).thenReturn(Optional.empty());
        Format result = formatService.getFormat("test");
        assertNull(result);
    }

    @Test
    public void found() {
        Format format = new Format();
        when(client.get(anyString(), any(), eq(Format.class))).thenReturn(Optional.of(format));
        Format result = formatService.getFormat("test");
        assertEquals(format, result);
    }
}