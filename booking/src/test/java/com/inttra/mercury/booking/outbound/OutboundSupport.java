package com.inttra.mercury.booking.outbound;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

public class OutboundSupport {

    public static TransactionParty getTransactionParty(String partyID, PartyRole role){
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role.toString());
        party.setPartyINTTRACompanyId(partyID);
        party.setPartyName(TestSupport.genRandomString("PARTY_NAME_"));

        return party;
    }

    public static NetworkParticipant getNetworkParticipant(String partyID){
        NetworkParticipant participant = new NetworkParticipant();
        participant.setInttraCompanyId(partyID);
        participant.setId(TestSupport.getRandomNumber());
        participant.setName(TestSupport.genRandomString("TEST_PARTY_"));
        return participant;
    }

    public static Location getLocation(int locationIdentifierValue, LocationType locationType){
        Location location = new Location();
        location.setLocationType(locationType);
        location.setIdentifierValue(String.valueOf(locationIdentifierValue));
        return location;
    }

    public static LocationAdditionalInfo getLocationAdditionalInfo(int locationId,LocationType locationType){
        LocationAdditionalInfo locationAdditionalInfo = new LocationAdditionalInfo();
        locationAdditionalInfo.setIdentifierValue(String.valueOf(locationId));
        locationAdditionalInfo.setLocationType(locationType);
        locationAdditionalInfo.setGeography(new Geography());
        locationAdditionalInfo.getGeography().setLocationId(locationId);

    System.out.println(locationAdditionalInfo.isResolved());
        return  locationAdditionalInfo;
    }

    public static Alias getTestAlias(){
        Alias alias = new Alias();
        alias.setAlias(TestSupport.genRandomString("TEST_ALIAS_"));
        return alias;
    }

}
