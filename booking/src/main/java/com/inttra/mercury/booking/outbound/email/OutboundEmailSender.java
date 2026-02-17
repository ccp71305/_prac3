package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.EmailContext;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.outbound.email.converter.CancelEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.ConfirmPendingEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.DeclineReplaceEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.MetadataVariableConverter;
import com.inttra.mercury.booking.outbound.email.converter.RequestAmendEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.subject.ErrorEmailSubjectGenerator;
import com.inttra.mercury.booking.outbound.email.subject.SuccessSubjectGenerator;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailResultCollector;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.email.service.RawEmailSender.REMOVE_NESTED_EMAIL_TAG;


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

    public EmailResultCollector<EmailSendResult> sendSuccessEmail(Contract contract,
                                                                  BookingRequestContract latestCustomerContract,
                                                                  ConfirmPendingMessage latestCarrierContract,
                                                                  List<String> recipients,
                                                                  EmailContext emailContext) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }
        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults = null;
        
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, emailContext.getChannel(), emailContext.getBookingVersionNumber(), emailContext.getDiff());
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                vars.put("IsIncludeHTMLAttachment",emailContext.isIncludeHTMLAttachment());
                vars.put("InttraReference",requestAmend.getInttraReference());
                vars.put(REMOVE_NESTED_EMAIL_TAG, emailContext.isRemoveNestedEmailFlag());
                vars.put("sendLegalTerms", emailContext.isSendLegalTerms());
                addWarningsToTemplateIfWarningsArePresent(emailContext.getErrors(), vars);
                sendResults =  templateEmailSender.sendTemplateEmail("RequestAmendTemplate",recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, emailContext.getChannel(), emailContext.getOriginalInttraReferenceNumber(), emailContext.getBookingVersionNumber());
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                vars.put("IsIncludeHTMLAttachment",emailContext.isIncludeHTMLAttachment());
                vars.put("InttraReference",pendingConfirm.getInttraReference());
                vars.put(REMOVE_NESTED_EMAIL_TAG, emailContext.isRemoveNestedEmailFlag());
                vars.put("sendLegalTerms", emailContext.isSendLegalTerms());
                sendResults = templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;
                
            case DECLINE: case REPLACE:
                DeclineReplaceMessage declineReplace = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplace, emailContext.getChannel(), emailContext.getBookingVersionNumber());
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailContext.getChannel(), emailContext.getBookingVersionNumber(), vars);
                vars.put("IsIncludeHTMLAttachment",emailContext.isIncludeHTMLAttachment());
                vars.put("InttraReference",declineReplace.getInttraReference());
                vars.put(REMOVE_NESTED_EMAIL_TAG, emailContext.isRemoveNestedEmailFlag());
                vars.put("sendLegalTerms", emailContext.isSendLegalTerms());
                sendResults = templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, emailContext.getChannel(), emailContext.getBookingVersionNumber());
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, emailContext.getChannel(), emailContext.getBookingVersionNumber(), vars);
                vars.put("IsIncludeHTMLAttachment",emailContext.isIncludeHTMLAttachment());
                vars.put("InttraReference",cancel.getInttraReference());
                vars.put(REMOVE_NESTED_EMAIL_TAG, emailContext.isRemoveNestedEmailFlag());
                vars.put("sendLegalTerms", emailContext.isSendLegalTerms());
                sendResults = templateEmailSender.sendTemplateEmail("CancelTemplate", recipients, vars);
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
        return sendResults;
    }

    private void addWarningsToTemplateIfWarningsArePresent(List<ValidationError> errors, Map<String, Object> vars) {
        if (errors != null && !errors.isEmpty()) {
            MultivaluedHashMap<String, ValidationMessage>  errorMap = ValidationError.validationErrorsToResponse(errors);
            MultivaluedHashMap<String, String> warningMap = extractErrorsOrWarnings(errorMap, ValidationType.WARNING);
            if (!warningMap.isEmpty()) {
                vars.put("ValidationWarnings", warningMap);
                vars.put("warningsExist", ValidationType.WARNING.getValidationType());
            }
        }
    }

    // TODO:  @ARK 2020-07-14
    // Notes: possible candidate for refactor - Behavior parameterization
    // This looks like COPY PASTE CODE && 99.9 % similar to sendSuccessEmail().
    // This method does not populate List<TranslatedDiff> and
    // Boolean isIncludeHTMLAttachment for the vars.
    // Not in current JIRA scope. Much bigger effort. Track separately.
    public EmailResultCollector<EmailSendResult> sendPushNotificationEmail(Contract contract,
																		   BookingRequestContract latestCustomerContract,
																		   ConfirmPendingMessage latestCarrierContract,
																		   List<String> recipients,
																		   EmailContext emailContext) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }

        Map<String, Object> vars;
        EmailResultCollector<EmailSendResult> sendResults = null;
        
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, emailContext.getChannel()
                        , emailContext.getBookingVersionNumber(), Collections.emptyList());
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                vars.put("sendLegalTerms",emailContext.isSendLegalTerms());
                addWarningsToTemplateIfWarningsArePresent(emailContext.getErrors(), vars);
                sendResults =  templateEmailSender.sendTemplateEmail("RequestAmendTemplate", recipients, vars);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, emailContext.getChannel()
                        , emailContext.getOriginalInttraReferenceNumber(), emailContext.getBookingVersionNumber());
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                vars.put("sendLegalTerms",emailContext.isSendLegalTerms());
                sendResults = templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;
                
            case REPLACE: case DECLINE:
                DeclineReplaceMessage decline = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(decline, emailContext.getChannel()
                        , emailContext.getBookingVersionNumber());
                vars.put("PushNotification", true);
                vars.put("sendLegalTerms",emailContext.isSendLegalTerms());
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract
                        , emailContext.getChannel(), emailContext.getBookingVersionNumber(), vars);
                sendResults = templateEmailSender.sendTemplateEmail("DeclineReplaceTemplate", recipients, vars);
                break;
                
            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, emailContext.getChannel()
                        , emailContext.getBookingVersionNumber());
                vars.put("PushNotification", true);
                vars.put("sendLegalTerms",emailContext.isSendLegalTerms());
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract
                        , emailContext.getChannel(), emailContext.getBookingVersionNumber(), vars);
                sendResults = templateEmailSender.sendTemplateEmail("CancelTemplate", recipients, vars);
                break;
                
            default:
                log.error("No Booking state matched when sending email");
                break;
        }
        return sendResults;
    }
    
    // TODO:  @ARK 2020-07-14
    // notes : sendValidationErrorEmail(), sendInternalErrorEmail(),
    //  and sendAlertEmail()  may be candidates for refactoring.
    //  There is much in common and maybe we can have
    //  only ONE sendEmail() method  here called from OutboundServiceImpl with
    //  different behaviour parameterization and encapsulating what varies.
    public EmailResultCollector<EmailSendResult> sendValidationErrorEmail(Contract contract, MultivaluedHashMap<String, ValidationMessage> errors,
																		  List<String> recipients, MetaData metaData, Format format,
																		  IntegrationProfile integrationProfile) {
        if (recipients == null || recipients.isEmpty()) {
            return null;
        }

        Map<String, Object> vars = new HashMap<>();
        if (contract != null && contract.getBookingStateValue() != null) {
            switch (contract.getBookingStateValue()) {
                case REQUEST:
                case AMEND:
                    BookingRequestContract requestAmend = (BookingRequestContract) contract;
                    vars = requestAmendEmailVariablesConverter.convert(requestAmend, null, null, Collections.emptyList());
                    vars.put("subject", errorEmailSubjectGenerator.generateCustomerValidateEmailSubject(requestAmend));
                    vars.put("submitter", requestAmend.getCarrier());
                    break;
                case PENDING:
                case CONFIRM:
                    ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                    vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, null, null, null);
                    vars.put("subject", errorEmailSubjectGenerator.generateCarrierValidateEmailSubject(confirmPendingMessage));
                    vars.put("submitter", confirmPendingMessage.getCarrier());
                    break;
                case REPLACE:
                case DECLINE:
                    DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                    vars = declineReplaceEmailVariablesConverter.convert(declineReplaceMessage, null, null);
                    vars.put("subject", errorEmailSubjectGenerator.generateCarrierValidateEmailSubject(declineReplaceMessage));
                    vars.put("submitter", declineReplaceMessage.getCarrier());
                    break;
                case CANCEL:
                    CancelMessage cancel = (CancelMessage) contract;
                    vars = cancelEmailVariablesConverter.convert(cancel, null, null);
                    vars.put("subject", errorEmailSubjectGenerator.generateCustomerValidateEmailSubject(cancel));
                    vars.put("submitter", cancel.getCarrier());
                    break;
                default:
                    log.error("No Booking state matched when sending error email");
                    break;
            }
        } else {
            vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
            vars.putIfAbsent("subject", errorEmailSubjectGenerator.generateSubjectWithFileName(metaData));
        }

        metadataVariableConverter.convert(metaData, format, integrationProfile, vars);
        MultivaluedHashMap<String, String> errorMap = extractErrorsOrWarnings(errors, ValidationType.ERROR);
        vars.put("ValidationErrors", errorMap);

        MultivaluedHashMap<String, String> warningMap = extractErrorsOrWarnings(errors, ValidationType.WARNING);
        if (!warningMap.isEmpty()) {
            vars.put("ValidationWarnings", warningMap);
            vars.put("warningsExist", true);
        }
        return templateEmailSender.sendTemplateEmail("ValidationErrorTemplate", recipients, vars);
    }

    // TODO @ARK Notes : See comments for sendValidationErrorEmail
    public EmailResultCollector<EmailSendResult> sendInternalErrorEmail(Contract contract, InternalException exception, MetaData metaData, Format format,
																		IntegrationProfile integrationProfile, List<String> internalRecipients) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("subject", errorEmailSubjectGenerator.generateInternalSubject(contract));

        if (contract != null && contract.getBookingStateValue() != null) {
            switch (contract.getBookingStateValue()) {
                case REQUEST:
                case AMEND:
                    BookingRequestContract request = (BookingRequestContract) contract;
                    vars = requestAmendEmailVariablesConverter.convert(request, Channel.EDI, null, Collections.emptyList());
                    vars.put("submitter", contract.getBooker());
                    break;
                case PENDING:
                case CONFIRM:
                    ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                    vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, Channel.EDI, null, null);
                    vars.put("submitter", confirmPendingMessage.getCarrier());
                    break;
                case REPLACE:
                case DECLINE:
                    DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
                    vars = declineReplaceEmailVariablesConverter.convert(declineReplaceMessage, null, null);
                    vars.put("submitter", declineReplaceMessage.getCarrier());
                    break;
                case CANCEL:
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

        return templateEmailSender.sendTemplateEmail("InternalErrorTemplate", internalRecipients, vars);
    }
    
    // TODO @ARK Notes : See comments for sendValidationErrorEmail
    public EmailResultCollector<EmailSendResult> sendAlertEmail(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData, Format format, IntegrationProfile profile, 
                                                                List<String> internalRecipients) {       
        return sendEmailWithInternalErrorTemplate(errors, metaData, format, profile, internalRecipients);
    }

    private EmailResultCollector<EmailSendResult> sendEmailWithInternalErrorTemplate(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData, Format format, IntegrationProfile profile, List<String> recipients) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("subject", errorEmailSubjectGenerator.generateInternalSubject(null));

        metadataVariableConverter.convert(metaData, format, profile, vars);

        vars.put("sourceEmail", emailSenderConfig.getSourceEmail());
        vars.put("ValidationErrors", errors);
        vars.put("notification", "N");
        vars.put("environment", "PROD");

        return templateEmailSender.sendTemplateEmail("InternalErrorTemplate", recipients, vars);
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
                                             Map<String, Object> vars) {

        Map<String, Object> subjectVars = new HashMap<>();

        if (latestCustomerContract != null) {
            Map<String, Object> customerSubjectVars = requestAmendEmailVariablesConverter.convert(latestCustomerContract, channel, version, Collections.emptyList());
            subjectVars.put("Booker", currentContract.getBooker());
            mergeVars(subjectVars, customerSubjectVars);
        }
        if (latestCarrierContract != null) {
            Map<String, Object> carrierSubjectVars = confirmPendingEmailVariablesConverter.convert(latestCarrierContract, channel, null, version);
            mergeVars(subjectVars, carrierSubjectVars);
        }

        mergeVars(subjectVars, vars);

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

    private MultivaluedHashMap<String, String> extractErrorsOrWarnings(MultivaluedHashMap<String, ValidationMessage> inMap, ValidationType validationType) {
        MultivaluedHashMap<String, String> outMap = new MultivaluedHashMap();
        if (validationType == ValidationType.WARNING) {
            inMap.forEach((x, y) -> {
                List<ValidationMessage> validationMessages = y.stream().filter(m -> m != null && m.getMessageType() != null && m.getMessageType().equalsIgnoreCase(ValidationType.WARNING.getValidationType())).collect(Collectors.toList());
                if (!validationMessages.isEmpty()) {
                    List<String> msg = validationMessages.stream().map(i -> i.getMessage()).collect(Collectors.toList());
                    outMap.put(x, msg);
                }
            });
        } else if (validationType == ValidationType.ERROR) {
            inMap.forEach((x, y) -> {
                List<ValidationMessage> validationMessages = y.stream().filter(m -> m != null && m.getMessageType() != null && m.getMessageType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())).collect(Collectors.toList());
                if (!validationMessages.isEmpty()) {
                    List<String> msg = validationMessages.stream().map(i -> i.getMessage()).collect(Collectors.toList());
                    outMap.put(x, msg);
                }
            });
        }
        return outMap;
    }
}
