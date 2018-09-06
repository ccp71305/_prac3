package com.inttra.mercury.booking.outbound.email;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.MultivaluedHashMap;

import com.inttra.mercury.booking.model.Party;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import com.amazonaws.util.CollectionUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.TemplateEmailSender;

import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundEmailSender {

    private TemplateEmailSender templateEmailSender;
    private RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter;
    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;
    private DeclineReplaceEmailVariablesConverter declineReplaceEmailVariablesConverter;
    private CancelEmailVariablesConverter cancelEmailVariablesConverter;
    private SubjectLineGenerator subjectLineGenerator;
    private MetadataVariableConverter metadataVariableConverter;
    private EmailSenderConfig emailSenderConfig;

    @Inject
    public OutboundEmailSender(TemplateEmailSender templateEmailSender,
                               RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter,
                               ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter,
                               DeclineReplaceEmailVariablesConverter declineReplaceEmailVariablesConverter,
                               CancelEmailVariablesConverter cancelEmailVariablesConverter,
                               SubjectLineGenerator subjectLineGenerator,
                               MetadataVariableConverter metadataVariableConverter,
                               EmailSenderConfig emailSenderConfig) {
        this.templateEmailSender = templateEmailSender;
        this.requestAmendEmailVariablesConverter = requestAmendEmailVariablesConverter;
        this.confirmPendingEmailVariablesConverter = confirmPendingEmailVariablesConverter;
        this.declineReplaceEmailVariablesConverter = declineReplaceEmailVariablesConverter;
        this.cancelEmailVariablesConverter = cancelEmailVariablesConverter;
        this.subjectLineGenerator = subjectLineGenerator;
        this.metadataVariableConverter = metadataVariableConverter;
        this.emailSenderConfig = emailSenderConfig;
    }

    public void sendSuccessEmail(Contract contract,
                                 BookingRequestContract latestCustomerContract,
                                 ConfirmPendingMessage latestCarrierContract,
                                 List<String> recipients,
                                 Channel channel,
                                 EmailReferences emailReferences,
                                 String originalInttraReferenceNumber,
                                 int version,
                                 Party resolvedCarrier) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version, resolvedCarrier);
                subjectLineGenerator.populateSubject(vars);
                templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel,
                    emailReferences, originalInttraReferenceNumber, version);
                subjectLineGenerator.populateSubject(vars);
                templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;

            case DECLINE: case REPLACE:
                DeclineReplaceMessage declineReplace = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplace, channel, emailReferences, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars, resolvedCarrier);
                templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, emailReferences, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars, resolvedCarrier);
                templateEmailSender.sendTemplateEmail("CancelTemplate", recipients, vars);
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }

    public void sendPushNotificationEmail(Contract contract,
                                 BookingRequestContract latestCustomerContract,
                                 ConfirmPendingMessage latestCarrierContract,
                                 List<String> recipients,
                                 Channel channel,
                                 EmailReferences emailReferences,
                                 String originalInttraReferenceNumber,
                                 int version,
                                 Party resolvedCarrier) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version, resolvedCarrier);
                subjectLineGenerator.populateShortSubject(vars);
                templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel,
                    emailReferences, originalInttraReferenceNumber, version);
                subjectLineGenerator.populateShortSubject(vars);
                templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;

            case REPLACE: case DECLINE:
                DeclineReplaceMessage decline = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(decline, channel, emailReferences, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars, resolvedCarrier);
                templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, emailReferences, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars, resolvedCarrier);
                templateEmailSender.sendTemplateEmail("CancelTemplate", recipients, vars);
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }

    public void sendValidationErrorEmail(Contract contract, MultivaluedHashMap<String, String> errors,
                                         List<String> recipients, MetaData metaData, Format format,
                                         IntegrationProfile integrationProfile) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars = new HashMap<>();
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, null, null, null);
                vars.put("subject", generateValidateEmailSubject(requestAmend));
                vars.put("submitter", requestAmend.getCarrier());
                break;
            case PENDING: case CONFIRM:
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, null, null, null, null);
                vars.put("subject", generateValidateEmailSubject(confirmPendingMessage));
                vars.put("submitter", confirmPendingMessage.getCarrier());
                break;
            case REPLACE: case DECLINE:
                DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplaceMessage, null, null, null);
                vars.put("subject", generateValidateEmailSubject(declineReplaceMessage));
                vars.put("submitter", declineReplaceMessage.getCarrier());
                break;
            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, null, null, null);
                vars.put("subject", generateValidateEmailSubject(cancel));
                vars.put("submitter", cancel.getCarrier());
                break;
            default:
                log.error("No Booking state matched when sending error email");
                break;
        }

        metadataVariableConverter.convert(metaData, format, integrationProfile, vars);
        vars.put("ValidationErrors", errors);
        templateEmailSender.sendTemplateEmail("ValidationErrorTemplate", recipients, vars);
        //Requested by SD to remove see here: https://inttra.atlassian.net/wiki/x/JABAE
        //sendExternalEmailInternally(contract, vars);
    }

    private void sendExternalEmailInternally(Contract contract, Map<String, Object> vars) {
        if (CollectionUtils.isNullOrEmpty(emailSenderConfig.getInternalEmails())) {
            return;
        }
        vars.put("subject", generateValidateEmailSubject(contract)
            + generateInternalSubjectAppend(contract));

        vars.put("notification", "Y");
        vars.put("environment", "PROD");

        templateEmailSender.sendTemplateEmail("InternalErrorTemplate", emailSenderConfig.getInternalEmails(), vars);
    }

    public void sendInternalErrorEmail(Contract contract, InternalException exception, MetaData metaData, Format format,
                                       IntegrationProfile integrationProfile) {
        if (CollectionUtils.isNullOrEmpty(emailSenderConfig.getInternalEmails())) {
            return;
        }
        List<String> internalRecipients = emailSenderConfig.getInternalEmails();
        Map<String, Object> vars = new HashMap<>();

        vars.put("subject", generateValidateEmailSubject(contract)
            + generateInternalSubjectAppend(contract));

        if (contract != null) {
            switch (contract.getBookingStateValue()) {
                case REQUEST:
                case AMEND:
                    BookingRequestContract request = (BookingRequestContract) contract;
                    vars = requestAmendEmailVariablesConverter.convert(request, Channel.EDI, null, null);
                    vars.put("submitter", contract.getBooker());
                    break;
                case PENDING:
                case CONFIRM:
                    ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                    vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, Channel.EDI, null, null, null);
                    vars.put("submitter", confirmPendingMessage.getCarrier());
                    break;
                case REPLACE:
                case DECLINE:
                    DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                    vars = declineReplaceEmailVariablesConverter.convert(declineReplaceMessage, null, null, null);
                    vars.put("submitter", declineReplaceMessage.getCarrier());
                    break;
                case CANCEL:
                    CancelMessage cancelMessage = (CancelMessage) contract;
                    //vars = requestAmendEmailVariablesConverter.convert(cancelMessage);
                    break;
                default:
                    log.error("No Booking state matched when sending email");
                    break;
            }
        }

        metadataVariableConverter.convert(metaData, format, integrationProfile, vars);

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("message", exception.getMessage());
        vars.put("stacktrace", getStackTrace(exception));
        vars.put("notification", "N");
        vars.put("environment", "PROD");

        templateEmailSender.sendTemplateEmail("InternalErrorTemplate", internalRecipients, vars);
    }

    public void sendAlertEmail(Contract contract, List<String> recipients) {
    }

    private String generateValidateEmailSubject(Contract contract) {
        if (contract == null) {
            return "INTTRA Booking 2.0 Error";
        }

        String subjectLine = "INTTRA Booking 2.0 Error";
        if (!StringUtils.isBlank(contract.getCarrierReferenceNumber())) {
            subjectLine += " Carrier Booking Number: " + contract.getCarrierReferenceNumber();
        }

        if (!StringUtils.isBlank(contract.getInttraReference())) {
            subjectLine += " INTTRA Reference Number: " + contract.getInttraReference();
        }

        String portOfLoad = getMainCarriagePortOfLoad(contract);
        if (portOfLoad != null) {
            subjectLine += " POL: " + portOfLoad;
        }
        return subjectLine;
    }

    private String generateInternalSubjectAppend(Contract message) {
        String subjectLine = " Internal Email";

        if (message != null && message.getCarrier() != null && message.getCarrier().getPartyScac() != null) {
            subjectLine = " " + message.getCarrier().getPartyScac() + subjectLine;
        }
        return subjectLine;
    }

    private String getMainCarriagePortOfLoad(Contract contract) {
        try {
            List<Leg> legs;
            if (contract.getBookingStateValue().isCarrierStatus()) {
                legs = ((ConfirmPendingMessage) contract).getTransportLegs();
            } else {
                legs = ((BookingRequestContract) contract).getTransportLegs();
            }

            return legs.stream()
                .filter(l -> l.getStage() == TransportStageType.MainCarriage)
                .findFirst()
                .map(l -> {
                    Location startLocation = l.getStartLocation();
                    if (startLocation.getIdentifierValue() != null) {
                        return startLocation.getIdentifierValue();
                    }
                    return (startLocation.getCity().length() > 35)
                        ? startLocation.getCity().substring(0, 35) : startLocation.getCity();
                }).orElse(null);
        } catch (Exception e) {
            //eat it.
        }
        return null;
    }

    String getStackTrace(InternalException exception) {
        if (exception == null) return null;

        return exception.getException() != null
            ? ExceptionUtils.getStackTrace(exception.getException())
            : ExceptionUtils.getStackTrace(exception);
    }

    private void populateDataFromLastVersion(Contract currentContract,
                                             BookingRequestContract latestCustomerContract,
                                             ConfirmPendingMessage latestCarrierContract,
                                             Channel channel,
                                             int version,
                                             Map<String, Object> vars,
                                             Party resolvedCarrier) {
        if (latestCustomerContract != null) {
            // Use last customer version to generate subject
            Map<String, Object> subjectVars = requestAmendEmailVariablesConverter.convert(latestCustomerContract, channel, version, resolvedCarrier);
            subjectVars.put("SubjectTitle", currentContract.getBookingStateValue().getEmailSubject());
            if (currentContract.getCarrierReferenceNumber() != null) {
                vars.put("CarrierBookingNumber", currentContract.getCarrierReferenceNumber());
            } else if (latestCarrierContract != null) {
                vars.put("CarrierBookingNumber", latestCarrierContract.getCarrierReferenceNumber());
            }

            boolean isPushNotification = vars.get("PushNotification") == null ? false : (boolean) vars.get("PushNotification");
            if(isPushNotification) {
                subjectLineGenerator.populateShortSubject(subjectVars);
            } else {
                subjectLineGenerator.populateSubject(subjectVars);
            }

            // put all available value into current contract
            for (Map.Entry<String, Object> entry : subjectVars.entrySet()) {
                if (!vars.containsKey(entry.getKey()) || vars.get(entry.getKey()) == null) {
                    vars.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }
}
