package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.model.Party;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Consignee;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.ContractParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.CustomsBroker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.FirstAdditionalNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Forwarder;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.FreightPayer;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.MainNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.MessageRecipient;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.SecondAdditionalNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Shipper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.LIST;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertThrows;
import static org.testng.AssertJUnit.assertEquals;
import static org.testng.AssertJUnit.assertFalse;
import static org.testng.AssertJUnit.assertTrue;

public class PartyValidationsTest {

  private PartyValidations validations;
  private BookingRequestContract bookingRequestContract;
  private ValidationContext validationContext;

  @BeforeTest
  public void setUp() throws Exception {
    validations = new PartyValidations();
    bookingRequestContract = new BookingRequestContract();
    validationContext = mock(ValidationContext.class);
    when(validationContext.getLocale()).thenCallRealMethod();
  }

    @Test
    public void checkCharges() {
        TransactionParty freightParty = TestSupport.getTestTransactionParty();
        freightParty.setPartyRole(PartyRole.FreightPayer.toString());
        Charge charge = Charge.builder().chargeType(ChargeType.AllCharges).paymentTerm(PaymentTermType.ThirdPartyToPay).build();
        freightParty.setCharges(Arrays.asList(charge, charge));
        TransactionParty bookerPartyWithNoCharges = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).build();
        bookingRequestContract.setParties(Arrays.asList(freightParty, bookerPartyWithNoCharges));
        List<ValidationError> errors = validations.checkForCharges(bookingRequestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 2);
        Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_214002);
        Assert.assertEquals(errors.get(1).getCode(), PartyValidations.ERROR_214002);
    }

  @Test
  public void checkPartyRoleCount() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty booker2 = new TransactionParty();
    booker2.setRole(PartyRole.Booker);
    booker2.setPartyName1("TestBooker2");
    brTransactionParties.add(booker2);

      TransactionParty booker1 = new TransactionParty();
    booker1.setRole(PartyRole.Booker);
    booker1.setPartyName1("TestBooker1");
    brTransactionParties.add(booker1);

    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingState.REQUEST);

    List<ValidationError> errors =
        validations.checkPartyRoleCountForRequestAmend(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_215054);
  }

    @Test
    public void checkPartyRoleCountForCancel() {

        List<TransactionParty> partyList = new ArrayList<TransactionParty>();

        TransactionParty party = new TransactionParty();
        party.setPartyRole(PartyRole.Booker.toString());
        party.setPartyINTTRACompanyId("80000");
        partyList.add(party);

        party = new TransactionParty();
        party.setPartyRole(PartyRole.Booker.toString());
        party.setPartyINTTRACompanyId("90000");
        partyList.add(party);

        party = new TransactionParty();
        party.setPartyRole(PartyRole.Carrier.toString());
        party.setPartyINTTRACompanyId("70000");
        partyList.add(party);

        party = new TransactionParty();
        party.setPartyRole(PartyRole.Exporter.toString());
        party.setPartyINTTRACompanyId("60000");
        partyList.add(party);

        party = new TransactionParty();
        party.setPartyRole(PartyRole.Exporter.toString());
        party.setPartyINTTRACompanyId("60000");
        partyList.add(party);


        CancelMessage contract = mock(CancelMessage.class);
        when(contract.getBookingStateValue()).thenReturn(BookingState.CANCEL);
        when(contract.getTransactionParties()).thenReturn(partyList);

        List<ValidationError> errors =
            validations.checkPartyRoleCountForCancel(contract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_215054);
    }

  @Test
  public void checkShipperFreightForwarderExists() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty booker = new TransactionParty();
    booker.setRole(PartyRole.Booker);
    booker.setPartyName1("TestBooker2");
    brTransactionParties.add(booker);

      TransactionParty carrier = new TransactionParty();
    carrier.setRole(PartyRole.Carrier);
    carrier.setPartyName1("TestCarrier1");
    brTransactionParties.add(carrier);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingState.REQUEST);

    List<ValidationError> errors =
        validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200771);
  }

  @Test
  public void checkShipperFreightForwarderPartyId() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty shipper = new TransactionParty();
    shipper.setRole(PartyRole.Shipper);
    shipper.setPartyName1("TestShipper");
    brTransactionParties.add(shipper);

      TransactionParty forwarder = new TransactionParty();
    forwarder.setRole(PartyRole.Forwarder);
    forwarder.setPartyName1("TestForwarder");
    brTransactionParties.add(forwarder);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingState.REQUEST);

    List<ValidationError> errors =
        validations.checkShipperFreightForwarderPartyId(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200773);
  }

  @Test
  public void checkPartyRole() {
    List<ValidationError> errors = new ArrayList<>();

    TransactionParty exporter = new TransactionParty();
    exporter.setPartyRole(PartyRole.Exporter.toString());
    exporter.setPartyName1("TestExporter");

    errors = validations.checkPartyRole(exporter, errors, acceptedParties());
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_228003);
  }


  @Test
  public void TestPartyRole() {
      List<ValidationError> errors = new ArrayList<>();
      TransactionParty party1 = TestSupport.getTestTransactionParty();
      party1.setPartyRole("Booker");

      errors = ValidationSupport.mustBeJsr303Valid(party1, validationContext);
      Assert.assertNotNull(errors);
      Assert.assertTrue(errors.isEmpty());

      TransactionParty party2 = TestSupport.getTestTransactionParty();
      party2.setPartyRole("Booker1");
      errors = ValidationSupport.mustBeJsr303Valid(party2, validationContext);
      Assert.assertNotNull(errors);
      Assert.assertFalse(errors.isEmpty());
      Assert.assertEquals(errors.get(0).getCode(), "555555");
  }

  private Set<PartyRole> acceptedParties() {
    Set<PartyRole> acceptedPartyRoles = new HashSet<>();
    acceptedPartyRoles.add(Carrier);
    acceptedPartyRoles.add(Consignee);
    acceptedPartyRoles.add(Shipper);
    acceptedPartyRoles.add(ContractParty);
    acceptedPartyRoles.add(FreightPayer);
    acceptedPartyRoles.add(Forwarder);
    acceptedPartyRoles.add(MessageRecipient);
    acceptedPartyRoles.add(MainNotifyParty);
    acceptedPartyRoles.add(FirstAdditionalNotifyParty);
    acceptedPartyRoles.add(SecondAdditionalNotifyParty);
    acceptedPartyRoles.add(Booker);
    acceptedPartyRoles.add(CustomsBroker);

    return acceptedPartyRoles;
  }

  @Test
  public void checkPartyIdentifierExists() {
    TransactionParty shipper = new TransactionParty();
    shipper.setPartyRole(Shipper.toString());

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkPartyIdentifierExists(shipper, errors, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_215066);
  }
  
  @Test
  public void checkPartyIdentifierExistsAndIsInValid() {
      TransactionParty shipper = new TransactionParty();
      shipper.setPartyRole(Shipper.toString());
      shipper.setPartyINTTRACompanyId("DEMO1234"); // invalid company id
      
      when(validationContext.getResolvedParties()).thenReturn(Collections.emptyMap());
      
      List<ValidationError> errors = new ArrayList<>();
      
      errors = validations.checkPartyIdentifierExists(shipper, errors, validationContext);
      assertThat(errors).isNotNull();
      assertThat(errors.size()).isEqualTo(0);
  }
  
  @Test
  public void checkInvalidPartyAlias() {
      TransactionParty shipper = new TransactionParty();
      shipper.setPartyRole(Shipper.toString());
      shipper.setPartyAlias("IVALIAS"); // invalid company alias
      
      when(validationContext.getResolvedParties()).thenReturn(Collections.emptyMap());
      
      List<ValidationError> errors = new ArrayList<>();
    
      errors = validations.checkPartyIdentifierExists(shipper, errors, validationContext);
      assertThat(errors).isNotNull();
      assertThat(errors.size()).isEqualTo(0);
  }

  @Test
  public void checkMessageRecipientPartyNotificationContact() {
    TransactionParty messageRecipient = new TransactionParty();
    messageRecipient.setPartyRole(PartyRole.MessageRecipient.toString());

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkMessageRecipientPartyNotificationContact(errors, messageRecipient);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200407);
  }

  @Test
  public void checkPhone() {

    List<String> phoneNumbers = new ArrayList<>();
    phoneNumbers.add(TestSupport.genRandomString("phone1_", 520));
    phoneNumbers.add(".");
    phoneNumbers.add(TestSupport.genRandomString("phone3_", 20));

    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    contact.setPhones(phoneNumbers);

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkPhone(errors, phoneNumbers, PartyRole.Shipper, "TestShipper");
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200134);
  }

  @Test
  public void checkEmails() {

    List<String> Emails = new ArrayList<>();
    Emails.add(TestSupport.genRandomString("phone1_", 520));
    Emails.add(TestSupport.genRandomString("phone3_", 10));
    Emails.add(TestSupport.genRandomString("phone3_", 20));

    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    contact.setFaxes(Emails);

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkEmail(errors, Emails, PartyRole.Shipper, "TestShipper", PartyValidations.ERROR_200135);
    errors.forEach(x -> x.calcMessage(mock(Contract.class), validationContext));
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertTrue(errors.get(0).getMessage().contains("Information Contact Email Address"));
  }

  @Test
  public void checkAnyOneContactExists() {
    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    contact.setName("TestContact");

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkAnyOneContactExists(errors, contact, PartyRole.Shipper, PartyValidations.ERROR_200132);
    errors.forEach(x -> x.calcMessage(mock(Contract.class), validationContext));
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertTrue(
        errors
            .get(0)
            .getMessage()
            .contains(
                "Information Contact Phone Number, Email Address or Fax Numbers should be provided"));
  }

  @Test
  public void checkAnyOneEmailExists() {
    Contact contact = new Contact();
    contact.setContactType(ContactType.NotificationContact);
    contact.setName("TestContact");

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkAnyOneEmailExists(errors, contact, PartyRole.Shipper, PartyValidations.ERROR_200140);
    errors.forEach(x -> x.calcMessage(mock(Contract.class), validationContext));
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertTrue(
        errors.get(0).getMessage().contains("Notification Contact Email Address must be provided"));
  }

  @Test
  public void checkContactName() {
    Contact contact = new Contact();
    contact.setContactType(ContactType.NotificationContact);
    contact.setName(".");

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkContactName(errors, contact, PartyRole.Shipper);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200131);
  }

  @Test
  public void checkNullContactName(){
      Contact contact = Contact.builder()
              .contactType(ContactType.InformationContact)
              .emails(Arrays.asList("email1@e2open.com", "email2@e2open.com"))
              .build();
      
      List<ValidationError> errors = new ArrayList<>();
      errors = validations.checkContactName(errors, contact, PartyRole.Shipper);
      // this validation checks that name should not be just dot or spaces in which case it throws ERROR_200131
      // it was throwing NPE at runtime when name was null      
      assertThat(errors).isEmpty();

      validations.checkContactNameExists(errors, contact, PartyRole.Shipper);
      assertThat(errors).isNotEmpty().hasSize(1);
      
      ValidationError error = errors.get(0);
      assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", PartyValidations.ERROR_200130);
      
  }
  @Test
  public void checkContactNameExists() {

    List<String> emails = new ArrayList<>();
    emails.add(TestSupport.genRandomString("phone1_", 35));
    emails.add(TestSupport.genRandomString("phone3_", 10));

    List<String> phones = new ArrayList<>();
    phones.add(TestSupport.genRandomString("phone3_", 20));

    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    contact.setEmails(emails);
    contact.setPhones(phones);

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkContactNameExists(errors, contact, PartyRole.Shipper);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200130);
  }

  @Test
  public void testVerifyBooker_Success() throws Exception {
      String bookerId = TestSupport.genRandomString("BookerId_");
      String bookerAlias = TestSupport.genRandomString("BookerAlias_");
      Party bookerParty = SimpleParty.builder().partyId(bookerId).partyRole(Booker).build();
      Party bookerResolvedParty = SimpleParty.builder().partyId(bookerId)
          .partyRole(Booker).partyAlias(bookerAlias).build();
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.REQUEST);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.CANCEL);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.AMEND);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.CONFIRM);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.PENDING);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.DECLINE);

      // booker is optional for Carrier based transactions.
      bookerParty = null;
      bookerResolvedParty = null;
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.CONFIRM);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.PENDING);
      validations.verifyBooker(bookerParty,bookerResolvedParty,BookingState.DECLINE);
  }

  @Test
  public void testVerifyCarrier_Success() throws Exception {
      String carrierId = TestSupport.genRandomString("carrierId_");
      String carrierAlias = TestSupport.genRandomString("CarrierAlias_");
      Party carrierParty = SimpleParty.builder().partyId(carrierId).partyRole(Booker).build();
      Party carrierResolvedParty = SimpleParty.builder().partyId(carrierId)
          .partyRole(Booker).partyAlias(carrierAlias).build();
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.REQUEST);
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.CANCEL);
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.AMEND);
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.CONFIRM);
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.PENDING);
      validations.verifyCarrier(carrierParty,carrierResolvedParty,BookingState.DECLINE);
  }

    @Test(expectedExceptions=ResolutionException.class,
    expectedExceptionsMessageRegExp = "Booker must be provided.")
    public void testVerifyBooker_BookerPartyMissing() throws Exception {
      validations.verifyBooker(null,null,BookingState.REQUEST);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Booker party is invalid. It must be either a valid INTTRA Company ID or an INTTRA registered Partner Alias.")
    public void testVerifyBooker_InvalidParty() throws Exception {
        Party bookerParty = SimpleParty.builder().partyRole(Booker).build();
        validations.verifyBooker(bookerParty,null,BookingState.REQUEST);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Booker identifier 'BookerPartyID' is an invalid INTTRA Company ID.")
    public void testVerifyBooker_BookerPartyIDNotResolved() throws Exception {
        String bookerPartyId = "BookerPartyID";
        Party bookerParty = SimpleParty.builder().partyId(bookerPartyId).partyRole(Booker).build();
        validations.verifyBooker(bookerParty,null,BookingState.REQUEST);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Booker identifier 'BookerAlias' is invalid. It must be a valid Partner Alias configured in INTTRA.")
    public void testVerifyBooker_BookerPartyAliasNotResolved() throws Exception {
        String bookerAlias = "BookerAlias";
        Party bookerParty = SimpleParty.builder().partyAlias(bookerAlias).partyRole(Booker).build();
        validations.verifyBooker(bookerParty,null,BookingState.REQUEST);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Carrier must be provided.")
    public void testVerifyCarrier_CarrierPartyMissing() throws Exception {
        validations.verifyCarrier(null,null,BookingState.REQUEST);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Carrier party is invalid. It must be either a valid INTTRA Company ID or an INTTRA registered Partner Alias.")
    public void testVerifyCarrier_InvalidParty() throws Exception {
        Party carrierParty = SimpleParty.builder().partyRole(Carrier).build();
        validations.verifyCarrier(carrierParty,null,BookingState.CONFIRM);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Carrier identifier 'CarrierPartyID' is an invalid INTTRA Company ID.")
    public void testVerifyCarrier_CarrierPartyIDNotResolved() throws Exception {
        String carrierPartyId = "CarrierPartyID";
        Party carrierParty = SimpleParty.builder().partyId(carrierPartyId).partyRole(Carrier).build();
        validations.verifyCarrier(carrierParty,null,BookingState.CONFIRM);
    }

    @Test(expectedExceptions=ResolutionException.class,
        expectedExceptionsMessageRegExp = "Carrier identifier 'CarrierAlias' is invalid. It must be a valid SCAC or a valid Partner Alias configured in INTTRA.")
    public void testVerifyCarrier_CarrierPartyAliasNotResolved() throws Exception {
        String carrierAlias = "CarrierAlias";
        Party carrierParty = SimpleParty.builder().partyAlias(carrierAlias).partyRole(Carrier).build();
        validations.verifyCarrier(carrierParty,null,BookingState.CONFIRM);
    }

    @Test
    public void test_haulageParties() throws Exception {

      Contact equipmentContact = Contact.builder().contactType(ContactType.EquipmentContact).name(TestSupport.genRandomString("NAME_")).build();
      TransactionParty haulageParty = TransactionParty.builder()
          .partyRole(PartyRole.ReeferSubcontractor.toString())
          .contacts(Arrays.asList(equipmentContact))
          .build();

        Equipment equipment = Equipment.builder().haulage(EquipmentHaulage.builder()
            .points(Arrays.asList(HaulagePoint.builder().haulageParty(haulageParty).build()))
            .build()).build();
        bookingRequestContract.setEquipments(Arrays.asList(equipment));
        List<ValidationError> validationErrorList = validations.checkForHaulageParties(bookingRequestContract, null);
        Assert.assertNotNull(validationErrorList);
        Assert.assertEquals(validationErrorList.size(), 1);
        Assert.assertEquals(validationErrorList.get(0).getKey(), "200664");
    }

    @Test
    public void testForNotificationContactMaxOccurance_BookingRequestAmend() {

        String errorText = "Maximum occurrences for communication contact under Booker cannot exceed 9. Provided occurrence count is 10.";
        // Booking request with Notification emails count = 9
        BookingRequestContract bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(9)));
        List<ValidationRule<BookingRequestContract>> requestRules = new ArrayList<>();
        requestRules.add(validations::checkForContactMaxOccurance);
        validationContext = new ValidationContext();
        new ValidationPlan(requestRules).execute(bookingRequestContract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());

        // Booking request with Notification emails count = 10
        bookingRequestContract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(10)));
        validationContext = new ValidationContext();
        new ValidationPlan(requestRules).execute(bookingRequestContract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(validationContext.getValidationErrors().size(), 1);
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getKey(), "228008");
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getMessage(), errorText);
    }

    @Test
    public void testForNotificationContactMaxOccurance_ConfirmPending() {

        String errorText = "Maximum occurrences for communication contact under Booker cannot exceed 9. Provided occurrence count is 10.";
        // ConfirmPending contract with Notification emails count = 9
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(9)));
        List<ValidationRule<ConfirmPendingMessage>> rules = new ArrayList<>();
        rules.add(validations::checkForContactMaxOccurance);
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());

        // ConfirmPending contract with Notification emails count = 10
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(10)));
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(validationContext.getValidationErrors().size(), 1);
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getKey(), "228008");
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getMessage(), errorText);
    }

    @Test
    public void testForNotificationContactMaxOccurance_CancelMessage() {

        String errorText = "Maximum occurrences for communication contact under Booker cannot exceed 9. Provided occurrence count is 10.";
        // Cancel Contract with Notification emails count = 9
        CancelMessage contract = new CancelMessage();
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(9)));
        List<ValidationRule<CancelMessage>> rules = new ArrayList<>();
        rules.add(validations::checkForContactMaxOccurance);
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());

        // Cancel Contract with Notification emails count = 10
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(10)));
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(validationContext.getValidationErrors().size(), 1);
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getKey(), "228008");
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getMessage(), errorText);
    }

    @Test
    public void testForNotificationContactMaxOccurance_DeclineMessage() {

        String errorText = "Maximum occurrences for communication contact under Booker cannot exceed 9. Provided occurrence count is 10.";
        // Decline Contract with Notification emails count = 9
        DeclineReplaceMessage contract = new DeclineReplaceMessage();
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(9)));
        List<ValidationRule<DeclineReplaceMessage>> rules = new ArrayList<>();
        rules.add(validations::checkForContactMaxOccurance);
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());

        // Decline Contract with Notification emails count = 10
        contract.setParties(Arrays.asList(getTestPartyWithNotificationContactEmails(10)));
        validationContext = new ValidationContext();
        new ValidationPlan(rules).execute(contract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(validationContext.getValidationErrors().size(), 1);
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getKey(), "228008");
        Assert.assertEquals(validationContext.getValidationErrors().get(0).getMessage(), errorText);
    }


    public TransactionParty getTestPartyWithNotificationContactEmails(int emailCount) {
        List<String> emails = new ArrayList<>();
        while (emails.size() < emailCount) {
            emails.add(TestSupport.genRandomString("EM_") + "@inttra.com");
        }
        return TransactionParty.builder()
            .partyRole(PartyRole.Booker.toString())
            .contacts(Arrays.asList(Contact.builder().contactType(ContactType.NotificationContact).emails(emails).build()))
            .build();
    }

    @Test
    public void checkCBPartyRole() {
        List<ValidationError> errors = new ArrayList<>();

        TransactionParty exporter = new TransactionParty();
        exporter.setPartyRole(CustomsBroker.toString());
        exporter.setPartyName1("TestExporter");

        errors = validations.checkPartyRole(exporter, errors, acceptedParties());
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void checkCBRoleCount() {
        List<TransactionParty> brTransactionParties = new ArrayList<>();
        TransactionParty cb2 = new TransactionParty();
        cb2.setRole(CustomsBroker);
        cb2.setPartyName1("TestCB2");
        brTransactionParties.add(cb2);

        TransactionParty cb1 = new TransactionParty();
        cb1.setRole(PartyRole.CustomsBroker);
        cb1.setPartyName1("TestBooker1");
        brTransactionParties.add(cb1);

        bookingRequestContract.setParties(brTransactionParties);
        bookingRequestContract.setBookingState(BookingState.REQUEST);

        List<ValidationError> errors =
                validations.checkPartyRoleCountForRequestAmend(bookingRequestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_215054);
    }


    @Test
    void checkForChargesReturnsEmptyWhenNoCharges() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        TransactionParty party = mock(TransactionParty.class);
        when(contract.getTransactionParties()).thenReturn(Collections.singletonList(party));
        when(party.getCharges()).thenReturn(null);
        assertTrue(validations.checkForCharges(contract, null).isEmpty());
    }

    @Test
    void checkForChargesReturnsErrorForInvalidPaymentTerm() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        TransactionParty party = mock(TransactionParty.class);
        Charge charge = mock(Charge.class);
        when(charge.getPaymentTerm()).thenReturn(null);
        when(party.getCharges()).thenReturn(Collections.singletonList(charge));
        when(contract.getTransactionParties()).thenReturn(Collections.singletonList(party));
        List<ValidationError> errors = validations.checkForCharges(contract, null);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkForHaulagePartiesReturnsEmptyWhenNoEquipment() {
        Contract contract = mock(Contract.class);
        when(contract.calcEquipment()).thenReturn(Collections.emptyList());
        assertTrue(validations.checkForHaulageParties(contract, null).isEmpty());
    }

    @Test
    void checkShipperFreightForwarderExistsAddsErrorIfNonePresent() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        when(contract.getTransactionParties()).thenReturn(Collections.emptyList());
        List<ValidationError> errors = validations.checkShipperFreightForwarderExists(contract, null);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkShipperFreightForwarderPartyIdReturnsErrorIfNoIds() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        TransactionParty shipper = mock(TransactionParty.class);
        when(shipper.calcPartyRole()).thenReturn(PartyRole.Shipper);
        when(shipper.getPartyId()).thenReturn("");
        when(shipper.getPartyAlias()).thenReturn("");
        when(contract.getTransactionParties()).thenReturn(Collections.singletonList(shipper));
        List<ValidationError> errors = validations.checkShipperFreightForwarderPartyId(contract, null);
        assertFalse(errors.isEmpty());
    }

  
    @Test
    void checkPartyIdentifierExistsAddsErrorIfAllFieldsEmpty() {
        TransactionParty party = mock(TransactionParty.class);
        when(party.getPartyAlias()).thenReturn("");
        when(party.getPartyINTTRACompanyId()).thenReturn("");
        when(party.getDunsNumber()).thenReturn("");
        when(party.getPassThroughCode()).thenReturn("");
        when(party.getPartyName()).thenReturn("");
        when(party.calcPartyRole()).thenReturn(PartyRole.Consignee);
        List<ValidationError> errors = validations.checkPartyIdentifierExists(party, new ArrayList<>(), null);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkPhoneAddsErrorForDotOnlyPhone() {
        List<String> phones = Collections.singletonList("...");
        List<ValidationError> errors = validations.checkPhone(new ArrayList<>(), phones, PartyRole.Consignee, "name");
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkEmailAddsErrorForLongEmail() {
        String longEmail = "a".repeat(513) + "@test.com";
        List<String> emails = Collections.singletonList(longEmail);
        List<ValidationError> errors = validations.checkEmail(new ArrayList<>(), emails, PartyRole.Consignee, "name", PartyValidations.ERROR_200135);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkAnyOneContactExistsAddsErrorIfNoContactDetails() {
        Contact contact = mock(Contact.class);
        when(contact.getName()).thenReturn("name");
        when(contact.getFaxes()).thenReturn(Collections.emptyList());
        when(contact.getEmails()).thenReturn(Collections.emptyList());
        when(contact.getPhones()).thenReturn(Collections.emptyList());
        List<ValidationError> errors = validations.checkAnyOneContactExists(new ArrayList<>(), contact, PartyRole.Consignee, PartyValidations.ERROR_200132);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkAnyOneEmailExistsAddsErrorIfNoEmails() {
        Contact contact = mock(Contact.class);
        when(contact.getName()).thenReturn("name");
        when(contact.getEmails()).thenReturn(Collections.emptyList());
        List<ValidationError> errors = validations.checkAnyOneEmailExists(new ArrayList<>(), contact, PartyRole.Consignee, PartyValidations.ERROR_200140);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkMessageRecipientPartyNotificationContactAddsErrorIfNone() {
        TransactionParty party = mock(TransactionParty.class);
        when(party.calcPartyRole()).thenReturn(PartyRole.MessageRecipient);
        when(party.getContacts()).thenReturn(Collections.emptyList());
        List<ValidationError> errors = validations.checkMessageRecipientPartyNotificationContact(new ArrayList<>(), party);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkContactNameAddsErrorForDotOnlyName() {
        Contact contact = mock(Contact.class);
        when(contact.getName()).thenReturn("...");
        List<ValidationError> errors = validations.checkContactName(new ArrayList<>(), contact, PartyRole.Consignee);
        assertFalse(errors.isEmpty());
    }

    @Test
    void checkContactNameExistsAddsErrorIfNameMissing() {
        Contact contact = mock(Contact.class);
        when(contact.getPhones()).thenReturn(Collections.singletonList("123"));
        when(contact.getEmails()).thenReturn(Collections.emptyList());
        when(contact.getFaxes()).thenReturn(Collections.emptyList());
        when(contact.getName()).thenReturn("");
        List<ValidationError> errors = validations.checkContactNameExists(new ArrayList<>(), contact, PartyRole.Consignee);
        assertFalse(errors.isEmpty());
    }

    @Test
    void verifyBookerThrowsIfBookerPartyNull() {
        assertThrows(ResolutionException.class, () -> validations.verifyBooker(null, null, BookingState.REQUEST));
    }

    @Test
    void verifyBookerThrowsIfBookerPartyIdAndAliasNull() {
        Party booker = mock(Party.class);
        when(booker.getPartyId()).thenReturn(null);
        when(booker.getPartyAlias()).thenReturn(null);
        assertThrows(ResolutionException.class, () -> validations.verifyBooker(booker, null, BookingState.REQUEST));
    }

    @Test
    void verifyBookerThrowsIfResolvedPartyNullAndPartyIdPresent() {
        Party booker = mock(Party.class);
        when(booker.getPartyId()).thenReturn("id");
        when(booker.getPartyAlias()).thenReturn(null);
        assertThrows(ResolutionException.class, () -> validations.verifyBooker(booker, null, BookingState.REQUEST));
    }

    @Test
    void verifyBookerThrowsIfResolvedPartyNullAndPartyAliasPresent() {
        Party booker = mock(Party.class);
        when(booker.getPartyId()).thenReturn(null);
        when(booker.getPartyAlias()).thenReturn("alias");
        assertThrows(ResolutionException.class, () -> validations.verifyBooker(booker, null, BookingState.REQUEST));
    }

    @Test
    void verifyCarrierThrowsIfCarrierPartyNull() {
        assertThrows(ResolutionException.class, () -> validations.verifyCarrier(null, null, BookingState.REQUEST));
    }

    @Test
    void verifyCarrierThrowsIfCarrierPartyIdAndAliasNull() {
        Party carrier = mock(Party.class);
        when(carrier.getPartyId()).thenReturn(null);
        when(carrier.getPartyAlias()).thenReturn(null);
        assertThrows(ResolutionException.class, () -> validations.verifyCarrier(carrier, null, BookingState.REQUEST));
    }

    @Test
    void verifyCarrierThrowsIfResolvedPartyNullAndPartyIdPresent() {
        Party carrier = mock(Party.class);
        when(carrier.getPartyId()).thenReturn("id");
        when(carrier.getPartyAlias()).thenReturn(null);
        assertThrows(ResolutionException.class, () -> validations.verifyCarrier(carrier, null, BookingState.REQUEST));
    }

    @Test
    void verifyCarrierThrowsIfResolvedPartyNullAndPartyAliasPresent() {
        Party carrier = mock(Party.class);
        when(carrier.getPartyId()).thenReturn(null);
        when(carrier.getPartyAlias()).thenReturn("alias");
        assertThrows(ResolutionException.class, () -> validations.verifyCarrier(carrier, null, BookingState.REQUEST));
    }

    @Test
    void checkForContactMaxOccuranceAddsErrorIfOverLimit() {
        Contract contract = mock(Contract.class);
        TransactionParty party = mock(TransactionParty.class);
        Contact contact = mock(Contact.class);
        when(contact.getEmails()).thenReturn(Arrays.asList("a","b","c","d","e","f","g","h","i","j"));
        when(contact.getPhones()).thenReturn(Collections.emptyList());
        when(contact.getFaxes()).thenReturn(Collections.emptyList());
        when(party.getContacts()).thenReturn(Collections.singletonList(contact));
        when(party.calcPartyRole()).thenReturn(PartyRole.Consignee);
        when(contract.getTransactionParties()).thenReturn(Collections.singletonList(party));
        List<ValidationError> errors = validations.checkForContactMaxOccurance(contract, null);
        assertFalse(errors.isEmpty());
    }

    @Test
    void returnsErrorWhenNoShipperOrForwarder() {
        List<TransactionParty> parties = new ArrayList<>();
        bookingRequestContract.setParties(parties);

        List<ValidationError> errors = validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);

        assertEquals(1, errors.size());
        assertEquals(PartyValidations.ERROR_200771, errors.get(0).getCode());
    }

    @Test
    void noErrorWhenShipperPresent() {
        TransactionParty shipper = mock(TransactionParty.class);
        when(shipper.calcPartyRole()).thenReturn(PartyRole.Shipper);
        List<TransactionParty> parties = Collections.singletonList(shipper);
        bookingRequestContract.setParties(parties);

        List<ValidationError> errors = validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);

        assertTrue(errors.isEmpty());
    }

    @Test
    void noErrorWhenForwarderPresent() {
        TransactionParty forwarder = mock(TransactionParty.class);
        when(forwarder.calcPartyRole()).thenReturn(PartyRole.Forwarder);
        List<TransactionParty> parties = Collections.singletonList(forwarder);
        bookingRequestContract.setParties(parties);

        List<ValidationError> errors = validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);

        assertTrue(errors.isEmpty());
    }

    @Test
    void noErrorWhenBothPresent() {
        TransactionParty shipper = mock(TransactionParty.class);
        TransactionParty forwarder = mock(TransactionParty.class);
        when(shipper.calcPartyRole()).thenReturn(PartyRole.Shipper);
        when(forwarder.calcPartyRole()).thenReturn(PartyRole.Forwarder);
        List<TransactionParty> parties = Arrays.asList(shipper, forwarder);
        bookingRequestContract.setParties(parties);

        List<ValidationError> errors = validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);

        assertTrue(errors.isEmpty());
    }

    @Test
    void testCheckParties_ValidParties() {
        TransactionParty shipper = TransactionParty.builder()
                .partyRole(PartyRole.Shipper.toString())
                .partyName1("Valid Shipper")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST@EMAIL.COM"))
                        .name("Valid Contact Name")
                        .phones(List.of("1234567890","0987654321"))
                        .faxes(List.of("1234567890")).build()))
                .build();

        TransactionParty consignee = TransactionParty.builder()
                .partyRole(PartyRole.Consignee.toString())
                .partyName1("Valid Consignee")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST1@EMAIL.COM"))
                        .name("Valid Contact Name1")
                        .phones(List.of("1234567890-1","0987654321"))
                        .faxes(List.of("1234567890-1")).build(),Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST2@EMAIL.COM"," TEST2A@EMAIL.COM"))
                        .name("Valid Contact Name2")
                        .phones(List.of("1234567890-2","0987654321"))
                        .faxes(List.of("1234567890-2")).build()))
                .build();

        TransactionParty messageRecipient = TransactionParty.builder()
                .partyRole(PartyRole.MessageRecipient.toString())
                .partyName1("Valid Message Recipient")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.NotificationContact)
                        .emails(List.of("TESTMR@EMAIL.COM"))
                        .name("Valid Contact NameMR")
                        .faxes(List.of("1234567890"))
                        .phones(List.of("0987654321")).build()))
                .build();
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(List.of(shipper, consignee,messageRecipient));

        List<ValidationError> errors = validations.checkParties(contract, validationContext);

        // Assert
        assertEquals(0, errors.size());
    }


    @Test
    void testCheckParties_ValidPartiesWithContact() {
        TransactionParty shipper = TransactionParty.builder()
                .partyRole(PartyRole.Shipper.toString())
                .partyName1("Valid Shipper")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST@EMAIL.COM"))
                        .name("Valid Contact Name")
                        .phones(List.of("1234567890","0987654321"))
                        .faxes(List.of("1234567890")).build()))
                .build();

        TransactionParty consignee = TransactionParty.builder()
                .partyRole(PartyRole.Consignee.toString())
                .partyName1("Valid Consignee")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST1@EMAIL.COM"))
                        .name("Valid Contact Name1")
                        .phones(List.of("1234567890-1","0987654321"))
                        .faxes(List.of("1234567890-1")).build(),Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST2@EMAIL.COM"," TEST2A@EMAIL.COM"))
                        .name("Valid Contact Name2")
                        .phones(List.of("1234567890-2","0987654321"))
                        .faxes(List.of("1234567890-2")).build()))
                .build();

        TransactionParty messageRecipient = TransactionParty.builder()
                .partyRole(PartyRole.MessageRecipient.toString())
                .partyName1("Valid Message Recipient")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.NotificationContact)
                        .emails(List.of("TESTMR@EMAIL.COM"))
                        .name("Valid Contact NameMR")
                        .faxes(List.of("1234567890"))
                        .phones(List.of("0987654321")).build()))
                .build();
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(List.of(shipper, consignee,messageRecipient));

        List<ValidationError> errors = validations.checkParties(contract, validationContext);

        // Assert
        assertEquals(0, errors.size());
    }

    @Test
    void testCheckParties_InvalidPartyDetails() {
        // Arrange
        TransactionParty shipper = mock(TransactionParty.class);
        when(shipper.calcPartyRole()).thenReturn(PartyRole.Shipper);
        when(shipper.getPartyName()).thenReturn("");

        TransactionParty consignee = mock(TransactionParty.class);
        when(consignee.calcPartyRole()).thenReturn(PartyRole.Consignee);
        when(consignee.getPartyName()).thenReturn("");

        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(List.of(shipper, consignee));

        List<ValidationError> errors = validations.checkParties(contract, validationContext);


        // Assert
        assertFalse(errors.isEmpty());
        assertEquals(2, errors.size());
    }

    @Test
    void testCheckParties_InvalidFax() {
        TransactionParty shipper = TransactionParty.builder()
                .partyRole(PartyRole.Shipper.toString())
                .partyName1("Valid Shipper")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST@EMAIL.COM"))
                        .name("Valid Contact Name")
                        .phones(List.of("1234567890","0987654321"))
                        .faxes(List.of("1234567890")).build()))
                .build();

        TransactionParty consignee = TransactionParty.builder()
                .partyRole(PartyRole.Consignee.toString())
                .partyName1("Valid Consignee")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST1@EMAIL.COM"))
                        .name("Valid Contact Name1")
                        .phones(List.of("1234567890-1","0987654321"))
                        .faxes(List.of("1234567890-1")).build(),Contact.builder()
                        .contactType(ContactType.InformationContact)
                        .emails(List.of("TEST2@EMAIL.COM"," TEST2A@EMAIL.COM"))
                        .name("Valid Contact Name2")
                        .phones(List.of("1234567890-2","0987654321"))
                        .faxes(List.of(".....")).build()))
                .build();

        TransactionParty messageRecipient = TransactionParty.builder()
                .partyRole(PartyRole.MessageRecipient.toString())
                .partyName1("Valid Message Recipient")
                .contacts(List.of(Contact.builder()
                        .contactType(ContactType.NotificationContact)
                        .emails(List.of("TESTMR@EMAIL.COM"))
                        .name("Valid Contact NameMR")
                        .faxes(List.of("1234567890"))
                        .phones(List.of("0987654321")).build()))
                .build();
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(List.of(shipper, consignee,messageRecipient));

        List<ValidationError> errors = validations.checkParties(contract, validationContext);

        // Assert
        assertEquals(1, errors.size());
        assertEquals(PartyValidations.ERROR_200138, errors.get(0).getCode());
    }

}
