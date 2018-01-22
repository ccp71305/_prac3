package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.util.MessageSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PartyValidations {
  private static final MessageSupport messages = new MessageSupport("PartyValidations");

  private BookingLocator bookingLocator;
  private NetworkParticipantServiceClient networkParticipantServiceClient;

  @Inject
  public PartyValidations(
      BookingLocator bookingLocator,
      NetworkParticipantServiceClient networkParticipantServiceClient) {
    this.bookingLocator = bookingLocator;
    this.networkParticipantServiceClient = networkParticipantServiceClient;
  }

  public List<ValidationError> checkPartyRoleCount(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);
    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();

    // if state is not cancel check all parties
    if (bookingRequestContract.getBookingState() != BookingRequestStateType.BookingCancellation) {
      for (PartyRole partyRole : PartyRole.values()) {
        if (getPartyCount(parties, partyRole) > 1) {
          errors.add(
              new ValidationError(
                  "PV-1",
                  messages.resolveMessage(
                      "PV-1",
                      MessageSupport.newELContext("partyRole", partyRole, "context", context))));
        }
      }
    }

    // if state is cancel, the Rule applies only to booker and carrier
    if (bookingRequestContract.getBookingState() == BookingRequestStateType.BookingCancellation) {
      // check booker occurrence
      if (getPartyCount(parties, PartyRole.Booker) > 1) {
        errors.add(
            new ValidationError(
                "PV-1",
                messages.resolveMessage(
                    "PV-1",
                    MessageSupport.newELContext(
                        "partyRole", PartyRole.Booker, "context", context))));
      }

      // check Carrier occurrence
      if (getPartyCount(parties, PartyRole.Carrier) > 1) {
        errors.add(
            new ValidationError(
                "PV-1",
                messages.resolveMessage(
                    "PV-1",
                    MessageSupport.newELContext(
                        "partyRole", PartyRole.Carrier, "context", context))));
      }
    }

    return errors;
  }

  private long getPartyCount(List<BRTransactionParty> parties, PartyRole partyRole) {
    return parties.stream().filter(p -> p.getPartyRole() == partyRole).count();
  }

  // Rule - 221030
  public List<ValidationError> checkBookerExists(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    if (parties.stream().noneMatch(f -> f.getPartyRole() == PartyRole.Booker)) {
      errors.add(
          new ValidationError(
              "PV-17", messages.resolveMessage("PV-17", MessageSupport.newELContext())));
    }
    return errors;
  }

  // Rule - 215053
  public List<ValidationError> checkCarrierExists(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    if (parties.stream().noneMatch(f -> f.getPartyRole() == PartyRole.Carrier)) {
      errors.add(
          new ValidationError(
              "PV-18", messages.resolveMessage("PV-18", MessageSupport.newELContext())));
    }
    return errors;
  }

  public List<ValidationError> checkShipperFreightForwarderExists(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    long shipperCount = parties.stream().filter(f -> f.getPartyRole() == PartyRole.Shipper).count();
    long freightForwarderCount =
        parties.stream().filter(f -> f.getPartyRole() == PartyRole.Forwarder).count();

    if (bookingRequestContract.getBookingState() != BookingRequestStateType.BookingCancellation
        && shipperCount == 0
        && freightForwarderCount == 0) {
      errors.add(
          new ValidationError(
              "PV-5", messages.resolveMessage("PV-5", MessageSupport.newELContext())));
    }
    return errors;
  }

  // Rule - 200773
  public List<ValidationError> checkShipperFreightForwarderPartyId(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);

    List<BRTransactionParty> parties = bookingRequestContract.getPartyList();
    BRTransactionParty shipper =
        parties
            .stream()
            .filter(f -> f.getPartyRole() == PartyRole.Shipper)
            .findFirst()
            .orElse(null);
    BRTransactionParty forwarder =
        parties
            .stream()
            .filter(f -> f.getPartyRole() == PartyRole.Forwarder)
            .findFirst()
            .orElse(null);
    if (bookingRequestContract.getBookingState() != BookingRequestStateType.BookingCancellation) {
      if ((shipper != null
              && ((shipper.getPartyINTTRACompanyId() == null
                  || shipper.getPartyINTTRACompanyId().isEmpty()
                      && (shipper.getPartyAlias() == null || shipper.getPartyAlias().isEmpty())))
          || (forwarder != null
              && ((forwarder.getPartyINTTRACompanyId() == null
                      || forwarder.getPartyINTTRACompanyId().isEmpty())
                  && (forwarder.getPartyAlias() == null
                      || forwarder.getPartyAlias().isEmpty()))))) {
        errors.add(
            new ValidationError(
                "PV-10", messages.resolveMessage("PV-10", MessageSupport.newELContext())));
      }
    }

    return errors;
  }

  public List<ValidationError> checkParties(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();

    List<PartyRole> acceptedPartyRoles = new ArrayList<>();
    acceptedPartyRoles.add(PartyRole.Carrier);
    acceptedPartyRoles.add(PartyRole.Consignee);
    acceptedPartyRoles.add(PartyRole.Shipper);
    acceptedPartyRoles.add(PartyRole.ContractParty);
    acceptedPartyRoles.add(PartyRole.FreightPayer);
    acceptedPartyRoles.add(PartyRole.Forwarder);
    acceptedPartyRoles.add(PartyRole.MessageRecipient);
    acceptedPartyRoles.add(PartyRole.MainNotifyParty);
    acceptedPartyRoles.add(PartyRole.FirstAdditionalNotifyParty);
    acceptedPartyRoles.add(PartyRole.SecondAdditionalNotifyParty);
    acceptedPartyRoles.add(PartyRole.Booker);

    for (BRTransactionParty party : parties) {

      // check party Enumeration
      errors = checkPartyRole(party, errors, acceptedPartyRoles);

      // validate party
      errors = validateParty(party, errors, context);

      // validate Contacts
      errors = validateContacts(party, errors);
    }
    return errors;
  }

  // validate party
  private List<ValidationError> validateParty(
      BRTransactionParty brTransactionParty,
      List<ValidationError> errors,
      ValidationContext context) {

    if (brTransactionParty.getPartyRole() != PartyRole.Booker
        && brTransactionParty.getPartyRole() != PartyRole.Carrier) {

      // Rule - 215066
      errors = checkPartyIdentifierExists(brTransactionParty, errors);

      // Rule - 215067 -- validate other parties INTTRA company id
      if (brTransactionParty.getPartyINTTRACompanyId() != null
          && !brTransactionParty.getPartyINTTRACompanyId().isEmpty()) {
        errors = checkOtherPartyInttraCompanyId(brTransactionParty, errors);
      }

      // Rule - 221037 -- validate other parties  /Alias resolve
      if (brTransactionParty.getPartyAlias() != null
          && !brTransactionParty.getPartyAlias().isEmpty()) {
        errors = checkOtherPartyAlias(brTransactionParty, errors, context);
      }
    }

    // Rule - 200407 - check notification contact exists for MessageRecipient party
    if (brTransactionParty.getPartyRole() == PartyRole.MessageRecipient) {
      errors = checkMessageRecipientPartyNotificationContact(errors, brTransactionParty);
    }

    return errors;
  }

  // Rule - 228003 -- validate party Enumeration
  public List<ValidationError> checkPartyRole(
      BRTransactionParty brTransactionParty,
      List<ValidationError> errors,
      List<PartyRole> acceptedPartyRoles) {

    if (!acceptedPartyRoles.contains(brTransactionParty.getPartyRole())) {
      errors.add(
          new ValidationError(
              "PV-19",
              messages.resolveMessage(
                  "PV-19",
                  MessageSupport.newELContext("partyRole", brTransactionParty.getPartyRole()))));
    }

    return errors;
  }

  // check party identifiers exists and party name exists
  public List<ValidationError> checkPartyIdentifierExists(
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {
    if ((brTransactionParty.getPartyAlias() == null || brTransactionParty.getPartyAlias().isEmpty())
        && (brTransactionParty.getPartyINTTRACompanyId() == null
            || brTransactionParty.getPartyINTTRACompanyId().isEmpty())
        && (brTransactionParty.getDunsNumber() == null
            || brTransactionParty.getDunsNumber().isEmpty())
        && (brTransactionParty.getPassThroughCode() == null
            || brTransactionParty.getPassThroughCode().isEmpty())
        && (brTransactionParty.getPartyName() == null
            || brTransactionParty.getPartyName().isEmpty())) {
      errors.add(
          new ValidationError(
              "PV-11", messages.resolveMessage("PV-11", MessageSupport.newELContext())));
    }

    return errors;
  }

  // validate Party INTTRA company id  and resolve to network participant ID
  // other than booker and carrier
  private List<ValidationError> checkOtherPartyInttraCompanyId(
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {
    try {
      NetworkParticipant networkParticipant =
          networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(
              brTransactionParty.getPartyINTTRACompanyId());
    } catch (Exception ex) {
      errors.add(
          new ValidationError(
              "PV-14",
              messages.resolveMessage(
                  "PV-14",
                  MessageSupport.newELContext(
                      "partyRole",
                      brTransactionParty.getPartyRole(),
                      "partyId",
                      brTransactionParty.getPartyINTTRACompanyId()))));
    }
    return errors;
  }

  // validate Party Alias and resolve to network participant ID
  // other than booker and carrier
  private List<ValidationError> checkOtherPartyAlias(
      BRTransactionParty brTransactionParty,
      List<ValidationError> errors,
      ValidationContext context) {
    try {
      Alias alias =
          networkParticipantServiceClient.getAlias(
              context.getBooker().getPartyId(), brTransactionParty.getPartyAlias());
    } catch (Exception ex) {
      errors.add(
          new ValidationError(
              "PV-13",
              messages.resolveMessage(
                  "PV-13",
                  MessageSupport.newELContext(
                      "partyRole",
                      brTransactionParty.getPartyRole(),
                      "partyId",
                      brTransactionParty.getPartyAlias()))));
    }
    return errors;
  }

  // iterate through contacts and add execute rules
  private List<ValidationError> validateContacts(
      BRTransactionParty party, List<ValidationError> errors) {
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

      // Rule 200133
      if (phoneNumber.length() > 512) {
        errors.add(
            new ValidationError(
                "PV-2",
                messages.resolveMessage(
                    "PV-2",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole,
                        "phoneNumber",
                        phoneNumber,
                        "name",
                        name,
                        "actualLength",
                        phoneNumber.length()))));
      }

      // Rule 200134
      if (phoneNumber.matches("^[\\.]*$")) {
        errors.add(
            new ValidationError(
                "PV-8",
                messages.resolveMessage(
                    "PV-8",
                    MessageSupport.newELContext(
                        "partyRole", partyRole, "phoneNumber", phoneNumber, "contactName", name))));
      }
    }
    return errors;
  }

  // Rule - 200135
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
                        partyRole,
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

      // Validation Rule 200137
      if (fax.length() > 512) {
        errors.add(
            new ValidationError(
                "PV-4",
                messages.resolveMessage(
                    "PV-4",
                    MessageSupport.newELContext(
                        "partyRole",
                        partyRole,
                        "faxNumber",
                        fax,
                        "name",
                        name,
                        "actualLength",
                        fax.length()))));
      }
    }
    return errors;
  }

  // validation rule - 200132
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
                      "partyRole", partyRole, "contactName", contact.getName()))));
    }
    return errors;
  }

  // validation rule - 200140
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
                      "partyRole", partyRole, "contactName", contact.getName()))));
    }
    return errors;
  }

  // Rule - 200407
  public List<ValidationError> checkMessageRecipientPartyNotificationContact(
      List<ValidationError> errors, BRTransactionParty party) {
    if (party.getPartyRole() == PartyRole.MessageRecipient
        && party
            .getContacts()
            .stream().noneMatch(f -> f.getContactType() == ContactType.NotificationContact)) {
      errors.add(
          new ValidationError(
              "PV-15", messages.resolveMessage("PV-15", MessageSupport.newELContext())));
    }

    return errors;
  }

  // Rule - 200131
  public List<ValidationError> checkContactName(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {
    if (contact.getName().matches("^[\\.]*$")) {
      errors.add(
          new ValidationError(
              "PV-16",
              messages.resolveMessage(
                  "PV-16",
                  MessageSupport.newELContext(
                      "partyRole", partyRole, "contactName", contact.getName()))));
    }
    return errors;
  }

  // Rule -200130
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
                  "PV-20", MessageSupport.newELContext("partyRole", partyRole))));
    }

    return errors;
  }
}
