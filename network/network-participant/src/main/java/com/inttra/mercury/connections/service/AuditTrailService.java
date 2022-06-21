package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.connections.model.AuditTrail;
import com.inttra.mercury.connections.model.AuditTrailValues;
import com.inttra.mercury.connections.persistence.AuditTrailInttraDao;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class AuditTrailService {

    private AuditTrailInttraDao dao;

    private static final int BUSINESS_PARTNER_ENTITY_TYPE = 49;
    private static final int SESSION_CONTEXT_TYPE_REG_2_CARRIER = 7;
    private static final String AUDIT_TRAIL_ACTION_UPDATE = "UPDATE";

    private static final String FIELD_ALIAS = "Company Alias";
    private static final String FIELD_SHARED_ALIAS = "Shared Alias";
    private static final String FIELD_COMMENTS = "Comments";
    private static final String FIELD_STATUS_REASON = "Reason For Status Change";

    private static final String TABLE_BUSINESS_PARTNER = "BUSINESS_PARTNER";
    private static final String TABLE_BUSINESS_PARTNER_DETAIL = "BUSINESS_PARTNER_DETAIL";
    private static final String TABLE_SHARED_ALIAS = "SHARED_ALIAS";
    private static final String TABLE_ES_ALIAS = "ES_ALIAS";

    private static final String COL_ALIAS = "ALIAS";
    private static final String COL_BUSINESS_PARTNER_REJECT_REASON = "REJECT_REASON";
    private static final String COL_BUSINESS_PARTNER_STATUS_REASON = "PARTNER_REQ_STATUS_REASON_ID";


    @Inject
    public AuditTrailService(AuditTrailInttraDao dao) {
        this.dao = dao;
    }

    public void processAuditTrailForCompanyAlias(String companyId, String partnerCompanyId, String loggedInUserName, String fieldValue) {
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_ES_ALIAS, COL_ALIAS, FIELD_ALIAS, fieldValue);
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_ES_ALIAS, COL_ALIAS, FIELD_ALIAS, fieldValue);
    }

    public void processAuditTrailForSharedAlias(String companyId, String partnerCompanyId, String loggedInUserName, String fieldValue) {
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_SHARED_ALIAS, COL_ALIAS, FIELD_SHARED_ALIAS, fieldValue);
        processAuditTrail(partnerCompanyId, companyId, loggedInUserName,
                TABLE_SHARED_ALIAS, COL_ALIAS, FIELD_SHARED_ALIAS, fieldValue);
    }

    public void processAuditTrailForBusinessPartner(String companyId, String partnerCompanyId, String loggedInUserName, String fieldValue) {
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_BUSINESS_PARTNER, COL_BUSINESS_PARTNER_REJECT_REASON, FIELD_COMMENTS, fieldValue);
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_BUSINESS_PARTNER, COL_BUSINESS_PARTNER_REJECT_REASON, FIELD_COMMENTS, fieldValue);
    }


    public void processAuditTrailForBusinessPartnerDetail(String companyId, String partnerCompanyId, String loggedInUserName, String fieldValue) {
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_BUSINESS_PARTNER_DETAIL, COL_BUSINESS_PARTNER_STATUS_REASON, FIELD_STATUS_REASON, fieldValue);
        processAuditTrail(companyId, partnerCompanyId, loggedInUserName,
                TABLE_BUSINESS_PARTNER_DETAIL, COL_BUSINESS_PARTNER_STATUS_REASON, FIELD_STATUS_REASON, fieldValue);
    }

    public void updateBusinessPartnerAudit(String companyId, String partnerCompanyId, BigDecimal userId) {
        dao.updateBusinessPartnerAudit(companyId, partnerCompanyId, userId);
    }



    private void processAuditTrail(String companyIdStr, String partnerCompanyIdStr, String loggedInUserName, String tableName, String colName, String fieldName, String fieldValue) {
        BigDecimal companyId = new BigDecimal(companyIdStr);
        BigDecimal partnerCompanyId = new BigDecimal(partnerCompanyIdStr);
        BigDecimal businessPartnerId = dao.getBusinessPartnerId(companyId, partnerCompanyId);
        String fieldValueStr = Strings.nullToEmpty(fieldValue);
        fieldValueStr = fieldValueStr.length() > 450 ? fieldValue.substring(0, 450) : fieldValueStr;
        if(businessPartnerId != null && businessPartnerId.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal auditTrailId = dao.getAuditTrailNextSequenceNumber();
            // Add audit trail
            AuditTrail auditTrail = AuditTrail.builder()
                    .auditTrailId(auditTrailId)
                    .entityId(businessPartnerId)
                    .entityTypeId(BigDecimal.valueOf(BUSINESS_PARTNER_ENTITY_TYPE))
                    .loginName(loggedInUserName)
                    .sessionContextTypeId(BigDecimal.valueOf(SESSION_CONTEXT_TYPE_REG_2_CARRIER))
                    .hostName(getHostAddress())
                    .build();
            dao.addAuditTrail(auditTrail);

            // Add audit trail values
            AuditTrailValues auditTrailValues = AuditTrailValues.builder()
                    .auditTrailId(auditTrailId)
                    .action(AUDIT_TRAIL_ACTION_UPDATE)
                    .tableName(tableName)
                    .tableColumnName(colName)
                    .fieldName(fieldName)
                    .fieldValue(fieldValueStr)
                    .build();
            dao.addAuditTrailValues(auditTrailValues);

        }
    }
    private String getHostAddress() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        }
        catch (Exception ex) {
            return "0.0.0.0";
        }
    }

}
