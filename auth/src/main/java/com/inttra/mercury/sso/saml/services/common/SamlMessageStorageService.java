package com.inttra.mercury.sso.saml.services.common;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.persistence.SamlMessageDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * Provider class to SamlMessage Dao
 */
@Slf4j
public class SamlMessageStorageService {
    private SamlMessageDetailDao samlMessageDetailDao;

    @Inject
    public SamlMessageStorageService(SamlMessageDetailDao samlMessageDetailDao) {
        this.samlMessageDetailDao = samlMessageDetailDao;
    }

    /**
     * Get Saml MessageDetail from DynamoDB matching messageId
     * @param messageId messageId (UUID)
     * @return SamlMessageDetail object
     */
    public SamlMessageDetail getSamlMessageDetail(String messageId, String entityId) {
        return samlMessageDetailDao.getSamlMessageDetail(messageId, entityId);
    }

    public List<SamlMessageDetail> getAllSamlMessageDetailsForMessageId(String messageId) {
        return samlMessageDetailDao.getAllSamlMessageDetailForMessageId(messageId);
    }

    /**
     * Persist saml messageDetails to DynamoDB
     * @param messageId MessageId
     * @param messageType MessageType
     * @param messageElements Key elements that needs to be stored.
     */
    public SamlMessageDetail persistSamlMessageDetail(String messageId, String entityId, String messageType, Map<String, String> messageElements) {
        return samlMessageDetailDao.saveSamlMessage(messageId, entityId, messageType, messageElements);
    }

}
