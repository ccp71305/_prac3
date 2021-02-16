package com.inttra.mercury.registration.model;

import com.google.common.base.Strings;
import lombok.Getter;

public enum EmailType {

    WLC( "Welcome email","WelcomeEmail"),
    ONH("On Hold email","OnHoldEmail"),
    DNR("Declined with no response email","DeclinedNoReponseEmail"),
    DDA( "Declined - Duplicate account found email", "DeclinedDuplicateAccountEmail"),
    DUA( "Declined - User added to existing account email", "DeclinedUserAddedToExistingAccountEmail"),
    APR("Approved email", "ApprovedEmail");


    @Getter
    private String templateName;

    @Getter
    private String description;

    private EmailType(String description, String templateName) {
        this.templateName = templateName;
        this.description = description;
    }

    public static EmailType fromString(String emailType) {
        if(!Strings.isNullOrEmpty(emailType)) {
            return EmailType.valueOf(emailType.toUpperCase().trim());
        }
        throw new IllegalArgumentException("Invalid EmailType");
    }
}
