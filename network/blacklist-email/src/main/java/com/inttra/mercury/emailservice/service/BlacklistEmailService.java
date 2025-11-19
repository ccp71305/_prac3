package com.inttra.mercury.emailservice.service;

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

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class BlacklistEmailService implements BlacklistEmailReadOnlyService {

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

    public List<BlacklistEmail> getFilteredBlackListWithNonEmptyEmails(List<String> emailAddressList) {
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
        List<BlacklistEmail> filteredBlackListEmails = getFilteredBlackListWithNonEmptyEmails(sourceEmailAddressList);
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
        if(scanResults != null & !scanResults.isEmpty()) {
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
        final List<String> preSignedUrls = new ArrayList<String>();
        // Taking only the first 5 emailMessageStorageLinks
        Collections.reverse(emailMessageStorageLinks);
        emailMessageStorageLinks.stream().limit(5).forEach((emailMessageLink) -> {
            final S3UriComponents s3URI = parseS3Uri(emailMessageLink);
            preSignedUrls.add(s3SignatureService.getPresignedUrl(s3URI.bucket, s3URI.key));
        });
        return preSignedUrls;
    }

    private S3UriComponents parseS3Uri(String s3Uri) {
        if (s3Uri == null) {
            throw new IllegalArgumentException("s3Uri must not be null");
        }
        
        // Handle s3://bucket/key format
        if (s3Uri.startsWith("s3://")) {
            final String withoutScheme = s3Uri.substring(5);
            final int slashIndex = withoutScheme.indexOf('/');
            if (slashIndex > 0) {
                return new S3UriComponents(
                    withoutScheme.substring(0, slashIndex),
                    withoutScheme.substring(slashIndex + 1)
                );
            }
        }
        
        // Handle https://bucket.s3.region.amazonaws.com/key format
        if (s3Uri.startsWith("https://") && s3Uri.contains(".s3.") && s3Uri.contains(".amazonaws.com/")) {
            final String withoutScheme = s3Uri.substring(8);
            final int bucketEnd = withoutScheme.indexOf(".s3.");
            final int keyStart = withoutScheme.indexOf(".amazonaws.com/");
            if (bucketEnd > 0 && keyStart > 0) {
                return new S3UriComponents(
                    withoutScheme.substring(0, bucketEnd),
                    withoutScheme.substring(keyStart + 15)
                );
            }
        }
        
        throw new IllegalArgumentException("Invalid S3 URI format: " + s3Uri);
    }

    private static final class S3UriComponents {
        final String bucket;
        final String key;

        S3UriComponents(String bucket, String key) {
            this.bucket = bucket;
            this.key = key;
        }
    }
}
