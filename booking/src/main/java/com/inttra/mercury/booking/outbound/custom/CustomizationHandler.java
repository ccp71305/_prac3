package com.inttra.mercury.booking.outbound.custom;

import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Customization;
import com.mysql.cj.util.StringUtils;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Catch all class for custom changes requested by customers (carriers & shippers). Simplistic to meet current needs
 * can be generalized in future if needed.
 * 
 */
@Slf4j
@NoArgsConstructor
public class CustomizationHandler {
    
    static final String DEFAULT = "DEFAULT";
    
    private NetworkParticipantService networkParticipantService;
    private EdiCustomizations ediCustomizations;
    
    private Map<Integer, Map<String, String>> regionCustomizations;
    private Map<Integer, Map<String, String>> globalIds;
    
    @Inject
    public CustomizationHandler(CustomizationConfig config,
                                NetworkParticipantService networkParticipantService,
                                EdiCustomizations ediCustomizations) {
        regionCustomizations = (config.getRegionConfig() == null) ? Collections.EMPTY_MAP : config.getRegionConfig();
        globalIds = (config.getGlobalIdConfig() == null) ? Collections.EMPTY_MAP : config.getGlobalIdConfig();
        this.networkParticipantService = networkParticipantService;
        this.ediCustomizations = ediCustomizations;
    }
    
    
    public void customize(Integer subscriptTargetInttraCompanyId, 
    		Contract contract, 
    		Booking booking, 
    		MetaData metaData) {

    	BookingDetail latestCustomerBookingDetail = booking.getLatestCustomerBookingDetail();
    	if (latestCustomerBookingDetail != null) {
    		EnrichedAttributes customerAttributes = latestCustomerBookingDetail.getEnrichedAttributes();
    		applyRegionFileToken(subscriptTargetInttraCompanyId, customerAttributes, metaData);
    	}
    	applyGlobalId(subscriptTargetInttraCompanyId, contract, booking);
        applyFileTokens(booking, metaData);

    }
    

    /**
     * ZIM Specific handler to insert Region into file name based on Place of Receipt country location. Only resolved 
     * geography country is used to identify Place of Receipt country. This country is mapped to a region token that is
     * added to the Metadata Tokens so that 
     * @param subscriptTargetInttraCompanyId
     * @param attributes
     */
    void applyRegionFileToken(Integer subscriptTargetInttraCompanyId,
                              EnrichedAttributes attributes,
                              MetaData metaData) {
        Map<String, String> regionMappings = regionCustomizations.get(subscriptTargetInttraCompanyId);
        log.debug("Checking Region File Name Customization for: " + subscriptTargetInttraCompanyId);
        if (regionMappings != null) {
            log.debug("Mapping found for " + subscriptTargetInttraCompanyId);
            String region = attributes.getTransactionLocationInfoList()
                    .stream()
                    .filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
                    .findFirst()
                    .map(loc -> regionMappings.get(loc.getGeography().getCountryCode()))
                    .orElse(regionMappings.get(DEFAULT));
            log.debug("Region: " + region);
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_REGION, region);
        } else {
            log.debug("No Mappings found for: " + subscriptTargetInttraCompanyId);
        }
    }

    /**
     * **Placeholder**
     * Cosco customiztion to set a global id in outbound IFTMBF for customers. 
     * 
     * @param subscriptTargetInttraCompanyId
     * @param contract
     * @param booking
     */
    void applyGlobalId(Integer subscriptTargetInttraCompanyId, Contract contract, Booking booking) {
        Map<String, String> globalIdMappings = globalIds.get(subscriptTargetInttraCompanyId);
        log.debug("Checking Global ID Customization for: " + subscriptTargetInttraCompanyId);
        if (globalIdMappings != null) {
            log.debug("Global ID Mapping found for " + subscriptTargetInttraCompanyId);

            TransactionParty booker = booking.calcBooker();

            if (booker != null) {
                Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(booker.getPartyId());
                String salesGlobalId = participant.map(p -> {
                    return p.getGlobalId();
                }).orElse(null);
                
                String globalId = globalIdMappings.get(salesGlobalId);
                if (!StringUtils.isNullOrEmpty(globalId)) {
                    contract.setGlobalId(globalId);
                    log.debug("GlobalID: " + globalId);
                } else {
                    contract.setGlobalId(globalIdMappings.get(DEFAULT));
                    log.debug("No Global ID Mappings found for: " + subscriptTargetInttraCompanyId);
                }
            }
        }
    }

    private void applyFileTokens(Booking booking, MetaData metaData) {
        
        if (!StringUtils.isNullOrEmpty(booking.getBookerId())) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_SUBMITTERID, booking.getBookerId());
        }

        String carrierPartyId = booking.calcCarrier().getPartyINTTRACompanyId();
        if (!StringUtils.isNullOrEmpty(carrierPartyId)) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_CARRIERID, carrierPartyId);
        }

        String inttraReferenceNumber = booking.getInttraReferenceNumber();
        if (!StringUtils.isNullOrEmpty(inttraReferenceNumber)) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_INTTRAREF, inttraReferenceNumber);
        }

        String shipmentId = booking.getShipmentId();
        if (!StringUtils.isNullOrEmpty(shipmentId)) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_SHIPMENTID, shipmentId);
        }
        
        String contractNumber = booking.calcContractNumber();
        if(!StringUtils.isNullOrEmpty(contractNumber)) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER, "_"+contractNumber);
        }else {
            // Contract Number is optional in IG. 
            // Per requirement in ION-7700, the format for the IPF file name pattern for the JSON_IFTMBF Outbound
            // will be like [format]2_[randomSequence]_[gmtDateTime]_[submitterId][_contractNumber]
            // Empty String is set in Projections so that Token resolution happens as per the 
            // above requirement in Distributor 
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_CONTRACT_NUMBER, "");
        }
    }

    public boolean applyCompanySpecificEDICustomizations(Contract contract, EnrichedAttributes enrichedAttributes, List<Customization> customizations, List<BRReference> customerReferences) {

        boolean allCustomizationsExecuted = true;
        try {
            if (customizations != null && !customizations.isEmpty()) {
                String carrierSCAC = enrichedAttributes.getResolvedParty(PartyRole.Carrier).getPartyScac();
                for (Customization customization : customizations) {
                    if (processCustomization(customization)) {
                        try {
                            Method customizationMethod = EdiCustomizations.class.getMethod(customization.getName(), Contract.class, String.class, List.class, List.class);
                            allCustomizationsExecuted = (allCustomizationsExecuted && (boolean) customizationMethod.invoke(ediCustomizations, contract, carrierSCAC, customization.getCarrierSCACs(), customerReferences));
                            if(!allCustomizationsExecuted){
                                return false;
                            }
                        } catch (NoSuchMethodException e) {
                            log.error("Customization: " + customization.getName() + " doesn't exists", e);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            log.error("Error in Customization Handler", e);
                        }
                        catch(Exception e){
                            log.error("Common exception in Customization Handler", e);
                            return false;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Error in Applying EDI customization", ex);
        }

        return allCustomizationsExecuted;
    }

    public void applyCommonEDICustomizations(Contract contract, List<BRReference> customerReferences) {
        /*
         *   Remove the following Carrier references (if they exist). Applicable for all customers/carriers.
         *   1. Shipper's Reference number (SI)
         *   2. Freight Forwarders Reference Number (FF)
         *   3. Purchase Order Number (ON)
         *   4. Contract Party Reference Number (AGB)
         */
        List<BCReference> references = null;
        if (contract.getBookingStateValue().equals(BookingState.CONFIRM) ||
            contract.getBookingStateValue().equals(BookingState.PENDING)) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            references = confirmPendingMessage.getReferences();
        } else if (contract.getBookingStateValue().equals(BookingState.DECLINE) ||
                contract.getBookingStateValue().equals(BookingState.REPLACE)) {
            DeclineReplaceMessage declineReplaceMessage = (DeclineReplaceMessage) contract;
            references = declineReplaceMessage.getReferences();
        }

        if (references != null && !references.isEmpty()) {
                removeCarrierReferencesIfPresent(references, customerReferences);
        }
    }

    private boolean processCustomization(Customization customization) {
        return customization.isEnabled();
    }

    private void removeCarrierReferencesIfPresent(List<BCReference> allReferences, List<BRReference> customerRefererences) {
        if (customerRefererences != null && !customerRefererences.isEmpty()) {
            List<String> ffNumberList = getCustomerReferenceValues(customerRefererences, BRReferenceType.FreightForwarderRefNumber);
            List<String> srNumberList = getCustomerReferenceValues(customerRefererences, BRReferenceType.ShipperReferenceNumber);
            List<String> poNumberList = getCustomerReferenceValues(customerRefererences, BRReferenceType.PurchaseOrderNumber);
            List<String> contractPartyNumberList = getCustomerReferenceValues(customerRefererences, BRReferenceType.ContractPartyReferenceNumber);
            List<String> outboundBookingAgentRefNum = getCustomerReferenceValues(customerRefererences, BRReferenceType.OutboundBookingAgentRefNumber);
            removeCarrierReference(allReferences, BCReferenceType.FreightForwarderRefNumber, ffNumberList);
            removeCarrierReference(allReferences, BCReferenceType.ShipperReferenceNumber, srNumberList);
            removeCarrierReference(allReferences, BCReferenceType.PurchaseOrderNumber, poNumberList);
            removeCarrierReference(allReferences, BCReferenceType.ContractPartyReferenceNumber, contractPartyNumberList);
            removeCarrierReference(allReferences, BCReferenceType.OutboundBookingAgentRefNumber, outboundBookingAgentRefNum);
        }
    }

    private void removeCarrierReference(List<BCReference> allReferences, BCReferenceType referenceType, List<String> customerValuesList) {
        if (customerValuesList != null && !customerValuesList.isEmpty()) {
            // Remove Carrier values of same type which don't exist in the customer list
            allReferences.removeIf(f -> f.getReferenceType() == referenceType && !customerValuesList.contains(f.getReferenceValue()));
        } else {
            allReferences.removeIf(f -> f.getReferenceType() == referenceType);
        }
    }

    public static List<BCReference> getReferences(List<BCReference> references, BCReferenceType bcReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(bcReferenceType))
                .collect(Collectors.toList());
    }

    public static String getReferenceValue(List<BCReference> references, BCReferenceType bcReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(bcReferenceType))
                .map(BCReference::getReferenceValue)
                .findFirst()
                .orElse(null);
    }

    public static List<String> getCustomerReferenceValues(List<BRReference> references, BRReferenceType brReferenceType) {
        return references.stream()
                .filter(ref -> ref.getReferenceType()!= null && ref.getReferenceType().equals(brReferenceType))
                .map(BRReference::getReferenceValue)
                .collect(Collectors.toList());
    }
}
