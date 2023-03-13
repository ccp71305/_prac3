package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.subscription.SubscriptionPreferences;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.javers.common.collections.Arrays;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class ServiceHelper {

    protected static final String[] DGS_INHALANT_UI_VALUES = new String[]{"A", "B", "C","D"};

    private final ReferenceDataService referenceDataService;


    @Inject
    public ServiceHelper(
            ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    public static Optional<TransactionParty> getResolvedPartyByRole(EnrichedAttributes resolvedAttributes, PartyRole partyRole) {
        return resolvedAttributes
                .getTransactionPartyList()
                .stream()
                .filter(

                        resolvedParty ->
                                resolvedParty.calcPartyRole() == partyRole)
                .findFirst();
    }

    public void processSubscriptionPreference(SubscriptionPreferences preference, Contract copyOfContract) {
        if (preference != null && copyOfContract != null) {
            switch (preference) {
                case INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING :
                    removeSeawayBillAndHouseBillOfLadingNumber(copyOfContract);
                    break;
                case INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI :
                    removeNetWeightAndMarksAndNumber(copyOfContract);
                    break;
                case INCLUDE_LATEST_DGS_IN_EDI:
                    removeLatestDGSFields(copyOfContract,referenceDataService);
                    break;
                default :
                    log.info("No available action for supplied preference : {}", preference.getCode());
            }

        }
    }

    private static void removeSeawayBillAndHouseBillOfLadingNumber(Contract copyOfContract) {
        if (copyOfContract instanceof ConfirmPendingMessage) {
            log.info("Removing House Bill of Lading Number from outbound for the Confirm message");
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) copyOfContract;
            confirmPendingMessage.getReferences().removeIf(ref ->ref.getReferenceType() == BCReferenceType.HouseBillOfLadingNumber);
        }
        if(copyOfContract instanceof BookingRequestContract) {
            log.info("Removing Requested Number of Sea Waybills from outbound for the Request/Amend message");
            BookingRequestContract requestContract = (BookingRequestContract) copyOfContract;
            requestContract.setNumberOfSeaWayBills(null);
        }
    }

    private static void removeNetWeightAndMarksAndNumber(Contract copyOfContract) {
        if (copyOfContract instanceof BookingRequestContract) {
            log.info("Removing NetWeight, MarksAndNumber for the Request/Amend message");
            BookingRequestContract reqAmend = (BookingRequestContract) copyOfContract;
            List<PackageDetails> details = reqAmend.getPackageDetails();
            details
                    .forEach(packageDetails ->
                    {
                        packageDetails.setGoodsNetWeight(null);
                        packageDetails.setMarksAndNumbers(Collections.emptyList());
                    });
        }
    }

    private void removeLatestDGSFields(Contract copyOfContract, ReferenceDataService referenceDataService) {
        if (copyOfContract instanceof BookingRequestContract) {
            BookingRequestContract contract = (BookingRequestContract) copyOfContract;
            List<PackageDetails> packageDetails = contract.calcPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                packageDetails.forEach(packageDetails1 -> {

                    //if dgs preference is not enabled then dont send IMO package details
                    if((PackageType.OUTER == packageDetails1.getPackageType() ||
                            PackageType.SINGLELINE == packageDetails1.getPackageType())
                            && PackageTypeCodeType.IMO == packageDetails1.calcPackageTypeCodeType() ){
                        if(StringUtils.isBlank(packageDetails1.getTypeDescription())
                                && StringUtils.isNotBlank(packageDetails1.getTypeValue())){
                            Optional<com.inttra.mercury.booking.networkservices.referencedata.model.PackageType> packageType =
                            referenceDataService.getDangerousPackageType(PackageTypeCodeType.IMO,packageDetails1.getTypeValue());
                            if (packageType.isPresent()) {
                                //ION-3295
                                String description = StringUtils.isNotBlank(packageType.get().getDescription())
                                        &&packageType.get().getDescription().length()>35
                                        ?packageType.get().getDescription().substring(0,35)
                                        :packageType.get().getDescription();
                                packageDetails1.setTypeDescription(description);
                                packageDetails1.setTypeCode(null);
                                packageDetails1.setTypeValue(null);
                            }
                        }else{
                            packageDetails1.setTypeCode(null);
                            packageDetails1.setTypeValue(null);
                        }

                    }else if(PackageType.INNER == packageDetails1.getPackageType()
                            && PackageTypeCodeType.IMO == packageDetails1.calcInPackageTypeCodeType()){
                        packageDetails1.setInTypeCode(null);
                        packageDetails1.setInTypeValue(null);
                    }else if(PackageType.INNERINNER == packageDetails1.getPackageType()
                            && PackageTypeCodeType.IMO == packageDetails1.calcInInPackageTypeCodeType()){
                        packageDetails1.setInInTypeCode(null);
                        packageDetails1.setInInTypeValue(null);
                    }

                    List<DangerousGoods> dangerousGoods = packageDetails1.getDangerousGoods();
                    if (dangerousGoods != null && !dangerousGoods.isEmpty()) {
                        dangerousGoods.forEach(dangerousGoods1 -> {
                            dangerousGoods1.setUndgNumberVariant(null);
                            dangerousGoods1.setWaste(false);
                            dangerousGoods1.setHot(false);
                            dangerousGoods1.setEmergencySupportContractReference(null);
                            dangerousGoods1.setSadp(null);
                            dangerousGoods1.setSadt(null);
                            dangerousGoods1.setEmergencyTemperature(null);
                            dangerousGoods1.setControlTemperature(null);
                            dangerousGoods1.setEndOfHoldingTime(null);
                            dangerousGoods1.setExceptedQuantity(null);
                            dangerousGoods1.setSegregationGroup(null);
                            dangerousGoods1.setSegregationGroups(null);
                            dangerousGoods1.setNaNumberApplicable(false);
                            dangerousGoods1.setReportableQuantity(false);
                            dangerousGoods1.setEmergencyResponseGuideNumber(null);
                            if (dangerousGoods1.getInhalantHazard() != null &&
                                    Arrays.asList(DGS_INHALANT_UI_VALUES).contains(dangerousGoods1.getInhalantHazard())) {
                                dangerousGoods1.setInhalantHazard("true");
                            }
                        });
                    }
                });
            }

            if (contract.getEquipments() != null && !contract.getEquipments().isEmpty()) {
                contract.getEquipments().forEach(equipment -> {
                    equipment.setFumigationDateAndTime(null);
                    equipment.setFumigationTypeAndAmount(null);
                });
            }
        }
    }

    public static void modifyForBackwardCompatibility(Contract copyOfContract) {

        /**If Severe Marine Pollutant is provided in inbound EDI
         and dgs preference is enabled, then
         Marine Pollutant Indicator will be sent in outbound EDI.
         FTX+AAC++P:122:ZZZ
         If dgs preference is not enabled, then
         Severe Marine Pollutant is sent in outbound EDI
         FTX+AAC++PP:122:ZZZ **/
        if (copyOfContract instanceof BookingRequestContract) {
            BookingRequestContract contract = (BookingRequestContract) copyOfContract;
            List<PackageDetails> packageDetails = contract.calcPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                packageDetails.forEach(packageDetails1 -> {
                    List<DangerousGoods> dangerousGoods = packageDetails1.getDangerousGoods();
                    if (dangerousGoods != null && !dangerousGoods.isEmpty()) {
                        dangerousGoods.forEach(dangerousGood -> {
                            if(dangerousGood.getMarinePollutant() != null
                                    && MarinePollutantType.SevereMarinePollutant == dangerousGood.getMarinePollutant()) {
                                dangerousGood.setMarinePollutant(MarinePollutantType.MarinePollutant);
                            }
                        });
                    }
                });
            }

        }
    }
}

