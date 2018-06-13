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
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LocationValidationsTest {

    private BookingRequestContract bookingRequestContract;
    private ValidationContext validationContext;
    private List<ValidationRule<BookingRequestContract>> rules;
    LocationValidations requestAmendLocationValidations;

  @BeforeMethod
  public void setUp() throws IOException {
      validationContext = new ValidationContext();
      rules = new ArrayList<>();
      requestAmendLocationValidations = new LocationValidations();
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

      Assert.assertNotNull(validationContext.getValidationErrors());
      Assert.assertFalse(validationContext.hasValidationError());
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

        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertFalse(validationContext.hasValidationError());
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

        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForLocationDates_Error() {
        bookingRequestContract = new BookingRequestContract();
        rules.add(requestAmendLocationValidations::checkForLocationDates);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        String errorMessage = "One of Earliest Departure Date at Place of Receipt or Latest Delivery Date at Place of Delivery or Main Carriage Vessel and Voyage must be provided.";
        Assert.assertNotNull(validationContext.getValidationErrors());
        Assert.assertTrue(validationContext.hasValidationError());
        Assert.assertEquals(1, validationContext.getValidationErrors().size());
        Assert.assertEquals(errorMessage, validationContext.getValidationErrors().get(0).getMessage());
    }
}