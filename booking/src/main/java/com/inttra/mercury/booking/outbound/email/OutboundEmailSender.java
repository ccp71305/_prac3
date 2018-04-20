package com.inttra.mercury.booking.outbound.email;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.email.service.TemplateEmailSender;
import lombok.extern.slf4j.Slf4j;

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

        switch (contract.getBookingStateValue()) {
            case REQUEST:
                BookingRequestContract request = (BookingRequestContract) contract;
                Map<String, Object> vars = emailVariablesConverter.convert(request);
                // TODO : send each one same email, evaluate performance later.
                recipients.forEach(recipient ->
                    templateEmailSender.sendTemplateEmail("RequestTemplate", recipient, null, vars)
                );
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

    public void sendValidationErrorEmail(Contract contract, List<String> recipients) {
    }

    public void sendInternalErrorEmail(Contract contract, List<String> recipients) {
    }

    public void sendAlertEmail(Contract contract, List<String> recipients) {
    }
}
