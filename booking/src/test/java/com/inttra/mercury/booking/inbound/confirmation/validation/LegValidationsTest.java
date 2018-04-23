package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.List;
import org.junit.Assert;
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
              .identifierValue(locationIdentifier).country(country).build());
      leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
          .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
      confirmPendingMessage.getTransportLegs().clear();
      confirmPendingMessage.getTransportLegs().add(leg);

      List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

      Assert.assertNotNull(errorList);
      Assert.assertEquals(1, errorList.size());
      Assert.assertEquals(LegValidations.ERROR_215047, errorList.get(0).getKey());
  }

    @Test
    public void testCheckTransportLegForInvalidAlias() throws Exception {
        String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
        LocationIdentifierType locationIdentifierType = LocationIdentifierType.PartnerAlias;
        Country country = Country.builder().id(TestSupport.getRandomNumber()).build();

        context.getTransactionLocationAddInfoList()
            .add(LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfLoad)
                .identifierValue(locationIdentifier).country(country).build());
        leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
            .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);

        List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

        Assert.assertNotNull(errorList);
        Assert.assertEquals(1, errorList.size());
        Assert.assertEquals(LegValidations.ERROR_224091, errorList.get(0).getKey());
    }

    @Test
    public void testCheckTransportLegForInvalidCountry() throws Exception {
        String locationIdentifier = TestSupport.genRandomString("LOC_IDENTIFIER_");
        LocationIdentifierType locationIdentifierType = LocationIdentifierType.PartnerAlias;

        context.getTransactionLocationAddInfoList()
            .add(LocationAdditionalInfo.builder().locationType(LocationType.PlaceOfLoad)
                .identifierValue(locationIdentifier).build());
        leg.setStartLocation(Location.builder().locationType(LocationType.PlaceOfLoad)
            .identifierType(locationIdentifierType).identifierValue(locationIdentifier).build());
        confirmPendingMessage.getTransportLegs().clear();
        confirmPendingMessage.getTransportLegs().add(leg);

        List<ValidationError> errorList = legValidations.checkTransportLeg(confirmPendingMessage, context);

        Assert.assertNotNull(errorList);
        Assert.assertEquals(2, errorList.size());
        Assert.assertEquals(LegValidations.ERROR_215050, errorList.get(1).getKey());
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

        Assert.assertNotNull(errorList);
        Assert.assertEquals(0, errorList.size());
    }
}