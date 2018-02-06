package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.service.PlatformService;
import javax.inject.Inject;

public class HeaderLocationEnrichment {

    private PlatformService platformService;
    private GeographyService geographyService;


    @Inject
    public  HeaderLocationEnrichment(PlatformService platformService, GeographyService geographyService){
        this.geographyService = geographyService;
        this.platformService = platformService;
    }
    
    public Contract enrichOutboundHeaderLocation(Contract inputContract,ResolvedAttributes resolvedAttributes){
        try{
            NetworkParticipant carrierNetworkParticipant =  getCarrierNetworkParticipant(resolvedAttributes);

            if(carrierNetworkParticipant == null){
                throw  new IllegalArgumentException("Not able to resolve carrier.");
            }

            ((BookingRequestContract)inputContract).getTransactionLocations().forEach(brTransactionLocation -> brTransactionLocation.);
        }
        catch (Exception ex){
            ex.printStackTrace();
        }

        
    }
    
    
    private NetworkParticipant getCarrierNetworkParticipant(ResolvedAttributes resolvedAttributes){
        String carrierInttraCompanyId = resolvedAttributes.getTransactionPartyList()
            .stream()
            .filter(party -> party.getPartyRole() == PartyRole.Carrier)
            .map(party -> party.getPartyId())
            .findFirst().orElse(null);
        
        return platformService.resolveInttraId(carrierInttraCompanyId);
    }
}
