package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.bouncebackemail.model.NotificationSubType;
import com.inttra.mercury.bouncebackemail.model.NotificationType;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BlacklistEmail {

    private String emailAddress;
    private List<String> emailMessageStorageLink;
    private String type;
    private String subType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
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

    public String getType(){ return this.type; }

    public void setType(String value) { this.type = value; }

    public String getSubType() { return this.subType; }

    public void setSubType(String value) { this.subType = value; }

    public Date getCreatedOn() {return this.createdOn; }

    public void setCreatedOn(Date value) {this.createdOn = value; }

    public Date getExpiresOn() { return  this.expiresOn; }

    public void setExpiresOn(Date value) {this.expiresOn = value; }

    public void setDates() {
        if(this.expiresOn == null) {

            // Set TTL to 1 day for transient bounce.
            if(NotificationType.Bounce.toString().equalsIgnoreCase(this.type) &&
                NotificationSubType.Transient.toString().equalsIgnoreCase(this.subType)) {
                this.expiresOn = Date.from(OffsetDateTime.now().plusDays(1).toInstant());
            }
            else{
                this.expiresOn = new Date(Long.MAX_VALUE);
            }
        }

        if(this.createdOn == null) {
            this.createdOn = Date.from(OffsetDateTime.now().toInstant());
        }
    }
}
