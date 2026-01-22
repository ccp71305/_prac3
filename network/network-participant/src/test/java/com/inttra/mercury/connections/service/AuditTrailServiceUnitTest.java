package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.persistence.AuditTrailInttraDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuditTrailServiceUnitTest {

    @Mock
    private AuditTrailInttraDao dao;

    private AuditTrailService service;

    @BeforeEach
    void setUp() {
        service = new AuditTrailService(dao);
    }

    @Test
    void testProcessAuditTrailForCompanyAlias_success() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, times(2)).getAuditTrailNextSequenceNumber();
        verify(dao, times(2)).addAuditTrail(any(AuditTrail.class));
        verify(dao, times(2)).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testProcessAuditTrailForCompanyAlias_withNullBusinessPartnerId() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(null);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, never()).addAuditTrail(any(AuditTrail.class));
        verify(dao, never()).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testProcessAuditTrailForCompanyAlias_withZeroBusinessPartnerId() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(BigDecimal.ZERO);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, never()).addAuditTrail(any(AuditTrail.class));
        verify(dao, never()).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testProcessAuditTrailForCompanyAlias_truncatesLongFieldValue() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        String longValue = "A".repeat(500);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", longValue)
        );

        ArgumentCaptor<AuditTrailValues> captor = ArgumentCaptor.forClass(AuditTrailValues.class);
        verify(dao, atLeast(1)).addAuditTrailValues(captor.capture());
        
        AuditTrailValues capturedValue = captor.getValue();
        assertNotNull(capturedValue);
        assertEquals(450, capturedValue.getFieldValue().length());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testProcessAuditTrailForCompanyAlias_withNullOrEmptyFieldValue(String fieldValue) {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", fieldValue)
        );

        ArgumentCaptor<AuditTrailValues> captor = ArgumentCaptor.forClass(AuditTrailValues.class);
        verify(dao, atLeast(1)).addAuditTrailValues(captor.capture());
        
        AuditTrailValues capturedValue = captor.getValue();
        assertNotNull(capturedValue);
        assertEquals("", capturedValue.getFieldValue());
    }

    @Test
    void testProcessAuditTrailForSharedAlias_success() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForSharedAlias("123", "456", "testUser", "SharedAlias")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, times(2)).getAuditTrailNextSequenceNumber();
        verify(dao, times(2)).addAuditTrail(any(AuditTrail.class));
        verify(dao, times(2)).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testProcessAuditTrailForSharedAlias_verifiesReversedOrder() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForSharedAlias("123", "456", "testUser", "SharedAlias")
        );

        ArgumentCaptor<BigDecimal> companyIdCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        ArgumentCaptor<BigDecimal> partnerIdCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        
        verify(dao, times(2)).getBusinessPartnerId(companyIdCaptor.capture(), partnerIdCaptor.capture());
        
        assertEquals(new BigDecimal("123"), companyIdCaptor.getAllValues().get(0));
        assertEquals(new BigDecimal("456"), partnerIdCaptor.getAllValues().get(0));
        assertEquals(new BigDecimal("456"), companyIdCaptor.getAllValues().get(1));
        assertEquals(new BigDecimal("123"), partnerIdCaptor.getAllValues().get(1));
    }

    @Test
    void testProcessAuditTrailForBusinessPartner_success() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForBusinessPartner("123", "456", "testUser", "Test comments")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, times(2)).getAuditTrailNextSequenceNumber();
        verify(dao, times(2)).addAuditTrail(any(AuditTrail.class));
        verify(dao, times(2)).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testProcessAuditTrailForBusinessPartnerDetail_success() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForBusinessPartnerDetail("123", "456", "testUser", "Status reason")
        );

        verify(dao, times(2)).getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class));
        verify(dao, times(2)).getAuditTrailNextSequenceNumber();
        verify(dao, times(2)).addAuditTrail(any(AuditTrail.class));
        verify(dao, times(2)).addAuditTrailValues(any(AuditTrailValues.class));
    }

    @Test
    void testUpdateBusinessPartnerAudit_success() {
        BigDecimal userId = BigDecimal.valueOf(789);

        assertDoesNotThrow(() ->
                service.updateBusinessPartnerAudit("123", "456", userId)
        );

        verify(dao).updateBusinessPartnerAudit(eq("123"), eq("456"), eq(userId));
    }

    @Test
    void testUpdateBusinessPartnerAudit_withNullUserId() {
        assertDoesNotThrow(() ->
                service.updateBusinessPartnerAudit("123", "456", null)
        );

        verify(dao).updateBusinessPartnerAudit(eq("123"), eq("456"), isNull());
    }

    @Test
    void testProcessAuditTrail_capturesCorrectAuditTrailFields() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );

        ArgumentCaptor<AuditTrail> auditCaptor = ArgumentCaptor.forClass(AuditTrail.class);
        verify(dao, atLeast(1)).addAuditTrail(auditCaptor.capture());
        
        AuditTrail capturedAudit = auditCaptor.getValue();
        assertNotNull(capturedAudit);
        assertEquals(auditTrailId, capturedAudit.getAuditTrailId());
        assertEquals(businessPartnerId, capturedAudit.getEntityId());
        assertEquals(BigDecimal.valueOf(49), capturedAudit.getEntityTypeId());
        assertEquals("testUser", capturedAudit.getLoginName());
        assertEquals(BigDecimal.valueOf(7), capturedAudit.getSessionContextTypeId());
        assertNotNull(capturedAudit.getHostName());
    }

    @Test
    void testProcessAuditTrail_capturesCorrectAuditTrailValuesFields() {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );

        ArgumentCaptor<AuditTrailValues> valuesCaptor = ArgumentCaptor.forClass(AuditTrailValues.class);
        verify(dao, atLeast(1)).addAuditTrailValues(valuesCaptor.capture());
        
        AuditTrailValues capturedValues = valuesCaptor.getValue();
        assertNotNull(capturedValues);
        assertEquals(auditTrailId, capturedValues.getAuditTrailId());
        assertEquals("UPDATE", capturedValues.getAction());
        assertEquals("ES_ALIAS", capturedValues.getTableName());
        assertEquals("ALIAS", capturedValues.getTableColumnName());
        assertEquals("Company Alias", capturedValues.getFieldName());
        assertEquals("TestAlias", capturedValues.getFieldValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {"100", "0", "-1"})
    void testProcessAuditTrailForCompanyAlias_withDifferentCompanyIds(String companyId) {
        BigDecimal businessPartnerId = BigDecimal.valueOf(100);
        BigDecimal auditTrailId = BigDecimal.valueOf(999);
        
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(businessPartnerId);
        when(dao.getAuditTrailNextSequenceNumber()).thenReturn(auditTrailId);

        assertDoesNotThrow(() ->
                service.processAuditTrailForCompanyAlias(companyId, "456", "testUser", "TestAlias")
        );

        verify(dao, times(2)).getBusinessPartnerId(eq(new BigDecimal(companyId)), any(BigDecimal.class));
    }

    @Test
    void testProcessAuditTrailForCompanyAlias_handlesDaoException() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () ->
                service.processAuditTrailForCompanyAlias("123", "456", "testUser", "TestAlias")
        );
    }

    @Test
    void testProcessAuditTrailForSharedAlias_handlesDaoException() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () ->
                service.processAuditTrailForSharedAlias("123", "456", "testUser", "SharedAlias")
        );
    }

    @Test
    void testProcessAuditTrailForBusinessPartner_handlesDaoException() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () ->
                service.processAuditTrailForBusinessPartner("123", "456", "testUser", "Comments")
        );
    }

    @Test
    void testProcessAuditTrailForBusinessPartnerDetail_handlesDaoException() {
        when(dao.getBusinessPartnerId(any(BigDecimal.class), any(BigDecimal.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () ->
                service.processAuditTrailForBusinessPartnerDetail("123", "456", "testUser", "Reason")
        );
    }

    @Test
    void testUpdateBusinessPartnerAudit_handlesDaoException() {
        doThrow(new RuntimeException("Update error"))
                .when(dao).updateBusinessPartnerAudit(anyString(), anyString(), any());

        assertThrows(RuntimeException.class, () ->
                service.updateBusinessPartnerAudit("123", "456", BigDecimal.valueOf(789))
        );
    }
}
