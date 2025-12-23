package com.inttra.mercury.booking.inbound.confirmation.validation;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;


public class CargoValidationsTest {
    private static final String ERROR_997016 = "997016";
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;
    private ReferenceDataService referenceDataService;


    @BeforeEach
    public void setUp() throws Exception {
        confirmPendingMessage = new ConfirmPendingMessage();
        referenceDataService = Mockito.mock(ReferenceDataService.class);
        cargoValidations = new CargoValidations(referenceDataService);
        validationContext = Mockito.mock(ValidationContext.class);
    }


    @Test
    public void checkGrossWeight() {
        List<ValidationError> errors =  new ArrayList<>();


        PackageDetails packageDetails;
        Weight weight;


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30f127");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        cargoValidations.checkGrossWeight(packageDetails, 1, errors);


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.12777");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        cargoValidations.checkGrossWeight(packageDetails, 1, errors);


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30,12777");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        cargoValidations.checkGrossWeight(packageDetails, 1, errors);


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.127");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        cargoValidations.checkGrossWeight(packageDetails, 1, errors);


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30123");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        cargoValidations.checkGrossWeight(packageDetails, 1, errors);


        Assertions.assertNotNull(errors);
        Assertions.assertEquals(errors.size(), 3);
    }

    @Test
    public void testCheckForPackageCount() {
        List<ValidationError> errors =  new ArrayList<>();
        PackageDetails packageDetails;

        errors =  new ArrayList<>();
        packageDetails = PackageDetails.builder().count(10).build();
        cargoValidations.checkForCargoPackageCount(packageDetails, 1, errors);
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals(errors.get(0).getKey(), "221111");

        errors =  new ArrayList<>();
        packageDetails = PackageDetails.builder().typeValue(TestSupport.genRandomString("CODEVAL_"))
            .typeDescription(TestSupport.genRandomString("DESC_")).count(10).build();
        cargoValidations.checkForCargoPackageCount(packageDetails, 1, errors);
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(0, errors.size());
    }

    @Test
    public void checkDangerousGoodsContactWithNoPhone() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        Contact contact = Contact.builder().name("John Doe").build();
        List<Contact> contacts = Collections.singletonList(contact);
        dangerousGoods.setContacts(contacts);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);
        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);
        Assertions.assertEquals(errors.size(), 1);
        Assertions.assertEquals(errors.get(0).getCode(), com.inttra.mercury.booking.model.request.validation.CargoValidations.ERROR_996011);
    }


    @Test
    public void checkFlashpointTemperature() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("1");
        dangerousGoods.setShipmentFlashpoint("1");
        dangerousGoods.setUndgNumber("2345");
        dangerousGoods.setShippingName("shippingName");
        List<String> phones = Collections.singletonList("201-202-5544");
        Contact contact = Contact.builder().name("John Doe").phones(phones).build();
        List<Contact> contacts = Collections.singletonList(contact);
        dangerousGoods.setContacts(contacts);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);
        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);
        Assertions.assertEquals(errors.size(), 0);
        Assertions.assertEquals(dangerousGoods.getShipmentFlashpoint(), "01.0");
    }

    @Test
    public void cv_checkReferenceLength_returnsErrorWhenUniqueConsignmentNumberExceedsMaxLength() {
        PackageDetails packageDetails = new PackageDetails();
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.UniqueConsignmentNumber);
        goodsReference.setValue("A".repeat(46));
        packageDetails.getGoodsReferences().add(goodsReference);

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
    }

    @Test
    public void cv_checkReferenceLength_returnsErrorWhenCCCNExceedsMaxLength() {
        PackageDetails packageDetails = new PackageDetails();
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.CanadianCargoControlNumber);
        goodsReference.setValue("A".repeat(46));
        packageDetails.getGoodsReferences().add(goodsReference);

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
    }



    @Test
    public void checkReferenceLength_returnsErrorWhenDefaultReferenceExceedsMaxLength() {
            PackageDetails packageDetails = new PackageDetails();
            GoodsReference goodsReference = new GoodsReference();
            goodsReference.setType(GoodsReferenceType.PurchaseOrderNumber);
            goodsReference.setValue("A".repeat(36));
            packageDetails.getGoodsReferences().add(goodsReference);

            List<ValidationError> errors = new ArrayList<>();

            cargoValidations.checkReferenceLength(packageDetails, errors);


        Assertions.assertNotNull(errors);
        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
    }

    @Test
    public void checkReferenceLength_returnsNoErrorWhenReferenceLengthsAreValid() {
        PackageDetails packageDetails = new PackageDetails();
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.PurchaseOrderNumber);
        goodsReference.setValue("A".repeat(35));
        GoodsReference goodsReference1 = new GoodsReference();
        goodsReference1.setType(GoodsReferenceType.UniqueConsignmentNumber);
        goodsReference1.setValue("A".repeat(45));
        GoodsReference goodsReference2 = new GoodsReference();
        goodsReference2.setType(GoodsReferenceType.CanadianCargoControlNumber);
        goodsReference2.setValue("A".repeat(45));
        packageDetails.setGoodsReferences(List.of(goodsReference, goodsReference1, goodsReference2));
        

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkGrossWeight_withNullWeight_noError() {
        List<ValidationError> errors = new ArrayList<>();
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(null);

        cargoValidations.checkGrossWeight(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkGrossWeight_withNullWeightValue_noError() {
        List<ValidationError> errors = new ArrayList<>();
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue(null);
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        cargoValidations.checkGrossWeight(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkGrossWeight_withBlankWeightValue_noError() {
        List<ValidationError> errors = new ArrayList<>();
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("");
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        cargoValidations.checkGrossWeight(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkGrossWeight_withNegativeWeight_returnsError() {
        List<ValidationError> errors = new ArrayList<>();
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("-10");
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        cargoValidations.checkGrossWeight(packageDetails, 0, errors);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals("215094", errors.get(0).getCode());
    }

    @Test
    public void checkPackageType_withValidPackageType_noError() {
        PackageType pkgType = new PackageType();
        Mockito.when(referenceDataService.getPackageType(Mockito.any(), Mockito.anyString()))
                .thenReturn(java.util.Optional.of(pkgType));

        List<ValidationError> errors = new ArrayList<>();
        PackageDetails packageDetails = PackageDetails.builder()
                .typeValue("CTN")
                .build();

        cargoValidations.checkPackageType(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkPackageType_withInvalidPackageType_returnsError() {
        Mockito.when(referenceDataService.getPackageType(Mockito.any(), Mockito.anyString()))
                .thenReturn(java.util.Optional.empty());

        List<ValidationError> errors = new ArrayList<>();
        PackageDetails packageDetails = PackageDetails.builder()
                .typeValue("INVALID")
                .typeCode("EDI")
                .build();

        cargoValidations.checkPackageType(packageDetails, 0, errors);

        Assertions.assertEquals(1, errors.size());
        Assertions.assertEquals("215079", errors.get(0).getCode());
    }

    @Test
    public void checkPackageType_withNullCodeType_noError() {
        List<ValidationError> errors = new ArrayList<>();
        PackageDetails packageDetails = PackageDetails.builder()
                .typeValue("CTN")
                .build();

        cargoValidations.checkPackageType(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkPackageType_withBlankTypeValue_noError() {
        List<ValidationError> errors = new ArrayList<>();
        PackageDetails packageDetails = PackageDetails.builder()
                .typeValue("")
                .build();

        cargoValidations.checkPackageType(packageDetails, 0, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void executeCargoValidations_withDangerousGoodsBlankShippingName_returnsError() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("3");
        dangerousGoods.setShippingName("");
        dangerousGoods.setUndgNumber("1234");
        List<String> phones = Collections.singletonList("201-202-5544");
        Contact contact = Contact.builder().name("John Doe").phones(phones).build();
        List<Contact> contacts = Collections.singletonList(contact);
        dangerousGoods.setContacts(contacts);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        Assertions.assertTrue(errors.stream().anyMatch(e -> e.getCode().equals("215147")));
    }

    @Test
    public void executeCargoValidations_withDangerousGoodsNullShippingName_returnsError() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("3");
        dangerousGoods.setShippingName(null);
        dangerousGoods.setUndgNumber("1234");
        List<String> phones = Collections.singletonList("201-202-5544");
        Contact contact = Contact.builder().name("John Doe").phones(phones).build();
        List<Contact> contacts = Collections.singletonList(contact);
        dangerousGoods.setContacts(contacts);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        Assertions.assertTrue(errors.stream().anyMatch(e -> e.getCode().equals("215147")));
    }

    @Test
    public void executeCargoValidations_withInvalidFlashpointFormat_returnsError() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("3");
        dangerousGoods.setShippingName("Test Shipping Name");
        dangerousGoods.setShipmentFlashpoint("invalid-format");
        dangerousGoods.setUndgNumber("1234");
        List<String> phones = Collections.singletonList("201-202-5544");
        Contact contact = Contact.builder().name("John Doe").phones(phones).build();
        List<Contact> contacts = Collections.singletonList(contact);
        dangerousGoods.setContacts(contacts);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        Assertions.assertTrue(errors.stream().anyMatch(e -> e.getCode().equals("215331")));
    }

    @Test
    public void executeCargoValidations_withDangerousGoodsBlankCode_skipsValidations() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("");
        dangerousGoods.setShippingName("");
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        // Should not have shipping name or flashpoint errors when code is blank
        Assertions.assertFalse(errors.stream().anyMatch(e -> e.getCode().equals("215147")));
        Assertions.assertFalse(errors.stream().anyMatch(e -> e.getCode().equals("215331")));
    }

    @Test
    public void executeCargoValidations_withDangerousGoodsNullCode_skipsValidations() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode(null);
        dangerousGoods.setShippingName("");
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        // Should not have shipping name or flashpoint errors when code is null
        Assertions.assertFalse(errors.stream().anyMatch(e -> e.getCode().equals("215147")));
        Assertions.assertFalse(errors.stream().anyMatch(e -> e.getCode().equals("215331")));
    }

    @Test
    public void executeCargoValidations_withNullDangerousGoods_noError() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setDangerousGoods(null);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        Assertions.assertTrue(errors.stream().noneMatch(e -> e.getCode().equals("215147") || e.getCode().equals("215331")));
    }

    @Test
    public void executeCargoValidations_withEmptyDangerousGoods_noError() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setDangerousGoods(new ArrayList<>());
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        Assertions.assertTrue(errors.stream().noneMatch(e -> e.getCode().equals("215147") || e.getCode().equals("215331")));
    }

    @Test
    public void executeCargoValidations_withDangerousGoodsNullContacts_noContactError() {
        PackageDetails packageDetails = new PackageDetails();
        DangerousGoods dangerousGoods = new DangerousGoods();
        dangerousGoods.setCode("3");
        dangerousGoods.setShippingName("Test Name");
        dangerousGoods.setContacts(null);
        List<DangerousGoods> dangerousGoodsList = Collections.singletonList(dangerousGoods);
        packageDetails.setDangerousGoods(dangerousGoodsList);
        List<PackageDetails> packageDetailsList = Collections.singletonList(packageDetails);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        // Should not have contact errors when contacts is null
        Assertions.assertFalse(errors.stream().anyMatch(e -> e.getCode().equals(com.inttra.mercury.booking.model.request.validation.CargoValidations.ERROR_996011)));
    }

    @Test
    public void executeCargoValidations_withMultiplePackageDetails_validatesAll() {
        Mockito.when(referenceDataService.getPackageType(Mockito.any(), Mockito.anyString()))
                .thenReturn(java.util.Optional.empty());

        PackageDetails packageDetails1 = PackageDetails.builder()
                .typeValue("INVALID1")
                .typeCode("X12")
                .build();
        
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("-10");
        PackageDetails packageDetails2 = PackageDetails.builder()
                .typeValue("INVALID2")
                .typeCode("Xml")
                .goodsGrossWeight(weight)
                .build();

        List<PackageDetails> packageDetailsList = List.of(packageDetails1, packageDetails2);
        confirmPendingMessage.setPackageDetails(packageDetailsList);

        List<ValidationError> errors = cargoValidations.executeCargoValidations(confirmPendingMessage, validationContext);

        // Should have errors from both package details
        Assertions.assertTrue(errors.size() >= 2);
        Assertions.assertTrue(errors.stream().anyMatch(e -> e.getCode().equals("215079")));
        Assertions.assertTrue(errors.stream().anyMatch(e -> e.getCode().equals("215094")));
    }

    @Test
    public void checkReferenceLength_withNullGoodsReferences_noError() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setGoodsReferences(null);

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkReferenceLength_withBlankReferenceValue_noError() {
        PackageDetails packageDetails = new PackageDetails();
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.PurchaseOrderNumber);
        goodsReference.setValue("");
        packageDetails.getGoodsReferences().add(goodsReference);

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertTrue(errors.isEmpty());
    }

    @Test
    public void checkReferenceLength_withNullReferenceValue_noError() {
        PackageDetails packageDetails = new PackageDetails();
        GoodsReference goodsReference = new GoodsReference();
        goodsReference.setType(GoodsReferenceType.PurchaseOrderNumber);
        goodsReference.setValue(null);
        packageDetails.getGoodsReferences().add(goodsReference);

        List<ValidationError> errors = new ArrayList<>();

        cargoValidations.checkReferenceLength(packageDetails, errors);

        Assertions.assertTrue(errors.isEmpty());
    }
}
