package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.exceptions.ResolutionException;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Singleton;
import org.apache.commons.lang.StringUtils;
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

@Singleton
public class PartyValidations {
  public static final String ERROR_215054 = "215054";
  public static final String ERROR_221030 = "221030";
  public static final String ERROR_221032 = "221032";
  public static final String ERROR_200771 = "200771";
  public static final String ERROR_200773 = "200773";
  public static final String ERROR_228003 = "228003";
  public static final String ERROR_215066 = "215066";
  public static final String ERROR_200407 = "200407";
  public static final String ERROR_200133 = "200133";
  public static final String ERROR_200134 = "200134";
  public static final String ERROR_200137 = "200137";
  public static final String ERROR_200138 = "200138";
  public static final String ERROR_200131 = "200131";
  public static final String ERROR_200130 = "200130";
  public static final String ERROR_200132 = "200132";
  public static final String ERROR_200135 = "200135";
  public static final String ERROR_200140 = "200140";
  public static final String ERROR_200143 = "200143";
  public static final String ERROR_221033 = "221033";
  public static final String ERROR_221037 = "221037";
  public static final String ERROR_215067 = "215067";
  public static final String ERROR_221036 = "221036";
  public static final String ERROR_215053 = "215053";
  public static final String ERROR_224099 = "224099";
  public static final String ERROR_224101 = "224101";
  public static final String ERROR_214002 = "214002";
  public static final String ERROR_221039 = "221039";
  public static final String ERROR_228008 = "228008";
  public static final String ERROR_200664 = "200664";
    public static final int MAX_CONTACT_COMM_COUNT = 9;

  private static final MessageSupport messages = new MessageSupport("PartyValidations");

  private final String dotRegex = "^[\\.]*$"; // checks if only '.' and spaces.

    private static final List<PaymentTermType> freightTypeAcceptedList = Arrays.asList(PaymentTermType.PayableElsewhere, PaymentTermType.Prepaid, PaymentTermType.Collect);
    private static final Set<PartyRole> haulagePartyRoleSet = CollectionSupport.set(PartyRole.EmptyPickUp,
        PartyRole.IntermediateStopOff, PartyRole.ReeferSubcontractor, PartyRole.ShipFrom, PartyRole.ShipTo);

  public List<ValidationError> checkPartyIdAlias(BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<Party> resolvedParties =
        context
            .getResolvedParties()
            .values()
            .stream()
            .filter(p -> p.getPartyId() == null)
            .collect(Collectors.toList());
    if (resolvedParties != null && resolvedParties.size() > 0) {
      List<TransactionParty> transactionParties = contract.getTransactionParties();
      for (Party party : resolvedParties) {
        errors.add(
            constructResolutionsErrors(
                Objects.requireNonNull(
                    transactionParties
                        .stream()
                        .filter(f -> f.calcPartyRole() == party.calcPartyRole())
                        .findFirst()
                        .orElse(null))));
      }
    }
    return errors;
  }

  public List<ValidationError> checkForCharges(BookingRequestContract bookingRequestContract, ValidationContext validationContext) {

      List<ValidationError> validationErrorList = new ArrayList<>();
      // check for Freight term
      bookingRequestContract.getTransactionParties().forEach(party ->{
          if(party != null && party.getCharges() != null && !party.getCharges().isEmpty()) {
              party.getCharges().stream().forEach(charge -> {
                  if(!freightTypeAcceptedList.contains(charge.getPaymentTerm())) {
                      validationErrorList.add(ValidationError.builder(messages, ERROR_214002).build());
                  }
              });
          }
      });

      // check for ChargeType
      List<ChargeType> chargeTypeList = bookingRequestContract.getTransactionParties().stream()
          .map(TransactionParty::getCharges).flatMap(List::stream).map(Charge::getChargeType)
          .collect(Collectors.toList());
      Arrays.asList(ChargeType.values()).forEach(chargeType -> {
          if(Collections.frequency(chargeTypeList, chargeType) > 1) {
              validationErrorList.add(ValidationError.builder(messages, ERROR_221039)
                  .identifierValue(chargeType.getDescription()).build());
          }
      });

      return validationErrorList;
  }

  public List<ValidationError> checkForHaulageParties(Contract contract, ValidationContext context) {
      List<ValidationError> validationErrorList = new ArrayList<>();
      contract.calcEquipment().forEach(equipment -> {
          if (equipment != null && equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
              equipment.getHaulage().getPoints().stream().filter(Objects::nonNull).forEach(haulagePoint -> {
                if(haulagePoint != null && haulagePoint.getHaulageParty() != null) {
                    List<ValidationError> errors = new ArrayList<>();

                    // 200664 -- At least one of Email, Phone or Fax must be provided for Equipment Contact.
                    TransactionParty transactionParty = haulagePoint.getHaulageParty();
                    if(haulagePartyRoleSet.contains(transactionParty.calcPartyRole()) &&
                        transactionParty.getContacts() != null && !transactionParty.getContacts().isEmpty()) {
                        for (Contact equipmentContact : transactionParty.getContacts().stream()
                            .filter(Objects::nonNull).filter(c -> ContactType.EquipmentContact.equals(c.getContactType()))
                            .collect(Collectors.toList())) {
                            errors = checkAnyOneContactExists(errors, equipmentContact, transactionParty.calcPartyRole(), ERROR_200664);

                        }
                    }

                    //215066=${partyRole} must at least have either Party Identifier or Party Name.
                    errors = checkPartyIdentifierExists(transactionParty, errors);
                    validationErrorList.addAll(errors);
                }
              });

          }
      });

      return validationErrorList;
  }


  private ValidationError constructResolutionsErrors(TransactionParty contractParty) {

    if (StringUtils.isNotBlank(contractParty.getPartyId())) {
      return ValidationError.builder(messages, ERROR_215067)
          .partyRole(contractParty.calcPartyRole().getDescription())
          .partyId(contractParty.getPartyId())
          .build();

    } else if (StringUtils.isNotBlank(contractParty.getPartyAlias())) {
      if (contractParty.calcPartyRole() == Carrier) {
        return ValidationError.builder(messages, ERROR_221036)
            .partyRole(contractParty.calcPartyRole().getDescription())
            .partyAlias(contractParty.getPartyAlias())
            .build();
      } else {
        return ValidationError.builder(messages, ERROR_221037)
            .partyRole(contractParty.calcPartyRole().getDescription())
            .partyAlias(contractParty.getPartyAlias())
            .build();
      }
    }
    return null;
  }

  // Rule - 215054 - Only one occurrence of the following PartyTypes is allowed per transaction
  public List<ValidationError> checkPartyRoleCountForRequestAmend(
      BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<PartyRole> partyRoleWithMoreOccurances = getPartyRolesWithMoreOccurances(contract);
    for (PartyRole partyRole : partyRoleWithMoreOccurances) {
      errors.add(
          ValidationError.builder(messages, ERROR_215054)
              .partyRole(partyRole.getDescription())
              .build());
    }

    return errors;
  }

  // Rule - 215054 - Only one occurrence of the following PartyTypes is allowed per transaction
  public List<ValidationError> checkPartyRoleCountForCancel(
      CancelMessage contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    List<PartyRole> partyRoleWithMoreOccurances = getPartyRolesWithMoreOccurances(contract);

    // if state is not cancel check all parties
    // if state is cancel, the Rule applies only to booker and carrier
    if (contract.getBookingStateValue() == BookingState.CANCEL) {
      partyRoleWithMoreOccurances =
          partyRoleWithMoreOccurances
              .stream()
              .filter(partyRole -> ((partyRole == Booker) || (partyRole == Carrier)))
              .collect(Collectors.toList());
    }

    for (PartyRole partyRole : partyRoleWithMoreOccurances) {
      errors.add(
          ValidationError.builder(messages, ERROR_215054)
              .partyRole(partyRole.getDescription())
              .build());
    }

    return errors;
  }

  public List<ValidationError> checkPartyIdAliasForCancel(
      CancelMessage contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    Optional<TransactionParty> resolvedParties =
        context
            .getResolvedParties()
            .values()
            .stream()
            .filter(p -> p.getPartyId() == null && p.calcPartyRole() == Carrier)
            .findFirst();

    if (resolvedParties.isPresent()) {
      Optional<TransactionParty> transactionParty =
          contract
              .getTransactionParties()
              .stream()
              .filter(f -> f.calcPartyRole() == Carrier)
              .findFirst();
      errors.add(constructResolutionsErrors(transactionParty.get()));
    }
    return errors;
  }

  private List<PartyRole> getPartyRolesWithMoreOccurances(Contract contract) {
    List<PartyRole> partyRoleList =
        contract
            .getTransactionParties()
            .stream()
            .map(party -> party.calcPartyRole())
            .collect(Collectors.toList());

    return partyRoleList
        .stream()
        .filter(i -> Collections.frequency(partyRoleList, i) > 1)
        .distinct()
        .collect(Collectors.toList());
  }

  // Rule - 221033 -- Booker  mandatory check
  public List<ValidationError> checkBookerExists(BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    if(context.getBooker() == null) {
      errors.add(ValidationError.builder(messages, ERROR_221033).build());
    }
    return errors;
  }

  // Rule - 221032 - carrier mandatory check
  public List<ValidationError> checkCarrierExists(BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();
    if(context.getCarrier() == null) {
      errors.add(ValidationError.builder(messages, ERROR_221032).build());
    }
    return errors;
  }

  // Rule - 200771 - Either Shipper or Freight Forwarder must be provided
  public List<ValidationError> checkShipperFreightForwarderExists(
      BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();

    List<TransactionParty> parties = contract.getTransactionParties();
    long shipperCount = parties.stream().filter(f -> f.calcPartyRole() == Shipper).count();
    long freightForwarderCount =
        parties.stream().filter(f -> f.calcPartyRole() == Forwarder).count();

    if (shipperCount == 0 && freightForwarderCount == 0) {
      errors.add(ValidationError.builder(messages, ERROR_200771).build());
    }
    return errors;
  }

  // Rule - 200773 - A Party Identifier (INTTRA Assigned Code, or Registered Customer Alias) must be
  // provided for Shipper or Freight Forwarder
  public List<ValidationError> checkShipperFreightForwarderPartyId(
      BookingRequestContract contract, ValidationContext context) {
    List<ValidationError> errors = new ArrayList<>();

    List<TransactionParty> parties = contract.getTransactionParties();
    TransactionParty shipper =
        parties.stream().filter(f -> f.calcPartyRole() == Shipper).findFirst().orElse(null);
    TransactionParty forwarder =
        parties.stream().filter(f -> f.calcPartyRole() == Forwarder).findFirst().orElse(null);

    if (!(shipper == null && forwarder == null)) {

      if (shipper != null && forwarder == null) {
        if (StringUtils.isBlank(shipper.getPartyId())
            && StringUtils.isBlank(shipper.getPartyAlias())) {
          errors.add(ValidationError.builder(messages, ERROR_200773).build());
          return errors;
        }
      }

      if (forwarder != null && shipper == null) {
        if (StringUtils.isBlank(forwarder.getPartyId())
            && StringUtils.isBlank(forwarder.getPartyAlias())) {
          errors.add(ValidationError.builder(messages, ERROR_200773).build());
          return errors;
        }
      }

      if (forwarder != null && shipper != null) {
        if (StringUtils.isBlank(shipper.getPartyId())
            && StringUtils.isBlank(shipper.getPartyAlias())
            && StringUtils.isBlank(forwarder.getPartyId())
            && StringUtils.isBlank(forwarder.getPartyAlias())) {
          errors.add(ValidationError.builder(messages, ERROR_200773).build());
          return errors;
        }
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
      TransactionParty transactionParty, List<ValidationError> errors, ValidationContext context) {

    if (transactionParty.calcPartyRole() != Booker && transactionParty.calcPartyRole() != Carrier) {

      // Rule - 215066 - One of Party Identifier (Partner Alias, INTTRA Company ID, DUNS Number,
      // Passthrough Code)
      // or Party Name is required, if the party is present in the transaction.
      errors = checkPartyIdentifierExists(transactionParty, errors);
    }

    // Rule - 200407 - check notification contact exists for MessageRecipient party
    if (transactionParty.calcPartyRole() == MessageRecipient) {
      errors = checkMessageRecipientPartyNotificationContact(errors, transactionParty);
    }

    return errors;
  }

  // Rule - 228003 -- validate party Enumeration
  public List<ValidationError> checkPartyRole(
      TransactionParty transactionParty,
      List<ValidationError> errors,
      Set<PartyRole> acceptedPartyRoles) {

    if (!acceptedPartyRoles.contains(transactionParty.calcPartyRole())) {
      errors.add(
          ValidationError.builder(messages, ERROR_228003)
              .partyRole(transactionParty.calcPartyRole().getDescription())
              .build());
    }

    return errors;
  }

  // check party identifiers exists and party name exists
  public List<ValidationError> checkPartyIdentifierExists(TransactionParty transactionParty, List<ValidationError> errors) {

    if ((transactionParty.getPartyAlias() == null || transactionParty.getPartyAlias().isEmpty())
        && (transactionParty.getPartyINTTRACompanyId() == null
            || transactionParty.getPartyINTTRACompanyId().isEmpty())
        && (transactionParty.getDunsNumber() == null || transactionParty.getDunsNumber().isEmpty())
        && (transactionParty.getPassThroughCode() == null
            || transactionParty.getPassThroughCode().isEmpty())
        && (transactionParty.getPartyName() == null || transactionParty.getPartyName().isEmpty())) {

        errors.add(ValidationError.builder(messages, ERROR_215066)
                .partyRole(transactionParty.calcPartyRole().getDescription())
                .build());
    }

    return errors;
  }

  // iterate through contacts and add execute rules
  private List<ValidationError> validateContacts(
      TransactionParty party, List<ValidationError> errors) {
    List<Contact> contacts = party.getContacts();

    if (contacts != null && !contacts.isEmpty()) {
      // Information Contact Validation Rules
      for (Contact contact :
          contacts
              .stream()
              .filter(f -> f.getContactType() == ContactType.InformationContact)
              .collect(Collectors.toList())) {

        // check Contact name exists or not
        errors = checkContactNameExists(errors, contact, party.calcPartyRole());

        // at least one email/phone/fax should present is name exists
        errors = checkAnyOneContactExists(errors, contact, party.calcPartyRole(), ERROR_200132);

        // name cannot be empty or only '.'
        errors = checkContactName(errors, contact, party.calcPartyRole());

        // check Phone number Rules
        errors = checkPhone(errors, contact.getPhones(), party.calcPartyRole(), contact.getName());

        // check Faxes Rules
        errors = checkFax(errors, contact.getFaxes(), party.calcPartyRole(), contact.getName());
      }

      // Notification Contact Validation Rules
      for (Contact contact :
          contacts
              .stream()
              .filter(f -> f.getContactType() == ContactType.NotificationContact)
              .collect(Collectors.toList())) {

        // check email exists or not
        checkAnyOneEmailExists(errors, contact, party.calcPartyRole(), ERROR_200140);

      }
    }
    return errors;
  }

  // Rule - 200133 & 200134
  public List<ValidationError> checkPhone(
      List<ValidationError> errors, List<String> phones, PartyRole partyRole, String name) {
    for (String phoneNumber : phones) {

      // Rule 200134 - Party Information Contact Phone numbers cannot consist entirely of dots ('.')
      // and spaces
      if (phoneNumber.matches(dotRegex)) {
        errors.add(
            ValidationError.builder(messages, ERROR_200134)
                .partyRole(partyRole.getDescription())
                .phoneNumber(phoneNumber)
                .contactName(name)
                .build());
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
            ValidationError.builder(messages, key)
                .partyRole(partyRole.getDescription())
                .emailAddress(email)
                .name(name)
                .actualLength(email.length())
                .build());
      }
    }
    return errors;
  }

  // Rule - 200138 , 200137
  public List<ValidationError> checkFax(
      List<ValidationError> errors, List<String> faxes, PartyRole partyRole, String name) {
    for (String fax : faxes) {

      // Rule 200138 - Party Information Contact Fax numbers cannot consist entirely of dots ('.')
      // and spaces.
      if (fax.matches(dotRegex)) {
        errors.add(
            ValidationError.builder(messages, ERROR_200138)
                .partyRole(partyRole.getDescription())
                .faxNumber(fax)
                .contactName(name)
                .build());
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
        && (contact.getFaxes() == null || contact.getFaxes().size() == 0)
        && (contact.getEmails() == null || contact.getEmails().size() == 0)
        && (contact.getPhones() == null ||contact.getPhones().size() == 0)) {
      errors.add(
          ValidationError.builder(messages, key)
              .partyRole(partyRole.getDescription())
              .contactName(contact.getName())
              .build());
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
          ValidationError.builder(messages, key)
              .partyRole(partyRole.getDescription())
              .contactName(contact.getName())
              .build());
    }
    return errors;
  }

  // Rule - 200407 - When Message Recipient Party is provided, at least one Notification Contact and
  // Communication Email is required per Notification Contact.
  public List<ValidationError> checkMessageRecipientPartyNotificationContact(
      List<ValidationError> errors, TransactionParty party) {
    if (party.calcPartyRole() == MessageRecipient
        && party
            .getContacts()
            .stream()
            .noneMatch(f -> f.getContactType() == ContactType.NotificationContact)) {
      errors.add(ValidationError.builder(messages, ERROR_200407).build());
    }

    return errors;
  }

  // Rule - 200131 - Party Information Contact Name cannot consist entirely of dots ('.') and
  // spaces.
  public List<ValidationError> checkContactName(
      List<ValidationError> errors, Contact contact, PartyRole partyRole) {
    if (contact.getName().matches(dotRegex)) {
      errors.add(
          ValidationError.builder(messages, ERROR_200131)
              .partyRole(partyRole.getDescription())
              .contactName(contact.getName())
              .build());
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
          ValidationError.builder(messages, ERROR_200130)
              .partyRole(partyRole.getDescription())
              .build());
    }

    return errors;
  }

  public void verifyBooker(Party bookerParty, Party resolvedParty, BookingState bookingState){
      String message = "";
      if(!bookingState.isCarrierStatus()) {
          if (bookerParty == null) {
              message = ValidationError.builder(messages, ERROR_221030).build().calcDefaultMessage();
              throw new ResolutionException(PartyValidations.ERROR_221030, message);
          }
          if (Strings.isNullOrEmpty(bookerParty.getPartyId()) && Strings.isNullOrEmpty(bookerParty.getPartyAlias())) {
              message = ValidationError.builder(messages, ERROR_221033).build().calcDefaultMessage();
              throw new ResolutionException(ERROR_221030, message);
          }
          if (resolvedParty == null) {
              if (!Strings.isNullOrEmpty(bookerParty.getPartyId())) {
                  message = ValidationError.builder(messages, ERROR_215067)
                      .partyId(bookerParty.getPartyId())
                      .partyRole(Booker.toString()).build().calcDefaultMessage();
                  throw new ResolutionException(ERROR_215067, message);
              } else if (!Strings.isNullOrEmpty(bookerParty.getPartyAlias())) {
                  message = ValidationError.builder(messages, ERROR_221037)
                      .partyAlias(bookerParty.getPartyAlias())
                      .partyRole(Booker.toString())
                      .build().calcDefaultMessage();
                  throw new ResolutionException(ERROR_221037, message);
              }
          }
      }
  }

  public void verifyCarrier(Party carrierParty, Party resolvedParty, BookingState bookingState){
      String message = "";
      if(carrierParty == null){
          message = ValidationError.builder(messages,ERROR_215053).build().calcDefaultMessage();
          throw new ResolutionException(PartyValidations.ERROR_215053, message);
      }
      if(bookingState.isCarrierStatus()) {
          if (Strings.isNullOrEmpty(carrierParty.getPartyId()) && Strings.isNullOrEmpty(carrierParty.getPartyAlias())) {
              message = ValidationError.builder(messages, ERROR_224099).build().calcDefaultMessage();
              throw new ResolutionException(ERROR_224099, message);
          }
          if (resolvedParty == null || resolvedParty.getPartyId() == null) {
              if (!Strings.isNullOrEmpty(carrierParty.getPartyId())) {
                  message = ValidationError.builder(messages, ERROR_215067)
                      .partyId(carrierParty.getPartyId())
                      .partyRole(Carrier.toString()).build().calcDefaultMessage();
                  throw new ResolutionException(ERROR_215067, message);
              } else if (!Strings.isNullOrEmpty(carrierParty.getPartyAlias())) {
                  message = ValidationError.builder(messages, ERROR_224101)
                      .partyAlias(carrierParty.getPartyAlias())
                      .partyRole(Carrier.toString())
                      .build().calcDefaultMessage();
                  throw new ResolutionException(ERROR_224101, message);
              }
          }
      }
  }

  public List<ValidationError> checkForContactMaxOccurance(Contract contract, ValidationContext validationContext) {
      List<ValidationError> errorList = new ArrayList<>();
      if(contract != null && contract.getTransactionParties() != null) {
        contract.getTransactionParties().stream().filter(Objects::nonNull).forEach(transactionParty -> {
            transactionParty.getContacts().stream().filter(Objects::nonNull).forEach(contact -> {
                int commsCount = (contact.getEmails() != null ? contact.getEmails().size(): 0) +
                    (contact.getPhones() != null ? contact.getPhones().size(): 0)  +
                    (contact.getFaxes() != null ? contact.getFaxes().size(): 0);
                if(commsCount > MAX_CONTACT_COMM_COUNT) {
                    errorList.add(ValidationError.builder(messages, ERROR_228008)
                        .partyRole(transactionParty.calcPartyRole().getDescription())
                        .actualLength(commsCount).build());
                }
            });

        });
      }
      return errorList;
  }
}
