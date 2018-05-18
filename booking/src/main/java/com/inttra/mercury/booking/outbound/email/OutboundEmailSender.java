package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.format.model.Format;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfile;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.email.service.TemplateEmailSender;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class OutboundEmailSender {

    private TemplateEmailSender templateEmailSender;
    private RequestEmailVariablesConverter requestEmailVariablesConverter;
    private ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter;
    private SubjectLineGenerator subjectLineGenerator;


    @Inject
    public OutboundEmailSender(TemplateEmailSender templateEmailSender,
                               RequestEmailVariablesConverter requestEmailVariablesConverter,
                               ConfirmPendingEmailVariablesConverter confirmPendingEmailVariablesConverter,
                               SubjectLineGenerator subjectLineGenerator) {
        this.templateEmailSender = templateEmailSender;
        this.requestEmailVariablesConverter = requestEmailVariablesConverter;
        this.confirmPendingEmailVariablesConverter = confirmPendingEmailVariablesConverter;
        this.subjectLineGenerator = subjectLineGenerator;
    }

    public void sendSuccessEmail(Contract contract, List<String> recipients, Channel channel, EmailReferences emailReferences) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars;
        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                vars = requestEmailVariablesConverter.convert(request, channel, emailReferences);
                subjectLineGenerator.populateSubject(vars);
                templateEmailSender.sendTemplateEmail("RequestTemplate", recipients, vars);
                break;

            case PENDING:
                break;

            case CONFIRM:
                ConfirmPendingMessage confirm = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(confirm, channel, emailReferences);
                subjectLineGenerator.populateSubject(vars);
                templateEmailSender.sendTemplateEmail("PendingConfirmTemplate", recipients, vars);
                break;

            case AMEND:
                break;

            case DECLINE:
                break;

            case CANCEL:
                break;

            case REPLACE:
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }

    public void sendValidationErrorEmail(Contract contract, Map<String, String> errors,
                                         List<String> recipients, MetaData metaData, Format format,
                                         IntegrationProfile integrationProfile) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        Map<String, Object> vars = new HashMap<>();
        switch (contract.getBookingStateValue()) {
            case REQUEST:
            case AMEND:
                BookingRequestContract request = (BookingRequestContract) contract;
                vars = requestEmailVariablesConverter.convert(request, null, null);
                break;
            case PENDING:
            case CONFIRM:
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
                vars = confirmPendingEmailVariablesConverter.convert(confirmPendingMessage, null, null);
                vars.put("subject", generateValidateEmailSubject(confirmPendingMessage));
                break;
            case DECLINE:
                DeclineMessage declineMessage = (DeclineMessage) contract;
                //vars = requestEmailVariablesConverter.convert(declineMessage);
                break;
            case CANCEL:
                CancelMessage cancelMessage = (CancelMessage) contract;
                //vars = requestEmailVariablesConverter.convert(cancelMessage);
                break;
            default:
                log.error("No Booking state matched when sending email");
                break;
        }

        requestEmailVariablesConverter.convert(metaData, format, integrationProfile, vars);
        vars.put("ValidationErrors", errors);
        templateEmailSender.sendTemplateEmail("ValidationErrorTemplate", recipients, vars);

    }

    public void sendInternalErrorEmail(Contract contract, InternalException exception, MetaData metaData) {

        List<String> internalRecipients = new ArrayList<>();
        internalRecipients.add("appianway@inttra.com");

        if (contract != null) {
            BookingRequestContract request = (BookingRequestContract) contract;
            Map<String, Object> vars = requestEmailVariablesConverter.convert(request, null, null);
        }
        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                Map<String, Object> vars = requestEmailVariablesConverter.convert(request, null, null);
                vars.put("InternalException", exception);
                templateEmailSender.sendTemplateEmail("InternalErrorTemplate", internalRecipients, vars);
                break;
            case PENDING:
                break;

            case CONFIRM:
                break;

            case AMEND:
                break;

            case DECLINE:
                break;

            case CANCEL:
                break;

            case REPLACE:
                break;

            default:
                log.error("No Booking state matched when sending email");
                break;
        }
    }

    public void sendAlertEmail(Contract contract, List<String> recipients) {
    }

    private String generateValidateEmailSubject(ConfirmPendingMessage contract) {
        if (contract == null) {
            return "INTTRA Booking 2.0 Error";
        }

        String subjectLine = "INTTRA Booking 2.0 Error";
        if (!StringUtil.isNullOrEmpty(contract.getCarrierReferenceNumber())) {
            subjectLine += " Carrier Booking Number: " + contract.getCarrierReferenceNumber();
        }

        if (!StringUtil.isNullOrEmpty(contract.getInttraReference())) {
            subjectLine +=" INTTRA Reference Number: " + contract.getInttraReference();
        }

        String portOfLoad = getMainCarriagePortOfLoad(contract);
        if (portOfLoad != null) {
            subjectLine += " POL: " + portOfLoad;
        }
        return subjectLine;
    }

    private String getMainCarriagePortOfLoad(ConfirmPendingMessage contract) {
        try {
            return contract.getTransportLegs().stream()
                    .filter(l -> l.getStage() == TransportStageType.MainCarriage )
                    .findFirst()
                    .map(l -> l.getStartLocation().getIdentifierValue()).orElse(null);
        } catch (Exception e) {
            //eat it.
        }
        return null;
    }

}
