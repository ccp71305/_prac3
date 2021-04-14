package com.inttra.mercury.visibility.common.networkservices.format;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class FormatServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition formatDef;
    private FormatServiceImpl formatService;

    @Before
    public void setup() {
        formatDef = new ServiceDefinition();
        formatDef.setName("format");
        formatDef.setUri("some url");
        formatService = new FormatServiceImpl(formatDef, client);
    }

    @Test
    public void notFound() {
        new Expectations() {{
            client.get(anyString, null, Format.class);
            result = Optional.empty();
        }};
        Format result = formatService.getFormat("test");
        assertNull(result);
    }

    @Test
    public void found() {
        Format format = new Format();
        new Expectations() {{
            client.get(anyString, null, Format.class);
            result = Optional.of(format);
        }};
        Format result = formatService.getFormat("test");
        assertEquals(format, result);
    }
}