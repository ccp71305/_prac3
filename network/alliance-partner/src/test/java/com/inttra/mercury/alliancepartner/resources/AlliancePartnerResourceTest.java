package com.inttra.mercury.alliancepartner.resources;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.services.AlliancePartnerService;
import com.inttra.mercury.auth.model.InttraPrincipal;

import jakarta.ws.rs.core.SecurityContext;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerResourceTest {

    @Mock
    private AlliancePartnerService alliancePartnerService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private AlliancePartnerResource resource;

    @BeforeEach
    void setUp() {
        resource = new AlliancePartnerResource(alliancePartnerService);
    }

    @Test
    void getAlliancePartner_returnsServiceResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(10);
        when(alliancePartnerService.getAlliancePartner(10)).thenReturn(expected);

        AlliancePartner actual = resource.getAlliancePartner(securityContext, 10);

        assertSame(expected, actual);
        verify(alliancePartnerService).getAlliancePartner(10);
    }

    @Test
    void createAlliancePartner_delegatesPayloadAndPrincipalToService() {
        AlliancePartner payload = new AlliancePartner();
        AlliancePartner expected = new AlliancePartner();
        expected.setId(101);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(alliancePartnerService.createAlliancePartner(payload, inttraPrincipal)).thenReturn(expected);

        AlliancePartner actual = resource.createAlliancePartner(securityContext, payload);

        assertSame(expected, actual);
        verify(alliancePartnerService).createAlliancePartner(payload, inttraPrincipal);
    }
}