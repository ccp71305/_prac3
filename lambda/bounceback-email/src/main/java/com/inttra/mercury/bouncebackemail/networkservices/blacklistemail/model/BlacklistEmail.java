package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model;

import java.util.List;

public class BlacklistEmail {
    private String emailAddress;
    private List<String> emailMessageStorageLink;

    public BlacklistEmail() {}

    public BlacklistEmail(String emailAddress, List<String> emailMessageStorageLink) {
        this.emailAddress = emailAddress;
        this.emailMessageStorageLink = emailMessageStorageLink;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public List<String> getEmailMessageStorageLink() {
        return emailMessageStorageLink;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public void setEmailMessageStorageLink(List<String> emailMessageStorageLink) {
        this.emailMessageStorageLink = emailMessageStorageLink;
    }
}
