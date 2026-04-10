package com.inttra.mercury.booking.outbound.email.converter;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.config.BookingEmailConfig;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

public class CancelEmailVariablesConverter {
    private BookingEmailConfig bookingEmailConfig;
    private Clock clock;

    @Inject
    public CancelEmailVariablesConverter(BookingEmailConfig bookingEmailConfig, Clock clock) {
        this.bookingEmailConfig = bookingEmailConfig;
        this.clock = clock;
    }

    public Map<String, Object> convert(CancelMessage contract,
                                       Channel channel,
                                       Integer version) {
        Map<String, Object> vars = new HashMap<>();

        vars.put("sourceEmail", bookingEmailConfig.getSourceEmail());
        vars.put("ProcessedTimeInGMT", VariablesConverterSupport.generateProcessedTime(clock));
        vars.put("Contract", contract);
        vars.put("Channel", channel);
        vars.put("transactionContact", contract.getTransactionContact());
        vars.put("Version", version);
        vars.put("SubjectTitle", contract.getBookingStateValue().getEmailSubject());

        for (TransactionParty party : contract.getParties()) {
            vars.put(party.getPartyRole(), party);
        }

        return vars;
    }

}
