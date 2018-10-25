package com.inttra.mercury.booking.outbound.custom;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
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
    
    private Map<Integer, Map<String, String>> regionCustomizations;
    
    @Inject
    public CustomizationHandler(CustomizationConfig config) {
        regionCustomizations = (config.getRegionConfig() == null) ? Collections.EMPTY_MAP : config.getRegionConfig();
    }
    
    
    public void customize(Integer subscriptTargetInttraCompanyId, 
                                 Contract contract, 
                                 Booking booking, 
                                 MetaData metaData) {
        
        EnrichedAttributes customerAttributes = booking.getLatestCustomerBookingDetail().getEnrichedAttributes();
        
        applyRegionFileToken(subscriptTargetInttraCompanyId, customerAttributes, metaData);
        applyGlobalId(subscriptTargetInttraCompanyId, customerAttributes);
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
        log.info("Checking Region File Name Customization for: " + subscriptTargetInttraCompanyId);
        if (regionMappings != null) {
            log.info("Mapping found for " + subscriptTargetInttraCompanyId);
            String region = attributes.getTransactionLocationInfoList()
                    .stream()
                    .filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
                    .findFirst()
                    .map(loc -> regionMappings.get(loc.getGeography().getCountryCode()))
                    .orElse(regionMappings.get(DEFAULT));
            log.info("Region: " + region);
            metaData.getProjections().put(MetaData.Projection.FILE_TOKEN_REGION, region);
        } else {
            log.info("No Mappings found for: " + subscriptTargetInttraCompanyId);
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
    void applyGlobalId(Integer subscriptTargetInttraCompanyId, EnrichedAttributes attributes) {
    }
    
}
