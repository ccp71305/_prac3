package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Party;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.request.types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.*;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;

public class PartyValidationsTest {

  private Validator validator;
  private MessageSupport messages;
  private PartyValidations validations;
  private BookingLocator bookingLocator;
  private BookingRequestContract bookingRequestContract;
  private ValidationContext validationContext;
  private NetworkParticipantServiceClient networkParticipantServiceClient;

  @Before
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
    messages = new MessageSupport("PartyValidations");
    bookingLocator = Mockito.mock(BookingLocator.class);
    networkParticipantServiceClient = Mockito.mock(NetworkParticipantServiceClient.class);
    validations = new PartyValidations(bookingLocator, networkParticipantServiceClient);
    bookingRequestContract = new BookingRequestContract();
    validationContext = Mockito.mock(ValidationContext.class);
  }

  @After
  public void tearDown() throws Exception {}

  @Test
  public void checkBookerExists() {
    List<BRTransactionParty> brTransactionParties = new ArrayList<>();
    BRTransactionParty shipper = new BRTransactionParty();
    shipper.setRole(BRTransactionPartyRole.Shipper);
    shipper.setPartyName("TestBooker2");
    brTransactionParties.add(shipper);

    BRTransactionParty carrier = new BRTransactionParty();
    carrier.setRole(BRTransactionPartyRole.Carrier);
    carrier.setPartyName("TestBooker1");
    brTransactionParties.add(carrier);

    bookingRequestContract.setParties(brTransactionParties);

    List<ValidationError> errors =
            validations.checkBookerExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-17");
  }

  @Test
  public void checkCarrierExists() {
    List<BRTransactionParty> brTransactionParties = new ArrayList<>();
    BRTransactionParty shipper = new BRTransactionParty();
    shipper.setRole(BRTransactionPartyRole.Shipper);
    shipper.setPartyName("TestBooker2");
    brTransactionParties.add(shipper);

    BRTransactionParty booker = new BRTransactionParty();
    booker.setRole(BRTransactionPartyRole.Booker);
    booker.setPartyName("TestBooker1");
    brTransactionParties.add(booker);

    bookingRequestContract.setParties(brTransactionParties);

    List<ValidationError> errors =
            validations.checkCarrierExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-18");
  }

  @Test
  public void checkPartyRoleCount() {
    List<BRTransactionParty> brTransactionParties = new ArrayList<>();
    BRTransactionParty booker2 = new BRTransactionParty();
    booker2.setRole(BRTransactionPartyRole.Booker);
    booker2.setPartyName("TestBooker2");
    brTransactionParties.add(booker2);

    BRTransactionParty booker1 = new BRTransactionParty();
    booker1.setRole(BRTransactionPartyRole.Booker);
    booker1.setPartyName("TestBooker1");
    brTransactionParties.add(booker1);

    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

    List<ValidationError> errors =
        validations.checkPartyRoleCount(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-1");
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


        CancelContract contract = Mockito.mock(CancelContract.class);
        Mockito.when(contract.getBookingStateValue()).thenReturn(BookingState.CANCEL);
        Mockito.when(contract.getTransactionParties()).thenReturn(partyList);

        List<ValidationError> errors =
            validations.checkPartyRoleCount(contract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getKey(), "PV-1");
    }

  @Test
  public void checkShipperFreightForwarderExists() {
    List<BRTransactionParty> brTransactionParties = new ArrayList<>();
    BRTransactionParty booker = new BRTransactionParty();
    booker.setRole(BRTransactionPartyRole.Booker);
    booker.setPartyName("TestBooker2");
    brTransactionParties.add(booker);

    BRTransactionParty carrier = new BRTransactionParty();
    carrier.setRole(BRTransactionPartyRole.Carrier);
    carrier.setPartyName("TestCarrier1");
    brTransactionParties.add(carrier);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

    List<ValidationError> errors =
        validations.checkShipperFreightForwarderExists(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-5");
  }

  @Test
  public void checkShipperFreightForwarderPartyId() {
    List<BRTransactionParty> brTransactionParties = new ArrayList<>();
    BRTransactionParty shipper = new BRTransactionParty();
    shipper.setRole(BRTransactionPartyRole.Shipper);
    shipper.setPartyName("TestShipper");
    brTransactionParties.add(shipper);

    BRTransactionParty forwarder = new BRTransactionParty();
    forwarder.setRole(BRTransactionPartyRole.Forwarder);
    forwarder.setPartyName("TestForwarder");
    brTransactionParties.add(forwarder);
    bookingRequestContract.setParties(brTransactionParties);
    bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);

    List<ValidationError> errors =
        validations.checkShipperFreightForwarderPartyId(bookingRequestContract, validationContext);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-10");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-19");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-11");
  }

  @Test
  public void checkMessageRecipientPartyNotificationContact() {
    TransactionParty messageRecipient = new TransactionParty();
    messageRecipient.setPartyRole(PartyRole.MessageRecipient.toString());

    List<ValidationError> errors = new ArrayList<>();
    errors = validations.checkMessageRecipientPartyNotificationContact(errors, messageRecipient);
    Assert.assertNotNull(errors);
    Assert.assertEquals(errors.size(), 1);
    Assert.assertEquals(errors.get(0).getKey(), "PV-15");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-2");
    Assert.assertEquals(errors.get(1).getKey(), "PV-8");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-4");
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
    errors = validations.checkEmail(errors, Emails, PartyRole.Shipper, "TestShipper", "PV-3");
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
    errors = validations.checkAnyOneContactExists(errors, contact, PartyRole.Shipper, "PV-7");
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
    errors = validations.checkAnyOneEmailExists(errors, contact, PartyRole.Shipper, "PV-9");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-16");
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
    Assert.assertEquals(errors.get(0).getKey(), "PV-20");
  }
}
