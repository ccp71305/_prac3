package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.common.validation.CommonHeaderValidation;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Singleton;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.BookingOffice;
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
    private static final String ERROR_215066 = "215066";
    private static final String ERROR_224102 = "224102";
    private static final String ERROR_215067 = "215067";
    private static final String ERROR_200140 = "200140";
    private static final String ERROR_200407 = "200407";

    private static final Set<PartyRole> validSet_ERROR_215066 = new HashSet<>
            (Arrays.asList(Consignee,
                    Shipper,
                    ContractParty,
                    FreightPayer,
                    Forwarder,
                    MessageRecipient,
                    MainNotifyParty,
                    FirstAdditionalNotifyParty,
                    SecondAdditionalNotifyParty));

    private static final Set<PartyRole> validSet_ERROR_224102_AND_ERROR_215067 = new HashSet<>
            (Arrays.asList(Carrier,
                    Booker,
                    Consignee,
                    Shipper,
                    ContractParty,
                    FreightPayer,
                    Forwarder,
                    MessageRecipient,
                    MainNotifyParty,
                    FirstAdditionalNotifyParty,
                    SecondAdditionalNotifyParty,
                    BookingOffice));

    private static final MessageSupport messages = new MessageSupport("PartyValidations");
    private static final MessageSupport headerMessages = new MessageSupport("HeaderValidations");

    // validate party
    public List<ValidationError> executeConfirmPendingPartyValidations(ConfirmPendingMessage contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<TransactionParty> validParties = new ArrayList<>();
        for (TransactionParty transactionParty : contract.getTransactionParties()) {
            if (transactionParty.calcPartyRole() != null) {
                if (validSet_ERROR_215066.contains(transactionParty.calcPartyRole())) {
                    checkPartyIdentifierExists(transactionParty, errors, context);
                }
                if (validSet_ERROR_224102_AND_ERROR_215067.contains(transactionParty.calcPartyRole())) {
                    checkPartyResolution(transactionParty, context, errors, validParties);
                    checkNotificationEmailExists(transactionParty, context, errors);
                }
                if(transactionParty.calcPartyRole() == MessageRecipient){
                    checkMessageRecipientNotificationEmailExists(transactionParty, context, errors);
                }
            }

            if (transactionParty.getContacts() != null) {
                for (Contact contact : transactionParty.getContacts()) {
                    checkContactDetailsForContact(contact, errors);
                }
            }
        }
        validParties.addAll(contract.getParties().stream().filter(party -> StringUtils.isBlank(party.getPartyINTTRACompanyId()) && StringUtils.isBlank(party.getPartyAlias())).collect(Collectors.toList()));
        return errors;
    }

    // check party identifiers exists and party name exists
    private void checkPartyIdentifierExists(TransactionParty transactionParty, List<ValidationError> errors, ValidationContext context) {
    if ((Strings.isNullOrEmpty(transactionParty.getPartyAlias()) || !transactionParty.isResolvedParty(transactionParty, context))
        && (Strings.isNullOrEmpty(transactionParty.getPartyINTTRACompanyId()) || !transactionParty.isResolvedParty(transactionParty, context))
        && (Strings.isNullOrEmpty(transactionParty.getDunsNumber()))
        && (Strings.isNullOrEmpty(transactionParty.getPassThroughCode()))
        && (Strings.isNullOrEmpty(transactionParty.getPartyName()))) {
            errors.add(ValidationError.builder(messages, ERROR_215066)
                    .partyRole(transactionParty.calcPartyRole().getDescription())
                    .build());
        }
    }

    private void checkPartyResolution(TransactionParty transactionParty, ValidationContext context,
                                      List<ValidationError> errors, List<TransactionParty> validParties) {
        if (transactionParty.calcPartyRole() == Carrier) {
            if (!transactionParty.isResolvedParty(transactionParty, context)) {
                // party id is provided but it's not valid, so isResolved would be false.
                if (transactionParty.getPartyId() != null) {
                    errors.add(ValidationError.builder(messages, ERROR_215067)
                            .partyRole(transactionParty.calcPartyRole().getDescription())
                            .partyId(transactionParty.getPartyId())
                            .build());
                }

                if (transactionParty.getPartyId() == null && transactionParty.getPartyAlias() != null) {
                    errors.add(ValidationError.builder(messages, ERROR_224102)
                            .partyRole(transactionParty.calcPartyRole().getDescription())
                            .partyAlias(transactionParty.getPartyAlias())
                            .build());
                }
            } else {
                validParties.add(transactionParty);
            }
        } else if (transactionParty.calcPartyRole() != Carrier &&
                transactionParty.isResolvedParty(transactionParty, context)) {
            validParties.add(transactionParty);
        }
    }

    //200140 -When Party Notification Contact is provided at least one Email is required per Notification Contact.
    private void checkNotificationEmailExists(TransactionParty transactionParty, ValidationContext context,
                                              List<ValidationError> errors) {
        if (transactionParty.getContacts() != null) {
            transactionParty.getContacts().forEach(contact -> {
                if (contact.getContactType() != null
                        && contact.getContactType().equals(ContactType.NotificationContact)
                        && StringUtils.isNotBlank(contact.getName())
                        && contact.getEmails().size() == 0) {
                    errors.add(ValidationError.builder(messages, ERROR_200140)
                            .partyRole(transactionParty.calcPartyRole().getDescription())
                            .name(contact.getName())
                            .build());
                }
            });
        }
    }

    //200407 - hen Message Recipient Party is provided, at least one Notification Contact and Communication Email is required per Notification Contact.
    private void checkMessageRecipientNotificationEmailExists(TransactionParty transactionParty, ValidationContext context,
                                                              List<ValidationError> errors) {
        if (transactionParty.getContacts() == null
                || transactionParty.getContacts().stream().noneMatch(f -> f.getContactType() == ContactType.NotificationContact)) {
            errors.add(ValidationError.builder(messages, ERROR_200407).build());
        }
    }

    private void checkContactDetailsForContact(Contact contact,
                                               List<ValidationError> errors) {
        if (CommonHeaderValidation.checkIfNameExistsWithoutContactInformation(contact)) {
            errors.add(ValidationError.builder(headerMessages, HeaderValidations.ERROR_228007).build());
        }
    }
}
