package com.inttra.mercury.selfservicereportsengine.email.service;

import com.google.inject.Inject;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.selfservicereportsengine.email.constants.EmailContants;
import com.inttra.mercury.selfservicereportsengine.email.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.email.exceptions.SendEmailException;
import com.inttra.mercury.selfservicereportsengine.email.model.EmailParams;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.DisplayParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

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


    public Map<String, Object> buildEmailVariables(EmailParams emailParams) {
        Map<String, Object> emailVariables = new HashMap<>();
        String fileName;
        switch(emailParams.getEmailType()){
            case ABR:
                emailVariables.put(EmailContants.USER_FULL_NAME,emailParams.getCreatorName());
                emailVariables.put("hasAttachment",true);
                emailVariables.put("attachmentType",emailParams.getAttachmentType());
                emailVariables.put("attachmentStream",emailParams.getAttachmentContent());
                RequestParameter carrierParam = findParam(emailParams,"P_CARRIER_ID");
                String carrierName = carrierParam.getDisplayValue();
                RequestParameter regionParam = findParam(emailParams,"P_REGION");
                String regionId = regionParam.getValue();
                String region = getRegionAbbr(regionId);
                fileName = "INTTRA_"
                        +emailParams.getReportId()
                        +"_"
                        +carrierName
                        +"_ABR_"
                        +"Report_"
                        + region+".xlsx";
                emailVariables.put("fileName", fileName);
                emailVariables.put("carrierName",carrierName);
                emailVariables.put("regionName",region);
                emailVariables.put("runDate",emailParams.getRunDateTime());
                break;
            case DnD:
                emailVariables.put("hasAttachment",true);
                emailVariables.put("attachmentType",emailParams.getAttachmentType());
                emailVariables.put("attachmentStream",emailParams.getAttachmentContent());
                fileName = "INTTRA_DnD_Report_" + emailParams.getRequestParams().getString(Parameter.START_DATE)+ ".xlsx";
                //emailParams.getRequestParams().getString(Parameter.END_DATE);
                emailVariables.put("fileName", fileName);
                break;
            default:
                break;
        }
        emailVariables.put(EmailContants.PREFFERED_LANGUAGE, emailParams.getPreferredLanguage());
        emailVariables.put(EmailContants.SOURCE_EMAIL, this.emailSenderConfig.getSourceEmail());
        return emailVariables;
    }

    private static RequestParameter findParam(EmailParams emailParams,String key) {
        return emailParams.getRequestParams().getRequestParameterList().stream()
                // for auto bk reminder two fields dont have display name. they are not used in the param sheet either.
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
