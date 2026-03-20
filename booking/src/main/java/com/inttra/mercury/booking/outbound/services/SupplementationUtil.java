package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class SupplementationUtil {

    public static final String RORO_CONTAINER_TYPE = "RORO";
    public static final String BREAKBULK_CONTAINER_TYPE = "BRBU";
    public static final String RORO_BB_AGENCY_CODE = "MutuallyDefined";

    public static void supplementOutboundContract(Contract copyOfContract, Booking booking) {

        if (booking == null) return;

        //ensure inttraReference is present.
        copyOfContract.setInttraReference(booking.getInttraReferenceNumber());

        //carrier of record is set in outbound.
        List<TransactionParty> parties = copyOfContract.getTransactionParties();
        if (parties != null) {
            TransactionParty carrier = booking.calcCarrier();
            for (int i=0; i<parties.size(); i++) {
                TransactionParty curr = parties.get(i);
                if (curr.getPartyRole().equals(PartyRole.Carrier.name())
                        && !carrier.getPartyId().equals(curr.getPartyId())) {
                    parties.set(i, carrier);
                    break;
                }
            }
        }

        supplementCustomerReferences(copyOfContract, booking);
        supplementCarrierReferences(copyOfContract, booking);
        supplementBooker(copyOfContract, booking);
    }

    static void supplementCustomerReferences(Contract copyOfContract, Booking booking) {

        //OCBN on OB cancel to Carriers
        if(!copyOfContract.getBookingStateValue().isCarrierStatus() && !copyOfContract.getBookingStateValue().isActive()){
            CancelMessage cancelMessage = (CancelMessage) copyOfContract;
            String carrierReferenceNumber = booking.calcCarrierReferenceNumber();
            cancelMessage.setCarrierReferenceNumber(carrierReferenceNumber);
        }

        //Supplement Shipment Id for cancel
        BookingRequestContract requestAmend = booking.getLatestCustomerContract();
        if (requestAmend != null && requestAmend.getShipmentId() != null && copyOfContract.getBookingStateValue() == BookingState.CANCEL) {
            CancelMessage message = (CancelMessage) copyOfContract;
            message.setShipmentId(requestAmend.getShipmentId());
        }

        if(copyOfContract.getBookingStateValue().equals(BookingState.AMEND) && StringUtils.isNotBlank(booking.calcCarrierReferenceNumber())) {
            BookingRequestContract amendContract = (BookingRequestContract) copyOfContract;
            amendContract.setCarrierReferenceNumber(booking.calcCarrierReferenceNumber());
        }
    }

    /**
     * 1. Collect latest active contract from both carrier and customer
     * 2. Supplemented Reference type - ShipmentId, SI, FF, ON, AGB
     * 3. Merge with latest carrier message
     * 4. ShipmentId and bookingNumber should be on top
     */
    static void supplementCarrierReferences(Contract copyOfContract, Booking booking) {

        if (copyOfContract.getBookingStateValue().isCarrierStatus()) {

            // Supplement Shipment Id for carrier
            BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
            if (latestCustomerContract != null && latestCustomerContract.getShipmentId() != null) {
                if (copyOfContract.getBookingStateValue().isActive()) {
                    ConfirmPendingMessage message = (ConfirmPendingMessage) copyOfContract;
                    BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, latestCustomerContract.getShipmentId());
                    message.addReference(shipmentId);
                } else {
                    DeclineReplaceMessage message = (DeclineReplaceMessage) copyOfContract;
                    message.setShipmentId(latestCustomerContract.getShipmentId());
                    BCReference shipmentId = new BCReference(BCReferenceType.ShipmentID, latestCustomerContract.getShipmentId());
                    message.addReference(shipmentId);
                }
            }

            /* Sequence in outbound EDI -
            1. Booking Number
            2. Shipment ID
            3. Customer provided references
            4. Carrier provided references

            Carrier Reference Supplementation (SI, FF, ON, AGB)
             */
            List<Contract> supplementedContracts = new ArrayList<>();
            supplementedContracts.add(latestCustomerContract);
            supplementedContracts.add(booking.getLatestCarrierContract());

            List<BCReference> allSupplementedReferences = supplementedContracts.stream()
                .filter(Objects::nonNull)
                .map(Contract::calcTransactionReferences)
                .flatMap(List::stream)
                .filter(r -> BCReferenceType.ContractPartyReferenceNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.FreightForwarderRefNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.PurchaseOrderNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.ShipperReferenceNumber.name().equals(r.calcReferenceType())
                    || BCReferenceType.OutboundBookingAgentRefNumber.name().equals(r.calcReferenceType())
                        //added InternalTransactionNumber for ANSI Supplementation. Only getting used in ANSI Confirm Out
                    || BCReferenceType.InternalTransactionNumber.name().equals(r.calcReferenceType()))
                .map(r -> BCReference.builder()
                    .referenceType(BCReferenceType.valueOf(r.calcReferenceType()))
                    .referenceValue(r.getReferenceValue())
                    .build())
                .collect(Collectors.toList());

            allSupplementedReferences = mergeAndRemoveDuplicate(copyOfContract, allSupplementedReferences);
            allSupplementedReferences = reorderReferences(allSupplementedReferences);

            if (copyOfContract.getBookingStateValue() == BookingState.CONFIRM || copyOfContract.getBookingStateValue() == BookingState.PENDING) {
                ((ConfirmPendingMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            } else {
                ((DeclineReplaceMessage) copyOfContract).setReferences(new ArrayList<>(allSupplementedReferences));
            }
        }
    }

    /**
     * Merge contract references and supplemented references
     * Remove duplicate and retain the order of references
     */
    private static List<BCReference> mergeAndRemoveDuplicate(Contract contract, List<BCReference> supplementedReferences) {
        List<BCReference> result = new ArrayList<>();
        Set<BCReference> unique = new HashSet<>();

        List<BCReference> contractReference;
        if (contract.getBookingStateValue() == BookingState.CONFIRM  || contract.getBookingStateValue() == BookingState.PENDING) {
            contractReference = ((ConfirmPendingMessage) contract).getReferences();
        } else {
            contractReference = ((DeclineReplaceMessage) contract).getReferences();
        }

        for (BCReference reference : supplementedReferences) {
            if (!unique.contains(reference)) {
                unique.add(reference);
                result.add(reference);
            }
        }
        for (BCReference reference : contractReference) {
            if (!unique.contains(reference)) {
                unique.add(reference);
                result.add(reference);
            }
        }
        return result;
    }

    /**
     * Put booking number and shipment id on top, otherwise they may got truncated
     */
    private static List<BCReference> reorderReferences(List<BCReference> allSupplementedReferences) {
        List<BCReference> reorderedReferences = allSupplementedReferences.stream()
            .filter(r -> isBookingNumberOrShipmentId(r))
            .collect(Collectors.toList());

        for (BCReference reference : allSupplementedReferences) {
            if (!isBookingNumberOrShipmentId(reference)) {
                reorderedReferences.add(reference);
            }
        }

        return reorderedReferences;
    }

    private static boolean isBookingNumberOrShipmentId(BCReference reference) {
        return BCReferenceType.ShipmentID.name().equals(reference.calcReferenceType())
            || BCReferenceType.BookingNumber.name().equals(reference.calcReferenceType());
    }

    public static void supplementBooker(Contract contract, Booking booking) {
        if(contract.getBookingStateValue().isCarrierStatus() && contract.getBooker() == null && booking.calcBooker() != null ) {
            if(contract.getBookingStateValue() == BookingState.CONFIRM || contract.getBookingStateValue() == BookingState.PENDING) {
                ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage)contract;
                confirmPendingMessage.addTransactionParties(booking.calcBooker());
            } else {
                DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage)contract;
                declineReplaceMessage.addTransactionParty(booking.calcBooker());
            }
        }
    }

    public static void supplementContainerLoadReference(Contract contract, Booking booking) {

        if (contract.getBookingStateValue().isCarrierStatus() && contract.getBookingStateValue().isActive()) {
            
            BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
            if (latestCustomerContract != null && latestCustomerContract.getBookingStateValue().isActive()) {
                
                List<Equipment> customerEquipments = latestCustomerContract.calcEquipment();
                ConfirmPendingMessage outbound = (ConfirmPendingMessage) contract;
                List<Equipment> outboundEquipments = outbound.getEquipments();
                
                if (customerEquipments == null || outboundEquipments == null) {
                    return;
                }

                Set<Integer> usedOutboundIndices = new HashSet<>();
                Set<Integer> mappedCustomerIndices = new HashSet<>();

                // Pass 1: Type-first mapping from customer CLR equipment to outbound equipment
                for (int customerIndex = 0; customerIndex < customerEquipments.size(); customerIndex++) {
                    Equipment customerEquip = customerEquipments.get(customerIndex);
                    if (!hasCustomerLoadReference(customerEquip)) {
                        continue;
                    }

                    if (mapCustomerByType(customerEquip, outboundEquipments, usedOutboundIndices)) {
                        mappedCustomerIndices.add(customerIndex);
                    }
                }

                // Pass 2: FIFO mapping for remaining customer CLR equipments
                for (int customerIndex = 0; customerIndex < customerEquipments.size(); customerIndex++) {
                    if (mappedCustomerIndices.contains(customerIndex)) {
                        continue;
                    }

                    Equipment customerEquip = customerEquipments.get(customerIndex);
                    if (!hasCustomerLoadReference(customerEquip)) {
                        continue;
                    }

                    if (mapCustomerByFifo(customerEquip, outboundEquipments, usedOutboundIndices)) {
                        mappedCustomerIndices.add(customerIndex);
                    }
                }
            }
        }
    }

    private static boolean mapCustomerByType(Equipment customerEquip,
                                             List<Equipment> outboundEquipments,
                                             Set<Integer> usedOutboundIndices) {
        String customerSizeCode = getSizeCodeValue(customerEquip);
        if (StringUtils.isBlank(customerSizeCode)) {
            return false;
        }

        for (int outboundIndex = 0; outboundIndex < outboundEquipments.size(); outboundIndex++) {
            if (usedOutboundIndices.contains(outboundIndex)) {
                continue;
            }

            Equipment outboundEquip = outboundEquipments.get(outboundIndex);
            if (hasCustomerLoadReference(outboundEquip)) {
                continue;
            }

            if (!customerSizeCode.equals(getSizeCodeValue(outboundEquip))) {
                continue;
            }

            copyCustomerLoadReferences(customerEquip, outboundEquip);
            usedOutboundIndices.add(outboundIndex);
            return true;
        }

        return false;
    }

    private static boolean mapCustomerByFifo(Equipment customerEquip,
                                             List<Equipment> outboundEquipments,
                                             Set<Integer> usedOutboundIndices) {
        for (int outboundIndex = 0; outboundIndex < outboundEquipments.size(); outboundIndex++) {
            if (usedOutboundIndices.contains(outboundIndex)) {
                continue;
            }

            Equipment outboundEquip = outboundEquipments.get(outboundIndex);
            if (hasCustomerLoadReference(outboundEquip)) {
                continue;
            }

            copyCustomerLoadReferences(customerEquip, outboundEquip);
            usedOutboundIndices.add(outboundIndex);
            return true;
        }

        return false;
    }

    private static boolean hasCustomerLoadReference(Equipment equipment) {
        return equipment.getReferences() != null
                && equipment.getReferences().stream()
                .anyMatch(r -> EquipmentReferenceType.CustomerLoadReference.name()
                        .equals(r.getEquipmentReferenceType()));
    }

    private static void copyCustomerLoadReferences(Equipment source, Equipment target) {
        if (source.getReferences() == null) {
            return;
        }
        List<EquipmentReference> customerCLRs = source.getReferences().stream()
                .filter(r -> EquipmentReferenceType.CustomerLoadReference.name()
                        .equals(r.getEquipmentReferenceType()))
                .collect(Collectors.toList());
        if (!customerCLRs.isEmpty()) {
            if (target.getReferences() == null) {
                target.setReferences(new ArrayList<>());
            }
            customerCLRs.forEach(r -> target.getReferences().add(
                    new EquipmentReference(r.getEquipmentReferenceType(), r.getEquipmentReferenceValue())));
        }
    }

    private static String getSizeCodeValue(Equipment equipment) {
        return equipment.getEquipmentSizeCode() != null
                ? equipment.getEquipmentSizeCode().getSizeCodeValue()
                : null;
    }

    public static void supplementEquipmentResponsibleAgencyCode(Contract contract){

        contract.calcEquipment().stream()
                .filter(equipment -> {
                    String sizeCodeValue = equipment.getEquipmentSizeCode() != null
                            ? equipment.getEquipmentSizeCode().getSizeCodeValue()
                            : null;
                    return StringUtils.isNotBlank(sizeCodeValue)
                            && (RORO_CONTAINER_TYPE.equalsIgnoreCase(sizeCodeValue) || BREAKBULK_CONTAINER_TYPE.equalsIgnoreCase(sizeCodeValue))
                            && (equipment.getEquipmentSizeCode().getSizeCodeType() == null
                            || EquipmentSizeCodeType.MutuallyDefined != equipment.getEquipmentSizeCode().getSizeCodeType());
                })
                .forEach(equipment -> equipment.getEquipmentSizeCode().setSizeCodeType(RORO_BB_AGENCY_CODE));
        
    }
}
