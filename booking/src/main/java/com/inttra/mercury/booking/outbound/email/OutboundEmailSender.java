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
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.outbound.email.converter.CancelEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.ConfirmPendingEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.DeclineReplaceEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.converter.MetadataVariableConverter;
import com.inttra.mercury.booking.outbound.email.converter.RequestAmendEmailVariablesConverter;
import com.inttra.mercury.booking.outbound.email.subject.ErrorEmailSubjectGenerator;
import com.inttra.mercury.booking.outbound.email.subject.SuccessSubjectGenerator;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailExceptionAccumulator;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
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
                                 String originalInttraReferenceNumber,
                                 int version,
                                 List<TranslatedDiff> diff,
                                 Boolean isIncludeHTMLAttachment,
								 EmailExceptionAccumulator accumulator) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version, diff);
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                vars.put("InttraReference",requestAmend.getInttraReference());
				templateEmailSender.sendTemplateEmail(
						"RequestAmendTemplate",
						recipients,
						vars,
						accumulator);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel, originalInttraReferenceNumber, version);
                vars.put("Subject", successSubjectGenerator.generateSuccessSubject(vars));
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                vars.put("InttraReference",pendingConfirm.getInttraReference());
				templateEmailSender.sendTemplateEmail(
						"PendingConfirmTemplate",
						recipients,
						vars,
						accumulator);
                break;
                
            case DECLINE: case REPLACE:
                DeclineReplaceMessage declineReplace = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(declineReplace, channel, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars);
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                vars.put("InttraReference",declineReplace.getInttraReference());
				templateEmailSender.sendTemplateEmail(
						"DeclineReplaceTemplate",
						recipients,
						vars,
						accumulator);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, version);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars);
                vars.put("IsIncludeHTMLAttachment",isIncludeHTMLAttachment);
                vars.put("InttraReference",cancel.getInttraReference());
				templateEmailSender.sendTemplateEmail(
						"CancelTemplate",
						recipients,
						vars,
						accumulator);
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }
	
	//TODO  @ARK Notes; possible candidate for refactor - Behavior parameterization
	//  this looks like COPY PASTE CODE && 99.9 % similar to sendSuccessEmail
	//  this method does not populate  List<TranslatedDiff> and
	//  Boolean isIncludeHTMLAttachment for the vars.
	//  Not in current JIRA scope. Much bigger effort. Track separate
    public void sendPushNotificationEmail(Contract contract,
                                 BookingRequestContract latestCustomerContract,
                                 ConfirmPendingMessage latestCarrierContract,
                                 List<String> recipients,
                                 Channel channel,
                                 String originalInttraReferenceNumber,
                                 int version,
								EmailExceptionAccumulator accumulator) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, channel, version, Collections.emptyList());
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                templateEmailSender.sendTemplateEmail(
                		"RequestAmendTemplate",
		                recipients,
		                vars,
		                accumulator);
                break;

            case PENDING: case CONFIRM:
                ConfirmPendingMessage pendingConfirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(pendingConfirm, channel, originalInttraReferenceNumber, version);
                vars.put("Subject", successSubjectGenerator.generatePushNotificationSubject(vars));
                templateEmailSender.sendTemplateEmail(
                		"PendingConfirmTemplate",
		                recipients,
		                vars,
		                accumulator);
                break;

            case REPLACE: case DECLINE:
                DeclineReplaceMessage decline = (DeclineReplaceMessage) contract;
                vars = declineReplaceEmailVariablesConverter.convert(decline, channel, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars);
                templateEmailSender.sendTemplateEmail(
                		"DeclineReplaceTemplate",
		                recipients,
		                vars,
		                accumulator);
                break;

            case CANCEL:
                CancelMessage cancel = (CancelMessage) contract;
                vars = cancelEmailVariablesConverter.convert(cancel, channel, version);
                vars.put("PushNotification", true);
                populateDataFromLastVersion(contract, latestCustomerContract, latestCarrierContract, channel, version, vars);
                templateEmailSender.sendTemplateEmail(
                		"CancelTemplate",
		                recipients,
		                vars,
		                accumulator);
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }
	// TODO  @ARK notes : sendValidationError Email , sendInternalErrorEmail
	//  and sendAlertEmail  may be candidates for refactoring.
	//  there is much in common and maybe we can have
	//  only ONE sendEmail () method  here called from OutboundServiceImpl with
	//  different behaviour parameterization and encasulating what varies
    public void sendValidationErrorEmail(Contract contract, MultivaluedHashMap<String, String> errors,
                                         List<String> recipients, MetaData metaData, Format format,
                                         IntegrationProfile integrationProfile,
										 EmailExceptionAccumulator accumulator) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars = new HashMap<>();
        switch (contract.getBookingStateValue()) {
            case REQUEST: case AMEND:
                BookingRequestContract requestAmend = (BookingRequestContract) contract;
                vars = requestAmendEmailVariablesConverter.convert(requestAmend, null, null, Collections.emptyList());
                vars.put("subject", errorEmailSubjectGenerator.generateCustomerValidateEmailSubject(requestAmend));
                vars.put("submitter", requestAmend.getCarrier());
                break;
            case PENDING: case CONFIRM:
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, null, null, null);
                vars.put("subject", errorEmailSubjectGenerator.generateCarrierValidateEmailSubject(confirmPendingMessage));
                vars.put("submitter", confirmPendingMessage.getCarrier());
                break;
            case REPLACE: case DECLINE:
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

        metadataVariableConverter.convert(metaData, format, integrationProfile, vars);
        vars.put("ValidationErrors", errors);
        templateEmailSender.sendTemplateEmail(
        		"ValidationErrorTemplate",
				recipients,
				vars,
				accumulator);
    }

    // TODO @ARK Notes : See comments for sendValidationErrorEmail
    public void sendInternalErrorEmail(Contract contract, InternalException exception, MetaData metaData, Format format,
                                       IntegrationProfile integrationProfile, EmailExceptionAccumulator accumulator) {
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
                    CancelMessage cancelMessage = (CancelMessage) contract;
	                // TODO : Attention Reviewers. Looks like Dead code. REMOVE ?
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

        templateEmailSender.sendTemplateEmail(
        		"InternalErrorTemplate",
		        internalRecipients,
		        vars,
		        accumulator);
    }
	
	// TODO @ARK Notes : See comments for sendValidationErrorEmail
    public void sendAlertEmail(MultivaluedHashMap<String, String> errors,
							   MetaData metaData, Format format,
							   IntegrationProfile profile,
							   EmailExceptionAccumulator accumulator) {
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

        templateEmailSender.sendTemplateEmail(
        		"InternalErrorTemplate",
		        internalRecipients,
		        vars,
		        accumulator);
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
}
