package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;
import jersey.repackaged.com.google.common.collect.Lists;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class IntegrationProfileFormatServiceImplTest {
    @Mocked
    private NetworkServiceClient client;

    private ServiceDefinition serviceDefinition;
    private IntegrationProfileFormatServiceImpl integrationProfileFormatService;

    @Before
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("ipf");
        serviceDefinition.setName("ipf");
        integrationProfileFormatService = new IntegrationProfileFormatServiceImpl(serviceDefinition, client);
    }

    @Test
    public void getById() {
        String ipfId = "123";
        String url = serviceDefinition.getUri() + "/" + ipfId;
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        Optional<IntegrationProfileFormat> optIpf = Optional.of(ipf);
        new Expectations() {{
            client.get(url, null, IntegrationProfileFormat.class);
            result = optIpf;
        }};
        assertEquals(ipf, integrationProfileFormatService.getIntegrationProfileFormat(ipfId));
    }

    @Test
    public void getNullById() {
        String ipfId = null;
        assertNull(integrationProfileFormatService.getIntegrationProfileFormat(ipfId));
    }

    @Test
    public void getByParam() {
        IntegrationProfileFormatRequestParams params = IntegrationProfileFormatRequestParams.builder()
                .format("format")
                .build();
        List<IntegrationProfileFormat> ipfs = List.of(new IntegrationProfileFormat());
        Optional<List<IntegrationProfileFormat>> optIpfs = Optional.of(ipfs);
        new Expectations() {{
            client.get(anyString, (MultivaluedHashMap<String, Object>)any, (GenericType) any);
            result = optIpfs;
        }};
        assertEquals(ipfs, integrationProfileFormatService.getIntegrationProfileFormat(params));
    }

    @Test
    public void missingAllFormatAttributes() {
        String ipfId = "123";
        String url = serviceDefinition.getUri() + "/" + ipfId;
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        Optional<IntegrationProfileFormat> optIpf = Optional.of(ipf);
        new Expectations() {{
            client.get(url, null, IntegrationProfileFormat.class);
            result = optIpf;
        }};
        assertEquals(2, integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().size());
    }

    @Test
    public void missingTransactionsPerFileAttribute() {
        String ipfId = "123";
        String url = serviceDefinition.getUri() + "/" + ipfId;
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        IntegrationProfileFormatAttribute timeLimitInMinutes = new IntegrationProfileFormatAttribute(
                1,
                IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name(),
                "5",
                null,
                null,
                null,
                null
        );
        ipf.setIntegrationProfileFormatAttributes(Lists.newArrayList(timeLimitInMinutes));
        Optional<IntegrationProfileFormat> optIpf = Optional.of(ipf);
        new Expectations() {{
            client.get(url, null, IntegrationProfileFormat.class);
            result = optIpf;
        }};
        assertEquals("5", integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().get(0).getValue());
        assertEquals("1", integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().get(1).getValue());        assertEquals(2, integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().size());
    }
}