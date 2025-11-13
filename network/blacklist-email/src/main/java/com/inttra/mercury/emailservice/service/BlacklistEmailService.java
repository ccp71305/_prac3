package com.inttra.mercury.emailservice.service;

import com.amazonaws.services.s3.AmazonS3URI;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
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
        List<String> distinctEmails = emailAddressList.stream()
            .distinct()
            .filter(Objects::nonNull)
            .filter(emailAddress -> !Strings.isNullOrEmpty(emailAddress))
            .collect(Collectors.toList());
        
        return blacklistEmailDao.findByEmailAddresses(distinctEmails);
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
        Optional<BlacklistEmail> blacklistEmailDBResult = blacklistEmailDao.findByEmailAddress(blacklistEmail.getEmailAddress());
        blacklistEmail.setCreatedOn(new Date());
        if(!blacklistEmailDBResult.isPresent()){
            blacklistEmail.setCreatedBy(inttraPrincipal.getName());
            blacklistEmail.setLastModifiedBy(inttraPrincipal.getName());
            blacklistEmail.setLastModifiedOn(new Date());
            blacklistEmail.setEmailAddress(blacklistEmail.getEmailAddress().replaceAll("\\s+",""));
            return blacklistEmailDao.save(blacklistEmail);
        }
        else
        {
            BlacklistEmail existingEmail = blacklistEmailDBResult.get();
            // If type is manual through
            if(TYPE_MANUAL.equalsIgnoreCase(existingEmail.getType())){
                throw new WebApplicationException(EMAIL_ALREADY_BLACKLISTED_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
            }
            // email is present in DB
            if(existingEmail.getEmailMessageStorageLink() == null){
                existingEmail.setEmailMessageStorageLink( new ArrayList<>());
            }
            List<String> emailStorageLink = existingEmail.getEmailMessageStorageLink();
            emailStorageLink.addAll(blacklistEmail.getEmailMessageStorageLink());
            emailStorageLink = emailStorageLink.stream().distinct().collect(Collectors.toList());
            // Limit to last 5 entries
            if (emailStorageLink.size() > 5) {
                emailStorageLink = emailStorageLink.subList(emailStorageLink.size() - 5, emailStorageLink.size());
            }
            existingEmail.setEmailMessageStorageLink(emailStorageLink);
            existingEmail.setType(blacklistEmail.getType());
            existingEmail.setSubType(blacklistEmail.getSubType());
            if(existingEmail.getCreatedOn() == null) {
                existingEmail.setCreatedOn(blacklistEmail.getCreatedOn());
            }

            if(existingEmail.getExpiresOn() == null) {
                existingEmail.setExpiresOn(blacklistEmail.getExpiresOn());
            }
            existingEmail.setLastModifiedBy(inttraPrincipal.getName());
            existingEmail.setLastModifiedOn(new Date());

            return blacklistEmailDao.save(existingEmail);
        }
    }

    /**
     * Deletes an email address from the blacklist.
     *
     * @param emailAddress the email address to delete
     * @throws WebApplicationException with 404 status if the email address is not found
     */
    public void deleteFromBlackListEmails(String emailAddress) {
        if (emailAddress == null) {
            throw new IllegalArgumentException("emailAddress must not be null");
        }
        emailAddress = emailAddress.toLowerCase();
        
        Optional<BlacklistEmail> existing = blacklistEmailDao.findByEmailAddress(emailAddress);
        if (!existing.isPresent()) {
            throw new WebApplicationException(
                String.format("Email address '%s' not found in blacklist", emailAddress),
                Response.Status.NOT_FOUND
            );
        }
        
        blacklistEmailDao.deleteByEmailAddress(emailAddress);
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
        if (exclusiveStartKey != null) {
            exclusiveStartKey = exclusiveStartKey.toLowerCase();
        }
        List<BlacklistEmail> scanResults = blacklistEmailDao.scanAll(limit, exclusiveStartKey);
        if(scanResults != null) {
            List<BlacklistEmail> finalResults = new ArrayList<BlacklistEmail>();
            scanResults.forEach((result) -> {
                result.setEmailMessageStorageLink(null);
                finalResults.add(result);
            });
            return finalResults;
        }
        return Collections.emptyList();
    }

    public Optional<BlacklistEmail> find(String emailAddress) {
        emailAddress = emailAddress.toLowerCase();
        Optional<BlacklistEmail> blacklistEmails = blacklistEmailDao.findByEmailAddress(emailAddress);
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
