package com.inttra.mercury.bouncebackemail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BounceNotification {
    private String notificationType;
    private Bounce bounce;
    private Complaint complaint;

    public BounceNotification(){}

    public BounceNotification(String notificationType, Bounce bounce, Complaint complaint) {
        this.notificationType = notificationType;
        this.bounce = bounce;
        this.complaint = complaint;
    }

    public Bounce getBounce() {
        return bounce;
    }

    public Complaint getComplaint() {
        return complaint;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setBounce(Bounce bounce) {
        this.bounce = bounce;
    }

    public void setComplaint(Complaint complaint) {
        this.complaint = complaint;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
}

