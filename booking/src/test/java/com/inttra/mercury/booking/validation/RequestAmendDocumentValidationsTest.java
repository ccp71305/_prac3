package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RequestAmendDocumentValidationsTest {
    
    private BookingRequestContract bookingRequestContract;
    private RequestAmendDocumentValidations requestAmendDocumentValidations;
    private ValidationHelper validationHelper;
    
    @BeforeEach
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
        bookingRequestContract.setNumberOfSeaWayBills("122222222222222222222222222222222222"); // max length 35
        ValidationContext context = mock(ValidationContext.class);
        when(context.getLocale()).thenCallRealMethod();
        List<ValidationError> errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertValidationErrorsForErrorMessage(errors, bookingRequestContract, context, 
            RequestAmendDocumentValidations.ERROR_999990,
            "Requested Number of Sea Waybills Length cannot exceed 35 characters");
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
        
        bookingRequestContract.setNumberOfSeaWayBills("05"); // leading zero is OK and treated as 5
        errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();

        bookingRequestContract.setNumberOfSeaWayBills("0095"); // leading zero is OK and treated as 95
        errors = requestAmendDocumentValidations.validateNumberOfSeaWayBills(bookingRequestContract, null);
        assertThat(errors).isEmpty();
    }
    
    private void assertValidationErrors(List<ValidationError> errors) {
        assertThat(errors).isNotEmpty();
        assertThat(errors.stream().
            filter(o-> o !=null && o.getValidationType() != null)
            .allMatch(o-> o.getValidationType().equalsIgnoreCase(ValidationType.ERROR.getValidationType())));
        assertThat(errors.get(0).getKey()).isEqualTo(RequestAmendDocumentValidations.ERROR_303030);
    }
    
    private void assertValidationErrorsForErrorMessage(List<ValidationError> errors, 
                                                       BookingRequestContract contract,
                                                       ValidationContext context,
                                                       String errorKey, 
                                                       String expectedErrorMessage) {
        assertThat(errors).isNotEmpty();
        errors = errors.stream()
            .filter(o-> o !=null && o.getValidationType() != null && o.getKey() != null)
            .filter(o-> o.getKey().equalsIgnoreCase(errorKey))
            .collect(Collectors.toList());
        assertThat(errors).isNotEmpty();
        errors.forEach(e -> e.calcMessage(contract, context));
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).toString().contains(expectedErrorMessage);
    }
}