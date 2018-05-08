package com.inttra.mercury.emailservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.emailservice.model.BlacklistedEmail;
import com.inttra.mercury.emailservice.model.BlacklistedEmailLite;
import com.inttra.mercury.emailservice.persistence.BlacklistedEmailDao;
import com.inttra.mercury.emailservice.persistence.BlacklistedEmailLiteDao;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class BlackListEmailService {

    private BlacklistedEmailDao blacklistedEmailDao;

    @Inject
    public BlackListEmailService(BlacklistedEmailDao blacklistedEmailDao) {
        this.blacklistedEmailDao = blacklistedEmailDao;
    }

    public boolean isEmailAddressBlackListed(String emailAddress) {
        final BlacklistedEmail blacklistedEmail = BlacklistedEmail.builder()
            .emailAddress(emailAddress).build();
        Optional<BlacklistedEmail> blacklistedEmail1Result = blacklistedEmailDao.findOne(blacklistedEmail);
        return blacklistedEmail1Result.map(BlacklistedEmail::isEnabled).orElse(false);
    }

    public List<String> filterBlackListedEmails(List<String> emailList) {
        List<String> validEmailAddressList = new ArrayList<>();
        List<DynamoHashKey<String>> hashKeyList = emailList.stream().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlacklistedEmail.builder()
            .emailAddress(emailAddress).build()).collect(Collectors.toList());
        List<BlacklistedEmail> resultSet = blacklistedEmailDao.findAll(hashKeyList);
        emailList.forEach(sourceEmailAddress -> {
            if(!resultSet.stream().filter(Objects::nonNull).anyMatch(blackListEmail ->
                blackListEmail.getEmailAddress().equals(sourceEmailAddress) && blackListEmail.isEnabled())) {
                validEmailAddressList.add(sourceEmailAddress);
            }
        });

        return validEmailAddressList;
    }

    public List<String> getAllBlackListEmails() {
        return blacklistedEmailLiteDao.findAll().stream().filter(BlacklistedEmailLite::isEnabled)
            .map(BlacklistedEmailLite::getEmailAddress).collect(Collectors.toList());
    }

    public void AddOrUpdateToBlackListedEmails(BlacklistedEmail blacklistedEmail) {
        Optional<BlacklistedEmail> blacklistedEmail1DBResult = blacklistedEmailDao.findOne(blacklistedEmail);
        if(!blacklistedEmail1DBResult.isPresent()) {
            blacklistedEmailDao.save(blacklistedEmail);
        }
        else {
            BlacklistedEmail updatedBlackList = blacklistedEmail1DBResult.get();
            updatedBlackList.addToEmailDetailList(blacklistedEmail.getEmailDetailsList());
            updatedBlackList.setEnabled(blacklistedEmail.isEnabled());
        }

    }

    public void deleteFromBlackListedEmails(BlacklistedEmail blacklistedEmail) {

    }

}
