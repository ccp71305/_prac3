package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class HeaderValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private HeaderValidations headerValidations;
    private List<ValidationRule<ConfirmPendingMessage>> rules;
    private ValidationHelper validationHelper;


    @BeforeMethod
    public void setUp() {
        confirmPendingMessage = new ConfirmPendingMessage();
        validationContext = new ValidationContext();
        validationHelper = new ValidationHelper(new DateValidations());
        headerValidations = new HeaderValidations(validationHelper);
        rules = new ArrayList<>();
    }

    @Test
    public void testCheckForMessageDate_InvalidDate() {
        Date messageDate = Date.builder().dateValue("201928182212").dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setCreationDate(messageDate);
        rules.add(headerValidations::checkForMessageDate);
        verifyDate();
    }

    @Test
    public void testCheckCreationDateNotNull() {
        confirmPendingMessage.setCreationDate(null);
        List<ValidationError> errors =
                headerValidations.mustExistCreationDate(confirmPendingMessage, null);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderValidations.ERROR_206009)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void testCheckCreationDateNotProvided() {
        List<ValidationError> errors =
                headerValidations.mustExistCreationDate(confirmPendingMessage, null);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderValidations.ERROR_206009)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void testCheckForMessageDate_ValidDate() {
        Date messageDate = Date.builder().dateValue(TestSupport.getSystemDate()).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setCreationDate(messageDate);
        rules.add(headerValidations::checkForMessageDate);
        verifyDate();
    }

    @Test
    public void testCheckForMessageDate_ValidPastDateOutofRange() {
        String pastDate = TestSupport.getPastDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String pastErrorMessage = String.format("Message Date '%s' is not within 400 days of '%s'.", pastDate, systemDate);
        Date messageDate = Date.builder().dateValue(pastDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setCreationDate(messageDate);
        rules.add(headerValidations::checkForMessageDate);
        verifyOutOfRangeDate("206010", pastErrorMessage);
    }

    @Test
    public void testCheckForMessageDate_ValidFutureDateOutofRange() {
        String futureDate = TestSupport.getFutureDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String futureErrorMessage = String.format("Message Date '%s' is not within 400 days of '%s'.", futureDate, systemDate);
        Date messageDate = Date.builder().dateValue(futureDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setCreationDate(messageDate);
        rules.add(headerValidations::checkForMessageDate);
        verifyOutOfRangeDate("206010", futureErrorMessage);

    }

    @Test
    public void testCheckForSIDocumentDate_InvalidDate() {
        Date siDocumentDate = Date.builder().dateValue("201928182212").dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setSiDueDate(siDocumentDate);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyDate();
    }

    @Test
    public void testCheckForSIDocumentDate_ValidDate() {
        Date siDocumentDate = Date.builder().dateValue(TestSupport.getSystemDate()).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setSiDueDate(siDocumentDate);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyDate();
    }

    @Test
    public void testCheckForSIDocumentDate_ValidPastDateOutofRange() {
        String pastDate = TestSupport.getPastDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String pastErrorMessage = String.format("SI Document Due Date '%s' is not within 400 days of '%s'.", pastDate, systemDate);
        Date siDocumentDate = Date.builder().dateValue(pastDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setSiDueDate(siDocumentDate);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyOutOfRangeDate("206012", pastErrorMessage);
    }

    @Test
    public void testCheckForSIDocumentDate_ValidFutureDateOutofRange() {
        String futureDate = TestSupport.getPastDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String futureErrorMessage = String.format("SI Document Due Date '%s' is not within 400 days of '%s'.", futureDate, systemDate);
        Date siDocumentDate = Date.builder().dateValue(futureDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setSiDueDate(siDocumentDate);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyOutOfRangeDate("206012", futureErrorMessage);
    }

    @Test
    public void testCheckForVGMCutOffDate_InvalidDate() {
        Date date = Date.builder().dateValue("201928182212").dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setVgmDueDate(date);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyDate();
    }

    @Test
    public void testCheckForVGMCutOffDate_ValidPastDateOutofRange() {
        String pastDate = TestSupport.getPastDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String futureErrorMessage = String.format("VGM Cut-off Date '%s' is not within 400 days of '%s'.", pastDate, systemDate);
        Date siDocumentDate = Date.builder().dateValue(pastDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setVgmDueDate(siDocumentDate);
        rules.add(headerValidations::checkForVGMCutOffDate);
        verifyOutOfRangeDate("200100", futureErrorMessage);
    }

    @Test
    public void testCheckForVGMCutOffDate_ValidFutureDateOutofRange() {
        String futureDate = TestSupport.getPastDate();
        String systemDate = TestSupport.getFormattedSystemDate();
        String futureErrorMessage = String.format("VGM Cut-off Date '%s' is not within 400 days of '%s'.", futureDate, systemDate);
        Date date = Date.builder().dateValue(futureDate).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setVgmDueDate(date);
        rules.add(headerValidations::checkForVGMCutOffDate);
        verifyOutOfRangeDate("200100", futureErrorMessage);
    }

    @Test
    public void testCheckForVGMCutOffDate_ValidDate() {
        Date date = Date.builder().dateValue(TestSupport.getSystemDate()).dateFormat(DateFormat.CCYYMMDD).build();
        confirmPendingMessage.setVgmDueDate(date);
        rules.add(headerValidations::checkForSIDocumentDate);
        verifyDate();
    }

    @Test
    public void testCheckCOMForCTA() {
        Contact contact = new Contact();
        contact.setName("John Doe");
        List<String> emailList = new ArrayList<>();
        List<String> phoneList = new ArrayList<>();
        List<String> faxList = new ArrayList<>();

        emailList.add("John.Doe@example.com");
        phoneList.add("201-800-9291");
        contact.setEmails(emailList);
        contact.setFaxes(faxList);
        contact.setPhones(phoneList);
        confirmPendingMessage.setTransactionContact(contact);
        rules.add(headerValidations::checkCOMForCTA);
        verifyContact();
    }

    private void verifyDate() {
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    private void verifyOutOfRangeDate(String errorKey, String errorMessage) {
        new ValidationPlan(rules).execute(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().size() == 1);
        Assertions.assertEquals(errorKey, validationContext.getValidationErrors().get(0).getKey());
        Assertions.assertEquals(errorMessage, validationContext.getValidationErrors().get(0).getMessage());
    }

    private void verifyContact() {
        new ValidationPlan(rules).execute(confirmPendingMessage, validationContext);
        Assertions.assertTrue(validationContext.getValidationErrors().isEmpty());
    }
}