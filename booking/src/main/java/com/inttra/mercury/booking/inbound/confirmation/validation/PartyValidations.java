package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
    public List<ValidationError> executeConfirmPendingPartyValidations(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        for (TransactionParty transactionParty : contract.getTransactionParties()) {
            if (transactionParty.getPartyRole() != null){
                if (validSet_ERROR_215066.contains(transactionParty.getPartyRole())) {
                    checkPartyIdentifierExists(transactionParty, errors);
                }
                if (validSet_ERROR_224102_AND_ERROR_215067.contains(transactionParty.getPartyRole())) {
                    checkPartyResolution(transactionParty, context, errors);
                }
            }
        }
        return errors;
    }

    // check party identifiers exists and party name exists
    private void checkPartyIdentifierExists(TransactionParty transactionParty, List<ValidationError> errors) {
        if ((transactionParty.getPartyAlias() == null || transactionParty.getPartyAlias().isEmpty())
                && (transactionParty.getPartyINTTRACompanyId() == null
                || transactionParty.getPartyINTTRACompanyId().isEmpty())
                && (transactionParty.getDunsNumber() == null || transactionParty.getDunsNumber().isEmpty())
                && (transactionParty.getPassThroughCode() == null
                || transactionParty.getPassThroughCode().isEmpty())
                && (transactionParty.getPartyName() == null || transactionParty.getPartyName().isEmpty())) {
            errors.add(ValidationError.builder(messages, ERROR_215066)
                    .partyRole(transactionParty.getPartyRole().getDescription())
                    .build());
        }
    }

    public List<ValidationError> checkPartyResolution(TransactionParty transactionParty, ValidationContext context, List<ValidationError> errors) {
        if (!transactionParty.isResolvedParty(transactionParty, context)) {

            if (transactionParty.getPartyId() != null && transactionParty.getPartyAlias() == null) {
                errors.add(ValidationError.builder(messages, ERROR_215067)
                        .partyRole(transactionParty.getPartyRole().getDescription())
                        .partyId(transactionParty.getPartyId())
                        .build());
            }

            if (transactionParty.getPartyId() == null && transactionParty.getPartyAlias() != null
                    && transactionParty.getPartyRole() != Carrier) {
                errors.add(ValidationError.builder(messages, ERROR_224102)
                        .partyRole(transactionParty.getPartyRole().getDescription())
                        .partyId(transactionParty.getPartyId())
                        .build());
            }
        }
        return errors;
    }
}
