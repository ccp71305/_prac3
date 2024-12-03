package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat;

import com.google.common.collect.Lists;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;


import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IntegrationProfileFormatServiceImplTest {
    @Mock
    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private IntegrationProfileFormatServiceImpl integrationProfileFormatService;

    @BeforeEach
    public void setup() {
        serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("ipf");
        serviceDefinition.setName("ipf");
        integrationProfileFormatService = new IntegrationProfileFormatServiceImpl(serviceDefinition, client);
        Mockito.clearInvocations(client);
    }

    @Test
    public void getById() {
        String ipfId = "123";
        String url = serviceDefinition.getUri() + "/" + ipfId;
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        Optional<IntegrationProfileFormat> optIpf = Optional.of(ipf);
        when(client.get(url, null, IntegrationProfileFormat.class)).thenReturn(optIpf);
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
                .format("format").integrationProfileId(1).envelopeVersion("1").active(true)
                .build();
        List<IntegrationProfileFormat> ipfs = List.of(new IntegrationProfileFormat());
        Optional<List<IntegrationProfileFormat>> optIpfs = Optional.of(ipfs);
        when(client.get(anyString(), any(), (GenericType) any())).thenReturn(optIpfs);
        assertEquals(ipfs, integrationProfileFormatService.getIntegrationProfileFormat(params));
        params = null;
        assertEquals(ipfs, integrationProfileFormatService.getIntegrationProfileFormat(params));
    }

    @Test
    public void missingAllFormatAttributes() {
        String ipfId = "123";
        String url = serviceDefinition.getUri() + "/" + ipfId;
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        Optional<IntegrationProfileFormat> optIpf = Optional.of(ipf);
        when(client.get(url, null, IntegrationProfileFormat.class)).thenReturn(optIpf);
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
        when(client.get(url, null, IntegrationProfileFormat.class)).thenReturn(optIpf);
        assertEquals("5", integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().get(0).getValue());
        assertEquals("1", integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().get(1).getValue());        assertEquals(2, integrationProfileFormatService.getIntegrationProfileFormat(ipfId).getIntegrationProfileFormatAttributes().size());
    }
}