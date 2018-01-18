package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.client.NetworkLocationServiceClient;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkLocation;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import javax.inject.Inject;

// Mercury Services
public class PlatformLocationService {

    private NetworkLocationServiceClient networkLocationServiceClient;

    @Inject
    public PlatformLocationService(NetworkLocationServiceClient networkLocationServiceClient){
        this.networkLocationServiceClient = networkLocationServiceClient;
    }


    public NetworkLocation getLocationFromUNCLocationCode(String unclocationCode){
        return networkLocationServiceClient.getLocationFromUNCLOCCode(unclocationCode);
    }

    public LocationAlias getAliasForLocation(String aliasLocationName, Integer ownerNetworkParticipantId){
       return networkLocationServiceClient.getAlias(ownerNetworkParticipantId,aliasLocationName);
    }
}
