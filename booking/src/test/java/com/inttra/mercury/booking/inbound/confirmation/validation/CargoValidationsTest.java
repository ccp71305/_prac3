package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OuterPackage;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class CargoValidationsTest {
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private CargoValidations cargoValidations;

    @Before
    public void setUp() throws Exception {
        confirmPendingMessage = new ConfirmPendingMessage();
        cargoValidations = new CargoValidations();
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @Test
    public void checkGrossWeight() {
        List<CargoLine> cargoLines = new ArrayList<>();
        CargoLine cargoLine;
        OuterPackage outerPackage;
        PackageDetails packageDetails;
        Weight weight;


        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30f127");

        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        outerPackage = new OuterPackage();
        outerPackage.setPackageDetails(packageDetails);

        cargoLine = new CargoLine();
        cargoLine.setLineNumber(1);
        cargoLine.setOuterPackage(outerPackage);
        cargoLines.add(cargoLine);

        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.12");

        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        outerPackage = new OuterPackage();
        outerPackage.setPackageDetails(packageDetails);

        cargoLine = new CargoLine();
        cargoLine.setLineNumber(2);
        cargoLine.setOuterPackage(outerPackage);
        cargoLines.add(cargoLine);

        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30.1277");

        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        outerPackage = new OuterPackage();
        outerPackage.setPackageDetails(packageDetails);

        cargoLine = new CargoLine();
        cargoLine.setLineNumber(3);
        cargoLine.setOuterPackage(outerPackage);
        cargoLines.add(cargoLine);

        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("-30.12");

        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        outerPackage = new OuterPackage();
        outerPackage.setPackageDetails(packageDetails);

        cargoLine = new CargoLine();
        cargoLine.setLineNumber(4);
        cargoLine.setOuterPackage(outerPackage);
        cargoLines.add(cargoLine);

        weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("30,12");

        packageDetails = new PackageDetails();
        packageDetails.setGoodsGrossWeight(weight);

        outerPackage = new OuterPackage();
        outerPackage.setPackageDetails(packageDetails);

        cargoLine = new CargoLine();
        cargoLine.setLineNumber(5);
        cargoLine.setOuterPackage(outerPackage);
        cargoLines.add(cargoLine);

        confirmPendingMessage.setCargoLines(cargoLines);

        List<ValidationError> errors = cargoValidations.checkGrossWeight(confirmPendingMessage, validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 4);
        Assert.assertEquals(errors.get(0).getCode(), "215094");

    }
}