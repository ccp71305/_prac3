package com.inttra.mercury.cam.clientconfig;


import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.util.Optional;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ClientConfigurationResourceTest {

    @Mock
    ClientConfigurationDao dao;

    @Mock
    NetworkParticipantServiceClient networkParticipantServiceClient;

    @Mock
    AuditService auditService;

    ClientConfigurationService service;

    ClientConfigurationResource resource;

    @Mock
    SecurityContext securityContext;

    @Mock
    InttraPrincipal principal;

    @Before
    public void before() {
        service = new ClientConfigurationService(dao, networkParticipantServiceClient, auditService);
        resource = new ClientConfigurationResource(service);
    }

    @Test
    public void getClientConfiguration() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(123);
        when(principal.getName()).thenReturn("test");
        when(networkParticipantServiceClient.getGlobalParticipantId(123)).thenReturn(456);
        ClientConfiguration config = ClientConfiguration.builder()
                .globalParticipantId(1).forecastDefaultStartWeek(8).build();
        when(dao.findOne(456)).thenReturn(Optional.of(config));

        ClientConfiguration actual = resource.getConfiguration(securityContext);

        Assert.assertEquals(config.getGlobalParticipantId(), actual.getGlobalParticipantId());
    }

    @Test
    public void getNoClientConfiguration_404() {
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(principal.getCompanyId()).thenReturn(123);
        when(principal.getName()).thenReturn("test");
        when(networkParticipantServiceClient.getGlobalParticipantId(123)).thenReturn(456);
        ClientConfiguration config = ClientConfiguration.builder()
                .globalParticipantId(1).forecastDefaultStartWeek(8).build();
        when(dao.findOne(456)).thenReturn(Optional.empty());

        try {
            ClientConfiguration actual = resource.getConfiguration(securityContext);
            Assert.fail("No 404 exception thrown");
        } catch (WebApplicationException ex) {
            Assert.assertEquals(404, ex.getResponse().getStatus());
        }
    }


}
