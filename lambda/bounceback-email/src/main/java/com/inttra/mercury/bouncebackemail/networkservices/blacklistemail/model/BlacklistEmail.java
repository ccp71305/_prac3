package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BlacklistEmail {
    private String emailAddress;
    private List<String> emailMessageStorageLink;
    private String type;
    private String subType;
    private Date createdOn;
    private Date expiresOn;

    public BlacklistEmail() {}

    public BlacklistEmail(String emailAddress, List<String> emailMessageStorageLink,
                          String type, String subType) {
        this.emailAddress = emailAddress;
        this.emailMessageStorageLink = emailMessageStorageLink;
        this.type = type;
        this.subType = subType;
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

    public void addEmailStorageLink(String emailStorageLink) {
        if(this.emailMessageStorageLink == null) {
            this.emailMessageStorageLink = new ArrayList<>();
        }
        this.emailMessageStorageLink.add(emailStorageLink);
    }

    private String getType(){ return this.type; }

    private void setType(String value) { this.type = value; }

    private String getSubType() { return this.subType; }

    private void setSubType(String value) { this.subType = value; }

    private Date getCreatedOn() {return this.createdOn; }

    private void setCreatedOn(Date value) {this.createdOn = value; }

    private Date getExpiresOn() { return  this.expiresOn; }

    private void setExpiresOn(Date value) {this.expiresOn = value; }
}
