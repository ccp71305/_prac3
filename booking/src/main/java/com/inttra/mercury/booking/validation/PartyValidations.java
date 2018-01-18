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

  private final String INTTRA_NETWORK_PARTICIPANT_ID = "1000";
  private Integer BOOKER_NETWORK_PARTICIPANT_ID;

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
              && (shipper.getPartyINTTRACompanyId().isEmpty() && shipper.getPartyAlias().isEmpty()))
          || (forwarder != null
              && (forwarder.getPartyINTTRACompanyId().isEmpty()
                  && forwarder.getPartyAlias().isEmpty()))) {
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
    for (BRTransactionParty party : parties) {

      // validate party
      errors = validateParty(party, errors);

      // validate Contacts
      errors = validateContacts(party, errors);
    }
    return errors;
  }

  // validate party
  private List<ValidationError> validateParty(
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {

    // Rule - 221033 -- booker ID validation / alias resolution
    if (brTransactionParty.getPartyRole() != PartyRole.Booker) {
      errors = checkBookerPartyIdentifier(brTransactionParty, errors);
    }

    if (brTransactionParty.getPartyRole() != PartyRole.Booker
        && brTransactionParty.getPartyRole() != PartyRole.Carrier) {

      // Rule - 215066
      errors = checkPartyIdentifierExists(brTransactionParty, errors);

      // Rule - 215067 -- validate other parties  /Alias resolve
      errors = checkOtherPartyInttraCompanyId(brTransactionParty, errors);
    }

    return errors;
  }

  // check party identifiers exists and party name exists
  private List<ValidationError> checkPartyIdentifierExists(
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {
    if (brTransactionParty.getPartyAlias().trim().isEmpty()
        && brTransactionParty.getPartyINTTRACompanyId().trim().isEmpty()
        && brTransactionParty.getDunsNumber().trim().isEmpty()
        && brTransactionParty.getPassThroughCode().trim().isEmpty()
        && brTransactionParty.getPartyName().trim().isEmpty()) {
      errors.add(
          new ValidationError(
              "PV-11", messages.resolveMessage("PV-11", MessageSupport.newELContext())));
    }

    return errors;
  }

  // check carrier party id is valid or not
  private List<ValidationError> checkBookerPartyIdentifier(
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {

    if (!brTransactionParty.getPartyINTTRACompanyId().isEmpty()) {
      try {
        NetworkParticipant networkParticipant =
            networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(
                brTransactionParty.getPartyINTTRACompanyId());

        this.BOOKER_NETWORK_PARTICIPANT_ID = networkParticipant.getId();
      } catch (Exception ex) {
        errors.add(
            new ValidationError(
                "PV-12",
                messages.resolveMessage(
                    "PV-12",
                    MessageSupport.newELContext(
                        "partyId", brTransactionParty.getPartyINTTRACompanyId()))));
      }

    } else {
      try {
        Alias alias =
            networkParticipantServiceClient.getAlias(
                this.INTTRA_NETWORK_PARTICIPANT_ID, brTransactionParty.getPartyAlias());

        this.BOOKER_NETWORK_PARTICIPANT_ID = alias.getRefId();

      } catch (Exception ex) {
        errors.add(
            new ValidationError(
                "PV-12",
                messages.resolveMessage(
                    "PV-12",
                    MessageSupport.newELContext("partyId", brTransactionParty.getPartyAlias()))));
      }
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
      BRTransactionParty brTransactionParty, List<ValidationError> errors) {
    try {
      Alias alias =
          networkParticipantServiceClient.getAlias(
              this.BOOKER_NETWORK_PARTICIPANT_ID.toString(), brTransactionParty.getPartyAlias());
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

        // at least one email/phone/fax should present is name exists
        errors = checkAnyOneContactExists(errors, contact, party.getPartyRole(), "PV-7");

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
        checkAnyOneContactExists(errors, contact, party.getPartyRole(), "PV-9");

        // check Email Address length is below 512 or not
        errors =
            checkEmail(
                errors, contact.getEmails(), party.getPartyRole(), contact.getName(), "PV-6");
      }
    }
    return errors;
  }

  private List<ValidationError> checkPhone(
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

  private List<ValidationError> checkEmail(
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
                        email))));
      }
    }
    return errors;
  }

  private List<ValidationError> checkFax(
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

  // validation rule - 200132 and 200140
  private List<ValidationError> checkAnyOneContactExists(
      List<ValidationError> errors, Contact contact, PartyRole partyRole, String key) {

    if (!contact.getName().isEmpty()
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
}
