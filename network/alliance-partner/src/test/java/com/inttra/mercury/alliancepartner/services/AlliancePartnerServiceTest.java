package com.inttra.mercury.alliancepartner.services;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.auth.model.InttraPrincipal;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerServiceTest {

    @Mock
    private AlliancePartnerDao alliancePartnerDao;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private AlliancePartnerService service;

    @BeforeEach
    void setUp() {
        service = new AlliancePartnerService(alliancePartnerDao);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");
    }

    @Test
    void getAlliancePartner_returnsDaoResult() {
        AlliancePartner expected = new AlliancePartner();
        expected.setId(200);
        when(alliancePartnerDao.getAlliancePartner(200)).thenReturn(expected);

        AlliancePartner actual = service.getAlliancePartner(200);

        assertSame(expected, actual);
        verify(alliancePartnerDao).getAlliancePartner(200);
    }

    @Test
    void createAlliancePartner_populatesAuditFieldsAndDelegatesToDao() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);

        AlliancePartner expected = new AlliancePartner();
        expected.setId(501);
        when(alliancePartnerDao.insertAlliancePartner(payload)).thenReturn(expected);

        AlliancePartner actual = service.createAlliancePartner(payload, inttraPrincipal);

        assertSame(expected, actual);
        assertNull(payload.getId());
        assertNotNull(payload.getCreatedOn());
        assertNotNull(payload.getUpdatedOn());
        verify(alliancePartnerDao).insertAlliancePartner(payload);
    }
}