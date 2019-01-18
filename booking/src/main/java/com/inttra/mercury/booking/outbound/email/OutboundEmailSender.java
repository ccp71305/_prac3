package com.inttra.mercury.booking.outbound.email;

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
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.email.converter.CancelEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.ConfirmPendingEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.DeclineReplaceEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.MetadataVariableConverter;
import com.inttra.mercury.booking.outbound.email.converter.RequestAmendEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.subject.ErrorEmailSubjectGenerator;
import com.inttra.mercury.booking.outbound.email.subject.SuccessSubjectGenerator;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class OutboundEmailSender {

    private TemplateEmailSender templateEmailSender;
    private RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter;
    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;
    private DeclineReplaceEmailVariablesConverter declineReplaceEmailVariablesConverter;
    private CancelEmailVariablesConverter cancelEmailVariablesConverter;
    private SuccessSubjectGenerator successSubjectGenerator;
    private ErrorEmailSubjectGenerator errorEmailSubjectGenerator;
    private MetadataVariableConverter metadataVariableConverter;
    private EmailSenderConfig emailSenderConfig;

    @Inject
    public OutboundEmailSender(TemplateEmailSender templateEmailSender,
                               RequestAmendEmailVariablesConverter requestAmendEmailVariablesConverter,
                               ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter,
                               DeclineReplaceEmailVariablesConverter declineReplaceEmailVariablesConverter,
                               CancelEmailVariablesConverter cancelEmailVariablesConverter,
                               SuccessSubjectGenerator successSubjectGenerator,
                               ErrorEmailSubjectGenerator errorEmailSubjectGenerator,
                               MetadataVariableConverter metadataVariableConverter,
                               EmailSenderConfig emailSenderConfig) {
        this.templateEmailSender = templateEmailSender;
        this.requestAmendEmailVariablesConverter = requestAmendEmailVariablesConverter;
        this.confirmPendingEmailVariablesConverter = confirmPendingEmailVariablesConverter;
        this.declineReplaceEmailVariablesConverter = declineReplaceEmailVariablesConverter;
        this.cancelEmailVariablesConverter = cancelEmailVariablesConverter;
        this.successSubjectGenerator = successSubjectGenerator;
        this.errorEmailSubjectGenerator = errorEmailSubjectGenerator;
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
                                 int version) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version);
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel,
                    emailReferences, originalInttraReferenceNumber, version);
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;

            case DECLINE: case REPLACE:
                DeclineReplaceMessage declineReplace = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplace, channel, emailReferences, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailReferences, channel, version, vars);
                templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, emailReferences, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailReferences, channel, version, vars);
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
                                 int version) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version);
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel,
                    emailReferences, originalInttraReferenceNumber, version);
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;

            case REPLACE: case DECLINE:
                DeclineReplaceMessage decline = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(decline, channel, emailReferences, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailReferences, channel, version, vars);
                templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, emailReferences, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailReferences, channel, version, vars);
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
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, null, null);
                vars.put("subject", errorEmailSubjectGenerator.generateCustomerValidateEmailSubject(requestAmend));
                vars.put("submitter", requestAmend.getCarrier());
                break;
            case PENDING: case CONFIRM:
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, null, null, null, null);
                vars.put("subject", errorEmailSubjectGenerator.generateCarrierValidateEmailSubject(confirmPendingMessage));
                vars.put("submitter", confirmPendingMessage.getCarrier());
                break;
            case REPLACE: case DECLINE:
                DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplaceMessage, null, null, null);
                vars.put("subject", errorEmailSubjectGenerator.generateCarrierValidateEmailSubject(declineReplaceMessage));
                vars.put("submitter", declineReplaceMessage.getCarrier());
                break;
            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, null, null, null);
                vars.put("subject", errorEmailSubjectGenerator.generateCustomerValidateEmailSubject(cancel));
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
        vars.put("subject", errorEmailSubjectGenerator.generateInternalSubject(contract));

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

        vars.put("subject", errorEmailSubjectGenerator.generateInternalSubject(contract));

        if (contract != null && contract.getBookingStateValue() != null) {
            switch (contract.getBookingStateValue()) {
                case REQUEST:
                case AMEND:
                    BookingRequestContract request = (BookingRequestContract) contract;
                    vars = requestAmendEmailVariablesConverter.convert(request, Channel.EDI, null);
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

    public void sendAlertEmail(MultivaluedHashMap<String, String> errors, MetaData metaData, Format format, IntegrationProfile profile) {
        if (CollectionUtils.isNullOrEmpty(emailSenderConfig.getInternalEmails())) {
            return;
        }
        List<String> internalRecipients = emailSenderConfig.getInternalEmails();
        Map<String, Object> vars = new HashMap<>();

        vars.put("subject", errorEmailSubjectGenerator.generateInternalSubject(null));

        metadataVariableConverter.convert(metaData, format, profile, vars);

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ValidationErrors", errors);
        vars.put("notification", "N");
        vars.put("environment", "PROD");

        templateEmailSender.sendTemplateEmail("InternalErrorTemplate", internalRecipients, vars);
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
                                             EmailReferences emailReferences,
                                             Channel channel,
                                             int version,
                                             Map<String, Object> vars) {

        Map<String, Object> subjectVars = new HashMap<>();

        if (latestCustomerContract != null) {
            Map<String, Object> customerSubjectVars = requestAmendEmailVariablesConverter.convert(latestCustomerContract, channel, version);
            mergeVars(subjectVars, customerSubjectVars);
        }
        if (latestCarrierContract != null) {
            Map<String, Object> carrierSubjectVars = confirmPendingEmailVariablesConverter.convert(latestCarrierContract, channel, emailReferences, null, version);
            mergeVars(subjectVars, carrierSubjectVars);
        }

        if (currentContract instanceof DeclineReplaceMessage) {
            Map<String, Object> declineSubjectVars = declineReplaceEmailVariablesConverter.convert((DeclineReplaceMessage)currentContract, channel, emailReferences, version);
            mergeVars(subjectVars, declineSubjectVars);
        } else if (currentContract instanceof CancelMessage) {
            Map<String, Object> cancelSubjectVars = cancelEmailVariablesConverter.convert((CancelMessage) currentContract, channel, emailReferences, version);
            mergeVars(subjectVars, cancelSubjectVars);
        }

        subjectVars.put("SubjectTitle", currentContract.getBookingStateValue().getEmailSubject());

        if (currentContract.getCarrierReferenceNumber() != null) {
            vars.put("CarrierBookingNumber", currentContract.getCarrierReferenceNumber());
        } else if (latestCarrierContract != null && latestCarrierContract.getCarrierReferenceNumber() != null) {
            vars.put("CarrierBookingNumber", latestCarrierContract.getCarrierReferenceNumber());
        } else if (latestCustomerContract != null && latestCustomerContract.getCarrierReferenceNumber() != null) {
            vars.put("CarrierBookingNumber", latestCustomerContract.getCarrierReferenceNumber());
        }

        subjectVars.put("Carrier", currentContract.getCarrier());

        boolean isPushNotification = vars.get("PushNotification") == null ? false : (boolean) vars.get("PushNotification");
        if(isPushNotification) {
            vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(subjectVars));
        } else {
            vars.put("Subject", successSubjectGenerator.generateSuccessSubject(subjectVars));
        }

        mergeVars(vars, subjectVars);
    }

    /**
     * merge from input2 into input1 (not override)
     */
    private void mergeVars(Map<String, Object> input1, Map<String, Object> input2) {
        for (Map.Entry<String, Object> entry : input2.entrySet()) {
            if (!input1.containsKey(entry.getKey()) || input1.get(entry.getKey()) == null) {
                input1.put(entry.getKey(), entry.getValue());
            }
        }
    }
}
