package com.inttra.mercury.booking.outbound;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.Subscription;
import java.util.Arrays;
import java.util.List;

public class OutboundSupport {

    public static TransactionParty getTransactionParty(String partyID, PartyRole role) {
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role.toString());
        party.setPartyINTTRACompanyId(partyID);
        party.setPartyName1(TestSupport.genRandomString("PARTY_NAME_"));

        return party;
    }

    public static TransactionParty getUnCodedTransactionPartyWithContact(PartyRole role) {
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role.toString());
        party.setPartyName1(TestSupport.genRandomString("PARTY_NAME_"));
        party.setContacts(Arrays.asList(Contact.builder().contactType(ContactType.NotificationContact).emails(Arrays.asList(role +
                "_email@e2open" +
                ".com")).build()));
        return party;
    }

    public static NetworkParticipant getNetworkParticipant(String partyID) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setInttraCompanyId(partyID);
        participant.setId(TestSupport.getRandomNumber());
        participant.setName(TestSupport.genRandomString("TEST_PARTY_"));
        participant.setAddress(Arrays.asList(Address.builder()
            .city(TestSupport.genRandomString("CITY_"))
            .country(TestSupport.genRandomString("COUNTRY_"))
            .geoLocationId(TestSupport.genRandomString("geoLocationID_"))
            .id(10)
            .postalCode(TestSupport.genRandomString("POSTALCODE_"))
            .street1(TestSupport.genRandomString("STREET1_"))
            .street2(TestSupport.genRandomString("STREET2_"))
            .street3(TestSupport.genRandomString("STREET3_"))
            .subdivision(TestSupport.genRandomString("SUBDIVISON_"))
            .build()));
        return participant;
    }

    public static com.inttra.mercury.booking.model.Common.Artifacts.Address getTransactionAddress() {
        return com.inttra.mercury.booking.model.Common.Artifacts.Address.builder()
            .street01(TestSupport.genRandomString("STREET1_"))
            .street02(TestSupport.genRandomString("STREET2_"))
            .city(TestSupport.genRandomString("CITY_"))
            .state(TestSupport.genRandomString("STATE_"))
            .postalCode(TestSupport.genRandomString("POSTCODE_"))
            .country(Country.builder().countryCodeValue("US").countryCodeType(CountryCodeType.ISO).countryName("United States").build())
            .build();

    }

    public static Location getLocation(int locationIdentifierValue, LocationType locationType) {
        Location location = new Location();
        location.setLocationType(locationType);
        location.setIdentifierValue(String.valueOf(locationIdentifierValue));
        return location;
    }

    public static LocationAdditionalInfo getLocationAdditionalInfo(int locationId,LocationType locationType) {
        LocationAdditionalInfo locationAdditionalInfo = new LocationAdditionalInfo();
        locationAdditionalInfo.setIdentifierValue(String.valueOf(locationId));
        locationAdditionalInfo.setLocationType(locationType);
        locationAdditionalInfo.setGeography(new Geography());
        locationAdditionalInfo.getGeography().setLocationId(locationId);

    System.out.println(locationAdditionalInfo.isResolved());
        return  locationAdditionalInfo;
    }

    public static Alias getTestAlias() {
        Alias alias = new Alias();
        alias.setAlias(TestSupport.genRandomString("TEST_ALIAS_"));
//        alias.setPrime(true); //// commented to revert ION-2403 changes as QA do not have bandwidth to test all Outbound maps in 22.4.3
        return alias;
    }

    public static List<Subscription> getStubbedSubscription() {
        Action action =  Action.builder()
                        .refId("10")
                        .actionType(ActionType.EDI)
                        .build();

        Action email_action = Action.builder()
                .refId("pritesh.motipara+bkint@inttra.com")
                .actionType(ActionType.EMAIL)
                .build();

        Action error_email = Action.builder()
                .refId("pritesh.motipara+bkint@inttra.com")
                .actionType(ActionType.ERROR_EMAIL)
                .build();

        return Arrays.asList(Subscription.builder()
                .actions(Arrays.asList(action, error_email, email_action))
                .inttraCompanyId(999999)
            .moduleType("Booking")
            .build());
    }

}
