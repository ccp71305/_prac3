package com.inttra.mercury.booking.validation;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.mysql.cj.util.StringUtils;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates Requested Number of Sea Way Bills in Request / Amend in EDIFACT FTX Segment with ACA Qualifier
 * E.g. FTX+ACA++1+2
 * Only positive whole numbers accepted, else reject  
 * Also validate for length no more than 35 characters 
 */

public class RequestAmendDocumentValidations {
    
    private ValidationHelper validationHelper;
    public static final String ERROR_303030 = "303030";
    public static final String ERROR_999990 = "999990";
    private static final MessageSupport messages = new MessageSupport("RequestAmendDocumentValidations");
    
    @Inject
    public RequestAmendDocumentValidations(ValidationHelper helper) {
        this.validationHelper = helper;
    }

    public List<ValidationError> validateNumberOfSeaWayBills(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        String numSWB = bookingRequestContract.getNumberOfSeaWayBills();
        if(!StringUtils.isNullOrEmpty(numSWB)) {
            if(numSWB.length() > 35) {
                errors.add(ValidationError.builder(messages, ERROR_999990)
                    .identifierValue(numSWB)
                    .build());
            }
            if (!validationHelper.checkForPositiveWholeNumberExcludingZero(numSWB)) {
                errors.add(ValidationError.builder(messages, ERROR_303030).build());
            }
        }
        return errors;
    }
}
