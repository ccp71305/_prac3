package com.inttra.mercury.emailservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.persistence.BlacklistEmailDao;
import java.util.ArrayList;
import java.util.List;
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

    @Inject
    public BlacklistEmailService(BlacklistEmailDao blacklistEmailDao) {
        this.blacklistEmailDao = blacklistEmailDao;
    }

    public Optional<BlacklistEmail> getBlackListEmail(String emailAddress) {
        final BlacklistEmail blacklistEmail = BlacklistEmail.builder()
            .emailAddress(emailAddress).build();
        return blacklistEmailDao.findOne(blacklistEmail);
    }

    public List<BlacklistEmail> getFilteredBlackListEmails(List<String> emailAddressList) {
        List<DynamoHashKey<String>> hashKeyList = emailAddressList.stream().distinct().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlacklistEmail.builder()
                .emailAddress(emailAddress).build()).collect(Collectors.toList());
        return blacklistEmailDao.findAll(hashKeyList);
    }

    public List<BlacklistEmail> getAllBlackListEmails() {
        return blacklistEmailDao.findAll();
    }

    public BlacklistEmail addOrUpdateToBlackListEmails(BlacklistEmail blacklistEmail) {

        if (blacklistEmail.getEmailMessageStorageLink() == null) {
            blacklistEmail.setEmailMessageStorageLink( new ArrayList<>());
        }
        else {
            blacklistEmail.setEmailMessageStorageLink(blacklistEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
        }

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
            blacklistEmailDBResult.getEmailMessageStorageLink().addAll(blacklistEmail.getEmailMessageStorageLink());
            blacklistEmailDBResult.setEmailMessageStorageLink(blacklistEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
            return blacklistEmailDao.save(blacklistEmailDBResult);
        }
    }

    public void deleteFromBlackListEmails(String emailAddress) {
       try
       {
           blacklistEmailDao.deleteById(BlacklistEmail.builder().emailAddress(emailAddress).build());
       }
       catch (DBRecordNotFoundException ex) {
           logger.info("Email Address does not exists : %s", emailAddress);
       }
    }



    public boolean isValidRequest(BlacklistEmail blacklistEmail){
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Set<ConstraintViolation<BlacklistEmail>> violations = validator.validate(blacklistEmail);
        return violations.stream().count() == 0;
    }

    public List<String> filterBlacklistedEmails(List<String> sourceEmailAddressList) {
        List<BlacklistEmail> filteredBlackListEmails = getFilteredBlackListEmails(sourceEmailAddressList);
        if(filteredBlackListEmails != null) {
            List<String> blackListEmails = filteredBlackListEmails.stream().map(BlacklistEmail::getEmailAddress).collect(Collectors.toList());
            sourceEmailAddressList.removeAll(blackListEmails);
        }
        return sourceEmailAddressList;
    }
}
