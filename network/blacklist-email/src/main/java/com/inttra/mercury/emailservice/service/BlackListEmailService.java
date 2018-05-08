package com.inttra.mercury.emailservice.service;

import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.emailservice.model.BlacklistedEmailLite;
import com.inttra.mercury.emailservice.persistence.BlacklistedEmailDao;
import com.inttra.mercury.emailservice.persistence.BlacklistedEmailLiteDao;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class BlackListEmailService {

    private BlacklistedEmailDao blacklistedEmailDao;

    private BlacklistedEmailLiteDao blacklistedEmailLiteDao;

    @Inject
    public BlackListEmailService(BlacklistedEmailDao blacklistedEmailDao , BlacklistedEmailLiteDao blacklistedEmailLiteDao) {
        this.blacklistedEmailDao = blacklistedEmailDao;
        this.blacklistedEmailLiteDao = blacklistedEmailLiteDao;
    }

    public boolean isEmailAddressBlackListed(String emailAddress) {
        final BlacklistedEmailLite blacklistedEmailLite = BlacklistedEmailLite.builder()
            .emailAddress(emailAddress).enabled(true).build();
        return blacklistedEmailLiteDao.findOne(blacklistedEmailLite).isPresent();
    }


    public List<String> filterBlackListedEmails(List<String> emailList) {
        List<String> validEmailAddressList = new ArrayList<>();
        List<DynamoHashKey<String>> hashKeyList = emailList.stream().map(emailAddress -> BlacklistedEmailLite.builder()
            .emailAddress(emailAddress).enabled(true).build()).collect(Collectors.toList());
        List<BlacklistedEmailLite> resultSet = blacklistedEmailLiteDao.findAll(hashKeyList);
        emailList.forEach(sourceEmailAddress -> {
            if(!resultSet.stream().anyMatch(blackListEmail -> blackListEmail.getEmailAddress().equals(sourceEmailAddress) && blackListEmail.isEnabled())) {
                validEmailAddressList.add(sourceEmailAddress);
            }
        });

        return validEmailAddressList;
    }


    private List<String> getAllBlackListEmails() {
        return blacklistedEmailLiteDao.findAll().stream().filter(BlacklistedEmailLite::isEnabled)
            .map(BlacklistedEmailLite::getEmailAddress).collect(Collectors.toList());
    }

}
