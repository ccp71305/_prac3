package com.inttra.mercury.emailservice.service;

import com.amazonaws.services.dynamodbv2.datamodeling.ScanResultPage;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.persistence.BlacklistEmailDao;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Singleton;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
@Singleton
public class BlacklistEmailService {

    private static final Logger logger = LoggerFactory.getLogger(BlacklistEmailService.class);
    private BlacklistEmailDao blacklistEmailDao;
    private static final Integer MAX_COUNT = 200;

    @Inject
    public BlacklistEmailService(BlacklistEmailDao blacklistEmailDao) {
        this.blacklistEmailDao = blacklistEmailDao;
    }

    public List<BlacklistEmail> getFilteredBlackListEmails(List<String> emailAddressList) {
        List<DynamoHashKey<String>> hashKeyList = emailAddressList.stream().distinct().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlacklistEmail.builder()
                .emailAddress(emailAddress).build()).collect(Collectors.toList());
        return blacklistEmailDao.findAll(hashKeyList);
    }

    public BlacklistEmail addOrUpdateToBlackListEmails(BlacklistEmail blacklistEmail) {

        if (blacklistEmail.getEmailMessageStorageLink() == null) {
            blacklistEmail.setEmailMessageStorageLink( new ArrayList<>());
        }
        else {
            blacklistEmail.setEmailMessageStorageLink(blacklistEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
        }
        blacklistEmail.setEmailAddress(blacklistEmail.getEmailAddress().toLowerCase());
        BlacklistEmail blacklistEmailDBResult = blacklistEmailDao.findOne(blacklistEmail).orElse(null);

        if(blacklistEmailDBResult == null){
            return blacklistEmailDao.save(blacklistEmail);
        }
        else
        {
            // email is present in DB
            if(blacklistEmailDBResult.getEmailMessageStorageLink() == null){
                blacklistEmailDBResult.setEmailMessageStorageLink( new ArrayList<>());
            }
            List<String> emailStorageLink = blacklistEmailDBResult.getEmailMessageStorageLink();
            emailStorageLink.addAll(blacklistEmail.getEmailMessageStorageLink());
            blacklistEmailDBResult.setEmailMessageStorageLink(emailStorageLink.stream().distinct().collect(Collectors.toList()));
            blacklistEmailDBResult.setType(blacklistEmail.getType());
            blacklistEmailDBResult.setSubType(blacklistEmail.getSubType());
            if(blacklistEmailDBResult.getCreatedOn() == null) {
                blacklistEmailDBResult.setCreatedOn(blacklistEmail.getCreatedOn());
            }

            if(blacklistEmailDBResult.getExpiresOn() == null) {
                blacklistEmailDBResult.setExpiresOn(blacklistEmail.getExpiresOn());
            }

            return blacklistEmailDao.save(blacklistEmailDBResult);
        }
    }

    public void deleteFromBlackListEmails(String emailAddress) throws DBRecordNotFoundException {
        emailAddress = emailAddress.toLowerCase();
        blacklistEmailDao.deleteById(BlacklistEmail.builder().emailAddress(emailAddress).build());
    }



    public boolean isValidRequest(BlacklistEmail blacklistEmail){
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Set<ConstraintViolation<BlacklistEmail>> violations = validator.validate(blacklistEmail);
        return violations.stream().count() == 0;
    }

    public List<String> filterBlacklistedEmails(List<String> sourceEmailAddressList) {
        sourceEmailAddressList = sourceEmailAddressList.stream().map(emailAddress -> emailAddress.toLowerCase()).collect(Collectors.toList());
        List<BlacklistEmail> filteredBlackListEmails = getFilteredBlackListEmails(sourceEmailAddressList);
        if(filteredBlackListEmails != null) {
            List<String> blackListEmails = filteredBlackListEmails.stream().map(BlacklistEmail::getEmailAddress).collect(Collectors.toList());
            sourceEmailAddressList.removeAll(blackListEmails);
        }
        return sourceEmailAddressList;
    }

    public List<BlacklistEmail> fetchAll(Integer limit, String exclusiveStartKey) {
        limit = limit == null ? MAX_COUNT : limit;
        exclusiveStartKey = exclusiveStartKey.toLowerCase();
        ScanResultPage<BlacklistEmail> scanResults = blacklistEmailDao.scanPage(limit, exclusiveStartKey);
        if(scanResults != null && scanResults.getResults() != null) {
            return scanResults.getResults();
        }
        return Collections.emptyList();
    }

    public Optional<BlacklistEmail> find(String emailAddress) {
        emailAddress = emailAddress.toLowerCase();
        return blacklistEmailDao.findOne(new DynamoHashKeyImpl<String>(emailAddress.toLowerCase()));
    }
}
