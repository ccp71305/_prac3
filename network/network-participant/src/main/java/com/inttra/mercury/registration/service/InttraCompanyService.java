package com.inttra.mercury.registration.service;

import com.google.inject.Inject;
import com.inttra.mercury.registration.model.ExceptionBlock;
import com.inttra.mercury.registration.model.ExceptionType;
import com.inttra.mercury.registration.model.ReqAccessCompany;
import com.inttra.mercury.registration.model.ReqAccessResult;
import com.inttra.mercury.registration.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.registration.persistence.inttra.InttraUserDao;
import com.inttra.mercury.registration.persistence.inttra.model.ESRequestForAccess;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.validator.routines.BigDecimalValidator;

import javax.validation.ValidationException;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Slf4j
public class InttraCompanyService {

    public static final String BRAZIL = "BRAZIL";
    public static final String ARGENTINA = "ARGENTINA";
    private InttraCompanyDao inttraCompanyDao;
    private InttraUserDao inttraUserDao;
    private XlogService xlogService;

    @Inject
    public InttraCompanyService(InttraCompanyDao inttraCompanyDao, InttraUserDao inttraUserDao, XlogService xlogService) {
        this.inttraCompanyDao = inttraCompanyDao;
        this.xlogService = xlogService;
        this.inttraUserDao = inttraUserDao;
    }


    private ReqAccessResult createAccount(ReqAccessCompany account){
        ReqAccessResult result = new ReqAccessResult();
        result.setExternalReferenceId(account.getExternalReferenceId().trim());

        try {

            Set<ValidationException> validationExceptionSet =  ValidationSupport.validateFields(account);
            if (validationExceptionSet != null && !validationExceptionSet.isEmpty()) {
                validationExceptionSet.forEach(vException -> addException(result, vException.getMessage()));
                return result;
            }
            String externalId = account.getExternalReferenceId().trim();
            validateExternalId(externalId);

            XlogDetail xlogDetail = xlogService.getXlogDetail(BigDecimalValidator.getInstance().validate(externalId));
            if(xlogDetail == null) {
                throw new ValidationException("XlogDetails not found for given externalId: " + externalId);
            }


            // TODO:: start XlogEventfor Registration processing

            // Todo:: validate approved user name.

            // Todo: validate primary business function (Other)


        }
        catch (ValidationException vEx) {
            log.error("Exception occured during validation:", vEx);
            addException(result, vEx.getMessage());
        }

        return result;
    }

    private void validateExternalId(String externalId) {
        if (BigDecimalValidator.getInstance().validate(externalId) == null) {
            throw new ValidationException("ExternalReferenceId is not in correct format (BigDecimal)");
        }
        else if (inttraCompanyDao.requestAccountFoundByExternalId(externalId.trim())) {
            throw new ValidationException("ExternalReferenceId [" + externalId + "] already exist");
        }
    }

    private void addException(ReqAccessResult result, String message) {
        log.error("Registration Exception: " + message);
        if (result.getExceptionBlock() == null) {
            result.setExceptionBlock(new ExceptionBlock());
        }
        result.getExceptionBlock().getException()
                .add(ExceptionType.builder().detail(message).build());
    }

    private void createCompanyAccessRequest(ReqAccessCompany account) {

        // insert ES_REQUEST_FOR_ACCESS
        inttraCompanyDao.insertESRequestForAccess(buildESRequestForAccess(account));
    }

    private ESRequestForAccess buildESRequestForAccess(ReqAccessCompany account) {
        String country = account.getAddressInformation().getCountry();
        return ESRequestForAccess.builder()
                .requestForAccessId(inttraCompanyDao.getNextSequenceNumberForESRequestForAccess())
                .companyName(account.getCompanyName())
                .status("PENDING")
                .statusDate(new Date())
                .loginName(account.getContactInformation().getIwLogin())
                .password(generateCompanyPassword())
                .createdDate(new Date())
                .role(account.getPrimaryBusinessFunction())
                .dsiFlag(false)
                .legalAgreementId(2L)
                .clientHost("SFDC")
                .accessTypeId(1)
                .cuit(ARGENTINA.equalsIgnoreCase(country) ? account.getGovernmentId() : null)
                .cnpj(BRAZIL.equalsIgnoreCase(country) ? account.getGovernmentId() : null)
                .governmentId(!(ARGENTINA.equalsIgnoreCase(country) || BRAZIL.equalsIgnoreCase(country)) ? account.getGovernmentId() : null)
                .externalReferenceId(account.getExternalReferenceId().trim())
                .build();
    }

    private String generateCompanyPassword() {
        String passwordFirst = null;
        String passwordSecond = null;
        while(true){
            passwordFirst = CMD5Digest.generateDigest(UUID.randomUUID().toString());
            passwordSecond = CMD5Digest.generateDigest(passwordFirst);

            if (!inttraUserDao.doesUerPasswordExists(passwordSecond)) {
                return passwordSecond;
            }
        }
    }



}
