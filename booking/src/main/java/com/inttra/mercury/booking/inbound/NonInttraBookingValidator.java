package com.inttra.mercury.booking.inbound;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.PartyLocator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
/**
 * This component encapsulates the necessary checks to enable NIB (non-inttra booking) processing in cloud 
 * These checks or safe guards include 
 * <li>checks the ssm parameter value for config attribute "nonInttraEnabled" is true</li>
 * <li>checks the resolved carrier party in the CPD message has the OptionalValidation rule name "standAloneBookingMigrated" turned on</li>
 * Finally it will check that the given CPD message is a true non-inttra booking and not an INTTRA split reconfirm 
 * An Inttra Split reconfirm could present itself without an Inttra Reference number 
 */
public class NonInttraBookingValidator {
    private final BookingConfig config;
    private final OptionalValidationsService optionalValidationsService;
    private final PartyLocator partyLocator;
    private static final String STAND_ALONE_BOOKING_MIGRATED = "standAloneBookingMigrated";
    
    @Inject
    public NonInttraBookingValidator(BookingConfig config, 
                                     OptionalValidationsService optionalValidationsService,
                                     PartyLocator partyLocator){
        this.config = config;
        this.optionalValidationsService = optionalValidationsService;
        this.partyLocator = partyLocator;
    }
    
    public boolean shouldProcessNonInttraBooking(ConfirmPendingMessage carrierRequest){
        return isNonInttraProcessingEnabled() && isCarrierEnabled(carrierRequest.getParty(PartyRole.Carrier));   
        // TODO add OCBN check to rule out a split reconfirm 
    }
    
    private boolean isCarrierEnabled(Party carrier) {
        // resolve the carrier party 
        Party resolvedParty = partyLocator.resolveCarrier(carrier);
        if (resolvedParty == null || StringUtils.isBlank(resolvedParty.getPartyId())) {
            log.error("Carrier party could not be resolved.");
            throw new RuntimeException("Carrier party could not be resolved.");
        }
        
        List<OptionalValidation> carrierOVs = this.optionalValidationsService.getOptionalValidations(resolvedParty.getPartyId());
        Optional<OptionalValidation> optionalValidation = Optional.empty();
        if (carrierOVs != null && carrierOVs.size() > 0) {
            optionalValidation = carrierOVs
                .stream()
                .filter(ov -> ov.getRuleName().equalsIgnoreCase(STAND_ALONE_BOOKING_MIGRATED))
                .findFirst();
        }
        return optionalValidation.isPresent();
        
    }
    
    private boolean isNonInttraProcessingEnabled() {
        if (config != null) {
            return Boolean.valueOf(config.getNonInttraEnabled());
        } else {
            log.info("Please configure a valid choice for non-Inttra processing.");
            return false;
        }
    }
}
