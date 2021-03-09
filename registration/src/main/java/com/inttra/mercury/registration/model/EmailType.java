package com.inttra.mercury.registration.model;

import com.google.common.base.Strings;
import lombok.Getter;

public enum EmailType {

    WLC( "Welcome email","WelcomeEmail", "\"Registration Received\" was sent to email address %s"),
    ONH("On Hold email","OnHoldEmail", "\"Registration OnHold\" was sent to email address %s"),
    DNR("Declined with no response email","DeclinedNoReponseEmail", "\"Registration Declined – No Response\" was sent to email address %s"),
    DDA( "Declined - Duplicate account found email", "DeclinedDuplicateAccountEmail", "\"Registration Declined – User Account Created\" was sent to email address %s"),
    DUA( "Declined - User added to existing account email", "DeclinedUserAddedToExistingAccountEmail", "\"Registration Declined – User Account Created\" was sent to email address %s"),
    APR("Approved email", "ApprovedEmail", "\"Registration Approved\" was sent to email address %s");


    @Getter
    private String templateName;

    @Getter
    private String description;

    @Getter
    private String emailLogFormat;

    private EmailType(String description, String templateName, String emailLogFormat) {
        this.templateName = templateName;
        this.description = description;
        this.emailLogFormat = emailLogFormat;

    }

    public static EmailType fromString(String emailType) {
        if(!Strings.isNullOrEmpty(emailType)) {
            return EmailType.valueOf(emailType.toUpperCase().trim());
        }
        throw new IllegalArgumentException("Invalid EmailType");
    }
}
