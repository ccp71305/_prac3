package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates Requested Number of Sea Way Bills in Request / Amend in EDIFACT FTX Segment with ACA Qualifier
 * E.g. FTX+ACA++1+2
 * Only positive whole numbers accepted, else reject  
 */
@NoArgsConstructor
public class RequestAmendDocumentValidations {
    
    private ValidationHelper validationHelper;
    private static final String ERROR_303030 = "303030";
    private static final MessageSupport messages = new MessageSupport("RequestAmendDocumentValidation.properties");

    
    public List<ValidationError> validateNumberOfSeaWayBills(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        BigInteger numSWB = bookingRequestContract.getNumberOfSeaWayBills();
        if (numSWB != null) {
            int signum = numSWB.signum();
            if (signum != 1) {
                errors.add(ValidationError.builder(messages, ERROR_303030).build());
            }
        }
        return errors;
    }
}
