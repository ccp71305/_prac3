package com.inttra.mercury.booking.outbound.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Stopwatch;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnService;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.subscription.model.PreferenceBasedEnhancements;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.outbound.custom.model.SpecialCharCustomization;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.javers.common.collections.Arrays;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS;

@Slf4j
public class ServiceHelper {

    protected static final String[] DGS_INHALANT_UI_VALUES = new String[]{"A", "B", "C","D"};
    public static final String SPL_CHAR_CUSTOMIZATION_FILE = "customization/splchar.yaml";
    public static final String CONTRACT_PAYLOAD = "PAYLOAD";

    public static final String CONTRACT = "CONTRACT";
    private final ReferenceDataService referenceDataService;
    private static HashMap<String, List<SpecialCharCustomization>> splChar;
    private final ParticipantAddOnService participantAddOnService;


    @Inject
    public ServiceHelper(
            ReferenceDataService referenceDataService,
            ParticipantAddOnService participantAddOnService) {
        this.referenceDataService = referenceDataService;
        this.splChar = loadSpecialCharacterConfig();
        this.participantAddOnService = participantAddOnService;
    }

    private HashMap<String, List<SpecialCharCustomization>> loadSpecialCharacterConfig(){
        try {
            ObjectMapper objectMapper = new ObjectMapper(new YAMLFactory());
            return objectMapper.readValue(getResourceAsString(), new TypeReference<HashMap<String, List<SpecialCharCustomization>>>() {
            });
        } catch (IOException ioException) {
            log.error("Error in loading Special Character Config file ", ioException);
        }
        return null;
    }

    private String getResourceAsString() throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(SPL_CHAR_CUSTOMIZATION_FILE);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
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

    public Map<String, Object> processSubscriptionPreference(SubscriptionPreferences preference, Contract copyOfContract) {
        Map<String, Object> vars = Collections.EMPTY_MAP;
        if (preference != null && copyOfContract != null) {
            switch (preference) {
                case INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING :
                    vars = removeSeawayBillAndHouseBillOfLadingNumber(copyOfContract);
                    break;
                case INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI :
                    vars = removeNetWeightAndMarksAndNumber(copyOfContract);
                    break;
                case INCLUDE_LATEST_DGS_IN_EDI:
                    vars = removeLatestDGSFields(copyOfContract,referenceDataService);
                    break;
                case REMOVEACCENTCHARACTERS:
                    vars = doSpecialCharTranslation(copyOfContract);
                    break;
                default :
                    log.info("No available action for supplied preference : {}", preference.getCode());
            }
        }
        return vars;
    }
    
    public void supplementContainerLoadReference(Contract copyOfContract, Booking booking, Subscription subscription) {
        List<String> includeEnhancements = subscription.getPreferenceMultiSelectValues(BK_INCLUDE_BOOKINGENHANCEMENTS);
                        
        if( includeEnhancements != null && includeEnhancements.contains(PreferenceBasedEnhancements.SUPPLEMENT_CONTAINER_LOAD_REFERENCE.getCode())) {    
            SupplementationUtil.supplementContainerLoadReference(copyOfContract, booking);
        }
       
    }

    public void excludePartiesByRole(Contract copyOfContract, PartyRole partyRole, String workflowId) {
        if (copyOfContract instanceof BookingRequestContract) {
            BookingRequestContract contract = (BookingRequestContract) copyOfContract;
            log.info("Removing {} from the Request message for workflowId {}", partyRole.toString(),workflowId);
            if(contract.getParties() != null && !contract.getParties().isEmpty()){
                contract.getParties().
                        removeIf(parties->parties.getPartyRole().equalsIgnoreCase(partyRole.toString()));
            }
        }else if (copyOfContract instanceof ConfirmPendingMessage) {
            ConfirmPendingMessage contract = (ConfirmPendingMessage) copyOfContract;
            log.info("Removing {} from the Confirm message for workflowId {}", partyRole.toString(),workflowId);
            if(contract.getParties() != null && !contract.getParties().isEmpty()){
                contract.getParties().
                        removeIf(parties->parties.getPartyRole().equalsIgnoreCase(partyRole.toString()));
            }
        }
    }

    public static boolean carrierScacHasSpecialCharConfig(Contract copyOfContract) {
        boolean rv = false;
        if (copyOfContract instanceof BookingRequestContract) {
            Optional<TransactionParty> carrier = copyOfContract.getTransactionParties().stream().filter(p -> p.calcPartyRole().equals(PartyRole.Carrier)).findFirst();
            if (carrier.isPresent()) {
                String carrierScac = StringUtils.isNotBlank(carrier.get().getPartyAlias()) ?
                        carrier.get().getPartyAlias() :
                        carrier.get().getPartyResolvedAlias();

                log.info("check if carrier scac {} has special char translations in splchar.yaml ..", carrierScac);
                if (splChar != null && !splChar.isEmpty() && splChar.get(carrierScac) != null) {
                    rv = true;
                    log.info("Special Character translation config values found for carrier scac {}", carrierScac);
                }
            }
        }
        return rv;
    }

    private static Map<String, Object> doSpecialCharTranslation(Contract copyOfContract) {
        Map<String, Object> vars = new HashMap<>();
        if (copyOfContract instanceof BookingRequestContract) {
            log.info("Starting special character translation ..");

            Optional<TransactionParty> carrier = copyOfContract.getTransactionParties().stream().filter(p -> p.calcPartyRole().equals(PartyRole.Carrier)).findFirst();

            if (carrier.isPresent()) {
                String carrierScac = StringUtils.isNotBlank(carrier.get().getPartyAlias()) ? carrier.get().getPartyAlias() : carrier.get().getPartyResolvedAlias();
                log.info("Carrier SCAC = {}", carrierScac);
                log.info("SplChar map size ={}", splChar.size());

                if (splChar != null && !splChar.isEmpty() && splChar.get(carrierScac) != null) {
                    log.info("Special Character translation config values found for carrier scac {}", carrierScac );

                    List<SpecialCharCustomization> translations = splChar.get(carrierScac);
                    log.info("Number of special character translations found in config file {} = {}", SPL_CHAR_CUSTOMIZATION_FILE, translations.size());

                    String payload = Json.toJsonString(copyOfContract);
                    log.info("Contract before translation = {} ", payload);

                    Stopwatch stopwatch = Stopwatch.createStarted();

                    payload = translations.stream()
                            .map(tr-> (Function<String, String>) s-> s.replaceAll(tr.getFromSpecialChar(), tr.getToChar()))
                            .reduce(Function.identity(), Function::andThen)
                            .apply(payload);

                    stopwatch.stop();

                    log.info("Translations completed in {} milliseconds", stopwatch.elapsed(TimeUnit.MILLISECONDS));

                    log.info("Contract after translation = {} ", payload);

                    vars.put(CONTRACT_PAYLOAD, payload);
                }else{
                    log.info("No Special Character translation config values found for the carrier scac {}", carrierScac);
                }
            }
        }
        return vars;
    }

    private static Map<String, Object> removeSeawayBillAndHouseBillOfLadingNumber(Contract copyOfContract) {
        Map<String, Object> vars = new HashMap<>();
        if (copyOfContract instanceof ConfirmPendingMessage) {
            log.info("Removing House Bill of Lading Number from outbound for the Confirm message");
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) copyOfContract;
            confirmPendingMessage.getReferences().removeIf(ref ->ref.getReferenceType() == BCReferenceType.HouseBillOfLadingNumber);
            vars.put(CONTRACT, confirmPendingMessage);
        }
        if(copyOfContract instanceof BookingRequestContract) {
            log.info("Removing Requested Number of Sea Waybills from outbound for the Request/Amend message");
            BookingRequestContract requestContract = (BookingRequestContract) copyOfContract;
            requestContract.setNumberOfSeaWayBills(null);
            vars.put(CONTRACT, requestContract);
        }
        return vars;
    }

    private static Map<String, Object> removeNetWeightAndMarksAndNumber(Contract copyOfContract) {
        Map<String, Object> vars = new HashMap<>();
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
            vars.put(CONTRACT, reqAmend);
        }
        return vars;
    }

    private Map<String, Object> removeLatestDGSFields(Contract copyOfContract, ReferenceDataService referenceDataService) {
        Map<String, Object> vars = new HashMap<>();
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
                            dangerousGoods1.setWaste(null);
                            dangerousGoods1.setHot(null);
                            dangerousGoods1.setEmergencySupportContractReference(null);
                            dangerousGoods1.setSadp(null);
                            dangerousGoods1.setSadt(null);
                            dangerousGoods1.setEmergencyTemperature(null);
                            dangerousGoods1.setControlTemperature(null);
                            dangerousGoods1.setEndOfHoldingTime(null);
                            dangerousGoods1.setExceptedQuantity(null);
                            dangerousGoods1.setSegregationGroup(null);
                            dangerousGoods1.setSegregationGroups(null);
                            dangerousGoods1.setNaNumberApplicable(null);
                            dangerousGoods1.setReportableQuantity(null);
                            dangerousGoods1.setEmergencyResponseGuideNumber(null);
                            if (dangerousGoods1.getInhalantHazard() != null &&
                                    Arrays.asList(DGS_INHALANT_UI_VALUES).contains(dangerousGoods1.getInhalantHazard())) {
                                dangerousGoods1.setInhalantHazard("true");
                            }
                            //ION-12080
                            dangerousGoods1.setVariantDescription(null);
                            dangerousGoods1.setApplicableReg(null);
                            dangerousGoods1.setVariant(null);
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
            vars.put(CONTRACT, contract);
        }
        return vars;
    }

    public static Map<String, Object> modifyForBackwardCompatibility(Contract copyOfContract) {
        Map<String, Object> vars = new HashMap<>();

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
            vars.put(CONTRACT, contract);
        }
        return vars;
    }

    public void processPreference(List<String> includeEnhancements, Contract copyOfContract, String workflowId) {
        if(includeEnhancements == null || !includeEnhancements.contains(PreferenceBasedEnhancements.CUSTOMS_BROKER.getCode())){
            excludePartiesByRole(copyOfContract,PartyRole.CustomsBroker,workflowId);
        }

        if(includeEnhancements == null || !includeEnhancements.contains(PreferenceBasedEnhancements.SHIPMENT_IDENTIFYING_NUMBER.getCode())){
            excludeGoodsReferenceByType(copyOfContract, GoodsReferenceType.ShipmentIdentifyingNumber,workflowId);
        }

        if(includeEnhancements != null && includeEnhancements.contains(PreferenceBasedEnhancements.FORMAT_PSN.getCode())){
            formatPSN(copyOfContract);
        }

    }

    private void formatPSN(Contract copyOfContract) {
            List<PackageDetails> packageDetails = copyOfContract.calcPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                packageDetails.forEach(packageDetail -> {
                    List<DangerousGoods> dangerousGoods = packageDetail.getDangerousGoods();
                    if (dangerousGoods != null && !dangerousGoods.isEmpty()) {
                        dangerousGoods.forEach(dangerousGood -> {
                            String properShippingName = dangerousGood.getShippingName();
                            dangerousGood.setShippingName(formatDGSProperShippingName(properShippingName));
                        });
                    }
                });
            }
    }

    public static void excludeCityFromHaulagePartyAddress(Contract copyOfContract, String workflowId, Subscription subscription) {
        List<String> includeEnhancements =
                subscription.getPreferenceMultiSelectValues(BK_INCLUDE_BOOKINGENHANCEMENTS);
        if (includeEnhancements == null || !includeEnhancements.contains(PreferenceBasedEnhancements.HAULAGE_PARTY_ADDRESS_CITY.getCode())) {
            copyOfContract.calcEquipment().forEach(equipment -> {
                if (equipment != null && equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null)
                    equipment.getHaulage().getPoints().forEach(point -> {
                        if (point != null && point.getHaulageParty() != null
                                && point.getHaulageParty().getAddress() != null
                                && StringUtils.isNotBlank(point.getHaulageParty().getAddress().getCity())) {
                            log.info("Removing city {} for Party {} from message for workflowId {}",
                                    point.getHaulageParty().getAddress().getCity(), point.getHaulageParty().getPartyRole(), workflowId);
                            point.getHaulageParty().getAddress().setCity(null);
                        }
                    });
            });
        }
    }

    private void excludeGoodsReferenceByType(Contract copyOfContract, GoodsReferenceType goodsReferenceType, String workflowId) {
            if (copyOfContract instanceof BookingRequestContract) {
                BookingRequestContract request = (BookingRequestContract) copyOfContract;
                log.info("Removing {} from the Request message for workflowId {}", goodsReferenceType.toString(),workflowId);
                if(request.getPackageDetails() != null && !request.getPackageDetails().isEmpty()){
                    request.getPackageDetails().forEach(packageDetail -> { 
                        if(packageDetail != null && packageDetail.getGoodsReferences() != null ) {
                        packageDetail.getGoodsReferences() //goods references is initialized
                            .removeIf(reference -> reference!=null && goodsReferenceType.equals(reference.getType()));}});
                }
            }else if (copyOfContract instanceof ConfirmPendingMessage) {
                ConfirmPendingMessage confirm = (ConfirmPendingMessage) copyOfContract;
                log.info("Removing {} from the Confirm message for workflowId {}", goodsReferenceType.toString(),workflowId);
                if(confirm.getPackageDetails() != null && !confirm.getPackageDetails().isEmpty()){
                    confirm.getPackageDetails().forEach(packageDetail -> {
                        if(packageDetail != null && packageDetail.getGoodsReferences() != null ) {
                            packageDetail.getGoodsReferences() //goods references is initialized
                                    .removeIf(reference -> reference!=null && goodsReferenceType.equals(reference.getType()));}});
                }
            }
        }

    public void excludeDGSVariant(Contract copyOfContract) {
        if (copyOfContract instanceof BookingRequestContract) {
            BookingRequestContract contract = (BookingRequestContract) copyOfContract;
            List<PackageDetails> packageDetails = contract.calcPackageDetails();
            if (packageDetails != null && !packageDetails.isEmpty()) {
                packageDetails.forEach(packageDetails1 -> {

                    List<DangerousGoods> dangerousGoods = packageDetails1.getDangerousGoods();
                    if (dangerousGoods != null && !dangerousGoods.isEmpty()) {
                        dangerousGoods.forEach(dangerousGoods1 -> {
                            dangerousGoods1.setUndgNumberVariant(null);
                            dangerousGoods1.setVariantDescription(null);
                            dangerousGoods1.setApplicableReg(null);
                            dangerousGoods1.setVariant(null);
                        });
                    }
                });
            }
        }
    }

    public static String formatDGSProperShippingName(String input) {

        if (StringUtils.isNotBlank(input)) {
                       
            // Find the index of the last uppercase letter
            int lastUppercaseIndex = -1;
            for (int i = 0; i < input.length(); i++) {
                if (Character.isUpperCase(input.charAt(i))) {
                    lastUppercaseIndex = i;
                }
            }
            
            // If no uppercase letter found, return the original string
            if (lastUppercaseIndex == -1) {
                return input;
            }
            
            // After the last uppercase, find the first lowercase letter
            int firstLowercaseAfter = -1;
            for (int i = lastUppercaseIndex + 1; i < input.length(); i++) {
                if (Character.isLowerCase(input.charAt(i))) {
                    firstLowercaseAfter = i;
                    break;
                }
            }
            
            // If no lowercase after last uppercase, keep everything
            if (firstLowercaseAfter == -1) {
                return input;
            }
            
            // Keep everything up to (but not including) the first lowercase after last uppercase
            String result = input.substring(0, firstLowercaseAfter);
            
            // Trim trailing whitespace and punctuation
            while (result.length() > 0) {
                char lastChar = result.charAt(result.length() - 1);
                if (!Character.isLetterOrDigit(lastChar) && lastChar != '.') {
                    result = result.substring(0, result.length() - 1);
                } else {
                    break;
                }
            }
            
            return result;
        }
            
        return input;
    }


    public boolean isValuePackActive(String bookerId, String addOnType) {

        
            if (StringUtils.isNotBlank(bookerId)) {
                List<ParticipantAddOn> participantAddOns = 
                        participantAddOnService.getParticipantAddOn(Integer.parseInt(bookerId), addOnType);
                if (participantAddOns != null && !participantAddOns.isEmpty()) {
                    ParticipantAddOn participantAddOn = participantAddOns.get(0);
                    return participantAddOn!=null?participantAddOn.isEffectiveStatus():false;
                }
            }
        
        return false;
    }

    public boolean isSendLegalTerms(String bookerId,Integer inttraCompanyId, boolean vpActive) {
        boolean sendLegalTerms;
        if(vpActive && StringUtils.isNotBlank(bookerId)
                && StringUtils.isNumeric(bookerId)
                && inttraCompanyId!=null && 
                inttraCompanyId.equals(Integer.valueOf(bookerId))) {
            sendLegalTerms = true;
        }else{
            sendLegalTerms = false;
        }
        return sendLegalTerms;
    }

    public boolean isVpActive(EnrichedAttributes enrichedAttributes, Integer inttraCompanyId) {
        List<TransactionParty> bookerParties = getMultiversionPartyByPartyRole(enrichedAttributes, PartyRole.Booker);

        if (bookerParties == null || bookerParties.isEmpty()) {
            return false;
        }

        TransactionParty booker = bookerParties.get(0);
        if (booker == null || StringUtils.isBlank(booker.getPartyId()) || !StringUtils.isNumeric(booker.getPartyId())) {
            return false;
        }

        String bookerId = booker.getPartyId();
        if (inttraCompanyId == null || !bookerId.equals(inttraCompanyId.toString())) {
            return false;
        }

        boolean vpActive = isValuePackActive(bookerId, "IONVB");
        log.info("Value Pack IONVB is {} for booker {}. This will be considered during subscription processing.", vpActive, bookerId);
        return vpActive;
    }

    public static List<TransactionParty> getMultiversionPartyByPartyRole(EnrichedAttributes resolvedAttributes, PartyRole partyRole) {
        Map<String, List<TransactionParty>> partyMap = resolvedAttributes
                .getMultiVersionAttributes()
                .getPartyMap();

        if (partyMap != null && partyMap.containsKey(partyRole.toString())) {
            return partyMap.get(partyRole.toString());
        }

        return null;
    }
}

