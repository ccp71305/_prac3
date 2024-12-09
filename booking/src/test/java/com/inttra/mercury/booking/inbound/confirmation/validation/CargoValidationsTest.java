package com.inttra.mercury.booking.inbound.confirmation.validation;


import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class CargoValidationsTest {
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

}
