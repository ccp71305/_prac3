package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.EventGenerator;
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
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class SupplementationUtil {

    public static final String RORO_CONTAINER_TYPE = "RORO";
    public static final String BREAKBULK_CONTAINER_TYPE = "BRBU";
    public static final String RORO_BB_AGENCY_CODE = "MutuallyDefined";
    private static final int MAX_EQUIPMENT_REFERENCES = 9;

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

    /**
     * trim and remove null value all references on the outbound contract:
     * - Header references (BRReference / BCReference)
     * - Cargo references (GoodsReference inside PackageDetails)
     * - Equipment references (EquipmentReference inside Equipment)
     *
     * For each: remove null elements, remove entries with blank values,
     * and trim leading/trailing whitespace from valid values.
     * This prevents invalid OB EDIFACT RFF segments like RFF+FF' (no value after qualifier).
     */
    static void trimAndFilterReferences(Contract contract) {
        trimAndFilterHeaderReferences(contract);
        trimAndFilterCargoReferences(contract);
        trimAndFilterEquipmentReferences(contract);
    }

    /**
     * trim and remove null value header-level references (BRReference for customer, BCReference for carrier).
     */
    private static void trimAndFilterHeaderReferences(Contract contract) {
        if (contract instanceof BookingRequestContract) {
            BookingRequestContract brc = (BookingRequestContract) contract;
            if (brc.getReferences() != null) {
                brc.getReferences().removeIf(ref -> ref == null || StringUtils.isBlank(ref.getReferenceValue()));
                brc.getReferences().forEach(ref -> ref.setReferenceValue(ref.getReferenceValue().trim()));
            }
        } else if (contract instanceof ConfirmPendingMessage) {
            ConfirmPendingMessage cpm = (ConfirmPendingMessage) contract;
            if (cpm.getReferences() != null) {
                cpm.getReferences().removeIf(ref -> ref == null || StringUtils.isBlank(ref.getReferenceValue()));
                cpm.getReferences().forEach(ref -> ref.setReferenceValue(ref.getReferenceValue().trim()));
            }
        } else if (contract instanceof DeclineReplaceMessage) {
            DeclineReplaceMessage drm = (DeclineReplaceMessage) contract;
            if (drm.getReferences() != null) {
                drm.getReferences().removeIf(ref -> ref == null || StringUtils.isBlank(ref.getReferenceValue()));
                drm.getReferences().forEach(ref -> ref.setReferenceValue(ref.getReferenceValue().trim()));
            }
        }
    }

    /**
     * trim and remove null value cargo-level references (GoodsReference inside each PackageDetails).
     */
    private static void trimAndFilterCargoReferences(Contract contract) {
        List<PackageDetails> packageDetailsList = contract.calcPackageDetails();
        if (packageDetailsList != null) {
            for (PackageDetails pkg : packageDetailsList) {
                if (pkg != null && pkg.getGoodsReferences() != null) {
                    pkg.getGoodsReferences().removeIf(ref -> ref == null || StringUtils.isBlank(ref.getValue()));
                    pkg.getGoodsReferences().forEach(ref -> ref.setValue(ref.getValue().trim()));
                }
            }
        }
    }

    /**
     * trim and remove null value equipment-level references (EquipmentReference inside each Equipment).
     */
    private static void trimAndFilterEquipmentReferences(Contract contract) {
        List<Equipment> equipmentList = contract.calcEquipment();
        if (equipmentList != null) {
            for (Equipment equip : equipmentList) {
                if (equip != null && equip.getReferences() != null) {
                    equip.getReferences().removeIf(ref -> ref == null || StringUtils.isBlank(ref.getEquipmentReferenceValue()));
                    equip.getReferences().forEach(ref -> ref.setEquipmentReferenceValue(ref.getEquipmentReferenceValue().trim()));
                }
            }
        }
    }

    /**
     * trim and remove null value customer BRReferences:
     * removes null elements, removes refs with blank values, trims valid values.
     * Returns a new sanitized list (or empty list if input is null).
     */
    public static List<BRReference> trimAndFilterCustomerReferences(List<BRReference> references) {
        if (references == null) {
            return new ArrayList<>();
        }
        return references.stream()
            .filter(ref -> ref != null && StringUtils.isNotBlank(ref.getReferenceValue()))
            .peek(ref -> ref.setReferenceValue(ref.getReferenceValue().trim()))
            .collect(Collectors.toList());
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

    public static void supplementCustomerLoadReference(Contract contract, Booking booking) {

        if (contract.getBookingStateValue().isCarrierStatus() && contract.getBookingStateValue().isActive()) {
            
            BookingRequestContract latestCustomerContract = booking.getLatestCustomerContract();
            if (latestCustomerContract != null && latestCustomerContract.getBookingStateValue().isActive()) {
                
                List<Equipment> customerEquipments = latestCustomerContract.calcEquipment();
                ConfirmPendingMessage carrierContract = (ConfirmPendingMessage) contract;
                List<Equipment> carrierEquipments = carrierContract.getEquipments();
                
                if (customerEquipments != null && !customerEquipments.isEmpty() && carrierEquipments != null && !carrierEquipments.isEmpty()) {
                    Set<Integer> mappedCustomerEquipIndices = new HashSet<>();
                    Set<Integer> usedCarrierEquipIndices = new HashSet<>();

                    mapByContainerType(customerEquipments, carrierEquipments, mappedCustomerEquipIndices, usedCarrierEquipIndices);

                    mapByIndex(customerEquipments, carrierEquipments, mappedCustomerEquipIndices, usedCarrierEquipIndices);
                }
            }
        }
    }
    
    private static void mapByContainerType(List<Equipment> customerEquipments, List<Equipment> carrierEquipments, 
                                            Set<Integer> mappedCustomerEquipIndices, Set<Integer> usedCarrierEquipIndices) {
        
        for (int customerEquipIndex = 0; customerEquipIndex < customerEquipments.size(); customerEquipIndex++)  {
            Equipment customerEquip = customerEquipments.get(customerEquipIndex);
            if (hasCustomerLoadReference(customerEquip)) {

                String customerEquipSizeCode = getSizeCodeValue(customerEquip);
                for (int carrierEquipIndex = 0; carrierEquipIndex < carrierEquipments.size(); carrierEquipIndex++) {
                    if (!usedCarrierEquipIndices.contains(carrierEquipIndex)) {

                        Equipment carrierEquip = carrierEquipments.get(carrierEquipIndex);
                        String carrierSizeCode = getSizeCodeValue(carrierEquip);
                        if (customerEquipSizeCode != null && customerEquipSizeCode.equals(carrierSizeCode)) {
                            if (!hasCustomerLoadReference(carrierEquip)) {
                                copyCustomerLoadReferences(customerEquip, carrierEquip);
                            }
                            mappedCustomerEquipIndices.add(customerEquipIndex);
                            usedCarrierEquipIndices.add(carrierEquipIndex);
                            break; 
                        }
                    }
                } 
            }
        }
    } 
    
    private static void mapByIndex(List<Equipment> customerEquipments, List<Equipment> carrierEquipments, 
                                    Set<Integer> mappedCustomerEquipIndices, Set<Integer> usedCarrierEquipIndices) {

        for (int customerEquipIndex = 0; customerEquipIndex < customerEquipments.size(); customerEquipIndex++) {
            if (!mappedCustomerEquipIndices.contains(customerEquipIndex)) {

                Equipment customerEquip = customerEquipments.get(customerEquipIndex);
                if (hasCustomerLoadReference(customerEquip)) { 

                    for (int carrierEquipIndex = 0; carrierEquipIndex < carrierEquipments.size(); carrierEquipIndex++) { 

                        Equipment carrierEquip = carrierEquipments.get(carrierEquipIndex);
                        if (!hasCustomerLoadReference(carrierEquip)) {
                            copyCustomerLoadReferences(customerEquip, carrierEquip); 
                            break;
                        }
                    }
                }
            }
        }
    }

    private static boolean hasCustomerLoadReference(Equipment equipment) {
        return equipment.getReferences() != null
                && equipment.getReferences().stream()
                .anyMatch(r -> EquipmentReferenceType.CustomerLoadReference.name()
                        .equals(r.getEquipmentReferenceType()));
    }

    private static void copyCustomerLoadReferences(Equipment source, Equipment target) {
        if (source.getReferences() != null && !source.getReferences().isEmpty()) {
           
            if (target.getReferences() == null) target.setReferences(new ArrayList<>());
            source.getReferences().stream()
                .filter(r -> EquipmentReferenceType.CustomerLoadReference.name().equals(r.getEquipmentReferenceType()))
                .forEach(r -> {
                    if (target.getReferences().size() < MAX_EQUIPMENT_REFERENCES) {
                        target.getReferences().add(new EquipmentReference(r.getEquipmentReferenceType(), r.getEquipmentReferenceValue()));
                    }
                });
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

    public static Map<String, String> populateSubscriptionTokens(Booking booking, Subscription subscription) {
        Map<String, String> subscriptionTokens = new HashMap<>();
        subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION, subscription.getHashKey());
        subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION_COMPANY_ID, String.valueOf(subscription.getInttraCompanyId()));
        if(booking !=null){
            if(StringUtils.isNotBlank(booking.getCarrierReferenceNumber())) {
                subscriptionTokens.put(EventGenerator.TOKEN_CARRIER_REF, booking.getCarrierReferenceNumber());
            }
            if(StringUtils.isNotBlank(booking.getInttraReferenceNumber())){
                subscriptionTokens.put(EventGenerator.TOKEN_INTTRA_REFERENCE_NUMBER, booking.getInttraReferenceNumber());
            }
        }
        if(subscription.getActions() != null) {
            String actions = subscription.getActions().stream()
                    .filter(action -> action != null && action.getActionType() != null)
                    .map(action -> action.getActionType().name())
                    .collect(Collectors.joining(", "));
            subscriptionTokens.put(EventGenerator.TOKEN_SUBSCRIPTION_ACTIONS, actions);
        }
        return subscriptionTokens;
    }
}
