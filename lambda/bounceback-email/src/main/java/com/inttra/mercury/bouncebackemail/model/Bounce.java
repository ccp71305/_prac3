package com.inttra.mercury.bouncebackemail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Bounce {
    private String bounceType;
    private List<Recipient> bouncedRecipients;

    public Bounce(){}

    public Bounce(String bounceType, List<Recipient> bouncedRecipients){
        this.bouncedRecipients = bouncedRecipients;
        this.bounceType = bounceType;
    }

    public String getBounceType(){
        return this.bounceType;
    }

    public List<Recipient> getBouncedRecipients() {
        return bouncedRecipients;
    }

    public void setBouncedRecipients(List<Recipient> bouncedRecipients) {
        this.bouncedRecipients = bouncedRecipients;
    }

    public void setBounceType(String bounceType) {
        this.bounceType = bounceType;
    }
}
