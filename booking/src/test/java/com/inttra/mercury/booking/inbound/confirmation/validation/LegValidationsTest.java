package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LegValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext context;
    private Leg leg;
    private LegValidations legValidations;

  @BeforeMethod
  public void setUp() throws Exception {
      confirmPendingMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
      leg = Leg.builder().SequenceNumber("01").stage(TransportStageType.MainCarriage).build();
      legValidations = new LegValidations();
      context = new ValidationContext();
  }

  @Test
  public void testCheckTransportLegForInvalidUNLOCCode() throws Exception {
      String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
      LocationIdentifierType locationIdentifierType = LocationIdentifierType.UNLOC;
      Country country = Country.builder().id(TestSupport.getRandomNumber()).build();

      context.getTransactionLocationAddInfoList()
          .add(LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfLoad)
              .identifierValue(locationIdentifier).locationIdentifierType(LocationIdentifierType.UNLOC).country(country).build());
      leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
          .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
      confirmPendingMessage.getTransportLegs().clear();
      confirmPendingMessage.getTransportLegs().add(leg);

      List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

      Assertions.assertNotNull(errorList);
      Assertions.assertTrue(errorList.stream().filter(x -> x.getKey().equals(LegValidations.ERROR_215047)).count() > 0);
  }

    @Test
    public void testCheckTransportLegForInvalidAlias() throws Exception {
        String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
        LocationIdentifierType locationIdentifierType = LocationIdentifierType.PartnerAlias;
        Country country = Country.builder().id(TestSupport.getRandomNumber()).build();

        context.getTransactionLocationAddInfoList()
            .add(LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfLoad)
                .identifierValue(locationIdentifier).locationIdentifierType(LocationIdentifierType.PartnerAlias).country(country).build());
        leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
            .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);

        List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

        Assertions.assertNotNull(errorList);
        Assertions.assertTrue(errorList.stream().filter(x -> x.getKey().equals(LegValidations.ERROR_224091)).count() > 0);
    }

    @Test
    public void testCheckTransportLegForInvalidCountry() throws Exception {
        String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
        LocationIdentifierType locationIdentifierType = LocationIdentifierType.PartnerAlias;

        com.inttra.mercury.booking.model.Common.Artifacts.Country country =
            com.inttra.mercury.booking.model.Common.Artifacts.Country.builder().countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("XY").build();
        context.getTransactionLocationAddInfoList()
            .add(LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfLoad)
                .identifierValue(locationIdentifier).build());
        leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
            .identifierType(locationIdentifierType).identifierValue(locationIdentifier).country(country).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);

        List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(2, errorList.size());
        Assertions.assertEquals(LegValidations.ERROR_215050, errorList.get(1).getKey());
    }

    @Test
    public void testCheckTransportLegForOtherLocationTypes() throws Exception {
        String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
        LocationIdentifierType locationIdentifierType = LocationIdentifierType.PartnerAlias;
        Country country = Country.builder().id(TestSupport.getRandomNumber()).build();

        context.getTransactionLocationAddInfoList()
            .add(LocationAdditionalInfo.builder().locationType(LocationType.BookingOffice)
                .identifierValue(locationIdentifier).country(country).build());
        leg.setStartLocation(Location.builder().locationType(LocationType.BookingOffice)
            .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);

        List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(0, errorList.size());
    }

    @Test
    public void testForEstimatedArrivalDate_Success() throws  Exception{
        TestForDate(LocationDateType.EstimatedArrivalDate, LocationType.PlaceOfDischarge,
            "215327", false);
    }

    @Test
    public void testForEstimatedArrivalDate_Failure() throws  Exception{
        TestForDate(LocationDateType.EstimatedArrivalDate, LocationType.PlaceOfDelivery,
            "215327", true);
    }

    @Test
    public void testForEstimatedDepartureDate_Success() throws  Exception{
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215328", false);

    }

    @Test
    public void testForEstimatedDepartureDate_Failure() throws  Exception{
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfDelivery,
            "215328", true);

    }

    @Test
    public void testForEstimatedClosingDate_Success() throws  Exception{
        TestForDate(LocationDateType.ClosingDate, LocationType.PlaceOfLoad,
            "224092", false);

    }

    @Test
    public void testForEstimatedClosingDate_Failure() throws  Exception{
        TestForDate(LocationDateType.ClosingDate, LocationType.PlaceOfReceipt,
            "224092", true);

    }

    @Test
    public void testForDateFormat_Success() throws Exception {
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215051", false, "20180430", DateFormat.CCYYMMDD);

        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215052", false, "201804301402", DateFormat.CCYYMMDDHHMM);
    }


    @Test
    public void testForDateFormat_Failure() throws Exception {
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215051", true, "201804301402", DateFormat.CCYYMMDD);

        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215052", true, "2018043014", DateFormat.CCYYMMDDHHMM);

        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "215052", true, "20180430140244", DateFormat.CCYYMMDDHHMM);
    }

    @Test
    public void testForEstimatedDepartureDateIsInRange() throws  Exception {
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "206106", false, TestSupport.getSystemDate(), DateFormat.CCYYMMDD);
    }

    @Test
    public void testForEstimatedDepartureDateIsNotInRange() throws  Exception {
        //older than 400 days
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "206106", true, TestSupport.getPastDate(), DateFormat.CCYYMMDD);

        // more than 400 days in future
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "206106", true, TestSupport.getFutureDate(), DateFormat.CCYYMMDD);
    }

    @Test
    public void testForClosingDateIsInRange() throws  Exception {
        TestForDate(LocationDateType.EstimatedDepartureDate, LocationType.PlaceOfLoad,
            "206108", false, TestSupport.getSystemDate(), DateFormat.CCYYMMDD);
    }

    @Test
    public void testForClosingDateIsNotInRange() throws  Exception {
        //older than 400 days
        TestForDate(LocationDateType.ClosingDate, LocationType.PlaceOfLoad,
            "206108", true, TestSupport.getPastDate(), DateFormat.CCYYMMDD);

        // more than 400 days in future
        TestForDate(LocationDateType.ClosingDate, LocationType.PlaceOfLoad,
            "206108", true, TestSupport.getFutureDate(), DateFormat.CCYYMMDD);
    }


    @Test
    public void testForEstimatedArrivalDateIsInRange() throws  Exception {
        TestForDate(LocationDateType.EstimatedArrivalDate, LocationType.PlaceOfLoad,
            "206117", false, TestSupport.getSystemDate(), DateFormat.CCYYMMDD);
    }

    @Test
    public void testForEstimatedArrivalDateIsNotInRange() throws  Exception {
        //older than 400 days
        TestForDate(LocationDateType.EstimatedArrivalDate, LocationType.PlaceOfLoad,
            "206117", true, TestSupport.getPastDate(), DateFormat.CCYYMMDD);

        // more than 400 days in future
        TestForDate(LocationDateType.EstimatedArrivalDate, LocationType.PlaceOfLoad,
            "206117", true, TestSupport.getFutureDate(), DateFormat.CCYYMMDD);
    }

    @Test
    public void testForTransportVesselFlagValidCountry() throws Exception {
        Country country = TestSupport.genRandomCountry();
        String countryIdentifierValue = country.getIdentifiers().get(0).getValue();
        LocationAdditionalInfo locationAdditionalInfo = LocationAdditionalInfo.builder().country(country)
            .countryIdentifierValue(countryIdentifierValue).build();
        context = new ValidationContext();
        context.getTransactionLocationAddInfoList().add(locationAdditionalInfo);

        leg.setVesselFlagCountry(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
            .countryCodeType(CountryCodeType.ISO).countryCodeValue(countryIdentifierValue).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);
        List<ValidationError> validationErrorList = legValidations.checkTransportLeg(confirmPendingMessage,context);
        Assertions.assertNotNull(validationErrorList);
        Assertions.assertFalse(validationErrorList.stream().anyMatch(validationError -> validationError.getKey().equals("215042")));
  }

    @Test
    public void testForTransportVesselFlagInvalidCountry() throws Exception {
        context = new ValidationContext();
        leg.setVesselFlagCountry(com.inttra.mercury.booking.model.Common.Artifacts.Country.builder()
            .countryCodeType(CountryCodeType.ISO).countryCodeValue(TestSupport.genRandomString("ID_")).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);
        List<ValidationError> validationErrorList = legValidations.checkTransportLeg(confirmPendingMessage,context);
        Assertions.assertNotNull(validationErrorList);
        Assertions.assertTrue(validationErrorList.stream().anyMatch(validationError -> validationError.getKey().equals("215042")));
    }

    private void TestForDate(LocationDateType locationDateType, LocationType locationType, String errorKey, boolean shouldhaveError) {
        TestForDate(locationDateType, locationType, errorKey, shouldhaveError, "20180430", DateFormat.CCYYMMDD);
    }

    private void TestForDate(LocationDateType locationDateType, LocationType locationType, String errorKey, boolean shouldhaveError,
                             String dateValue, DateFormat dateFormat) {
        LocationDate locationDate = new LocationDate(locationDateType, dateValue, dateFormat);
        Location location = Location.builder().locationType(locationType)
            .locationDates(Arrays.asList(locationDate)).build();
        leg.setStartLocation(location);
        leg.setEndLocation(location);
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);
        List<ValidationError> validationErrorList = legValidations.checkTransportLeg(confirmPendingMessage,context);
        Assertions.assertNotNull(validationErrorList);
        boolean condition = validationErrorList.stream().anyMatch(validationError -> validationError.getKey().equals(errorKey));
        if(shouldhaveError) {
            Assertions.assertTrue(condition);
        }
        else {
            Assertions.assertFalse(condition);
        }


    }


}