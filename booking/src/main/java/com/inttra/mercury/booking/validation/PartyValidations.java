package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;

import java.util.Map;
import java.util.function.Function;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.naming.Context;
import org.apache.ibatis.transaction.Transaction;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.*;

@Singleton
public class PartyValidations {
  private static final MessageSupport messages = new MessageSupport("PartyValidations");

  private final String dotRegex = "^[\\.]*$"; // checks if only '.' and spaces.

  private BookingLocator bookingLocator;
  private NetworkParticipantServiceClient networkParticipantServiceClient;

  @Inject
  public PartyValidations(
      BookingLocator bookingLocator,
      NetworkParticipantServiceClient networkParticipantServiceClient) {
    this.bookingLocator = bookingLocator;
    this.networkParticipantServiceClient = networkParticipantServiceClient;
  }

  // Rule - 215054 - Only one occurrence of the following PartyTypes is allowed per transaction
  public List<ValidationError> checkPartyRoleCountForRequestAmend(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
      List<PartyRole> partyRoleWithMoreOccurances = getPartyRolesWithMoreOccurances(contract);
    for (PartyRole partyRole : partyRoleWithMoreOccurances ) {
          errors.add(
              new ValidationError(
                  "PV-1",
                  messages.resolveMessage(
                      "PV-1",
                      MessageSupport.newELContext(
                          "partyRole", partyRole.getDescription(), "context", context))));

      }

    return errors;
  }


    // Rule - 215054 - Only one occurrence of the following PartyTypes is allowed per transaction
    public List<ValidationError> checkPartyRoleCountForCancel(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<PartyRole> partyRoleWithMoreOccurances = getPartyRolesWithMoreOccurances(contract);

        // if state is not cancel check all parties
        // if state is cancel, the Rule applies only to booker and carrier
        if(contract.getBookingStateValue() == BookingState.CANCEL) {
            partyRoleWithMoreOccurances = partyRoleWithMoreOccurances
                .stream()
                .filter(partyRole -> ((partyRole == Booker) || (partyRole == Carrier)))
                .collect(Collectors.toList());

        }

        for (PartyRole partyRole : partyRoleWithMoreOccurances ) {
            errors.add(
                new ValidationError(
                    "PV-1",
                    messages.resolveMessage(
                        "PV-1",
                        MessageSupport.newELContext(
                            "partyRole", partyRole.getDescription(), "context", context))));

        }

        return errors;
    }


  private List<PartyRole> getPartyRolesWithMoreOccurances(Contract contract){

      List<PartyRole> partyRoleList = contract.getTransactionParties()
          .stream()
          .map(party -> party.getPartyRole()).collect(Collectors.toList());

      Map<PartyRole,Long> partyRoleCountMap = partyRoleList
          .stream()
          .collect(Collectors.groupingBy(Function.identity(),Collectors.counting()));

      return partyRoleCountMap.entrySet()
          .stream()
          .filter(partyRole -> partyRole.getValue() > 1)
          .map(partyRole -> partyRole.getKey())
          .collect(Collectors.toList());
  }

  // get count per role
  private long getPartyCount(List<BRTransactionParty> parties, PartyRole partyRole) {
    return parties.stream().filter(p -> p.getPartyRole() == partyRole).count();
  }

  // Rule - 221030 -- Booker  mandatory check
  public List<ValidationError> checkBookerExists(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    if (parties.stream().noneMatch(f -> f.getPartyRole() == Booker)) {
      errors.add(
          new ValidationError(
              "PV-17", messages.resolveMessage("PV-17", MessageSupport.newELContext())));
    }
    return errors;
  }

  // Rule - 215053 - carrier mandatory check
  public List<ValidationError> checkCarrierExists(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    if (parties.stream().noneMatch(f -> f.getPartyRole() == Carrier)) {
      errors.add(
          new ValidationError(
              "PV-18", messages.resolveMessage("PV-18", MessageSupport.newELContext())));
    }
    return errors;
  }

  // Rule - 200771 - Either Shipper or Freight Forwarder must be provided
  public List<ValidationError> checkShipperFreightForwarderExists(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    long shipperCount = parties.stream().filter(f -> f.getPartyRole() == Shipper).count();
    long freightForwarderCount =
        parties.stream().filter(f -> f.getPartyRole() == Forwarder).count();

    if (shipperCount == 0 && freightForwarderCount == 0) {
      errors.add(
          new ValidationError(
              "PV-5", messages.resolveMessage("PV-5", MessageSupport.newELContext())));
    }
    return errors;
  }

  // Rule - 200773 - A Party Identifier (INTTRA Assigned Code, or Registered Customer Alias) must be
  // provided for Shipper or Freight Forwarder
  public List<ValidationError> checkShipperFreightForwarderPartyId(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    BRTransactionParty shipper =
        parties.stream().filter(f -> f.getPartyRole() == Shipper).findFirst().orElse(null);
    BRTransactionParty forwarder =
        parties.stream().filter(f -> f.getPartyRole() == Forwarder).findFirst().orElse(null);
    if (bookingRequestContract.getBookingStateValue() != BookingState.CANCEL) {
      if ((shipper == null
              || ((shipper.getPartyINTTRACompanyId() == null
                      || shipper.getPartyINTTRACompanyId().isEmpty())
                  && (shipper.getPartyAlias() == null || shipper.getPartyAlias().isEmpty())))
          && (forwarder == null
              || ((forwarder.getPartyINTTRACompanyId() == null
                      || forwarder.getPartyINTTRACompanyId().isEmpty())
                  && (forwarder.getPartyAlias() == null || forwarder.getPartyAlias().isEmpty())))) {
        errors.add(
            new ValidationError(
                "PV-10", messages.resolveMessage("PV-10", MessageSupport.newELContext())));
      }
    }

    return errors;
  }

  // check party rules
  public List<ValidationError> checkParties(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();

    for (TransactionParty party : contract.getTransactionParties()) {

      // Rule - 228003 - check party Enumeration
      errors = checkPartyRole(party, errors, acceptedParties());

      // validate party
      errors = validateParty(party, errors, context);

      // validate Contacts
      errors = validateContacts(party, errors);
    }
    return errors;
  }

  // set of accepted party types in Booking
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

  // validate party
  private List<ValidationError> validateParty(
      TransactionParty transactionParty,
      List<ValidationError> errors,
      ValidationContext context) {

    if (transactionParty.getPartyRole() != Booker
        && transactionParty.getPartyRole() != Carrier) {

      // Rule - 215066 - One of Party Identifier (Partner Alias, INTTRA Company ID, DUNS Number,
      // Passthrough Code)
      // or Party Name is required, if the party is present in the transaction.
      errors = checkPartyIdentifierExists(transactionParty, errors);
    }

    // Rule - 200407 - check notification contact exists for MessageRecipient party
    if (transactionParty.getPartyRole() == MessageRecipient) {
      errors = checkMessageRecipientPartyNotificationContact(errors, transactionParty);
    }

    return errors;
  }

  // Rule - 228003 -- validate party Enumeration
  public List<ValidationError> checkPartyRole(
      TransactionParty transactionParty,
      List<ValidationError> errors,
      Set<PartyRole> acceptedPartyRoles) {

    if (!acceptedPartyRoles.contains(transactionParty.getPartyRole())) {
      errors.add(
          new ValidationError(
              "PV-19",
              messages.resolveMessage(
                  "PV-19",
                  MessageSupport.newELContext(
                      "partyRole", transactionParty.getPartyRole().getDescription()))));
    }

    return errors;
  }

  // check party identifiers exists and party name exists
  public List<ValidationError> checkPartyIdentifierExists(
      TransactionParty transactionParty, List<ValidationError> errors) {
    if ((transactionParty.getPartyAlias() == null || transactionParty.getPartyAlias().isEmpty())
        && (transactionParty.getPartyINTTRACompanyId() == null
            || transactionParty.getPartyINTTRACompanyId().isEmpty())
        && (transactionParty.getDunsNumber() == null
            || transactionParty.getDunsNumber().isEmpty())
        && (transactionParty.getPassThroughCode() == null
            || transactionParty.getPassThroughCode().isEmpty())
        && (transactionParty.getPartyName() == null
            || transactionParty.getPartyName().isEmpty())) {
      errors.add(
          new ValidationError(
              "PV-11",
              messages.resolveMessage(
                  "PV-11",
                  MessageSupport.newELContext(
                      "partyRole", transactionParty.getPartyRole().getDescription()))));
    }

    return errors;
  }

  // iterate through contacts and add execute rules
  private List<ValidationError> validateContacts(
      TransactionParty party, List<ValidationError> errors) {
    List<Contact> contacts = party.getContacts();

    if (!contacts.isEmpty()) {
      // Information Contact Validation Rules
      for (Contact contact :
          contacts
              .stream()
              .filter(f -> f.getContactType() == ContactType.InformationContact)
              .collect(Collectors.toList())) {

        // check Contact name exists or not
        errors = checkContactNameExists(errors, contact, party.getPartyRole());

        // at least one email/phone/fax should present is name exists
        errors = checkAnyOneContactExists(errors, contact, party.getPartyRole(), "PV-7");

        // name cannot be empty or only '.'
        errors = checkContactName(errors, contact, party.getPartyRole());

        // check Phone number Rules
        errors = checkPhone(errors, contact.getPhones(), party.getPartyRole(), contact.getName());

        // check Email Address Rules
        errors =
            checkEmail(
                errors, contact.getEmails(), party.getPartyRole(), contact.getName(), "PV-3");

        // check Faxes Rules
        errors = checkFax(errors, contact.getFaxes(), party.getPartyRole(), contact.getName());
      }

      // Notification Contact Validation Rules
      for (Contact contact :
          contacts
              .stream()
              .filter(f -> f.getContactType() == ContactType.NotificationContact)
              .collect(Collectors.toList())) {

        // check email exists or not
        checkAnyOneEmailExists(errors, contact, party.getPartyRole(), "PV-9");

        // check Email Address length is below 512 or not
        errors =
            checkEmail(
                errors, contact.getEmails(), party.getPartyRole(), contact.getName(), "PV-6");
      }
    }
    return errors;
  }

  // Rule - 200133 & 200134
  public List<ValidationError> checkPhone(
      List<ValidationError> errors, List<String> phones, PartyRole partyRole, String name) {
    for (String phoneNumber : phones) {

      // Rule 200133 - Party Information Contact Phone Number length cannot exceed 512 characters.
      if (phoneNumber.length() > 512) {
        errors.add(
            new ValidationError(
                "PV-2",
                messages.resolveMessage(
                    "PV-2",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole.getDescription(),
                        "phoneNumber",
                        phoneNumber,
                        "name",
                        name,
                        "actualLength",
                        phoneNumber.length()))));
      }

      // Rule 200134 - Party Information Contact Phone numbers cannot consist entirely of dots ('.')
      // and spaces
      if (phoneNumber.matches(dotRegex)) {
        errors.add(
            new ValidationError(
                "PV-8",
                messages.resolveMessage(
                    "PV-8",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole.getDescription(),
                        "phoneNumber",
                        phoneNumber,
                        "contactName",
                        name))));
      }
    }
    return errors;
  }

  // Rule - 200135 - Party Information Contact Email Address length cannot exceed 512 characters.
  public List<ValidationError> checkEmail(
      List<ValidationError> errors,
      List<String> emails,
      PartyRole partyRole,
      String name,
      String key) {
    for (String email : emails) {

      // Rule 200135
      if (email.length() > 512) {
        errors.add(
            new ValidationError(
                key,
                messages.resolveMessage(
                    key,
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole.getDescription(),
                        "emailAddress",
                        email,
                        "name",
                        name,
                        "actualLength",
                        email.length()))));
      }
    }
    return errors;
  }

  // Rule - 200138 , 200137
  public List<ValidationError> checkFax(
      List<ValidationError> errors, List<String> faxes, PartyRole partyRole, String name) {
    for (String fax : faxes) {

      // Validation Rule 200137 - Party Information Contact Fax Number length cannot exceed 512
      // characters.
      if (fax.length() > 512) {
        errors.add(
            new ValidationError(
                "PV-4",
                messages.resolveMessage(
                    "PV-4",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole.getDescription(),
                        "faxNumber",
                        fax,
                        "name",
                        name,
                        "actualLength",
                        fax.length()))));
      }

      // Rule 200138 - Party Information Contact Fax numbers cannot consist entirely of dots ('.')
      // and spaces.
      if (fax.matches(dotRegex)) {
        errors.add(
            new ValidationError(
                "PV-21",
                messages.resolveMessage(
                    "PV-21",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole.getDescription(),
                        "fax",
                        fax,
                        "contactName",
                        name))));
      }
    }
    return errors;
  }

  // validation rule - 200132 - At least one of Email, Phone or Fax must be provided for Party
  // Information Contact.
  public List<ValidationError> checkAnyOneContactExists(
      List<ValidationError> errors, Contact contact, PartyRole partyRole, String key) {

    if (contact.getName() != null
        && !contact.getName().isEmpty()
        && contact.getFaxes().size() == 0
        && contact.getEmails().size() == 0
        && contact.getPhones().size() == 0) {
      errors.add(
          new ValidationError(
              key,
              messages.resolveMessage(
                  key,
                  MessageSupport.newELContext(
                      "partyRole", partyRole.getDescription(), "contactName", contact.getName()))));
    }
    return errors;
  }

  // validation rule - 200140 - When Party Notification Contact is provided at least one Email is
  // required per Notification Contact.
  public List<ValidationError> checkAnyOneEmailExists(
      List<ValidationError> errors, Contact contact, PartyRole partyRole, String key) {

    if (contact.getName() != null
        && !contact.getName().isEmpty()
        && contact.getEmails().size() == 0) {
      errors.add(
          new ValidationError(
              key,
              messages.resolveMessage(
                  key,
                  MessageSupport.newELContext(
                      "partyRole", partyRole.getDescription(), "contactName", contact.getName()))));
    }
    return errors;
  }

  // Rule - 200407 - When Message Recipient Party is provided, at least one Notification Contact and
  // Communication Email is required per Notification Contact.
  public List<ValidationError> checkMessageRecipientPartyNotificationContact(
      List<ValidationError> errors, TransactionParty party) {
    if (party.getPartyRole() == MessageRecipient
        && party
            .getContacts()
            .stream()
            .noneMatch(f -> f.getContactType() == ContactType.NotificationContact)) {
      errors.add(
          new ValidationError(
              "PV-15", messages.resolveMessage("PV-15", MessageSupport.newELContext())));
    }

    return errors;
  }

  // Rule - 200131 - Party Information Contact Name cannot consist entirely of dots ('.') and
  // spaces.
  public List<ValidationError> checkContactName(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {
    if (contact.getName().matches(dotRegex)) {
      errors.add(
          new ValidationError(
              "PV-16",
              messages.resolveMessage(
                  "PV-16",
                  MessageSupport.newELContext(
                      "partyRole", partyRole.getDescription(), "contactName", contact.getName()))));
    }
    return errors;
  }

  // Rule -200130 - Party Information Contact Name is required when party information contact
  // details (e.g. Phone, Fax or Email) are provided.
  public List<ValidationError> checkContactNameExists(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {

    if ((contact.getPhones().size() > 0
            || contact.getEmails().size() > 0
            || contact.getFaxes().size() > 0)
        && (contact.getName() == null || contact.getName().isEmpty())) {
      errors.add(
          new ValidationError(
              "PV-20",
              messages.resolveMessage(
                  "PV-20", MessageSupport.newELContext("partyRole", partyRole.getDescription()))));
    }

    return errors;
  }
}
