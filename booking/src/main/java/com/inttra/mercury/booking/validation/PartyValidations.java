package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;

import java.awt.print.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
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
    List<ValidationError> errors = new ArrayList<ValidationError>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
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
    return errors;
  }

  private long getPartyCount(List<BRTransactionParty> parties, PartyRole partyRole) {
    return parties.stream().filter(p -> p.getPartyRole() == partyRole).count();
  }

  public List<ValidationError> checkInformationContactPhoneLength(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<ValidationError>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
    for (BRTransactionParty party : parties) {
      List<Contact> contacts = party.getContacts();
      if (!contacts.isEmpty()) {
        for (Contact contact :
            contacts
                .stream()
                .filter(f -> f.getContactType() == ContactType.InformationContact)
                .collect(Collectors.toList())) {
          for (String phoneNumber : contact.getPhones()) {
            if (phoneNumber.length() > 512) {
              errors.add(
                  new ValidationError(
                      "PV-2",
                      messages.resolveMessage(
                          "PV-2",
                          MessageSupport.newELContext(
                              "partyRole",
                              party.getPartyRole(),
                              "phoneNumber",
                              phoneNumber,
                              "name",
                              contact.getName(),
                              "actualLength",
                              phoneNumber.length()))));
            }
          }
        }
      }
    }
    return errors;
  }

  public List<ValidationError> checkNotificationContactEmailLength(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
    for (BRTransactionParty party : parties) {
      List<Contact> contacts = party.getContacts();
      if (!contacts.isEmpty()) {
        for (Contact contact :
            contacts
                .stream()
                .filter(f -> f.getContactType() == ContactType.NotificationContact)
                .collect(Collectors.toList())) {
          for (String emailAddress : contact.getEmails()) {
            if (emailAddress.length() > 512) {
              errors.add(
                  new ValidationError(
                      "PV-3",
                      messages.resolveMessage(
                          "PV-3",
                          MessageSupport.newELContext(
                              "partyRole",
                              party.getPartyRole(),
                              "emailAddress",
                              emailAddress,
                              "name",
                              contact.getName(),
                              "actualLength",
                              emailAddress.length()))));
            }
          }
        }
      }
    }
    return errors;
  }

  public List<ValidationError> checkInformationContactFaxLength(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
    for (BRTransactionParty party : parties) {
      List<Contact> contacts = party.getContacts();
      if (!contacts.isEmpty()) {
        for (Contact contact :
            contacts
                .stream()
                .filter(f -> f.getContactType() == ContactType.InformationContact)
                .collect(Collectors.toList())) {
          for (String faxNumber : contact.getFaxes()) {
            if (faxNumber.length() > 512) {
              errors.add(
                  new ValidationError(
                      "PV-4",
                      messages.resolveMessage(
                          "PV-4",
                          MessageSupport.newELContext(
                              "partyRole",
                              party.getPartyRole(),
                              "faxNumber",
                              faxNumber,
                              "name",
                              contact.getName(),
                              "actualLength",
                              faxNumber.length()))));
            }
          }
        }
      }
    }
    return errors;
  }

    public List<ValidationError> checkInformationContactEmailLength(
            Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
        for (BRTransactionParty party : parties) {
            List<Contact> contacts = party.getContacts();
            if (!contacts.isEmpty()) {
                for (Contact contact :
                        contacts
                                .stream()
                                .filter(f -> f.getContactType() == ContactType.InformationContact)
                                .collect(Collectors.toList())) {
                    for (String emailAddress : contact.getEmails()) {
                        if (emailAddress.length() > 512) {
                            errors.add(
                                    new ValidationError(
                                            "PV-3",
                                            messages.resolveMessage(
                                                    "PV-3",
                                                    MessageSupport.newELContext(
                                                            "partyRole",
                                                            party.getPartyRole(),
                                                            "emailAddress",
                                                            emailAddress,
                                                            "name",
                                                            contact.getName(),
                                                            "actualLength",
                                                            emailAddress.length()))));
                        }
                    }
                }
            }
        }
        return errors;
    }

  public List<ValidationError> checkShipperFreightForwarder(
      Contract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<BRTransactionParty> parties = ((BookingRequestContract) contract).getPartyList();
    long shipperCount = parties.stream().filter(f -> f.getPartyRole() == PartyRole.Shipper).count();
    long freightForwarderCount =
        parties.stream().filter(f -> f.getPartyRole() == PartyRole.Forwarder).count();
    if (shipperCount == 0 && freightForwarderCount == 0) {
      errors.add(
          new ValidationError(
              "PV-5", messages.resolveMessage("PV-5", MessageSupport.newELContext())));
    }
    return errors;
  }
}
