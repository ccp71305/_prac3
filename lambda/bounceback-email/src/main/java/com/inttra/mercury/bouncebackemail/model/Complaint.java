package com.inttra.mercury.bouncebackemail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Complaint {
    private List<Recipient> complainedRecipients;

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
}
