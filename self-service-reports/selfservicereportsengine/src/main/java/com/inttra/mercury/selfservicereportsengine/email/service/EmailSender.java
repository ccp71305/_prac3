package com.inttra.mercury.selfservicereportsengine.email.service;

import com.google.inject.Inject;
import com.inttra.mercury.email.constants.EmailContants;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.selfservicereportsengine.email.exceptions.SendEmailException;
import com.inttra.mercury.selfservicereportsengine.email.model.EmailParams;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class EmailSender {

    private TemplateEmailSender templateEmailSender;

    private EmailSenderConfig emailSenderConfig;

    @Inject
    public EmailSender(TemplateEmailSender templateEmailSender, EmailSenderConfig emailSenderConfig) {
        this.templateEmailSender = templateEmailSender;
        this.emailSenderConfig = emailSenderConfig;
    }

    public void sendEmail(EmailParams emailParams) {
        EmailResultCollector<EmailSendResult> resultCollector = templateEmailSender.sendTemplateEmail(emailParams.getEmailType().getTemplateName(),
                new ArrayList<>(emailParams.getEmailAddress()), buildEmailVariables(emailParams));
        if(resultCollector != null && resultCollector.getFailedEmailList() != null && !resultCollector.getFailedEmailList().isEmpty()) {
            throw new SendEmailException(String.format("Error while welcome sending email to %s : %s", resultCollector.getFailedEmailListAsString(),
                    resultCollector.getFailedEmailList().get(0).getException().getMessage()));
        }
    }


    /**
     * Create the map to be sent to the email sender module
     * for each email type. (vars)
     * HAS_ATTACHMENT,ATTACHMENT_TYPE,ATTACHMENT_STREAM,FILENAME are required if an
     * attchment is to be sent
     * @param emailParams
     * @return
     */
    public Map<String, Object> buildEmailVariables(EmailParams emailParams) {
        Map<String, Object> emailVariables = new HashMap<>();
        String fileName;
        switch(emailParams.getEmailType()){
            case ABR:
                emailVariables.put(EmailContants.USER_FULL_NAME,emailParams.getCreatorName());
                emailVariables.put(EmailContants.HAS_ATTACHMENT,true);
                emailVariables.put(EmailContants.ATTACHMENT_TYPE,emailParams.getAttachmentType());
                emailVariables.put(EmailContants.ATTACHMENT_STREAM,emailParams.getAttachmentContent());
                RequestParameter carrierParam = findParam(emailParams,Parameter.CARRIER_ID);
                String carrierName = carrierParam.getDisplayValue();
                RequestParameter regionParam = findParam(emailParams,Parameter.P_REGION);
                String regionId = regionParam.getValue();
                String region = getRegionAbbr(regionId);
                fileName = "INTTRA_"
                        +emailParams.getReportId()
                        +"_"
                        +carrierName
                        +"_ABR_Report_"
                        + region
                        +EmailContants.XLSX;
                emailVariables.put(EmailContants.FILE_NAME, fileName);
                emailVariables.put(Constants.CARRIER_NAME,carrierName);
                emailVariables.put(Constants.REGION_NAME,region);
                emailVariables.put(Constants.RUN_DATE,emailParams.getRunDateTime());
                break;
            case DnD:
                emailVariables.put(EmailContants.HAS_ATTACHMENT,true);
                emailVariables.put(EmailContants.ATTACHMENT_TYPE,emailParams.getAttachmentType());
                emailVariables.put(EmailContants.ATTACHMENT_STREAM,emailParams.getAttachmentContent());
                fileName = "INTTRA"
                        +emailParams.getReportId()
                        +"_DnD_Report_"
                        + emailParams.getRequestParams().getString(Parameter.START_DATE)
                        +"-"
                        +emailParams.getRequestParams().getString(Parameter.END_DATE)
                        + EmailContants.XLSX;
                emailVariables.put(EmailContants.FILE_NAME, fileName);
                break;
            default:
                break;
        }
        emailVariables.put(EmailContants.PREFERRED_LANGUAGE, emailParams.getPreferredLanguage());
        emailVariables.put(EmailContants.SOURCE_EMAIL, this.emailSenderConfig.getSourceEmail());
        return emailVariables;
    }

    /**
     * To find a param from the request parameter list
     * with the keyname provided
     * @param emailParams
     * @param key
     * @return
     */
    private static RequestParameter findParam(EmailParams emailParams,String key) {
        return emailParams.getRequestParams().getRequestParameterList().stream()
                .filter(requestParameter -> requestParameter.getName().equals(key))
                .findAny().orElse(RequestParameter.builder().displayValue("").value("").build());
    }

    public String getRegionAbbr(String regionId){
        String region ;
        switch (regionId) {
            case "7":
                region = "APAC";
                break;
            case "8":
                region = "EMEA";
                break;
            case "9":
                region = "NAM";
                break;
            case "10":
                region = "LAM";
                break;
            default:
                region = "";
                break;
        }
        return region;
    }

}
