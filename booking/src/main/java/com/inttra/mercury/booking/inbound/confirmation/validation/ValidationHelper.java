package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class ValidationHelper extends DateValidations {

    protected List<ValidationError> checkForDateRange(Date date , MessageSupport messageSupport, String errorCode) {
        if(date != null && isValidDateValue(date) && !isDateWithinRange(date)) {
            return Arrays.asList(ValidationError.builder(messageSupport,errorCode).datevalue(date.getDateValue())
                .systemdate(getSystemDate()).build());
        }
        return Collections.emptyList();
    }

}
