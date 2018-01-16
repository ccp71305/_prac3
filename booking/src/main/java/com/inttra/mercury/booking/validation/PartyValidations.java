package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;

import java.awt.print.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PartyValidations {
  private static final MessageSupport messages = new MessageSupport("PartyValidations");

  private BookingDao bookingDao;

  @Inject
  public PartyValidations(BookingDao bookingDao) {
    this.bookingDao = bookingDao;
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

  public List<ValidationError> checkShipperFreightForwarder(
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

  public List<ValidationError> checkContact(Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
    for (BRTransactionParty party : parties) {
      List<Contact> contacts = party.getContacts();

      if (!contacts.isEmpty()) {
        // Information Contact Validation Rules
        for (Contact contact :
            contacts
                .stream()
                .filter(f -> f.getContactType() == ContactType.InformationContact)
                .collect(Collectors.toList())) {

          // at least one email/phone/fax should present is name exists
          errors = checkAnyOneContactExists_200132(errors, contact, party.getPartyRole());

          // check Phone number length is below 512 or not
          errors =
              checkPhoneLength_200133(
                  errors, contact.getPhones(), party.getPartyRole(), contact.getName());

          // check Email Address length is below 512 or not
          errors =
              checkEmailLength_200135(
                  errors, contact.getEmails(), party.getPartyRole(), contact.getName(), "PV-3");

          // check Faxes length is below 512 or not
          errors =
              checkFaxLength(errors, contact.getFaxes(), party.getPartyRole(), contact.getName());
        }

        // Notification Contact Validation Rules
        for (Contact contact :
            contacts
                .stream()
                .filter(f -> f.getContactType() == ContactType.NotificationContact)
                .collect(Collectors.toList())) {

          // check email exists or not
          checkAnyOneContactExists_200140(errors, contact, party.getPartyRole());

          // check Email Address length is below 512 or not
          errors =
              checkEmailLength_200135(
                  errors, contact.getEmails(), party.getPartyRole(), contact.getName(), "PV-6");
        }
      }
    }
    return errors;
  }

  private List<ValidationError> checkPhoneLength_200133(
      List<ValidationError> errors, List<String> phones, PartyRole partyRole, String name) {
    for (String phoneNumber : phones) {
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
      if (name.matches("^[\\.]*$")) {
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

  private List<ValidationError> checkEmailLength_200135(
      List<ValidationError> errors,
      List<String> emails,
      PartyRole partyRole,
      String name,
      String key) {
    for (String email : emails) {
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

  private List<ValidationError> checkFaxLength(
      List<ValidationError> errors, List<String> faxes, PartyRole partyRole, String name) {
    for (String fax : faxes) {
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

  private List<ValidationError> checkAnyOneContactExists_200132(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {

    if (!contact.getName().isEmpty()
        && contact.getFaxes().size() == 0
        && contact.getEmails().size() == 0
        && contact.getPhones().size() == 0) {
      errors.add(
          new ValidationError(
              "PV-7",
              messages.resolveMessage(
                  "PV-7",
                  MessageSupport.newELContext(
                      "partyRole", partyRole, "contactName", contact.getName()))));
    }
    return errors;
  }

  private List<ValidationError> checkAnyOneContactExists_200140(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {

    if (!contact.getName().isEmpty() && contact.getPhones().size() == 0) {
      errors.add(
          new ValidationError(
              "PV-9",
              messages.resolveMessage(
                  "PV-9",
                  MessageSupport.newELContext(
                      "partyRole", partyRole, "contactName", contact.getName()))));
    }
    return errors;
  }
}
