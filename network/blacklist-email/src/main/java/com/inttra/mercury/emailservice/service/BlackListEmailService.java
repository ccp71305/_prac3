package com.inttra.mercury.emailservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.emailservice.model.BlackListEmail;
import com.inttra.mercury.emailservice.persistence.BlackListEmailDao;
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
public class BlackListEmailService {

    private static final Logger logger = LoggerFactory.getLogger(BlackListEmailService.class);
    private BlackListEmailDao blackListEmailDao;

    @Inject
    public BlackListEmailService(BlackListEmailDao blackListEmailDao) {
        this.blackListEmailDao = blackListEmailDao;
    }

    public Optional<BlackListEmail> getBlackListEmail(String emailAddress) {
        final BlackListEmail blackListEmail = BlackListEmail.builder()
            .emailAddress(emailAddress).build();
        return blackListEmailDao.findOne(blackListEmail);
    }

    public List<BlackListEmail> getFilteredBlackListEmails(List<String> emailAddressList) {
        List<DynamoHashKey<String>> hashKeyList = emailAddressList.stream().distinct().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlackListEmail.builder()
                .emailAddress(emailAddress).build()).collect(Collectors.toList());
        return blackListEmailDao.findAll(hashKeyList);
    }

    public List<BlackListEmail> getAllBlackListEmails() {
        return blackListEmailDao.findAll();
    }

    public BlackListEmail addOrUpdateToBlackListEmails(BlackListEmail blackListEmail) {

        if (blackListEmail.getEmailMessageStorageLink() == null) {
            blackListEmail.setEmailMessageStorageLink( new ArrayList<>());
        }
        else {
            blackListEmail.setEmailMessageStorageLink(blackListEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
        }

        BlackListEmail blacklistEmailDBResult = blackListEmailDao.findOne(blackListEmail).orElse(null);

        if(blacklistEmailDBResult == null){
            return blackListEmailDao.save(blackListEmail);
        }
        else
        {
            // email is present in DB
            if(blacklistEmailDBResult.getEmailMessageStorageLink() == null){
                blacklistEmailDBResult.setEmailMessageStorageLink( new ArrayList<>());
            }
            blacklistEmailDBResult.getEmailMessageStorageLink().addAll(blackListEmail.getEmailMessageStorageLink());
            blacklistEmailDBResult.setEmailMessageStorageLink(blackListEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
            return blackListEmailDao.save(blacklistEmailDBResult);
        }
    }

    public void deleteFromBlackListEmails(String emailAddress) {
       try
       {
           blackListEmailDao.deleteById(BlackListEmail.builder().emailAddress(emailAddress).build());
       }
       catch (DBRecordNotFoundException ex) {
           logger.info("Email Address does not exists : %s", emailAddress);
       }
    }



    public boolean isValidRequest(BlackListEmail blackListEmail){
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Set<ConstraintViolation<BlackListEmail>> violations = validator.validate(blackListEmail);
        return violations.stream().count() == 0;
    }
}
