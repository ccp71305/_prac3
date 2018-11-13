package com.inttra.mercury.bouncebackemail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Complaint {
    private List<Recipient> complainedRecipients;
    private String complaintFeedbackType;

    public Complaint(){}

    public Complaint(List<Recipient> complainedRecipients) {
        this.complainedRecipients = complainedRecipients;
    }

    public List<Recipient> getComplainedRecipients() {
        return complainedRecipients;
    }

    public void setComplainedRecipients(List<Recipient> complainedRecipients) {
        this.complainedRecipients = complainedRecipients;
    }

    public String getComplaintFeedbackType() {
        return this.complaintFeedbackType;
    }

    public void setComplaintFeedbackType(String value) {
        this.complaintFeedbackType = value;
    }
}
