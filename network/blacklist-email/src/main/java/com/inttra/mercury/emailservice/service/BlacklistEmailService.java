package com.inttra.mercury.emailservice.service;

import com.amazonaws.services.dynamodbv2.datamodeling.ScanResultPage;
import com.amazonaws.services.s3.AmazonS3URI;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKeyImpl;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.emailservice.persistence.BlacklistEmailDao;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class BlacklistEmailService implements BlacklistEmailReadOnlyService {

    private static final Logger logger = LoggerFactory.getLogger(BlacklistEmailService.class);
    private BlacklistEmailDao blacklistEmailDao;
    private static final Integer MAX_COUNT = 200;
    private final S3SignatureService s3SignatureService;
    private static final String EMAIL_ALREADY_BLACKLISTED_ERROR_MESSAGE = "Email already Blacklisted";
    private static final String TYPE_MANUAL = "Manual";

    @Inject
    public BlacklistEmailService(BlacklistEmailDao blacklistEmailDao, S3SignatureService s3SignatureService) {
        this.blacklistEmailDao = blacklistEmailDao;
        this.s3SignatureService = s3SignatureService;
    }

    public List<BlacklistEmail> getFilteredBlackListEmails(List<String> emailAddressList) {
        List<DynamoHashKey<String>> hashKeyList = emailAddressList.stream().distinct().filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .map(emailAddress -> BlacklistEmail.builder()
                .emailAddress(emailAddress).build()).collect(Collectors.toList());
        return blacklistEmailDao.findAll(hashKeyList);
    }

    public BlacklistEmail addOrUpdateToBlackListEmails(BlacklistEmail blacklistEmail, InttraPrincipal inttraPrincipal) {

        if (blacklistEmail.getEmailMessageStorageLink() == null) {
            blacklistEmail.setEmailMessageStorageLink( new ArrayList<>());
        }
        else {
            blacklistEmail.setEmailMessageStorageLink(blacklistEmail.getEmailMessageStorageLink()
                .stream().distinct().collect(Collectors.toList()));
            // Limit to last 5 entries
            if (blacklistEmail.getEmailMessageStorageLink().size() > 5) {
                List<String> trimmedLinks = blacklistEmail.getEmailMessageStorageLink();
                trimmedLinks = trimmedLinks.subList(trimmedLinks.size() - 5, trimmedLinks.size());
                blacklistEmail.setEmailMessageStorageLink(trimmedLinks);
            }
        }
        blacklistEmail.setEmailAddress(blacklistEmail.getEmailAddress().toLowerCase());
        BlacklistEmail blacklistEmailDBResult = blacklistEmailDao.findOne(blacklistEmail).orElse(null);
        blacklistEmail.setCreatedOn(new Date());
        if(blacklistEmailDBResult == null){
            blacklistEmail.setCreatedBy(inttraPrincipal.getName());
            blacklistEmail.setLastModifiedBy(inttraPrincipal.getName());
            blacklistEmail.setLastModifiedOn(new Date());
            blacklistEmail.setEmailAddress(blacklistEmail.getEmailAddress().replaceAll("\\s+",""));
            return blacklistEmailDao.save(blacklistEmail);
        }
        else
        {
            // If type is manual through
            if(TYPE_MANUAL.equalsIgnoreCase(blacklistEmailDBResult.getType())){
                throw new WebApplicationException(EMAIL_ALREADY_BLACKLISTED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }
            // email is present in DB
            if(blacklistEmailDBResult.getEmailMessageStorageLink() == null){
                blacklistEmailDBResult.setEmailMessageStorageLink( new ArrayList<>());
            }
            List<String> emailStorageLink = blacklistEmailDBResult.getEmailMessageStorageLink();
            emailStorageLink.addAll(blacklistEmail.getEmailMessageStorageLink());
            emailStorageLink = emailStorageLink.stream().distinct().collect(Collectors.toList());
            // Limit to last 5 entries
            if (emailStorageLink.size() > 5) {
                emailStorageLink = emailStorageLink.subList(emailStorageLink.size() - 5, emailStorageLink.size());
            }
            blacklistEmailDBResult.setEmailMessageStorageLink(emailStorageLink);
            blacklistEmailDBResult.setType(blacklistEmail.getType());
            blacklistEmailDBResult.setSubType(blacklistEmail.getSubType());
            if(blacklistEmailDBResult.getCreatedOn() == null) {
                blacklistEmailDBResult.setCreatedOn(blacklistEmail.getCreatedOn());
            }

            if(blacklistEmailDBResult.getExpiresOn() == null) {
                blacklistEmailDBResult.setExpiresOn(blacklistEmail.getExpiresOn());
            }
            blacklistEmailDBResult.setLastModifiedBy(inttraPrincipal.getName());
            blacklistEmailDBResult.setLastModifiedOn(new Date());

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
            List<BlacklistEmail> finalResults = new ArrayList<BlacklistEmail>();
            scanResults.getResults().forEach((result) -> {
                result.setEmailMessageStorageLink(null);
                finalResults.add(result);
            });
            return finalResults;
        }
        return Collections.emptyList();
    }

    public Optional<BlacklistEmail> find(String emailAddress) {
        emailAddress = emailAddress.toLowerCase();
        Optional<BlacklistEmail> blacklistEmails = blacklistEmailDao.findOne(new DynamoHashKeyImpl<String>(emailAddress.toLowerCase()));
        if(blacklistEmails.isPresent()) {
            BlacklistEmail blacklistEmail = blacklistEmails.get();
            if (blacklistEmail.getEmailMessageStorageLink() != null && blacklistEmail.getEmailMessageStorageLink().size() > 0) {
                blacklistEmail.setEmailMessageStorageLink(generatePresignedURL(blacklistEmail.getEmailMessageStorageLink()));
            }
        }
        return blacklistEmails;
    }

    private List<String> generatePresignedURL(List<String> emailMessageStorageLinks){
        List<String> preSignedUrls = new ArrayList<String>();
        // Taking only the first 5 emailMessageStorageLinks
        Collections.reverse(emailMessageStorageLinks);
        emailMessageStorageLinks.stream().limit(5).forEach((emailMessageLink) -> {
            AmazonS3URI s3URI = new AmazonS3URI(emailMessageLink);
            preSignedUrls.add(s3SignatureService.getPresignedUrl(s3URI.getBucket(),s3URI.getKey()));
        });
        return preSignedUrls;
    }
}
