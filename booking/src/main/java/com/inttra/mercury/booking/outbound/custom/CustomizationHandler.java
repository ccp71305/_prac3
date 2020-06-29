package com.inttra.mercury.booking.outbound.custom;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Catch all class for custom changes requested by customers (carriers & shippers). Simplistic to meet current needs
 * can be generalized in future if needed.
 * 
 */
@Slf4j
public class CustomizationHandler {
    
    static final String DEFAULT = "DEFAULT";
    
    private NetworkParticipantService networkParticipantService;
    
    private Map<Integer, Map<String, String>> regionCustomizations;
    private Map<Integer, Map<String, String>> globalIds;
    
    @Inject
    public CustomizationHandler(CustomizationConfig config, NetworkParticipantService networkParticipantService) {
        regionCustomizations = (config.getRegionConfig() == null) ? Collections.EMPTY_MAP : config.getRegionConfig();
        globalIds = (config.getGlobalIdConfig() == null) ? Collections.EMPTY_MAP : config.getGlobalIdConfig();
        this.networkParticipantService = networkParticipantService;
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
}
