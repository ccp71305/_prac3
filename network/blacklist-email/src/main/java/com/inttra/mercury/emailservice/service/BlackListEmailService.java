package com.inttra.mercury.emailservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.emailservice.model.BlackListEmail;
import com.inttra.mercury.emailservice.model.BlackListEmailLite;
import com.inttra.mercury.emailservice.persistence.BlackListEmailDao;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Singleton;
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

    public Optional<BlackListEmailLite> getBlackListEmail(String emailAddress) {
        return getBlackListEmailDetails(emailAddress).map(blEmail ->
            BlackListEmailLite.builder().emailAddress(blEmail.getEmailAddress())
                .isBlackListed(blEmail.isEnabled()).build());
    }

    public Optional<BlackListEmail> getBlackListEmailDetails(String emailAddress) {
        final BlackListEmail blackListEmail = BlackListEmail.builder()
            .emailAddress(emailAddress).build();
        return blackListEmailDao.findOne(blackListEmail);
    }

    public List<BlackListEmailLite> getFilteredBlackListEmails(List<String> emailAddressList) {
        List<DynamoHashKey<String>> hashKeyList = emailAddressList.stream().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlackListEmail.builder()
                .emailAddress(emailAddress).build()).collect(Collectors.toList());
        List<BlackListEmail> resultSet = blackListEmailDao.findAll(hashKeyList);
        return resultSet.stream().filter(Objects::nonNull)
            .map(blackListEmail -> BlackListEmailLite.builder()
                .emailAddress(blackListEmail.getEmailAddress()).isBlackListed(blackListEmail.isEnabled())
                .build()).collect(Collectors.toList());
    }

    public List<BlackListEmailLite> getAllBlackListEmails() {
        return blackListEmailDao.findAll().stream().filter(Objects::nonNull)
            .map(blackListEmail -> BlackListEmailLite.builder()
                .emailAddress(blackListEmail.getEmailAddress()).isBlackListed(blackListEmail.isEnabled())
                .build()).collect(Collectors.toList());

    }

    public BlackListEmail AddOrUpdateToBlackListEmails(BlackListEmail blackListEmail) {
        BlackListEmail blacklistEmailDBResult = blackListEmailDao.findOne(blackListEmail).orElse(null);
        if(blacklistEmailDBResult == null){
            return blackListEmailDao.save(blackListEmail);
        }
        else
        {
            blacklistEmailDBResult.addToEmailDetailList(blackListEmail.getEmailDetailsList());
            blacklistEmailDBResult.setEnabled(blackListEmail.isEnabled());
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

}
