package com.inttra.mercury.utils.email;

import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

public class EmailSender {

    public static final String RESET_PASSWORD_EMAIL_TEMPLATE_NAME = "ResetPasswordEmailTemplate";
    public static final String CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME = "ChangePasswordConfirmationEmailTemplate";
    private final HandlebarsTemplateEmailSender emailSender;

    @Inject
    public EmailSender(HandlebarsTemplateEmailSender handlebarsTemplateEmailSender) {
        emailSender = handlebarsTemplateEmailSender;
    }

    public void sendResetPwdEmail(String firstName, String lastName, String loginName, String communicationEmail, String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail){
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("resetPasswordLink", resetPasswordLink);
        vars.put("resetPasswordLinkExpiryTime", resetPasswordLinkExpiryTime);
        vars.put("fromEmail", fromEmail);

        EmailSendResult result = emailSender.sendTemplateEmail(RESET_PASSWORD_EMAIL_TEMPLATE_NAME, communicationEmail, firstName + " " + lastName, vars);

        //TODO: Handle Message Send Failure
    }

    public void sendChangePwdConfirmationEmail(String firstName, String lastName, String loginName, String communicationEmail, String fromEmail){
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("fromEmail", fromEmail);

        EmailSendResult result = emailSender.sendTemplateEmail(CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME, communicationEmail, firstName + " " + lastName, vars);

        //TODO: Handle Message Send Failure
    }
}
