package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.persistence.mapper.AuditTrailInttraMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditTrailIntraDaoTest {

    @Mock
    private AuditTrailInttraMapper mapper;

    @InjectMocks
    private AuditTrailInttraDao auditTrailInttraDao;

    @Test
    void testAddAuditTrail() {
        AuditTrail auditTrail = new AuditTrail();
        auditTrail.setAuditTrailId(BigDecimal.valueOf(12345));

        auditTrailInttraDao.addAuditTrail(auditTrail);

        verify(mapper, times(1)).addAuditTrail(auditTrail);
    }

    @Test
    void testAddAuditTrailValues() {
        AuditTrailValues auditTrailValues = new AuditTrailValues();
        auditTrailValues.setAuditTrailId(BigDecimal.valueOf(12345));

        auditTrailInttraDao.addAuditTrailValues(auditTrailValues);

        verify(mapper, times(1)).addAuditTrailValues(auditTrailValues);
    }

    @Test
    void testGetBusinessPartnerId() {
        BigDecimal companyId = BigDecimal.valueOf(100);
        BigDecimal partnerCompanyId = BigDecimal.valueOf(200);
        BigDecimal expectedId = BigDecimal.valueOf(999);

        when(mapper.getBusinessPartnerId(companyId, partnerCompanyId)).thenReturn(expectedId);

        BigDecimal result = auditTrailInttraDao.getBusinessPartnerId(companyId, partnerCompanyId);

        assertEquals(expectedId, result);
        verify(mapper, times(1)).getBusinessPartnerId(companyId, partnerCompanyId);
    }

    @Test
    void testGetAuditTrailNextSequenceNumber() {
        long expectedSequence = 12345L;

        when(mapper.getAuditTrailNextSequenceNumber()).thenReturn(expectedSequence);

        BigDecimal result = auditTrailInttraDao.getAuditTrailNextSequenceNumber();

        assertEquals(BigDecimal.valueOf(expectedSequence), result);
        verify(mapper, times(1)).getAuditTrailNextSequenceNumber();
    }

    @Test
    void testUpdateBusinessPartnerAudit() {
        String companyId = "100";
        String partnerCompanyId = "200";
        BigDecimal userId = BigDecimal.valueOf(50);

        auditTrailInttraDao.updateBusinessPartnerAudit(companyId, partnerCompanyId, userId);

        verify(mapper, times(1)).updateBusinessPartnerAudit(companyId, partnerCompanyId, userId);
    }
}
