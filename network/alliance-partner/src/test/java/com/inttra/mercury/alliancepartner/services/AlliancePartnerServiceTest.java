package com.inttra.mercury.alliancepartner.services;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.auth.model.InttraPrincipal;

import jakarta.ws.rs.WebApplicationException;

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
    }

    @Test
    void getAlliancePartnerDao_returnsInjectedDao() {
        assertSame(alliancePartnerDao, service.getAlliancePartnerDao());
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
    void searchAlliancePartner_returnsDaoResult() {
        AlliancePartner first = new AlliancePartner();
        first.setId(11);
        AlliancePartner second = new AlliancePartner();
        second.setId(12);
        List<AlliancePartner> expected = Arrays.asList(first, second);
        when(alliancePartnerDao.searchAlliancePartner(222, "Blue Water", "US", "Seattle")).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(222, "Blue Water", "US", "Seattle");

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(222, "Blue Water", "US", "Seattle");
    }

    @Test
    void searchAlliancePartner_handlesPartialFilters() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, null, "SG", null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, null, "SG", null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, null, "SG", null);
    }

    @Test
    void searchAlliancePartner_handlesNameOnlyFilter() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, "Harbor", null, null)).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, "Harbor", null, null);

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, "Harbor", null, null);
    }

    @Test
    void searchAlliancePartner_handlesCityOnlyFilter() {
        List<AlliancePartner> expected = Arrays.asList();
        when(alliancePartnerDao.searchAlliancePartner(null, null, null, "Dubai")).thenReturn(expected);

        List<AlliancePartner> actual = service.searchAlliancePartner(null, null, null, "Dubai");

        assertSame(expected, actual);
        verify(alliancePartnerDao).searchAlliancePartner(null, null, null, "Dubai");
    }

    @Test
    void searchAlliancePartner_throwsWhenAllCriteriaMissing() {
        assertThrows(WebApplicationException.class,
                () -> service.searchAlliancePartner(null, null, null, null));
    }

    @Test
    void createAlliancePartner_populatesAuditFieldsAndDelegatesToDao() {
        AlliancePartner payload = new AlliancePartner();
        payload.setId(99);
        when(inttraPrincipal.calcFullName()).thenReturn("Test User");

        AlliancePartner expected = new AlliancePartner();
        expected.setId(501);
        when(alliancePartnerDao.insertAlliancePartner(payload)).thenReturn(expected);

        AlliancePartner actual = service.createAlliancePartner(payload, inttraPrincipal);

        assertSame(expected, actual);
        assertEquals(99, payload.getId());
        assertEquals("Test User", payload.getCreatedBy());
        assertEquals("Test User", payload.getUpdatedBy());
        assertNotNull(payload.getCreatedOn());
        assertNotNull(payload.getUpdatedOn());
        assertEquals(payload.getCreatedOn(), payload.getUpdatedOn());
        verify(alliancePartnerDao).insertAlliancePartner(payload);
    }

    @Test
    void createAlliancePartner_overwritesExistingAuditFields() {
        AlliancePartner payload = new AlliancePartner();
        payload.setCreatedBy("Old User");
        payload.setUpdatedBy("Old User");
        when(inttraPrincipal.calcFullName()).thenReturn("New User");
        when(alliancePartnerDao.insertAlliancePartner(payload)).thenReturn(payload);

        AlliancePartner actual = service.createAlliancePartner(payload, inttraPrincipal);

        assertSame(payload, actual);
        assertEquals("New User", payload.getCreatedBy());
        assertEquals("New User", payload.getUpdatedBy());
        assertNotNull(payload.getCreatedOn());
        assertNotNull(payload.getUpdatedOn());
    }

    @Test
    void getAlliancePartner_returnsNull_whenDaoReturnsNull() {
        when(alliancePartnerDao.getAlliancePartner(404)).thenReturn(null);

        AlliancePartner actual = service.getAlliancePartner(404);

        assertSame(null, actual);
        verify(alliancePartnerDao).getAlliancePartner(404);
    }
}