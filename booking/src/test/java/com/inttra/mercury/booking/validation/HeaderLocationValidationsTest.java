package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.service.BookingServiceTest;

public class HeaderLocationValidationsTest {

    private HeaderLocationValidations validations;
    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;
    private BookingServiceTest bookingServiceTest;

    @BeforeTest
    public void setUp(){
        validations = new HeaderLocationValidations();
        bookingRequestContract = new BookingRequestContract();
        validationContext = Mockito.mock(ValidationContext.class);
        bookingServiceTest = new BookingServiceTest();
    }

    @Test
    public void comparePlaceOfReceiptPlaceOfDelivery() throws Exception {
        String identifierValue = "802441";
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.PlaceOfDelivery);
        brTransactionLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation.setIdentifierValue(identifierValue);
        Location brTransactionLocation2 = new Location();
        brTransactionLocation2.setLocationType(LocationType.PlaceOfDelivery);
        brTransactionLocation2.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation2.setIdentifierValue("802441");
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        brTransactionLocations.add(brTransactionLocation2);
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,802441,identifierValue,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_200031)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
    }

    @Test
    public void checkLocationTypeCount() throws Exception {
        Location brTransactionLocation1 = new Location();
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocation1.setLocationType(LocationType.PlaceOfReceipt);
        brTransactionLocation1.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation1.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation1);
        Location brTransactionLocation2 = new Location();
        brTransactionLocation2.setLocationType(LocationType.PlaceOfReceipt);
        brTransactionLocation2.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation2.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation2);
        Location brTransactionLocation3 = new Location();
        brTransactionLocation3.setLocationType(LocationType.PlaceOfDelivery);
        brTransactionLocation3.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation3.setIdentifierValue("9999");
        brTransactionLocations.add(brTransactionLocation3);

        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,802441,"9999",null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
        		.filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_221020))
        		.map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
        		.collect(Collectors.toList());
        Assert.assertEquals(errors.size(),1);
        Assert.assertEquals(errors.get(0).getCode(), HeaderLocationValidations.ERROR_221020);
        System.out.println(errors.iterator().next().getMessage());

    }

    @Test
    public void checkEmptyPlaceOfReceipt() throws Exception {
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.PlaceOfDelivery);
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,802441,"9999",null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
        		.filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_200030))
        		.map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
        		.collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), HeaderLocationValidations.ERROR_200030);
        System.out.println(errors.iterator().next().getMessage());
    }

    @Test
    public void checkEmptyPlaceOfDelivery() throws Exception {
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.PlaceOfReceipt);
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,802441,"9999",null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
        		.filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_200042))
        		.map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
        		.collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), HeaderLocationValidations.ERROR_200042);
        System.out.println(errors.get(0).getMessage());
    }

    @Test
    public void invalidUNLOC() throws Exception {
        String locationIdentifier = "111111";
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.GoodsOrigin);
        brTransactionLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation.setIdentifierValue(locationIdentifier);
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
        		.filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020))
        		.map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
        		.collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        System.out.println(errors.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441,locationIdentifier,null,null);
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }


    @Test
    public void invalidAlias() throws Exception {
        String locationIdentifier = "111111";
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.GoodsOrigin);
        brTransactionLocation.setIdentifierType(LocationIdentifierType.PartnerAlias);
        brTransactionLocation.setIdentifierValue(locationIdentifier);
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
        		.filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_221023))
        		.map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
        		.collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        System.out.println(errors.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441,locationIdentifier,null,null);
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_221023)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void invalidCountry() throws Exception {
        String locationIdentifier = "111111";
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.GoodsOrigin);
        brTransactionLocation.setIdentifierType(LocationIdentifierType.PartnerAlias);
        brTransactionLocation.setIdentifierValue(locationIdentifier);
        Country country = new Country();
        country.setCountryCodeType("ISO");
        country.setCountryCodeValue("ADO");
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocation.setCountry(country);
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingRequestStateType.BookingRequest);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        List<ValidationError> errors2 = new ArrayList<>();
        errors2 = errors.stream()
                .filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_221023))
                .map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
                .collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 1);
        System.out.println(errors2.get(0).getMessage());
        errors2 = errors = errors.stream()
                .filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023))
                .map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
                .collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 1);
        System.out.println(errors2.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441,locationIdentifier,18,null);
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors2 = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_221023)).collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 0);
        errors2 = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023)).collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 0);
    }
}