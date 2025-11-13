package com.inttra.mercury.sso.common.services;

import com.google.inject.Inject;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.common.persistence.SSOMessageDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class SSOMessageRepository {

    private SSOMessageDetailDao ssoMessageDetailDao;

    @Inject
    public SSOMessageRepository(SSOMessageDetailDao ssoMessageDetailDao) {
        this.ssoMessageDetailDao = ssoMessageDetailDao;
    }

    public Optional<SSOMessageDetail> getSSOMessageDetail(String messageId, String messageType) {
        return ssoMessageDetailDao.findById(messageId, messageType);
    }

    public void saveSSOMessageDetail(SSOMessageDetail ssoMessageDetail) {
        ssoMessageDetailDao.save(ssoMessageDetail);
    }
}
