package com.inttra.mercury.booking.outbound.custom;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.subscription.model.Customization;
import com.mysql.cj.util.StringUtils;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
     * @param contract
     * @param attributes
     * @param tokens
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
     * @param attributes
     * @param tokens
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

        if (!StringUtils.isNullOrEmpty(booking.calcCarrier().getPartyINTTRACompanyId())) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_CARRIERID, booking.calcCarrier().getPartyINTTRACompanyId());
        }

        if (!StringUtils.isNullOrEmpty(booking.getInttraReferenceNumber())) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_INTTRAREF, booking.getInttraReferenceNumber());
        }

        if (!StringUtils.isNullOrEmpty(booking.getShipmentId())) {
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_SHIPMENTID, booking.getShipmentId());
        }
    }


    public boolean ApplyCompanySpecificEDICustomizations(Contract contract, EnrichedAttributes enrichedAttributes, List<Customization> customizations) {

        try {
            if (customizations != null && !customizations.isEmpty()) {
                String carrierSCAC = enrichedAttributes.getResolvedParty(PartyRole.Carrier).getPartyScac();
                for (Customization customization : customizations) {
                    if (processCustomization(customization, carrierSCAC)) {
                        try {
                            Method customizationMethod = EdiCustomizations.class.getMethod(customization.getName(), Contract.class, String.class);
                            return (boolean) customizationMethod.invoke(ediCustomizations, contract, carrierSCAC);
                        } catch (NoSuchMethodException e) {
                            log.error("Customization: " + customization.getName() + " doesn't exists", e);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            log.error("Error in Customization Handler", e);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Error in Applying EDI customization", ex);
        }

        return true;
    }

    private boolean processCustomization(Customization customization, String carrierSCAC) {
        return customization.isEnabled() && (customization.getCarrierSCACs() == null ||
                                                customization.getCarrierSCACs().isEmpty() ||
                                                customization.getCarrierSCACs().contains(carrierSCAC));
    }
}
