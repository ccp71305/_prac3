package com.inttra.mercury.booking.validation;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Consignee;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.ContractParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.FirstAdditionalNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Forwarder;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.FreightPayer;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.MainNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.MessageRecipient;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.SecondAdditionalNotifyParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Shipper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public class PartyValidationsTest {

  private PartyValidations validations;
  private BookingRequestContract bookingRequestContract;
  private ValidationContext validationContext;

  @BeforeTest
  public void setUp() throws Exception {
    validations = new PartyValidations();
    bookingRequestContract = new BookingRequestContract();
    validationContext = Mockito.mock(ValidationContext.class);
    Mockito.when(validationContext.getLocale()).thenCallRealMethod();
  }

  @Test
  public void checkBookerExists() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty shipper = new TransactionParty();
    shipper.setRole(PartyRole.Shipper);
    shipper.setPartyName("TestBooker2");
    brTransactionParties.add(shipper);

      TransactionParty carrier = new TransactionParty();
    carrier.setRole(PartyRole.Carrier);
    carrier.setPartyName("TestBooker1");
    brTransactionParties.add(carrier);

    bookingRequestContract.setParties(brTransactionParties);

    List<ValidationError> errors =
            validations.checkBookerExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_221033);
  }

  @Test
  public void checkCarrierExists() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty shipper = new TransactionParty();
    shipper.setRole(PartyRole.Shipper);
    shipper.setPartyName("TestBooker2");
    brTransactionParties.add(shipper);

      TransactionParty booker = new TransactionParty();
    booker.setRole(PartyRole.Booker);
    booker.setPartyName("TestBooker1");
    brTransactionParties.add(booker);

    bookingRequestContract.setParties(brTransactionParties);

    List<ValidationError> errors =
            validations.checkCarrierExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_221032);
  }

  @Test
  public void checkPartyRoleCount() {
    List<TransactionParty> brTransactionParties = new ArrayList<>();
      TransactionParty booker2 = new TransactionParty();
    booker2.setRole(PartyRole.Booker);
    booker2.setPartyName("TestBooker2");
    brTransactionParties.add(booker2);

      TransactionParty booker1 = new TransactionParty();
    booker1.setRole(PartyRole.Booker);
    booker1.setPartyName("TestBooker1");
    brTransactionParties.add(booker1);

    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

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


        CancelMessage contract = Mockito.mock(CancelMessage.class);
        Mockito.when(contract.getBookingStateValue()).thenReturn(BookingState.CANCEL);
        Mockito.when(contract.getTransactionParties()).thenReturn(partyList);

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
    booker.setPartyName("TestBooker2");
    brTransactionParties.add(booker);

      TransactionParty carrier = new TransactionParty();
    carrier.setRole(PartyRole.Carrier);
    carrier.setPartyName("TestCarrier1");
    brTransactionParties.add(carrier);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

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
    shipper.setPartyName("TestShipper");
    brTransactionParties.add(shipper);

      TransactionParty forwarder = new TransactionParty();
    forwarder.setRole(PartyRole.Forwarder);
    forwarder.setPartyName("TestForwarder");
    brTransactionParties.add(forwarder);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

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
    exporter.setPartyName("TestExporter");

    errors = validations.checkPartyRole(exporter, errors, acceptedParties());
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_228003);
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

    return acceptedPartyRoles;
  }

  @Test
  public void checkPartyIdentifierExists() {
    TransactionParty shipper = new TransactionParty();
    shipper.setPartyRole(PartyRole.FirstAdditionalNotifyParty.toString());

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkPartyIdentifierExists(shipper, errors);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_215066);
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
    Assert.assertEquals(errors.size(), 2);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200133);
    Assert.assertEquals(errors.get(1).getCode(), PartyValidations.ERROR_200134);
  }

  @Test
  public void checkFax() {

    List<String> faxes = new ArrayList<>();
    faxes.add(TestSupport.genRandomString("phone1_", 520));
    faxes.add(TestSupport.genRandomString("phone3_", 10));
    faxes.add(TestSupport.genRandomString("phone3_", 20));

    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    contact.setFaxes(faxes);

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkFax(errors, faxes, PartyRole.Shipper, "TestShipper");
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getCode(), PartyValidations.ERROR_200137);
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
    errors.forEach(x -> x.calcMessage(Mockito.mock(Contract.class), validationContext));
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
    errors.forEach(x -> x.calcMessage(Mockito.mock(Contract.class), validationContext));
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
    errors.forEach(x -> x.calcMessage(Mockito.mock(Contract.class), validationContext));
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
}
