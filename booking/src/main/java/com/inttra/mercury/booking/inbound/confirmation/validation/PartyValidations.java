package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    private static final String ERROR_224100 = "224100";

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

    // validate party
    public List<ValidationError> executeConfirmPendingPartyValidations(ConfirmPendingMessage contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        for (TransactionParty transactionParty : contract.getTransactionParties()) {
            // edit TRIR-3033 - for confirm pending messages, validate party resolution only for Carrier
            if (transactionParty.calcPartyRole() != null && transactionParty.calcPartyRole() == Carrier) {
                if (validSet_ERROR_215066.contains(transactionParty.calcPartyRole())) {
                    checkPartyIdentifierExists(transactionParty, errors);
                }
                if (validSet_ERROR_224102_AND_ERROR_215067.contains(transactionParty.calcPartyRole())) {
                    checkPartyResolution(transactionParty, context, errors);
                }
                // Check if Booker has at least alias or Id
                // TRIR-3033 - for confirm pending message, this check would never be executed
                if (transactionParty.calcPartyRole() == Booker) {
                    checkBookerPartyIdOrAliasExists(transactionParty, errors);
                }
            }
        }
        return errors;
    }

    // check party identifiers exists and party name exists
    private void checkPartyIdentifierExists(TransactionParty transactionParty, List<ValidationError> errors) {
    if (Strings.isNullOrEmpty(transactionParty.getPartyAlias())
        && (Strings.isNullOrEmpty(transactionParty.getPartyINTTRACompanyId()))
        && (Strings.isNullOrEmpty(transactionParty.getDunsNumber()))
        && (Strings.isNullOrEmpty(transactionParty.getPassThroughCode()))
        && (Strings.isNullOrEmpty(transactionParty.getPartyName()))) {
            errors.add(ValidationError.builder(messages, ERROR_215066)
                    .partyRole(transactionParty.calcPartyRole().getDescription())
                    .build());
        }
    }

    // check Booker party has at least alias of ID provided in input contract
    private void checkBookerPartyIdOrAliasExists(TransactionParty transactionParty, List<ValidationError> errors) {
        if (Strings.isNullOrEmpty(transactionParty.getPartyAlias())
                && (Strings.isNullOrEmpty(transactionParty.getPartyINTTRACompanyId()))) {
            errors.add(ValidationError.builder(messages, ERROR_224100)
                    .build());
        }
    }

    private void checkPartyResolution(TransactionParty transactionParty, ValidationContext context, List<ValidationError> errors) {
        if (!transactionParty.isResolvedParty(transactionParty, context)) {

            // party id is provided but it's not valid, so isResolved would be false.
            if (transactionParty.getPartyId() != null) {
                errors.add(ValidationError.builder(messages, ERROR_215067)
                        .partyRole(transactionParty.calcPartyRole().getDescription())
                        .partyId(transactionParty.getPartyId())
                        .build());
            }

            if (transactionParty.getPartyId() == null && transactionParty.getPartyAlias() != null
                    && transactionParty.calcPartyRole() != Carrier) {
                errors.add(ValidationError.builder(messages, ERROR_224102)
                        .partyRole(transactionParty.calcPartyRole().getDescription())
                        .partyAlias(transactionParty.getPartyAlias())
                        .build());
            }
        }
    }
}
