package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.service.BookingServiceTest;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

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
        bookingRequestContract.setBookingState(BookingState.REQUEST);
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
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,null,null,null,null);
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
        brTransactionLocation.setLocationType(LocationType.PlaceOfDelivery);
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDelivery,null,null,null,null);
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
        bookingRequestContract.setBookingState(BookingState.REQUEST);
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
        bookingRequestContract.setBookingState(BookingState.REQUEST);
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
        country.setCountryCodeType(CountryCodeType.ISO);
        country.setCountryCodeValue("ADO");
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocation.setCountry(country);
        brTransactionLocations.add(brTransactionLocation);
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        List<ValidationError> errors2 = new ArrayList<>();
        errors2 = errors = errors.stream()
                .filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023))
                .map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
                .collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 1);
        System.out.println(errors2.get(0).getMessage());
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441,locationIdentifier,18,"ADO");
        errors =
                validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors2 = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023)).collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 0);
    }
    
    @Test
    public void invalidHeaderLocationsTest() throws Exception{
        bookingRequestContract.setTransactionLocations(buildAndGetLocations(LocationTypeCategory.LEG));

        assertThat(bookingRequestContract.getTransactionLocations().size()).isEqualTo(2);
        LocationType one = bookingRequestContract.getTransactionLocations().get(0).getLocationType();
        LocationType two = bookingRequestContract.getTransactionLocations().get(1).getLocationType();

        bookingRequestContract.setBookingState(BookingState.REQUEST);
        validationContext = bookingServiceTest.getContext(
            BookingState.REQUEST, LocationType.PlaceOfReceipt, null, null, null, null);
        List<ValidationError> errors = validations.executeHeaderLocationRules(bookingRequestContract, validationContext);
        assertThat(errors).isNotNull();
        errors = errors.stream().filter(x -> x.getCode().equals(HeaderLocationValidations.ERROR_333333)).collect(Collectors.toList());
        assertThat(errors).isNotEmpty();
        assertThat(errors).size().isEqualTo(2);
        errors.forEach(x -> x.calcMessage(bookingRequestContract, validationContext));
        assertThat(errors.get(0)).toString().contains("Invalid LocationType '" +one.name() +"'");
        assertThat(errors.get(1)).toString().contains("Invalid LocationType '" +two.name() +"'");
    }
    
    @Test
    public void validHeaderLocationsTest() throws Exception{
        bookingRequestContract.setTransactionLocations(buildAndGetLocations(LocationTypeCategory.HEADER));
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        validationContext = bookingServiceTest.getContext(
            BookingState.REQUEST, LocationType.PlaceOfReceipt, null, null, null, null);
        List<ValidationError> errors = validations.executeHeaderLocationRules(bookingRequestContract, validationContext);
        errors = errors.stream().filter(x -> x.getCode().equals(HeaderLocationValidations.ERROR_333333)).collect(Collectors.toList());
        assertThat(errors).isEmpty();
    }
    
    private List<Location> buildAndGetLocations(LocationTypeCategory category){
        Map<Enum<LocationTypeCategory>, List<Location>> locationMap = new HashMap<>();
        List<Location> headerLocations = new ArrayList<>();
        List<Location> legLocations = new ArrayList<>();
        List<Location> chargeLocations = new ArrayList<>();
        List<Location> amsLocations = new ArrayList<>();
        
        headerLocations.add(Location.builder()
            .locationType(LocationType.PlaceOfReceipt)
            .identifierType(LocationIdentifierType.UNLOC)
            
            .identifierValue("USNYC").build());
        
        headerLocations.add(Location.builder()
            .locationType(LocationType.PlaceOfDelivery)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("CNSGH").build());
    
        headerLocations.add(Location.builder()
            .locationType(LocationType.ProhibitedTransshipmentLocation)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USMIA").build());
    
        headerLocations.add(Location.builder()
            .locationType(LocationType.RequestedTransshipmentLocation)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USHOU").build());
    
        headerLocations.add(Location.builder()
            .locationType(LocationType.BookingOffice)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USLOU").build());

        locationMap.put(LocationTypeCategory.HEADER, headerLocations);
        
        legLocations.add(Location.builder()
            .locationType(LocationType.PlaceOfLoad)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USZ2E").build());
        
        legLocations.add(Location.builder()
            .locationType(LocationType.PlaceOfDischarge)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("CNSHA").build());
    
        locationMap.put(LocationTypeCategory.LEG, legLocations);
        
        chargeLocations.add(Location.builder()
            .locationType(LocationType.PlaceOfPayment)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USPAY").build());
    
        locationMap.put(LocationTypeCategory.CHARGE, chargeLocations);
        
        amsLocations.add(Location.builder()
            .locationType(LocationType.FinalPortForAMSDocumentation)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USMAI").build());
    
        amsLocations.add(Location.builder()
            .locationType(LocationType.FirstForeignPortOfAcceptance)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USFLO").build());
    
        amsLocations.add(Location.builder()
            .locationType(LocationType.LastNonUSPort)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USSDG").build());
    
        amsLocations.add(Location.builder()
            .locationType(LocationType.FirstUSPort)
            .identifierType(LocationIdentifierType.UNLOC)
            .identifierValue("USSFO").build());
        
        locationMap.put(LocationTypeCategory.AMS, amsLocations);
        
        return locationMap.get(category);
    }    
    
    @Test
    public void testInvalidUnLocCodeMissingIdentifierValue() throws Exception {
        String locationIdentifier = null;
        Location brTransactionLocation = new Location();
        brTransactionLocation.setLocationType(LocationType.BookingOffice);
        brTransactionLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation.setIdentifierValue(locationIdentifier); // null (loc identifier not set)
        
        List<Location> brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
        
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
        
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.BookingOffice,null,locationIdentifier,null,null);
        
        List<ValidationError> errors = validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
        
        assertThat(errors).isNotNull();
        
        errors = errors.stream()
            .filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020))
            .map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
            .collect(Collectors.toList());
    
        assertThat(errors.size()).isEqualTo(1);
    
        // set identifier value to empty 
        locationIdentifier = "";
        brTransactionLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        brTransactionLocation.setIdentifierValue(locationIdentifier); // empty (loc identifier empty)
    
        brTransactionLocations = new ArrayList<>();
        brTransactionLocations.add(brTransactionLocation);
    
        bookingRequestContract.setTransactionLocations(brTransactionLocations);
    
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.BookingOffice,null,locationIdentifier,null,null);
    
        errors = validations.executeHeaderLocationRules(bookingRequestContract,validationContext);
    
        assertThat(errors).isNotNull();
    
        errors = errors.stream()
            .filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020))
            .map(x -> { x.calcMessage(bookingRequestContract, validationContext); return x; })
            .collect(Collectors.toList());
    
        assertThat(errors.size()).isEqualTo(1);
    }
    
    enum LocationTypeCategory{
        HEADER, LEG, CHARGE, AMS
    }
}
