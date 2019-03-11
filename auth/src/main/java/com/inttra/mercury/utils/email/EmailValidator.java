package com.inttra.mercury.utils.email;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class EmailValidator {
    private static final String EMAIL_DOMAIN_BLACKLIST_FILE = "email-domain-blacklist/disposable-email-provider-domains";

    private List<String> blacklistDomains = new ArrayList<>();

    public EmailValidator() {
        log.info("EmailValidator loading " + EMAIL_DOMAIN_BLACKLIST_FILE);
        try {
            BufferedReader reader = new BufferedReader(new FileReader(Resources.getResourceAsFile(EMAIL_DOMAIN_BLACKLIST_FILE)));
            blacklistDomains = reader.lines().collect(Collectors.toList());
        } catch (IOException e) {
            log.error("EmailValidator::EmailValidator() error with loading " + EMAIL_DOMAIN_BLACKLIST_FILE, e);
        }
        log.info("EmailValidator loaded " + EMAIL_DOMAIN_BLACKLIST_FILE);
    }

    /**
     * Validate email is not apart of blacklist domains
     *
     * @param email
     *            email for validation
     * @return true email domain not on blacklist, false email domain on blacklist
     */
    public boolean validate(final String email) {
        if (!email.contains("@")) {
            return false;
        }

        String domain = email.substring(email.indexOf("@") + 1).trim().toLowerCase();

        return !blacklistDomains.contains(domain);
    }
}