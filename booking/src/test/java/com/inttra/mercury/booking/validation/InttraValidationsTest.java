package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InttraValidationsTest {

    private OptionalValidationsService optionalValidationsService;
    private InttraValidations inttraValidations;
    private ValidationContext validationContext;

    @BeforeEach
    public void setUp() throws Exception {
        optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        inttraValidations = new InttraValidations(optionalValidationsService);
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @Test
    public void testBookingRequesterWithSanctionedCountries() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Booker, populateParty(PartyRole.Booker, "RU"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditions());
        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        partyMap.put(PartyRole.Booker, populateParty(PartyRole.Booker, "US"));

        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);
    }

    @Test
    public void testBookerWithSanctionedCountries() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "RU"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditions());
        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "US"));
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);
    }

    @Test
    public void testBookingLocationsWithSanctionedCountries() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "US"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditions());
        Set<LocationAdditionalInfo> locations = new HashSet<>();
        LocationAdditionalInfo pod =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfDelivery).countryIdentifierValue("RU").build();
        LocationAdditionalInfo por =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfReceipt).countryIdentifierValue("IN").build();
        locations.add(pod);
        locations.add(por);
        Mockito.when(validationContext.getTransactionLocationAddInfoList()).thenReturn(locations);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        pod.setCountryIdentifierValue("SG");
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);

        por.setCountryIdentifierValue("RU");
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");
    }

    @Test
    public void testNonConditionLoc() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "US"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditions());
        Set<LocationAdditionalInfo> locations = new HashSet<>();
        LocationAdditionalInfo pod =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfDelivery).geography(Geography.builder().unLocode("INDEL").build()).countryIdentifierValue("AR").build();
        LocationAdditionalInfo por =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfReceipt).geography(Geography.builder().unLocode("ABCDE").build()).countryIdentifierValue("IN").build();
        locations.add(pod);
        locations.add(por);
        Mockito.when(validationContext.getTransactionLocationAddInfoList()).thenReturn(locations);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);

    }

    @Test
    public void testAllConditionLoc() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "RU"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditionsWithAllowedPLOR());
        Set<LocationAdditionalInfo> locations = new HashSet<>();
        LocationAdditionalInfo pod =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfDelivery).geography(Geography.builder().unLocode("INDEL").build()).countryIdentifierValue("RU").build();
        LocationAdditionalInfo por =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfReceipt).geography(Geography.builder().unLocode("ABCDE").build()).countryIdentifierValue("BY").build();
        locations.add(pod);
        locations.add(por);
        Mockito.when(validationContext.getTransactionLocationAddInfoList()).thenReturn(locations);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        pod.setGeography(Geography.builder().unLocode("RUODI").build());
       validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

    }


    @Test
    public void testWithAllowedUNLOC() {
        BookingRequestContract contract = new BookingRequestContract();
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Requestor, populateParty(PartyRole.Requestor, "US"));
        Mockito.when(validationContext.getResolvedParties()).thenReturn(partyMap);
        mockGetOptionalValidations(getConditionsWithAllowedPLOR());
        Set<LocationAdditionalInfo> locations = new HashSet<>();
        LocationAdditionalInfo pod =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfDelivery).countryIdentifierValue("RU").build();
        LocationAdditionalInfo por =
                LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfReceipt).geography(Geography.builder().unLocode("RUODI").build()).countryIdentifierValue("IN").build();
        locations.add(pod);
        locations.add(por);
        Mockito.when(validationContext.getTransactionLocationAddInfoList()).thenReturn(locations);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);

        pod.setCountryIdentifierValue("RU");
        por.setGeography(Geography.builder().unLocode("RUXXX").build());
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        por.setGeography(Geography.builder().unLocode("RUREN").build());
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertEquals(validationErrors.size(), 0);
    }

    private TransactionParty populateParty(PartyRole partyRole, String countryCode) {
        Address address =
                Address.builder().country(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder().countryCodeValue(
                        countryCode).build()).build();
        TransactionParty party = new TransactionParty();
        party.setRole(partyRole);
        party.setAddress(address);
        return party;
    }



    private void mockGetOptionalValidations(List<Condition> conditions) {
        OptionalValidation optionalValidation =
                OptionalValidation.builder().ruleName(InttraValidations.DISABLE_BOOKING_FOR_LOCATIONS)
                        .moduleType(ModuleType.Booking).conditions(conditions).validationType("error").build();
        List<OptionalValidation> optionalValidations = new ArrayList<>();
        optionalValidations.add(optionalValidation);
        Mockito.when(optionalValidationsService.getOptionalValidations("1000")).thenReturn(optionalValidations);

        Party dummyParty = TransactionParty.builder().build();
        Mockito.when(validationContext.getBooker()).thenReturn(dummyParty);
        Mockito.when(validationContext.getCarrier()).thenReturn(dummyParty);

    }

    @NotNull
    private static List<Condition> getConditions() {
        List<Condition> conditions = new ArrayList<>();

        List<String> values = new ArrayList<>();
        values.add("RU");
        values.add("BY");
        Condition plorCondtion = Condition.builder().values(values).targetType(TargetType.PLACE_OF_RECEIPT).valueType(ValueType.COUNTRY_CODE).build();
        conditions.add(plorCondtion);


        Condition plodCondition = Condition.builder().values(values).targetType(TargetType.PLACE_OF_DELIVERY).valueType(ValueType.COUNTRY_CODE).build();
        conditions.add(plodCondition);

        List<String> bookerValues = new ArrayList<>();
        bookerValues.add("RU");
        Condition bookerCondition = Condition.builder().values(bookerValues).targetType(TargetType.SUBMITTER_LOCATION).build();
        conditions.add(bookerCondition);
        return conditions;
    }


    @NotNull
    private static List<Condition> getConditionsWithAllowedPLOR() {
        List<Condition> conditions = new ArrayList<>();

        List<String> values = new ArrayList<>();
        values.add("RU");
        values.add("BY");
        Condition plorCondtion = Condition.builder().values(values).targetType(TargetType.PLACE_OF_RECEIPT).valueType(ValueType.COUNTRY_CODE).build();
        conditions.add(plorCondtion);


        Condition plodCondition = Condition.builder().values(values).targetType(TargetType.PLACE_OF_DELIVERY).valueType(ValueType.COUNTRY_CODE).build();
        conditions.add(plodCondition);

        List<String> bookerValues = new ArrayList<>();
        bookerValues.add("RU");
        Condition bookerCondition = Condition.builder().values(bookerValues).targetType(TargetType.SUBMITTER_LOCATION).build();
        conditions.add(bookerCondition);

        List<String> unlocValues = new ArrayList<>();
        unlocValues.add("RUODI");
        unlocValues.add("RUREN");
        Condition plorUNLOCCondtion = Condition.builder().values(unlocValues).targetType(TargetType.PLACE_OF_RECEIPT).valueType(ValueType.UNLOC).build();
        conditions.add(plorUNLOCCondtion);

        Condition plodUNLOCCondtion = Condition.builder().values(unlocValues).targetType(TargetType.PLACE_OF_DELIVERY).valueType(ValueType.UNLOC).build();
        conditions.add(plodUNLOCCondtion);

        return conditions;
    }
}