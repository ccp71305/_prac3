package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SpotRatePreferenceTest {

     OptionalValidationsService optionalValidationsService;
     NetworkParticipantService networkParticipantService;
     GeographyService geographyService;
     SpotRatePreference spotRatePreference;
     public static final String CARRIER_COMPANY_ID = "800000";
    public static final String BOOKER_COMPANY_ID = "800001";

     @BeforeEach
    void setUp(){
        optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        networkParticipantService = Mockito.mock(NetworkParticipantService.class);
        geographyService = Mockito.mock(GeographyService.class);
        spotRatePreference = new SpotRatePreference(optionalValidationsService, networkParticipantService, geographyService);

     }

     @Test
     void testIsSpotRateBookingAllowed(){

         List<OptionalValidation> ovList = new ArrayList<>();
         OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                 .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                 .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKER)
                 .valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.IN).values(Collections.singletonList(BOOKER_COMPANY_ID)).build())).build();
         OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
         ovList.add(ov1);
         ovList.add(ov2);

         when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
         Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
         when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
         when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

         boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
         Assertions.assertTrue(pref);
         verify(geographyService, times(1)).getGeographyById(any());
         verify(geographyService, times(1)).getCountryByName(any());

     }

    @Test
    void testIsSpotRateBookingAllowedEqual(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.EQ).values(Collections.singletonList(BOOKER_COMPANY_ID)).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertTrue(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }

    @Test
    void testIsSpotRateBookingNotAllowedIn(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.NOT_IN).values(Collections.singletonList(BOOKER_COMPANY_ID)).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertFalse(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }

    @Test
    void testIsSpotRateBookingAllowedCountryCode(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
                        .valueType(ValueType.COUNTRY_CODE).operator(Operator.STARTS_WITH).values(Collections.singletonList("US")).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertTrue(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }

    @Test
    void testIsSpotRateBookingAllowedCountryCodeContains(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
                        .valueType(ValueType.COUNTRY_CODE).operator(Operator.CONTAINS).values(Collections.singletonList("US")).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertTrue(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }

    @Test
    void testIsSpotRateBookingAllowedCountryCodeNotEq(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
                        .valueType(ValueType.COUNTRY_CODE).operator(Operator.NOT_EQ).values(Collections.singletonList("US")).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertFalse(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }


    @Test
    void testIsSpotRateBookingAllowedCountryCodeInvalidValueType(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKERS_LOCATION)
                        .valueType(ValueType.INTTRA_COMPANY_ID).operator(Operator.NOT_EQ).values(Collections.singletonList("US")).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertFalse(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }

    @Test
    void testIsSpotRateBookingAllowedCountryCodeInvalidTargetType(){

        List<OptionalValidation> ovList = new ArrayList<>();
        OptionalValidation ov1 = OptionalValidation.builder().moduleType(ModuleType.Booking)
                .inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("spotRateBookingAllowed")
                .conditionOperator(ConditionOperator.AND).conditions(Collections.singletonList(Condition.builder().targetType(TargetType.BOOKING_OFFICE)
                        .valueType(ValueType.COUNTRY_CODE).operator(Operator.NOT_EQ).values(Collections.singletonList("US")).build())).build();
        OptionalValidation ov2 = OptionalValidation.builder().moduleType(ModuleType.Booking).inttraCompanyId(Integer.parseInt(CARRIER_COMPANY_ID)).ruleName("testOVCache-getList-2").build();
        ovList.add(ov1);
        ovList.add(ov2);

        when(optionalValidationsService.getOptionalValidations(any())).thenReturn(ovList);
        Mockito.when(networkParticipantService.getByInttraCompanyId(any())).thenReturn(Optional.ofNullable(getNetworkParticipant(BOOKER_COMPANY_ID)));
        when(geographyService.getGeographyById(any())).thenReturn(Optional.ofNullable(Geography.builder().countryCode("").build()));
        when(geographyService.getCountryByName(any())).thenReturn(Optional.ofNullable(Country.builder().id(1).identifiers(Collections.singletonList(CountryIdentifier.builder().type(CountryIdentifierType.ISOAlpha2).value("US").build())).build()));

        boolean pref = spotRatePreference.isSpotRateBookingAllowed(CARRIER_COMPANY_ID,BOOKER_COMPANY_ID);
        Assertions.assertFalse(pref);
        verify(geographyService, times(1)).getGeographyById(any());
        verify(geographyService, times(1)).getCountryByName(any());

    }


    public NetworkParticipant getNetworkParticipant(String partyID) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setInttraCompanyId(partyID);
        participant.setId(TestSupport.getRandomNumber());
        participant.setName(TestSupport.genRandomString("TEST_PARTY_"));
        participant.setAddress(Arrays.asList(Address.builder()
                .city(TestSupport.genRandomString("CITY_"))
                .country("INDIA")
                .geoLocationId("123")
                .id(10)
                .postalCode(TestSupport.genRandomString("POSTALCODE_"))
                .street1(TestSupport.genRandomString("STREET1_"))
                .street2(TestSupport.genRandomString("STREET2_"))
                .street3(TestSupport.genRandomString("STREET3_"))
                .subdivision(TestSupport.genRandomString("SUBDIVISON_"))
                .build()));
        return participant;
    }

}
