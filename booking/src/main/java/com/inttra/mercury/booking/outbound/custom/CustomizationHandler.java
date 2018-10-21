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

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Catch all class for custom changes requested by customers (carriers & shippers). Simplistic to meet current needs
 * can be generalized in future if needed.
 * 
 */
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
                                 Map<String, String> tokens) {
        
        EnrichedAttributes customerAttributes = booking.getLatestCustomerBookingDetail().getEnrichedAttributes();
        
        applyRegionFileToken(subscriptTargetInttraCompanyId, customerAttributes, tokens);
        applyGlobalId(subscriptTargetInttraCompanyId, customerAttributes, tokens);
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
                              Map<String, String> tokens) {
        Map<String, String> regionMappings = regionCustomizations.get(subscriptTargetInttraCompanyId);

        if (regionMappings != null) {
            String region = attributes.getTransactionLocationInfoList()
                    .stream()
                    .filter(x -> x.getLocationType() == LocationType.PlaceOfReceipt)
                    .findFirst()
                    .map(loc -> regionMappings.get(loc.getGeography().getCountryCode()))
                    .orElse(regionMappings.get(DEFAULT));
            tokens.put(MetaData.Projection.FILE_TOKEN_REGION, region);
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
    void applyGlobalId(Integer subscriptTargetInttraCompanyId, EnrichedAttributes attributes, 
                       Map<String, String> tokens) {
    }
    
}
