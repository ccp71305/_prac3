package com.inttra.mercury.booking.model.request.validation;

import com.google.inject.internal.Errors;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationRule;
import com.inttra.mercury.booking.validation.ValidationSupport;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@SuppressWarnings("rawtypes")
public class CargoValidationsTest {
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;
    private BookingRequestContract bookingRequestContract;
    private List<ValidationRule<BookingRequestContract>> rules;
    private ReferenceDataService referenceDataService;

  @BeforeMethod
  public void setUp() {
      DateValidations dateValidations = new DateValidations();
      ValidationHelper validationHelper = new ValidationHelper(dateValidations);
      referenceDataService = Mockito.mock(ReferenceDataService.class);
      cargoValidations = new CargoValidations(validationHelper, referenceDataService);
      validationContext = new ValidationContext();
      rules = new ArrayList<>();
      bookingRequestContract = new BookingRequestContract();
  }

  @Test
  public void testCheckForGrossWeight_ValidDecimal() {
      String weightValue = "123.123";
      PackageDetails packageDetails = getPackageDetailsForWeightValidation(weightValue);
      bookingRequestContract.setPackageDetails(Arrays.asList(packageDetails));
      rules.add(cargoValidations::executeCargoValidations);
      new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
      Assert.assertNotNull(validationContext);
      Assert.assertFalse(validationContext.hasValidationError());
  }

    @Test
    public void testCheckForGrossWeight_ValidWholeNumber() {
        String weightValue = "12323";
        PackageDetails packageDetails = getPackageDetailsForWeightValidation(weightValue);
        bookingRequestContract.setPackageDetails(Arrays.asList(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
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
      PackageDetails packageDetails = getPackageDetailsForWeightValidation(weightValue);
      bookingRequestContract.setPackageDetails(Arrays.asList(packageDetails));
      rules.add(cargoValidations::executeCargoValidations);
      new ValidationPlan(rules).execute(bookingRequestContract,validationContext);
      String errorText = String.format("Gross Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 1; Package Level: Outer Pack", weightValue);
      Assert.assertNotNull(validationContext);
      Assert.assertTrue(validationContext.hasValidationError());
      Assert.assertEquals(1, validationContext.getValidationErrors().size());
      Assert.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
      Assert.assertEquals("215094", validationContext.getValidationErrors().get(0).getKey());

  }

    private PackageDetails getPackageDetailsForWeightValidation(String weightValue) {
        return PackageDetails.builder()
                .goodsGrossWeight(Weight.builder()
                        .weightValue(weightValue).weightType(WeightType.KGM).build())
                .build();
    }
    
	@Test
    public void testPrimaryImoCodeNull() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setUndgNumber("123"); // don't trigger
    	dangerous0.setShippingName("shippingName");
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), DangerousGoods.ERROR_996001);
    	errors0.get(0).calcMessage(dangerous0, context);
    	Assert.assertEquals(errors0.get(0).getMessage(), "Primary IMO Class is required when hazmat details are provided for a cargo item.");
    }
    
	@Test
    public void testCheckImoCodeUnknownValue() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode(TestSupport.genRandomString("", 3));
    	dangerous0.setUndgNumber("123"); // don't trigger
    	dangerous0.setShippingName("shippingName");
    	List<ValidationError> errors0 = new ArrayList<ValidationError>();
    	cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "333333");
    }
	
	@Test
	public void testUndgNumberNull() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1"); // don't trigger
    	dangerous0.setShippingName("shippingName");
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "666660");
	}

	@Test
	public void testUndgNumberInvalid() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("23455a");
    	dangerous0.setShippingName("shippingName");
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), DangerousGoods.ERROR_996002);
    	errors0.get(0).calcMessage(dangerous0, context);
    	Assert.assertEquals(errors0.get(0).getMessage(), "UN Number must be a 4-digit positive whole number.");
	}
	
	@Test
	public void testCheckDgsPackageDetailsNoCount() {
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("FX"))).thenReturn(Optional.of(PackageType.builder().edifactCode("FX").build()));
		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerous0 = new DangerousGoods();
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
		packageDetails0.setTypeCode("EDI");
		packageDetails0.setTypeValue("FX");
		BookingRequestContract request = new BookingRequestContract();
		request.setPackageDetails(CollectionSupport.list(packageDetails0));

		List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996004);
	}

	@Test
	public void testCheckDgsPackageDetailsCountOutOfRange() {
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("FX"))).thenReturn(Optional.of(PackageType.builder().edifactCode("FX").build()));
		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerous0 = new DangerousGoods();
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
		packageDetails0.setTypeCode("EDI");
		packageDetails0.setTypeValue("FX");
		packageDetails0.setCount(0);
		BookingRequestContract request = new BookingRequestContract();
		request.setPackageDetails(CollectionSupport.list(packageDetails0));

		List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996003);

    	packageDetails0.setCount(100000000);
		List<ValidationError> errors1 = cargoValidations.executeCargoValidations(request, context);
		Assert.assertEquals(errors1.size(), 1);
    	Assert.assertEquals(errors1.get(0).getCode(), CargoValidations.ERROR_996003);

	}
	
	@Test
	public void testCheckDgsPackageDetailsNoPackageType() {
		ValidationContext context = Mockito.mock(ValidationContext.class);
		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerous0 = new DangerousGoods();
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
		packageDetails0.setCount(1);
		BookingRequestContract request = new BookingRequestContract();
		request.setPackageDetails(CollectionSupport.list(packageDetails0));

		List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996005);
	}
	
	@Test
	public void testCheckDgsPackageDetailsUnknownPackageType() {
		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(referenceDataService.getPackageType(Mockito.any(), Mockito.any())).thenReturn(Optional.empty());
		PackageDetails packageDetails0 = new PackageDetails();
		DangerousGoods dangerous0 = new DangerousGoods();
		packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
		packageDetails0.setTypeCode("EDI");
		packageDetails0.setTypeValue("FlbX");
		packageDetails0.setCount(1);
		BookingRequestContract request = new BookingRequestContract();
		request.setPackageDetails(CollectionSupport.list(packageDetails0));
		
		List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996006);
	}
	
	@Test
	public void testShippingNameNull() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	//dangerous0.setShippingName(TestSupport.genRandomString("X", 512));
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), DangerousGoods.ERROR_215147);
	}
	
	@Test
	public void testShippingNameOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName(TestSupport.genRandomString("X", 1024));
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}

	@Test
	public void testTechnicalNameOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setTechnicalName(TestSupport.genRandomString("X", 1024));
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}
	
	@Test
	public void testNetNetWeightOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetNetWeight(Weight.builder().weightValue(TestSupport.genRandomString("X", 18)).build());
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}
	
	@Test
	public void testNetNetWeightUnderThreeDecimalPlaces() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetNetWeight(Weight.builder().weightValue("123.4242").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996007);
	}

	@Test
	public void testNetNetWeightNoCommas() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetNetWeight(Weight.builder().weightValue("123,4").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996008);
	}
	
	@Test
	public void testNetNetWeightNumberFormat() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetNetWeight(Weight.builder().weightValue("tree fitty").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996007);
	}

	@Test
	public void testNetVolumeOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetVolume(Volume.builder().volumeValue(TestSupport.genRandomString("X", 18)).build());
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}
	
	@Test
	public void testNetVolumeUnderFourDecimalPlaces() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetVolume(Volume.builder().volumeValue("123.42425").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996009);
	}

	@Test
	public void testNetVolumeNoCommas() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetVolume(Volume.builder().volumeValue("123,4").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996010);
	}
	
	@Test
	public void testNetVolumeNumberFormat() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setNetVolume(Volume.builder().volumeValue("tree fitty").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996009);
	}

	@Test
	public void testContactNoPhone() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setContacts(CollectionSupport.list(Contact.builder().name("name").build()));
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996011);
	}
	
	@Test
	public void testRadioactivityMeasureValueAsString() {
		String s1 = "{\"type\":\"MBQ\",\"value\":\"123.4\"}";
		JsonSupport.fromJson(s1, RadioactivityMeasure.class);
		String s2 = "{\"type\":\"MBQ\",\"value\":123.4}";
		RadioactivityMeasure r2 = JsonSupport.fromJson(s2, RadioactivityMeasure.class);
		Assert.assertEquals(r2.getValue(), "123.4");
	}
	
	@Test
	public void testRadioactivityOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setRadioactivity(RadioactivityMeasure.builder().value(TestSupport.genRandomString("X", 18)).build());
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}
	
	@Test
	public void testRadioactivityUnderThreeDecimalPlaces() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("123.4242").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996013);
	}

	@Test
	public void testRadioactivityNoCommas() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("123,4").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996012);
	}
	
	@Test
	public void testRadioactivityNumberFormat() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("tree fitty").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996013);
	}

	@Test
	public void testAcidConcentrationOutOfRange() {
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setAcidConcentration(AcidConcentration.builder().value(TestSupport.genRandomString("X", 18)).build());
    	List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
    	Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), "999990");
	}
	
	@Test
	public void testAcidConcentrationUnderThreeDecimalPlaces() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setAcidConcentration(AcidConcentration.builder().value("123.4242").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996015);
	}

	@Test
	public void testAcidConcentrationNoCommas() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setAcidConcentration(AcidConcentration.builder().value("123,4").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996014);
	}
	
	@Test
	public void testAcidConcentrationNumberFormat() {
    	DangerousGoods dangerous0 = new DangerousGoods();
    	dangerous0.setCode("1");
    	dangerous0.setUndgNumber("2345");
    	dangerous0.setShippingName("shippingName");
    	dangerous0.setAcidConcentration(AcidConcentration.builder().value("tree fitty").build());
		List<ValidationError> errors0 = new ArrayList<ValidationError>();
		cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0);
		Assert.assertEquals(errors0.size(), 1);
    	Assert.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996015);
	}
	
}