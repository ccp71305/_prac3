package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CargoValidationsTest {
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;
    private BookingRequestContract bookingRequestContract;
    private List<ValidationRule<BookingRequestContract>> rules;

  @BeforeMethod
  public void setUp() {
      DateValidations dateValidations = new DateValidations();
      ValidationHelper validationHelper = new ValidationHelper(dateValidations);
      cargoValidations = new CargoValidations(validationHelper);
      validationContext = new ValidationContext();
      rules = new ArrayList<>();
      bookingRequestContract = new BookingRequestContract();
  }

  @Test
  public void testCheckForGrossWeight_ValidDecimal() {
      String weightValue = "123.123";
      CargoLine cargoLine = getCargoLineForWeightValidation(weightValue);
      bookingRequestContract.setCargoLines(Arrays.asList(cargoLine));
      rules.add(cargoValidations::checkForGrossWeightVolume);
      new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
      Assert.assertNotNull(validationContext);
      Assert.assertFalse(validationContext.hasValidationError());
  }

    @Test
    public void testCheckForGrossWeight_ValidWholeNumber() {
        String weightValue = "12323";
        CargoLine cargoLine = getCargoLineForWeightValidation(weightValue);
        bookingRequestContract.setCargoLines(Arrays.asList(cargoLine));
        rules.add(cargoValidations::checkForGrossWeightVolume);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assert.assertNotNull(validationContext);
        Assert.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForGrossWeight_NegativeValue() {
        checkForInvalidWeightFormat("-10");
    }

    @Test
    public void testCheckForGrossWeight_MoreThan3DecimalPoint() {
        checkForInvalidWeightFormat("10.02033");
    }

    @Test
    public void testCheckForGrossWeight_Multipledots() {
        checkForInvalidWeightFormat("10.02.033");
    }

    @Test
    public void testCheckForGrossWeight_Comma() {
        checkForInvalidWeightFormat("10.020,33");
    }

    @Test
    public void testCheckForGrossWeight_CommaWholeNumber() {
        checkForInvalidWeightFormat("10,02033");
    }

    @Test
    public void testCheckForGrossWeight_AllInvalid() {
        checkForInvalidWeightFormat("-10.0.20,33");
    }

  private void checkForInvalidWeightFormat(String weightValue) {
      CargoLine cargoLine = getCargoLineForWeightValidation(weightValue);
      bookingRequestContract.setCargoLines(Arrays.asList(cargoLine));
      rules.add(cargoValidations::checkForGrossWeightVolume);
      new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
      String errorText = String.format("Gross Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 1; Package Level: Outer Pack", weightValue);
      Assert.assertNotNull(validationContext);
      Assert.assertTrue(validationContext.hasValidationError());
      Assert.assertEquals(1, validationContext.getValidationErrors().size());
      Assert.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
      Assert.assertEquals("215094", validationContext.getValidationErrors().get(0).getKey());

  }

  private CargoLine getCargoLineForWeightValidation(String weightValue) {
      return CargoLine.builder()
          .outerPackage(OuterPackage.builder()
                  .packageDetails(PackageDetails.builder()
                      .goodsGrossWeight(Weight.builder()
                          .weightValue(weightValue).weightType(WeightType.KGM).build())
                      .build())
                  .build())
          .build();
  }
}