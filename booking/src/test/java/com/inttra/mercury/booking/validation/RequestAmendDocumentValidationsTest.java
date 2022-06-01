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
    private ValidationHelper validationHelper;
    
    @Before
    public void setUp() {
        bookingRequestContract = new BookingRequestContract();
        validationHelper = new ValidationHelper();
        requestAmendDocumentValidations = new RequestAmendDocumentValidations(validationHelper);
    }
    
    @Test
    public void validNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("4"); // only positive whole number is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();
    }
    
    @Test
    public void negativeNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("-4"); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void zeroNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("0"); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void decimalNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("1.1"); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void lenGreaterThan35NumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("12222222222222222222222222222222222"); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void invalidNumberOfSeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills("abc"); // only positive whole number > 0 is valid
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    
        bookingRequestContract.setNumberOfSeaWayBills("1bc"); // only positive whole number > 0 is valid
        errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isNotEmpty();
        assertValidationErrors(errors);
    }
    
    @Test
    public void nullOrEmptySeaWayBills() {
        bookingRequestContract.setNumberOfSeaWayBills(""); // empty or null is OK 
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();
    
        bookingRequestContract.setNumberOfSeaWayBills(null); // empty or null is OK 
        errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();
        
    }
    
    private void assertValidationErrors(List<ValidationError> errors) {
        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().
            filter(o-> o !=null && o.getValidationType() != null)
            .allMatch(o-> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())));
        assertThat(errors.get(0).getKey()).isEqualTo(ERROR_KEY);
    }
}