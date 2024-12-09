package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LocationValidationsTest {

    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;
    private List<ValidationRule<BookingRequestContract>> rules;
    LocationValidations requestAmendLocationValidations;
    private static final String INVALID_DATE_STRING = "200903";
  
  @BeforeMethod
  public void setUp() throws IOException {
      validationContext = new ValidationContext();
      rules = new ArrayList<>();
      DateValidations dateValidations = new DateValidations();
      ValidationHelper validationHelper = new ValidationHelper(dateValidations);
      requestAmendLocationValidations = new LocationValidations(validationHelper);
  }

  @Test
  public void testCheckForLocationDates_PlaceOfReceipt() {
      bookingRequestContract = new BookingRequestContract();
      Location placeOfReceipt = TestSupport.genRandomLocation(LocationType.PlaceOfReceipt);
      LocationDate earliestDepartureDate = TestSupport.genRandomLocationDate(LocationDateType.EarliestDepartureDate, DateFormat.CCYYMMDD);
      placeOfReceipt.setLocationDates(Arrays.asList(earliestDepartureDate));
      bookingRequestContract.setTransactionLocations(Arrays.asList(placeOfReceipt));
      rules.add(requestAmendLocationValidations::checkForLocationDates);
      new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

      Assertions.assertNotNull(validationContext.getValidationErrors());
      Assertions.assertFalse(validationContext.hasValidationError());
  }

    @Test
    public void testCheckForLocationDates_PlaceOfDelivery() {
        bookingRequestContract = new BookingRequestContract();
        Location placeOfDelivery = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate latestDeliveryDate = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDD);
        placeOfDelivery.setLocationDates(Arrays.asList(latestDeliveryDate));
        bookingRequestContract.setTransactionLocations(Arrays.asList(placeOfDelivery));
        rules.add(requestAmendLocationValidations::checkForLocationDates);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForLocationDates_Vessel() {
        bookingRequestContract = new BookingRequestContract();
        Leg mainCarriageLeg = Leg.builder().stage(TransportStageType.MainCarriage)
            .vesselName(TestSupport.genRandomString("VESS_NAME_"))
            .conveyanceNumber(TestSupport.genRandomString("C_N_"))
            .build();
        bookingRequestContract.setTransportLegs(Arrays.asList(mainCarriageLeg));
        rules.add(requestAmendLocationValidations::checkForLocationDates);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForLocationDates_Error() {
        bookingRequestContract = new BookingRequestContract();
        rules.add(requestAmendLocationValidations::checkForLocationDates);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        String errorMessage = "One of Earliest Departure Date at Place of Receipt or Latest Delivery Date at Place of Delivery or Main Carriage Vessel and Voyage must be provided.";
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertEquals(1, validationContext.getValidationErrors().size());
        Assertions.assertEquals(errorMessage, validationContext.getValidationErrors().get(0).getMessage());
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_200039() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfReceipt);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.EarliestDepartureDate, DateFormat.CCYYMMDD);
        locationDate.setDateValue(TestSupport.getFutureDate());
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("Earliest Departure Date '%s' at Place of Receipt is not within 400 days of '%s'.", TestSupport.getFutureDate(), TestSupport.getFormattedSystemDate());
        validateHeaderLocationDate(Arrays.asList(location), "200039", errorText);


    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_200048() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDD);
        locationDate.setDateValue(TestSupport.getFutureDate());
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("Latest Delivery Date '%s' at Place of Delivery is not within 400 days of '%s'.", TestSupport.getFutureDate(), TestSupport.getFormattedSystemDate());
        validateHeaderLocationDate(Arrays.asList(location), "200048", errorText);
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_215024() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDD);
        locationDate.setDateValue(TestSupport.getFutureDate() + "120000");
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("%s '%s' for %s is invalid. When format is 'CCYYMMDD' the date must not include time.", LocationDateType.LatestDeliveryDate.getDescription(),
            TestSupport.getFutureDate() + "120000", LocationType.PlaceOfDelivery.getDescription());
        validateHeaderLocationDate(Arrays.asList(location), "215024", errorText);
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_215025() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDDHHMM);
        locationDate.setDateValue(TestSupport.getFutureDate());
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("%s '%s' for %s is invalid. When format is 'CCYYMMDDHH24MI' the date must include time component between 0000 and 2359.", LocationDateType.LatestDeliveryDate.getDescription(),
            TestSupport.getFutureDate(), LocationType.PlaceOfDelivery.getDescription());
        validateHeaderLocationDate(Arrays.asList(location), "215025", errorText);
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_200040() {
        Location location1 = TestSupport.genRandomLocation(LocationType.PlaceOfReceipt);
        LocationDate locationDate1 = TestSupport.genRandomLocationDate(LocationDateType.EarliestDepartureDate, DateFormat.CCYYMMDD);
        locationDate1.setDateValue(TestSupport.formatDate(LocalDate.now().plusDays(10)));
        location1.setLocationDates(Arrays.asList(locationDate1));

        Location location2 = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate locationDate2 = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDD);
        locationDate2.setDateValue(TestSupport.formatDate(LocalDate.now()));
        location2.setLocationDates(Arrays.asList(locationDate2));

        String errorText = String.format("Latest Delivery Date '%s' at Place of Delivery must be later than the Earliest Departure Date '%s' at Place of Receipt.", locationDate2.getDateValue(), locationDate1.getDateValue());
        validateHeaderLocationDate(Arrays.asList(location1, location2), "200040", errorText);
    }
  
  @Test
  public void testCheckForHeaderLocationDateRangeAndFormat_InvalidDate_DateFormat_CCYYMMDD() {
    Location location1 = getTestLocation(LocationType.PlaceOfReceipt,
        LocationDateType.EarliestDepartureDate,
        DateFormat.CCYYMMDD,
        INVALID_DATE_STRING);
  
    Location location2 = getTestLocation(LocationType.PlaceOfDelivery,
        LocationDateType.LatestDeliveryDate,
        DateFormat.CCYYMMDD,
        TestSupport.formatDate(LocalDate.now()));
    
    String errorText = String.format("%s '%s' for %s is invalid. When format is 'CCYYMMDD' the date must not include time.",
        LocationDateType.EarliestDepartureDate.getDescription(),
        INVALID_DATE_STRING, LocationType.PlaceOfReceipt.getDescription());
    validateHeaderLocationDate(Arrays.asList(location1, location2), "215024", errorText);
  }
  
    @Test
    public void testCheckForHeaderLocationDateRangeAndFormat_InvalidDate_DateFormat_CCYYMMDDHHMM() {
      Location location1 = getTestLocation(LocationType.PlaceOfReceipt,
                                                                          LocationDateType.EarliestDepartureDate,
                                                                          DateFormat.CCYYMMDDHHMM,
                                                                          INVALID_DATE_STRING);
      
      Location location2 = getTestLocation(LocationType.PlaceOfDelivery,
                                                                          LocationDateType.LatestDeliveryDate,
                                                                          DateFormat.CCYYMMDDHHMM,
                                                                          TestSupport.formatDate(LocalDate.now()));
  
      String errorText = String.format("%s '%s' for %s is invalid. When format is 'CCYYMMDDHH24MI' the date must include time component between 0000 and 2359.",
          LocationDateType.EarliestDepartureDate.getDescription(),
          INVALID_DATE_STRING, LocationType.PlaceOfReceipt.getDescription());
      validateHeaderLocationDate(Arrays.asList(location1, location2), "215025", errorText);
    }
    
    private Location getTestLocation(LocationType locationType,
                                     LocationDateType locationDateType,
                                     DateFormat dateFormat,
                                     String dateValue) {
      Location location1 = TestSupport.genRandomLocation(locationType);
      LocationDate locationDate1 = TestSupport.genRandomLocationDate(locationDateType, dateFormat);
      locationDate1.setDateValue(dateValue);
      location1.setLocationDates(Arrays.asList(locationDate1));
      return location1;
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_221024() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfReceipt);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.LatestDeliveryDate, DateFormat.CCYYMMDDHHMM);
        locationDate.setDateValue(TestSupport.getFutureDate());
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("Latest Delivery Date '%s' can only be provided with Place of Delivery.", locationDate.getDateValue());
        validateHeaderLocationDate(Arrays.asList(location), "221024", errorText);
    }

    @Test
    public void testcheckForHeaderLocationDateRangeAndFormat_ForError_221025() {
        Location location = TestSupport.genRandomLocation(LocationType.PlaceOfDelivery);
        LocationDate locationDate = TestSupport.genRandomLocationDate(LocationDateType.EarliestDepartureDate, DateFormat.CCYYMMDDHHMM);
        locationDate.setDateValue(TestSupport.getFutureDate());
        location.setLocationDates(Arrays.asList(locationDate));
        String errorText = String.format("Earliest Departure Date '%s' can only be provided with Place of Receipt.", locationDate.getDateValue());
        validateHeaderLocationDate(Arrays.asList(location), "221025", errorText);
    }

    private void validateHeaderLocationDate(List<Location> locationList, String errorCode, String errorText ) {
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setTransactionLocations(locationList);
        rules.add(requestAmendLocationValidations::checkForHeaderLocationDateRangeAndFormat);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext.getValidationErrors());
        Assertions.assertTrue(validationContext.hasValidationError());
        ValidationError error = validationContext.getValidationErrors().stream().filter(x -> x.getCode().equals(errorCode)).findFirst().orElse(null);
        Assertions.assertNotNull(error);
        Assertions.assertEquals(errorText, error.getMessage());
    }
}