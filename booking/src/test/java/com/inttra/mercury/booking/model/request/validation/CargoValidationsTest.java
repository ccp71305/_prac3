package com.inttra.mercury.booking.model.request.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dgs.validation.DGSApiValidations;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.MarksAndNumber;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.mock;

@SuppressWarnings("rawtypes")
public class CargoValidationsTest {
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;
    private BookingRequestContract bookingRequestContract;
    private List<ValidationRule<BookingRequestContract>> rules;
    private ReferenceDataService referenceDataService;
    private DGSApiValidations dgsApiValidations;

    @BeforeEach
    public void setUp() {
        DateValidations dateValidations = new DateValidations();
        ValidationHelper validationHelper = new ValidationHelper(dateValidations);
        referenceDataService = mock(ReferenceDataService.class);
        dgsApiValidations = mock(DGSApiValidations.class);
        cargoValidations = new CargoValidations(validationHelper, referenceDataService, dgsApiValidations);
        validationContext = new ValidationContext();
        rules = new ArrayList<>();
        bookingRequestContract = new BookingRequestContract();
    }

    @Test
    public void testCheckForGrossWeight_ValidDecimal() {
        String weightValue = "123.123";
        PackageDetails packageDetails = getPackageDetailsForWeightValidation(weightValue);
        bookingRequestContract.setPackageDetails(Collections.singletonList(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testCheckForGrossWeight_ValidWholeNumber() {
        String weightValue = "12323";
        PackageDetails packageDetails = getPackageDetailsForWeightValidation(weightValue);
        bookingRequestContract.setPackageDetails(Collections.singletonList(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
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
        bookingRequestContract.setPackageDetails(Collections.singletonList(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        String errorText = String.format("Gross / Net Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 1; Package Level: OUTER", weightValue);
        Assertions.assertNotNull(validationContext);
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertEquals(validationContext.getValidationErrors().size(), 1);
        Assertions.assertEquals(errorText, validationContext.getValidationErrors().get(0).getMessage());
        Assertions.assertEquals(validationContext.getValidationErrors().get(0).getKey(), "215094");

    }

    private PackageDetails getPackageDetailsForWeightValidation(String weightValue) {
        return PackageDetails.builder()
                .lineNumber(1)
                .goodsGrossWeight(Weight.builder()
                        .weightValue(weightValue).weightType(WeightType.KGM).build())
                .build();
    }

    private PackageDetails getPackageDetails(String weightValue, WeightType weightType,
                                             com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType packageType,Integer lineItemNumber) {
        return PackageDetails.builder()
                .packageType(packageType)
                .lineNumber(lineItemNumber)
                .goodsNetWeight(Weight.builder()
                        .weightType(weightType)
                        .weightValue(weightValue).build())
                .build();
    }

    @Test
    public void test_valid_NetWeight_AllPackageLevels() {
        // Test for valid decimal, valid whole, all package levels, and valid weight types
        PackageDetails outer = getPackageDetails("123.12", WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails("456.78", WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails("99", WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        assertThat(validationContext.hasValidationError()).isFalse();
        assertThat(validationContext.getValidationErrors()).isEmpty();
    }

    @Test
    public void test_moreThan3DecimalPrecision_NetWeight_allPackageLevels() {

        String netWeightValue = "10.1234";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    private void assertInvalidNetWeightErrors(List<ValidationError> errors, String netWeightValue) {
        boolean allMatch = errors.stream().allMatch(e -> e.getKey().equals("215094"));
        assertThat(allMatch).isTrue();

        String errTextOuter = String.format("Gross / Net Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 1; Package Level: OUTER", netWeightValue);
        String errTextInner = String.format("Gross / Net Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 2; Package Level: INNER", netWeightValue);
        String errTextInnerInner = String.format("Gross / Net Weight '%s' is invalid. It may only be a positive number with maximum precision of 3 decimal places, a single decimal and no commas. Cargo Line Number: 3; Package Level: INNERINNER", netWeightValue);

        assertThat(errors.get(0).getMessage()).isEqualTo(errTextOuter);
        assertThat(errors.get(1).getMessage()).isEqualTo(errTextInner);
        assertThat(errors.get(2).getMessage()).isEqualTo(errTextInnerInner);
    }

    @Test
    public void test_negative_NetWeight_allPackageLevels() {

        String netWeightValue = "-123";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    @Test
    public void test_comma_NetWeight_allPackageLevels() {

        String netWeightValue = "1.3,02";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    @Test
    public void test_commaWholeNumber_NetWeight_allPackageLevels() {

        String netWeightValue = "13,02";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    @Test
    public void test_allInvalid_NetWeight_allPackageLevels() {

        String netWeightValue = "-13.0.2,34";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    @Test
    public void test_multipledecimal_NetWeight_allPackageLevels() {

        String netWeightValue = "12.30.023";

        PackageDetails outer = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER,1);
        PackageDetails inner = getPackageDetails(netWeightValue, WeightType.KGM, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER,1);
        PackageDetails innerInner = getPackageDetails(netWeightValue, WeightType.LBR, com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER,1);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(outer, inner, innerInner));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(3);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertInvalidNetWeightErrors(errors, netWeightValue);
    }

    @Test
    public void testValidMarksAndNumbers() {
        // 9 PCI segments each with max 10 elements of 35 characters
        PackageDetails pd = getPackageDetailWithValidMarksAndNumber();
        bookingRequestContract.setPackageDetails(CollectionSupport.list(pd));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isFalse();
        assertThat(validationContext.getValidationErrors()).isEmpty();
        assertThat(validationContext.getValidationErrors()).isEmpty();
    }

    @Test
    public void testMaxMarksAndNumberLinesExceeded() {
        // has 9 MarksAndNumber
        PackageDetails pd = getPackageDetailWithValidMarksAndNumber();

        MarksAndNumber ten = new MarksAndNumber();
        pd.getMarksAndNumbers().add(ten);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(pd));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(1);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertThat(errors.get(0).getKey()).isEqualTo("215095");
        assertThat(errors.get(0).getMessage()).isEqualTo("Marks & Numbers allows up to 9 lines only. Cargo Line Number: 1");
    }

    @Test
    public void testMarksAndNumberElementSizeExceeded() {
        // has 9 MarksAndNumber each with 10 elements, each element 35 chars max length
        PackageDetails pd = getPackageDetailWithValidMarksAndNumber();

        // get the 5th and 9th lines and for each of these lines, set the 5th and 9th element's length to 36 characters
        MarksAndNumber line5 = pd.getMarksAndNumbers().get(4);
        MarksAndNumber line9 = pd.getMarksAndNumbers().get(8);

        String fifthElement = TestSupport.genRandomString("MARK_", 31);
        String ninthElement = TestSupport.genRandomString("MARK_", 31);

        assertThat(fifthElement).hasSize(36);
        assertThat(ninthElement).hasSize(36);

        line5.getMarks().set(4, fifthElement);
        line9.getMarks().set(8, ninthElement);

        bookingRequestContract.setPackageDetails(CollectionSupport.list(pd));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        assertThat(validationContext.hasValidationError()).isTrue();
        assertThat(validationContext.getValidationErrors()).isNotEmpty();
        assertThat(validationContext.getValidationErrors()).hasSize(2);

        List<ValidationError> errors = validationContext.getValidationErrors();
        assertThat(errors.get(0).getKey()).isEqualTo("215096");
        assertThat(errors.get(1).getKey()).isEqualTo("215096");
        assertThat(errors.get(0).getMessage()).isEqualTo("Marks & Numbers allows up to 9 lines and each line may have up to 10 elements. Each element of Marks & Numbers must not exceed 35 characters. Cargo Line Number: 1, Marks & Numbers Line Number: 5, Element Number: 5");
        assertThat(errors.get(1).getMessage()).isEqualTo("Marks & Numbers allows up to 9 lines and each line may have up to 10 elements. Each element of Marks & Numbers must not exceed 35 characters. Cargo Line Number: 1, Marks & Numbers Line Number: 9, Element Number: 9");
    }

    private PackageDetails getPackageDetailWithValidMarksAndNumber() {
        return PackageDetails.builder()
                .lineNumber(1)
                .marksAndNumbers(getValidMarksAndNumber())
                .build();
    }

    private List<MarksAndNumber> getValidMarksAndNumber() {
        List<MarksAndNumber> lines = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            lines.add(
                    MarksAndNumber.builder()
                            .marks(TestSupport.genRandomStringsWithMaxLength("MARK_", 10, 30))
                            .build());
        }
        return lines;
    }

    @Test
    public void testPrimaryImoCodeNull() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("123");
        dangerous0.setShippingName("shippingName");
        dangerous0.setCode(null);
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        assertThat(errors0).isNotNull().isNotEmpty().hasSize(2).extracting(ValidationError::getCode).containsOnly(DangerousGoods.ERROR_996001);
        errors0.get(0).calcMessage(dangerous0, context);
        assertThat(errors0.get(0).getMessage()).isEqualTo("Primary IMO Class is required when hazmat details are provided for a cargo item.");
    }

    @Test
    public void testPrimaryImoCodeNotNullButEmpty() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("123");
        dangerous0.setShippingName("shippingName");
        dangerous0.setCode("");
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        assertThat(errors0).isNotNull().isNotEmpty().hasSize(1).extracting(ValidationError::getCode).containsOnly(DangerousGoods.ERROR_996001);
        errors0.get(0).calcMessage(dangerous0, context);
        assertThat(errors0.get(0).getMessage()).isEqualTo("Primary IMO Class is required when hazmat details are provided for a cargo item.");
    }

    @Test
    public void testPrimaryImoCodeNotNullButBlank() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("123");
        dangerous0.setShippingName("shippingName");
        dangerous0.setCode(" ");
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        assertThat(errors0).isNotNull().isNotEmpty().hasSize(1).extracting(ValidationError::getCode).containsOnly(DangerousGoods.ERROR_996001);
        errors0.get(0).calcMessage(dangerous0, context);
        assertThat(errors0.get(0).getMessage()).isEqualTo("Primary IMO Class is required when hazmat details are provided for a cargo item.");
    }

    @Test
    public void testUndgNumberNull() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1"); // don't trigger
        dangerous0.setShippingName("shippingName");
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "666660");
    }

    @Test
    public void testUndgNumberInvalid() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("23455a");
        dangerous0.setShippingName("shippingName");
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), DangerousGoods.ERROR_996002);
        errors0.get(0).calcMessage(dangerous0, context);
        Assertions.assertEquals(errors0.get(0).getMessage(), "UN Number must be a 4-digit positive whole number.");
    }

    @Test
    public void testUndgNumberVariantInvalid() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setUndgNumberVariant("abcde");
        dangerous0.setShippingName("shippingName");
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        assertThat(errors0).isNotNull().isNotEmpty().extracting("code").containsExactly(CargoValidations.ERROR_996019);

        errors0.clear();
        dangerous0.setUndgNumberVariant("1234");
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        assertThat(errors0).isNotNull().isEmpty();
    }

    @Test
    public void testCheckDgsPackageDetailsNoCount() {
        ValidationContext context = mock(ValidationContext.class);
        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("FX"))).thenReturn(Optional.of(PackageType.builder().edifactCode("FX").build()));
        PackageDetails packageDetails0 = new PackageDetails();
        packageDetails0.setLineNumber(1);
        packageDetails0.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1224");
        packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
        packageDetails0.setTypeCode("EDI");
        packageDetails0.setTypeValue("FX");
        BookingRequestContract request = new BookingRequestContract();
        request.setPackageDetails(CollectionSupport.list(packageDetails0));

        List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
        assertThat(errors0).isNotNull().hasSize(2).extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder(CargoValidations.ERROR_996004,CargoValidations.ERROR_996016);
    }

    @Test
    public void testCheckDgsPackageDetailsCountOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("FX"))).thenReturn(Optional.of(PackageType.builder().edifactCode("FX").build()));
        PackageDetails packageDetails0 = new PackageDetails();
        packageDetails0.setLineNumber(1);
        packageDetails0.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1224");
        packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
        packageDetails0.setTypeCode("EDI");
        packageDetails0.setTypeValue("FX");
        packageDetails0.setCount(0);
        BookingRequestContract request = new BookingRequestContract();
        request.setPackageDetails(CollectionSupport.list(packageDetails0));

        List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
        assertThat(errors0).isNotNull().hasSize(2).extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder(CargoValidations.ERROR_996003,CargoValidations.ERROR_996016);

        packageDetails0.setCount(100000000);
        List<ValidationError> errors1 = cargoValidations.executeCargoValidations(request, context);
        assertThat(errors0).isNotNull().hasSize(2).extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder(CargoValidations.ERROR_996003,CargoValidations.ERROR_996016);

    }

    @Test
    public void testCheckDgsPackageDetailsNoPackageType() {
        ValidationContext context = mock(ValidationContext.class);
        PackageDetails packageDetails0 = new PackageDetails();
        packageDetails0.setLineNumber(1);
        packageDetails0.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1224");
        packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
        packageDetails0.setCount(1);
        BookingRequestContract request = new BookingRequestContract();
        request.setPackageDetails(CollectionSupport.list(packageDetails0));

        List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
        assertThat(errors0).isNotNull().hasSize(2).extracting(ValidationError::getCode)
                .containsExactlyInAnyOrder(CargoValidations.ERROR_996005,CargoValidations.ERROR_996017);
    }

    @Test
    public void testCheckDgsPackageDetailsUnknownPackageType() {
        ValidationContext context = mock(ValidationContext.class);
        Mockito.when(referenceDataService.getPackageType(Mockito.any(), Mockito.any())).thenReturn(Optional.empty());
        PackageDetails packageDetails0 = new PackageDetails();
        packageDetails0.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        packageDetails0.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1224");
        packageDetails0.setDangerousGoods(CollectionSupport.list(dangerous0));
        packageDetails0.setTypeCode("EDI");
        packageDetails0.setTypeValue("FlbX");
        packageDetails0.setCount(1);
        BookingRequestContract request = new BookingRequestContract();
        request.setPackageDetails(CollectionSupport.list(packageDetails0));

        List<ValidationError> errors0 = cargoValidations.executeCargoValidations(request, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996006);
    }

    @Test
    public void testShippingNameOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName(TestSupport.genRandomString("X", 1024));
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testTechnicalNameOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setTechnicalName(TestSupport.genRandomString("X", 1024));
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testNetNetWeightOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetNetWeight(Weight.builder().weightValue(TestSupport.genRandomString("X", 18)).build());
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testNetNetWeightUnderThreeDecimalPlaces() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetNetWeight(Weight.builder().weightValue("123.4242").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996007);
    }

    @Test
    public void testNetNetWeightNoCommas() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetNetWeight(Weight.builder().weightValue("123,4").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996008);
    }

    @Test
    public void testNetNetWeightNumberFormat() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetNetWeight(Weight.builder().weightValue("tree fitty").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996007);
    }

    @Test
    public void testNetVolumeOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetVolume(Volume.builder().volumeValue(TestSupport.genRandomString("X", 18)).build());
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testNetVolumeUnderFourDecimalPlaces() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetVolume(Volume.builder().volumeValue("123.42425").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996009);
    }

    @Test
    public void testNetVolumeNoCommas() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetVolume(Volume.builder().volumeValue("123,4").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996010);
    }

    @Test
    public void testNetVolumeNumberFormat() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setNetVolume(Volume.builder().volumeValue("tree fitty").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996009);
    }

    @Test
    public void testContactNoPhone() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setContacts(CollectionSupport.list(Contact.builder().name("name").build()));
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996011);
    }

    @Test
    public void testRadioactivityMeasureValueAsString() {
        String s1 = "{\"type\":\"MBQ\",\"value\":\"123.4\"}";
        JsonSupport.fromJson(s1, RadioactivityMeasure.class);
        String s2 = "{\"type\":\"MBQ\",\"value\":123.4}";
        RadioactivityMeasure r2 = JsonSupport.fromJson(s2, RadioactivityMeasure.class);
        Assertions.assertEquals(r2.getValue(), "123.4");
    }

    @Test
    public void testRadioactivityOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setRadioactivity(RadioactivityMeasure.builder().value(TestSupport.genRandomString("X", 18)).build());
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testRadioactivityUnderThreeDecimalPlaces() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("123.4242").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996013);
    }

    @Test
    public void testRadioactivityNoCommas() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("123,4").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996012);
    }

    @Test
    public void testRadioactivityNumberFormat() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setRadioactivity(RadioactivityMeasure.builder().value("tree fitty").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996013);
    }

    @Test
    public void testAcidConcentrationOutOfRange() {
        ValidationContext context = mock(ValidationContext.class);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setAcidConcentration(AcidConcentration.builder().value(TestSupport.genRandomString("X", 18)).build());
        List<ValidationError> errors0 = ValidationSupport.mustBeJsr303Valid(dangerous0, context);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), "999990");
    }

    @Test
    public void testAcidConcentrationUnderThreeDecimalPlaces() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setAcidConcentration(AcidConcentration.builder().value("123.4242").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996015);
    }

    @Test
    public void testAcidConcentrationNoCommas() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setAcidConcentration(AcidConcentration.builder().value("123,4").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996014);
    }

    @Test
    public void testAcidConcentrationNumberFormat() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setAcidConcentration(AcidConcentration.builder().value("tree fitty").build());
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 1);
        Assertions.assertEquals(errors0.get(0).getCode(), CargoValidations.ERROR_996015);
    }

    @Test
    public void testTemperatureFormat() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setCode("1");
        dangerous0.setUndgNumber("2345");
        dangerous0.setShippingName("shippingName");
        dangerous0.setShipmentFlashpoint("99");
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        Assertions.assertEquals(errors0.size(), 0);
        Assertions.assertEquals(dangerous0.getShipmentFlashpoint(), "99.0");
    }

    @Test
    public void testMandatoryUNNumber() {
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber(null);
        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 1);
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber
        ).as("code, cargoLine").containsExactly(tuple(CargoValidations.ERROR_215333, 1L));
        dangerous0.setUndgNumber("1234");
        errors0.clear();
        cargoValidations.dgsValidations(CollectionSupport.list(dangerous0), errors0, 0);
        assertThat(errors0).isNotNull().isEmpty();
    }

    @Test
    public void testPackageTypeAndCountMandatoryForDG() {
        PackageDetails outerPackage = new PackageDetails();
        outerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outerPackage.setLineNumber(1);
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        PackageDetails innerInnerPackage = new PackageDetails();
        innerInnerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInnerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        innerInnerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outerPackage);
        packages.add(innerPackage);
        packages.add(innerInnerPackage);

        List<ValidationError> errors0 = new ArrayList<>();
        cargoValidations.checkDgsPackageDetails(innerInnerPackage, errors0, 1, packages);
        assertThat(errors0).isNotNull().hasSize(2).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber
        ).containsExactlyInAnyOrder(tuple(CargoValidations.ERROR_996016, 1L), tuple(CargoValidations.ERROR_996017, 1L));


        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("BG"))).thenReturn(Optional.of(PackageType.builder().edifactCode("BG").build()));
        errors0.clear();
        outerPackage.setCount(1);
        outerPackage.setTypeCode("EDI");
        outerPackage.setTypeValue("BG");
        outerPackage.setTypeDescription("Bag");
        cargoValidations.checkDgsPackageDetails(innerInnerPackage, errors0, 0, packages);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testEndOFHoldingTimeForDG() {
        PackageDetails innerInnerPackage = new PackageDetails();
        innerInnerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerInnerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setEndOfHoldingTime(Date.builder().dateFormat(DateFormat.CCYYMMDDHHMMSS).dateValue("202210150649").build());
        innerInnerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerInnerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_996018, 1L));
    }

    @Test
    public void testInnerPacksForDGS() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE);
        packageDetails.setLineNumber(1);
        packageDetails.setCount(1);
        packageDetails.setTypeDescription("Outer Pck desc");
        packageDetails.setInCount(1);
        packageDetails.setInInCount(2);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        packageDetails.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(packageDetails);
        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkDgsPackageDetails(packageDetails, errors, 1,packages);
        assertThat(errors).isNotNull().isNotEmpty().extracting(ValidationError::getCode,
                ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_996005, 1L),
                        tuple(CargoValidations.ERROR_996005, 1L));

        errors.clear();
        packageDetails.setInTypeDescription("InTypeDescription");
        packageDetails.setInInTypeDescription("InTypeDescription");
        assertThat(errors).isEmpty();
    }


    @Test
    public void testSegregationGroupForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroup(SegregationGroup.BROMATES);
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_997010, 1L));
    }

    @Test
    public void testSegregationGroupsForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.BROMATES));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testSadtSadpDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        Temperature sadt = new Temperature(TemperatureType.CEL,"23");
        Temperature sapt = new Temperature(TemperatureType.FAH,"24");
        dangerous0.setSadp(sapt);
        dangerous0.setSadt(sadt);
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_997011, 1L));
    }

    public void testSadtDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        Temperature sadt = new Temperature(TemperatureType.CEL,"23");
        dangerous0.setSadt(sadt);
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    public void testSadpDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        Temperature sapt = new Temperature(TemperatureType.FAH,"24");
        dangerous0.setSadp(sapt);
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testSegregationGroupNONEForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.BROMATES,SegregationGroup.None,SegregationGroup.ACIDS));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotEmpty();
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_997012, 1L));
    }

    @Test
    public void testSegregationGroupsValidForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.BROMATES,SegregationGroup.ACIDS));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testSegregationGroupsValidNoneForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.None));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testSegregationGroupsValidMultiNoneForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.None,SegregationGroup.None));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testSegregationGroupsCountForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.PERCHLORATES,SegregationGroup.PERMANGANATES));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testInvalidSegregationGroupsCountForDGS() {
        PackageDetails innerPackage = new PackageDetails();
        innerPackage.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        innerPackage.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setSegregationGroups(Arrays.asList(SegregationGroup.PERCHLORATES,SegregationGroup.PERMANGANATES,
                SegregationGroup.ACIDS,SegregationGroup.ALKALIS,SegregationGroup.AZIDES));
        innerPackage.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(innerPackage);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotEmpty();
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_997013, 1L));
    }

    @Test
    public void testIHLForDGS() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setInhalantHazard("E");
        outer.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isNotEmpty();
        assertThat(errors0).isNotNull().hasSize(1).extracting(ValidationError::getCode, ValidationError::getCargoLineNumber)
                .containsExactly(tuple(CargoValidations.ERROR_997014, 1L));
    }

    @Test
    public void testValidIHLForDGS() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        dangerous0.setInhalantHazard("A");
        outer.setDangerousGoods(Collections.singletonList(dangerous0));
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        List<ValidationError> errors0 = new ArrayList<>();

        cargoValidations.dgsValidations(Collections.singletonList(dangerous0), errors0, 1);
        assertThat(errors0).isEmpty();
    }

    @Test
    public void testInvalidPackageTypeCode() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("TTT");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();

        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkPackageTypeCode(packageDetail,errors0,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 1,errors0.size());
        Assertions.assertEquals("997015",errors0.get(0).getCode() );
    }


    @Test
    public void testTwoInvalidPackageTypeCode() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("KKK");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("TTT");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();

        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkPackageTypeCode(packageDetail,errors0,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 2,errors0.size());
        Assertions.assertEquals("997015",errors0.get(0).getCode() );
        Assertions.assertEquals("997015",errors0.get(1).getCode() );
    }


    @Test
    public void testAllInvalidPackageTypeCode() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("KKK");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("TTT");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("C");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();

        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkPackageTypeCode(packageDetail,errors0,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 3,errors0.size());
        Assertions.assertEquals("997015",errors0.get(0).getCode() );
        Assertions.assertEquals("997015",errors0.get(1).getCode() );
        Assertions.assertEquals("997015",errors0.get(2).getCode() );
    }

    @Test
    public void testValidPackageTypeCode() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();

        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkPackageTypeCode(packageDetail,errors0,index+1);
        }
        assertThat(errors0).isEmpty();
    }



    @Test
    public void testInvalidLineItemNumber() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer2.setLineNumber(1);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        List<Integer> lineNumbers = new ArrayList<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkDuplicateLineItemNumber(packageDetail,errors0,lineNumbers,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 1,errors0.size());
        Assertions.assertEquals("997016",errors0.get(0).getCode() );
    }


    @Test
    public void testValidLineItemNumber() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer2.setLineNumber(2);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        List<Integer> lineNumbers = new ArrayList<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkDuplicateLineItemNumber(packageDetail,errors0,lineNumbers,index+1);
        }
        assertThat(errors0).isEmpty();

    }

    @Test
    public void testAllInvalidLineItemNumber() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails outer1 = new PackageDetails();
        outer1.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer1.setLineNumber(1);
        outer1.setTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer2.setLineNumber(1);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(outer1);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        List<Integer> lineNumbers = new ArrayList<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkDuplicateLineItemNumber(packageDetail,errors0,lineNumbers,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 2,errors0.size());
        Assertions.assertEquals("997016",errors0.get(0).getCode() );
        Assertions.assertEquals("997016",errors0.get(1).getCode() );

    }


    @Test
    public void testInvalidLineItemNumberSingleLine() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.SINGLELINE);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer2.setLineNumber(1);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        List<Integer> lineNumbers = new ArrayList<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.checkDuplicateLineItemNumber(packageDetail,errors0,lineNumbers,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 1,errors0.size());
        Assertions.assertEquals("997016",errors0.get(0).getCode() );

    }

    @Test
    public void testInvalidPackageTypeHierarchy() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        outer2.setLineNumber(1);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem = new HashMap<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.populatePackageLineItem(packageLineItem,packageDetail);
        }
        cargoValidations.checkPackageTypeHierarchy(errors0, packageLineItem);
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 1,errors0.size());
        Assertions.assertEquals(CargoValidations.ERROR_997017,errors0.get(0).getCode() );

    }

    @Test
    public void testInvalidInInPackageTypeHierarchy() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        inner.setLineNumber(2);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        outer2.setLineNumber(2);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem = new HashMap<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.populatePackageLineItem(packageLineItem,packageDetail);
        }
        cargoValidations.checkPackageTypeHierarchy(errors0, packageLineItem);
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 1,errors0.size());
        Assertions.assertEquals(CargoValidations.ERROR_997018,errors0.get(0).getCode() );

    }

    @Test
    public void testValidPackageTypeHierarchy() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        outer2.setLineNumber(1);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem = new HashMap<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.populatePackageLineItem(packageLineItem,packageDetail);
        }
        cargoValidations.checkPackageTypeHierarchy(errors0, packageLineItem);
        assertThat(errors0).isEmpty();

    }

    @Test
    public void testInvalidMultiPackageTypeHierarchy() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        inner.setLineNumber(2);
        inner.setInTypeCode("EDI");
        PackageDetails outer2 = new PackageDetails();
        outer2.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        outer2.setLineNumber(3);
        outer2.setTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(outer2);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();
        Map<Integer, Set<com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType>> packageLineItem = new HashMap<>();
        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.populatePackageLineItem(packageLineItem,packageDetail);
        }
        cargoValidations.checkPackageTypeHierarchy(errors0, packageLineItem);
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals( 3,errors0.size());
        Assertions.assertEquals(CargoValidations.ERROR_997018,errors0.get(0).getCode() );
        Assertions.assertEquals(CargoValidations.ERROR_997018,errors0.get(1).getCode() );
        Assertions.assertEquals(CargoValidations.ERROR_997018,errors0.get(2).getCode() );

    }


    @Test
    public void testValidNonDgsPackageTypeValue() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        outer.setTypeValue("1A1");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        inner.setInTypeValue("CT");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("EDI");
        innerInner.setInInTypeValue("AE");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);

        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("AE")))
                .thenReturn(Optional.of(PackageType.builder().edifactCode("AE").build()));

        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("CT")))
                .thenReturn(Optional.of(PackageType.builder().edifactCode("CT").build()));

        Mockito.when(referenceDataService.getDangerousPackageType(Mockito.eq(PackageTypeCodeType.IMO), Mockito.eq("1A1")))
                .thenReturn(Optional.of(PackageType.builder().imoCode("1A1").build()));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
    }

    @Test
    public void testInvalidNonDgsPackageTypeValue() {
        PackageDetails outer = new PackageDetails();
        outer.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.OUTER);
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        outer.setTypeValue("1A1");
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        inner.setInTypeValue("ABCD");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("EDI");
        innerInner.setInInTypeValue("AE");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);

        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("ABCD")))
                .thenReturn(Optional.empty());

        Mockito.when(referenceDataService.getPackageType(Mockito.eq(PackageTypeCodeType.EDI), Mockito.eq("AE")))
                .thenReturn(Optional.of(PackageType.builder().edifactCode("AE").build()));

        Mockito.when(referenceDataService.getDangerousPackageType(Mockito.eq(PackageTypeCodeType.IMO), Mockito.eq("1A1")))
                .thenReturn(Optional.of(PackageType.builder().imoCode("1A1").build()));

        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().size()==0);
       // Assertions.assertTrue(validationContext.getValidationErrors().get(0).getMessage().equals("Invalid Package Type ABCD is provided at the INNER Pack level in Cargo Line 2."));
    }


    @Test
    public void testInvalidCountForDGS (){
        PackageDetails outer = new PackageDetails();
        outer.setLineNumber(1);
        outer.setTypeCode("IMO");
        DangerousGoods dangerous0 = new DangerousGoods();
        dangerous0.setUndgNumber("1234");
        outer.setDangerousGoods(Collections.singletonList(dangerous0));
        PackageDetails inner = new PackageDetails();
        inner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNER);
        inner.setLineNumber(1);
        inner.setInTypeCode("EDI");
        PackageDetails innerInner = new PackageDetails();
        innerInner.setPackageType(com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType.INNERINNER);
        innerInner.setLineNumber(1);
        innerInner.setInInTypeCode("ShortName");
        List<PackageDetails> packages = new ArrayList<>();
        packages.add(outer);
        packages.add(inner);
        packages.add(innerInner);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(packages);
        List<ValidationError> errors0 = new ArrayList<>();

        for (int index = 0; index < bookingRequestContract.calcPackageDetails().size(); index++) {
            PackageDetails packageDetail = bookingRequestContract.calcPackageDetails().get(index);
            cargoValidations.validatePackageDetails(packageDetail,errors0,index+1);
        }
        assertThat(errors0).isNotEmpty();
        Assertions.assertEquals(2,errors0.size() );
        Assertions.assertTrue(errors0.stream().anyMatch(error->error.getCode().equals(CargoValidations.ERROR_997021)));

    }

    @Test
    public void testSplitGoodsDetailsNullValidation() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setLineNumber(1);
        // Case 1: null list
        packageDetails.setSplitGoodsDetailsList(null);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().size() == 0);
    }

    @Test
    public void testSplitGoodsDetailsEmptyValidation() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setLineNumber(1);
        // Case 2: empty list
        packageDetails.setSplitGoodsDetailsList(Collections.emptyList());
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);

        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().size() == 0);
    }

    @Test
    public void testSplitGoodsDetailsValidation() {
        PackageDetails packageDetails = new PackageDetails();
        // Case 3: all valid equipment identifiers
        SplitGoodsDetails s1 = new SplitGoodsDetails();
        s1.setEquipmentIdentifier("CONT123");
        SplitGoodsDetails s2 = new SplitGoodsDetails();
        s2.setEquipmentIdentifier("CONT456");
        packageDetails.setSplitGoodsDetailsList(Arrays.asList(s1, s2));
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.getValidationErrors().stream().findAny()
                .map(error -> error.getCode().equals(CargoValidations.ERROR_997022))
                .orElse(false));
    }

    @Test
    public void testSplitGoodsDetailsIdentifierMissing() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setLineNumber(1);
        SplitGoodsDetails s1 = new SplitGoodsDetails();
        s1.setEquipmentIdentifier("CONT123");
        // Case 4: one blank equipment identifier
        SplitGoodsDetails s3 = new SplitGoodsDetails();
        s3.setEquipmentIdentifier("");
        packageDetails.setSplitGoodsDetailsList(Arrays.asList(s1, s3));
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().stream().findAny()
                .map(error -> error.getCode().equals(CargoValidations.ERROR_997022))
                .orElse(false));
    }

    @Test
    public void testNoLineItemNumber() {
        PackageDetails packageDetails = new PackageDetails();
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().stream().findAny()
                .map(error -> error.getCode().equals(CargoValidations.ERROR_997023))
                .orElse(false));
    }

    @Test
    public void testInvalidLineItemNumberSize() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setLineNumber(123456);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertTrue(validationContext.hasValidationError());
        Assertions.assertTrue(validationContext.getValidationErrors().stream().findAny()
                .map(error -> error.getCode().equals(CargoValidations.ERROR_997023))
                .orElse(false));
    }

    @Test
    public void testValidLineItemNumberSize() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setLineNumber(12345);
        bookingRequestContract = new BookingRequestContract();
        bookingRequestContract.setPackageDetails(List.of(packageDetails));
        rules.add(cargoValidations::executeCargoValidations);
        new ValidationPlan(rules).execute(bookingRequestContract, validationContext);
        Assertions.assertNotNull(validationContext);
        Assertions.assertFalse(validationContext.hasValidationError());
       
    }
}