package com.inttra.mercury.rates;

import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.participant.model.ParticipantIdentifier;
import com.inttra.mercury.rates.spot.model.canonical.Container;

import java.util.Arrays;
import java.util.List;

public class SharedTestUtil {

    public static NetworkParticipant createNetworkParticipant(String scac) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setScacCode(scac);
        networkParticipant.setId(scac.hashCode());
        networkParticipant.setInttraCompanyId(scac.hashCode());
        networkParticipant.setName(scac);
        List<ParticipantIdentifier> identifiers = Arrays.asList(new ParticipantIdentifier(), new ParticipantIdentifier());
        identifiers.get(0).setType("scacCode");
        identifiers.get(0).setValue(scac);
        identifiers.get(1).setType("inttraCompanyId");
        identifiers.get(1).setValue(String.valueOf(scac.hashCode()));
        networkParticipant.setIdentifier(identifiers);
        return networkParticipant;
    }

    public static Geography createGeography(String unloc) {
        Geography geography = new Geography();
        geography.setUnLocode(unloc);
        geography.setLocationName(unloc);
        geography.setCountryName(unloc);
        geography.setSubdivisionName(unloc);
        return geography;
    }

    public static Container createCanonicalContainer(int count, String code) {
        Container container = new Container();
        container.setCount(count);
        container.setIsoCode(code);
        return container;
    }
}
