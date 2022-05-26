package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import org.junit.Before;
import org.junit.Test;

import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

public class RequestAmendDocumentValidationsTest {
    
    private final String ERROR_KEY = "303030";
    private BookingRequestContract bookingRequestContract;
    private RequestAmendDocumentValidations requestAmendDocumentValidations;
    
    @Before
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        requestAmendDocumentValidations = new RequestAmendDocumentValidations();
    }
    
    @Test
    public void validNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills(BigInteger.valueOf(4)); // only positive whole number is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();
    }
    
    @Test
    public void negativeNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills(BigInteger.valueOf(-4)); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void zeroNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills(BigInteger.valueOf(0)); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    private void assertValidationErrors(List<ValidationError> errors) {
        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().
            filter(o-> o !=null && o.getValidationType() != null)
            .allMatch(o-> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())));
        assertThat(errors.get(0).getKey()).isEqualTo(ERROR_KEY);
    }
}