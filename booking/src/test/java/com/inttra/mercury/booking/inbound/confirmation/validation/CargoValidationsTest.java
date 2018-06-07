package com.inttra.mercury.booking.inbound.confirmation.validation;


import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;


public class CargoValidationsTest {
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;
    private ReferenceDataService referenceDataService;


    @Before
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
        errors.addAll(cargoValidations.checkGrossWeight(packageDetails, 1));


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.12777");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        errors.addAll(cargoValidations.checkGrossWeight(packageDetails, 1));


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30,12777");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        errors.addAll(cargoValidations.checkGrossWeight(packageDetails, 1));


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.127");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        errors.addAll(cargoValidations.checkGrossWeight(packageDetails, 1));


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30123");


        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);
        errors.addAll(cargoValidations.checkGrossWeight(packageDetails, 1));


        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 3);
    }
}
