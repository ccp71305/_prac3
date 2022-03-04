package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;

public class InttraValidationsTest {

    private OptionalValidationsService optionalValidationsService;
    private InttraValidations inttraValidations;
    private ValidationContext validationContext;

    @Before
    public void setUp() throws Exception {
        optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        inttraValidations = new InttraValidations(optionalValidationsService);
        validationContext = Mockito.mock(ValidationContext.class);
        mockGetOptionalValidations();

    }

    @Test
    public void testBookingRequesterWithSanctionedCountries() {
        BookingRequestContract contract = new BookingRequestContract();
        Address address = populateRequesterAddress(contract);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.size() == 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        address.getCountry().setCountryCodeValue("US");
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.size() == 0);
    }

    @Test
    public void testBookingLocationsWithSanctionedCountries() {
        BookingRequestContract contract = new BookingRequestContract();
        Address address = populateRequesterAddress(contract);
        address.getCountry().setCountryCodeValue("US");

        List<Location> locations = new ArrayList<>();
        Location pod =
                Location.builder().locationType(LocationType.PlaceOfDelivery).country(Country.builder().countryCodeValue("RU").build()).build();
        Location por =
                Location.builder().locationType(LocationType.PlaceOfReceipt).country(Country.builder().countryCodeValue("IN").build()).build();
        locations.add(pod);
        locations.add(por);
        contract.setTransactionLocations(locations);

        List<ValidationError> validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.size() == 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");

        pod.getCountry().setCountryCodeValue("SG");
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.size() == 0);

        por.getCountry().setCountryCodeValue("RU");
        validationErrors = inttraValidations.isBookingFromOrToSanctionedCountry(contract,
                validationContext);
        Assert.assertNotNull(validationErrors);
        Assert.assertTrue(validationErrors.size() == 1);
        Assert.assertEquals(validationErrors.get(0).getCode(), "UNAUTHORIZED_TRANSACTION");
    }

    private Address populateRequesterAddress(BookingRequestContract contract) {
        List<TransactionParty> parties = new ArrayList<>();
        Address address = Address.builder().country(Country.builder().countryCodeValue("RU").build()).build();
        TransactionParty requester = new TransactionParty();
        requester.setRole(PartyRole.Requestor);
        requester.setAddress(address);
        parties.add(requester);
        contract.setParties(parties);
        return address;
    }

    private void mockGetOptionalValidations() {
        List<Condition> conditions = new ArrayList<>();
        List<String> values = new ArrayList<>();
        values.add("RU");
        Condition condition = Condition.builder().values(values).build();
        conditions.add(condition);
        OptionalValidation optionalValidation =
                OptionalValidation.builder().ruleName(InttraValidations.DISABLE_BOOKING_FOR_LOCATIONS)
                        .moduleType(ModuleType.Booking).conditions(conditions).validationType("error").build();
        List<OptionalValidation> optionalValidations = new ArrayList<>();
        optionalValidations.add(optionalValidation);
        Mockito.when(optionalValidationsService.getOptionalValidations("1000")).thenReturn(optionalValidations);
    }
}