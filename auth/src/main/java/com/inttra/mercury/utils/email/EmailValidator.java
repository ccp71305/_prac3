package com.inttra.mercury.utils.email;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
public class EmailValidator {
    private static final String EMAIL_DOMAIN_BLACKLIST_FILE = "email-domain-blacklist/disposable-email-provider-domains";

    private List<String> blacklistDomains = new ArrayList<>();

    public EmailValidator() {
        log.info("EmailValidator loading " + EMAIL_DOMAIN_BLACKLIST_FILE);
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(EMAIL_DOMAIN_BLACKLIST_FILE);
            Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
            while (scanner.hasNext()) {
                blacklistDomains.add(scanner.nextLine());
            }
            log.info("EmailValidator loaded " + EMAIL_DOMAIN_BLACKLIST_FILE);
        } catch (Exception e) {
            log.error("EmailValidator::EmailValidator() error with loading " + EMAIL_DOMAIN_BLACKLIST_FILE, e);
        }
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