package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.service.BookingServiceTest;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class RequestLegValidationsTest {

  private RequestLegValidations validations;
  private BookingRequestContract bookingRequestContract;
  private ValidationContext validationContext;
  private BookingServiceTest bookingServiceTest;

  @BeforeTest
  public void setUp(){
    validations = new RequestLegValidations();
    bookingRequestContract = new BookingRequestContract();
    validationContext = Mockito.mock(ValidationContext.class);
    bookingServiceTest = new BookingServiceTest();
  }

  @Test
  public void countLegDateType() {
      //single Leg, repeated same LocationDateType
      LocationDate locationDate1 = new LocationDate();
      locationDate1.setType(LocationDateType.EstimatedArrivalDate);
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setLocationDates(Collections.singletonList(locationDate1));
      transportLocation1.setLocationType(LocationType.PlaceOfDischarge);
      transportLocation1.setIdentifierValue("999999");
      Leg brLeg1 = new Leg();
      brLeg1.setStartLocation(transportLocation1);
      brLeg1.setEndLocation(transportLocation1);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg1);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215329)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_215329);
      // Multiple Legs, same LocationDateType
      Leg brLeg2 = new Leg();
      brLeg2.setStartLocation(transportLocation1);
      Leg brLeg3 = new Leg();
      brLeg3.setStartLocation(transportLocation1);
      brLegs.clear();
      brLegs.add(brLeg2);
      brLegs.add(brLeg3);
      bookingRequestContract.setTransportLegs(brLegs);
      errors.clear();
      errors = validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215329)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 0);
  }

  @Test
  public void isValidDateFormat_CCYYMMDDHHMM() {
      LocationDate locationDate = new LocationDate();
      locationDate.setType(LocationDateType.EstimatedArrivalDate);
      locationDate.setDateFormat(DateFormat.CCYYMMDDHHMM);
      locationDate.setDateValue("201803082302");
      TransportLocation transportLocation = new TransportLocation();
      transportLocation.setLocationDates(Collections.singletonList(locationDate));
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation);
      brLeg.setEndLocation(transportLocation);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215052)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 0);
  }

  @Test
  public void isValidDateFormat_CCYYMMDD() {
        LocationDate locationDate = new LocationDate();
        locationDate.setType(LocationDateType.EstimatedArrivalDate);
        locationDate.setDateFormat(DateFormat.CCYYMMDD);
        locationDate.setDateValue("20180308");
        TransportLocation transportLocation = new TransportLocation();
        transportLocation.setLocationDates(Collections.singletonList(locationDate));
        Leg brLeg = new Leg();
        brLeg.setStartLocation(transportLocation);
        List<Leg> brLegs = new ArrayList<>();
        brLegs.add(brLeg);
        bookingRequestContract.setTransportLegs(brLegs);
        List<ValidationError> errors =
                validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215052)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }

  @Test
  public void isInvalidDateFormat_CCYYMMDDHHMM() throws Exception {
      LocationDate locationDate = new LocationDate();
      locationDate.setType(LocationDateType.EstimatedArrivalDate);
      locationDate.setDateFormat(DateFormat.CCYYMMDDHHMM);
      locationDate.setDateValue("2018030823");
      TransportLocation transportLocation = new TransportLocation();
      transportLocation.setLocationDates(Collections.singletonList(locationDate));
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215052)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_215052);
  }

  @Test
    public void locationRequiredArrivalDatePortOfDischarge() {
        LocationDate locationDate = new LocationDate();
        locationDate.setType(LocationDateType.EstimatedArrivalDate);
        TransportLocation transportLocation = new TransportLocation();
        transportLocation.setLocationDates(Collections.singletonList(locationDate));
        transportLocation.setLocationType(LocationType.PlaceOfReceipt);
        Leg brLeg = new Leg();
        brLeg.setStartLocation(transportLocation);
        List<Leg> brLegs = new ArrayList<>();
        brLegs.add(brLeg);
        bookingRequestContract.setTransportLegs(brLegs);
        List<ValidationError> errors =
                validations.executeRequestLegRules(bookingRequestContract, validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_200117)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_200117);
    }

  @Test
  public void locationRequiredDepartureDatePortOfLoad() {
      LocationDate locationDate = new LocationDate();
      locationDate.setType(LocationDateType.EstimatedDepartureDate);
      TransportLocation transportLocation = new TransportLocation();
      transportLocation.setLocationDates(Collections.singletonList(locationDate));
      transportLocation.setLocationType(LocationType.PlaceOfReceipt);
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract, validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_200767)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_200767);
  }
  @Test
  public void locationArrivalDate400Days() {
      LocationDate locationDate = new LocationDate();
      locationDate.setType(LocationDateType.EstimatedArrivalDate);
      locationDate.setDateValue("20160101");
      locationDate.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation = new TransportLocation();
      transportLocation.setLocationDates(Collections.singletonList(locationDate));
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract, validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_200116)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_200116);
  }
  @Test
  public void locationDepartureDate400Days() {
      LocationDate locationDate = new LocationDate();
      locationDate.setType(LocationDateType.EstimatedDepartureDate);
      locationDate.setDateValue("20160101");
      locationDate.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation = new TransportLocation();
      transportLocation.setLocationDates(Collections.singletonList(locationDate));
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract, validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_200107)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_200107);
  }

  @Test
  public void locationDepartureAfterArrival() {
      LocationDate locationDate1 = new LocationDate();
      locationDate1.setType(LocationDateType.EstimatedDepartureDate);
      locationDate1.setDateValue("20180401");
      locationDate1.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setLocationDates(Collections.singletonList(locationDate1));
      transportLocation1.setCity("New york");
      LocationDate locationDate2 = new LocationDate();
      locationDate2.setType(LocationDateType.EstimatedArrivalDate);
      locationDate2.setDateValue("20180301");
      locationDate2.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation2 = new TransportLocation();
      transportLocation2.setLocationDates(Collections.singletonList(locationDate2));
      transportLocation2.setCity("Parisppany");
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation1);
      brLeg.setEndLocation(transportLocation2);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract, validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_200108)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_200108);
  }

  @Test
  public void checkLocationTypeCount() throws Exception{
      LocationDate locationDate1 = new LocationDate();
      locationDate1.setType(LocationDateType.EstimatedDepartureDate);
      locationDate1.setDateValue("20180401");
      locationDate1.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setLocationDates(Collections.singletonList(locationDate1));
      transportLocation1.setLocationType(LocationType.PlaceOfDischarge);
      LocationDate locationDate2 = new LocationDate();
      locationDate2.setType(LocationDateType.EstimatedArrivalDate);
      locationDate2.setDateValue("20180301");
      locationDate2.setDateFormat(DateFormat.CCYYMMDD);
      TransportLocation transportLocation2 = new TransportLocation();
      transportLocation2.setLocationDates(Collections.singletonList(locationDate2));
      transportLocation2.setLocationType(LocationType.PlaceOfDischarge);
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation1);
      brLeg.setEndLocation(transportLocation2);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract, validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream()
              .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215043))
              .collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);

  }

  @Test
  public void invalidUNLOC() throws Exception {
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setIdentifierType(LocationIdentifierType.UNLOC);
      transportLocation1.setIdentifierValue("666666");
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation1);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDischarge,null,"666666",null,"IN");
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream()
                .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215047))
                .collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDischarge,802441,"666666",null,"IN");
        errors =
                validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215047)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 0);
    }


  @Test
  public void invalidAlias() throws Exception {
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setIdentifierType(LocationIdentifierType.PartnerAlias);
      transportLocation1.setIdentifierValue("666666");
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation1);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
      bookingRequestContract.setTransportLegs(brLegs);
      validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDischarge,null,"666666",null,"IN");
      List<ValidationError> errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream()
              .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_221028))
              .collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 1);
      validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfDischarge,802441,"666666",null,"IN");
      errors =
              validations.executeRequestLegRules(bookingRequestContract,validationContext);
      Assert.assertNotNull(errors);
      errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_221028)).collect(Collectors.toList());
      Assert.assertEquals(errors.size(), 0);
  }

  @Test
  public void invalidCountry() throws Exception {
      Country country = new Country();
      country.setCountryCodeType(CountryCodeType.ISO);
      country.setCountryCodeValue("IN");
      TransportLocation transportLocation1 = new TransportLocation();
      transportLocation1.setIdentifierType(LocationIdentifierType.UNLOC);
      transportLocation1.setIdentifierValue("666666");
      transportLocation1.setCountry(country);
      transportLocation1.setLocationType(LocationType.PlaceOfLoad);
      Leg brLeg = new Leg();
      brLeg.setStartLocation(transportLocation1);
      List<Leg> brLegs = new ArrayList<>();
      brLegs.add(brLeg);
        bookingRequestContract.setBookingState(BookingState.REQUEST);
        bookingRequestContract.setTransportLegs(brLegs);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.PlaceOfLoad,null,"666666",null,"IN");
        List<ValidationError> errors =
                validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        List<ValidationError> errors2;
        errors2 = errors.stream()
                .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215050))
                .collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 1);
        errors2 = errors = errors.stream()
                .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215050))
                .collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 1);
        validationContext = bookingServiceTest.getContext(BookingState.REQUEST,LocationType.GoodsOrigin,802441,"666666",18,"IN");
        errors =
                validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors2 = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215050)).collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 0);
        errors2 = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215050)).collect(Collectors.toList());
        Assert.assertEquals(errors2.size(), 0);
    }
    
    @Test
    public void testExecuteRequestLegRulesWithInValidDateFormat_CCYYMMDD() {
        LocationDate locationDate = new LocationDate();
        locationDate.setType(LocationDateType.EstimatedArrivalDate);
        locationDate.setDateFormat(DateFormat.CCYYMMDD);
        locationDate.setDateValue("202020-12-17T00:00:00");
        TransportLocation transportLocation = new TransportLocation();
        transportLocation.setLocationDates(Collections.singletonList(locationDate));
        Leg brLeg = new Leg();
        brLeg.setStartLocation(transportLocation);
        List<Leg> brLegs = new ArrayList<>();
        brLegs.add(brLeg);
        bookingRequestContract.setTransportLegs(brLegs);
        List<ValidationError> errors =
            validations.executeRequestLegRules(bookingRequestContract,validationContext);
        Assert.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215051)).collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), RequestLegValidations.ERROR_215051);
    }
    
    @Test
    public void testCheckLocationDateTypeCountWithInvalidDateFormat_CCYYMMDD() {
        LocationDate locationDate1 = new LocationDate();
        locationDate1.setType(LocationDateType.EstimatedDepartureDate);
        locationDate1.setDateValue("202020-12-17T00:00:00");
        locationDate1.setDateFormat(DateFormat.CCYYMMDD);
        
        TransportLocation transportLocation1 = new TransportLocation();
        transportLocation1.setLocationDates(Collections.singletonList(locationDate1));
        transportLocation1.setLocationType(LocationType.PlaceOfDischarge);
       
        LocationDate locationDate2 = new LocationDate();
        locationDate2.setType(LocationDateType.EstimatedArrivalDate);
        locationDate2.setDateValue("202021-01-16T00:00:00");
        locationDate2.setDateFormat(DateFormat.CCYYMMDD);
        
        TransportLocation transportLocation2 = new TransportLocation();
        transportLocation2.setLocationDates(Collections.singletonList(locationDate2));
        transportLocation2.setLocationType(LocationType.PlaceOfDischarge);
        
        Leg brLeg = new Leg();
        brLeg.setStartLocation(transportLocation1);
        brLeg.setEndLocation(transportLocation2);
        List<Leg> brLegs = new ArrayList<>();
        brLegs.add(brLeg);
        
        bookingRequestContract.setTransportLegs(brLegs);
        List<ValidationError> errors =
            validations.executeRequestLegRules(bookingRequestContract, validationContext);
        
        Assert.assertNotNull(errors);
        errors = errors.stream()
            .filter(p -> p.getCode().equals(RequestLegValidations.ERROR_215051))
            .collect(Collectors.toList());
        Assert.assertEquals(errors.size(), 2);
    
    
    }
}