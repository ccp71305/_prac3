package com.inttra.mercury.registration.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.registration.model.ExceptionBlock;
import com.inttra.mercury.registration.model.ExceptionType;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InttraCompanyService {

    private InttraCompanyDao inttraCompanyDao;
    private XlogService xlogService;

    @Inject
    public InttraCompanyService(InttraCompanyDao inttraCompanyDao, XlogService xlogService) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.xlogService = xlogService;
    }


    private ReqAccessResult createAccount(ReqAccessCompany account){
        ReqAccessResult result = new ReqAccessResult();

        String externalId = Strings.nullToEmpty(account.getExternalReferenceId()).trim();
        result.setExternalReferenceId(externalId);

        if (validateExternalId(result, externalId)) {
            XlogDetail xlogDetail = xlogService.getXlogDetail()
        }
        return result;
    }

    private void validateExternalId(ReqAccessResult result, String externalId) {
        if (Strings.isNullOrEmpty(externalId)) {
            addException(result, "ExternalReferenceId is empty or null.");
        }

        if (inttraCompanyDao.requestAccountFoundByExternalId(externalId)) {
            addException(result, "ExternalReferenceId [" + externalId + "] already exist");
        }

        return result.getExceptionBlock() == null || result.getExceptionBlock().getException().isEmpty();
    }

    private void addException(ReqAccessResult result, String message) {
        log.error("Registration Exception: " + message);
        if (result.getExceptionBlock() == null) {
            result.setExceptionBlock(new ExceptionBlock());
        }
        result.getExceptionBlock().getException()
                .add(ExceptionType.builder().detail(message).build());
    }


}
