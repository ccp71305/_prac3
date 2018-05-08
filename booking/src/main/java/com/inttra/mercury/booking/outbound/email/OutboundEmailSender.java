package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class OutboundEmailSender {

    private TemplateEmailSender templateEmailSender;
    private EmailVariablesConverter emailVariablesConverter;


    @Inject
    public OutboundEmailSender(TemplateEmailSender templateEmailSender, EmailVariablesConverter emailVariablesConverter) {
        this.templateEmailSender = templateEmailSender;
        this.emailVariablesConverter = emailVariablesConverter;
    }

    public void sendSuccessEmail(Contract contract, List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                Map<String, Object> vars = emailVariablesConverter.convert(request);
                templateEmailSender.sendTemplateEmail("RequestTemplate", recipients, vars);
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

    public void sendValidationErrorEmail(Contract contract, List<ValidationError> errors,
                                                              List<String> recipients, MetaData metaData) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }

        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                Map<String, Object> vars = emailVariablesConverter.convert(request);
                vars.put("ValidationErrors", errors);
                vars.put("subject", getValidationErrorEmailSubject(metaData));
                templateEmailSender.sendTemplateEmail("ValidationErrorTemplate", recipients, vars);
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

    public void sendInternalErrorEmail(Contract contract, InternalException exception, MetaData metaData) {

        List<String> internalRecipients = new ArrayList<>();
        internalRecipients.add("appianway@inttra.com");

        if (contract != null) {
            BookingRequestContract request = (BookingRequestContract) contract;
            Map<String, Object> vars = emailVariablesConverter.convert(request);
        }
        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                Map<String, Object> vars = emailVariablesConverter.convert(request);
                vars.put("InternalException", exception);
                vars.put("subject", getValidationErrorEmailSubject(metaData));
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

    private String getValidationErrorEmailSubject(MetaData metaData) {
        return "To be implemented";
    }
}
