package com.inttra.mercury.watermill.booking.transformer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.DangerousGoods;
import com.e2open.watermill.proto.logistics.GoodsReferenceType;
import com.e2open.watermill.proto.logistics.HazmatSubstanceType;
import com.e2open.watermill.proto.logistics.PackageDangerType;
import com.e2open.watermill.proto.logistics.PackageDetails;
import com.e2open.watermill.proto.logistics.RadioactivityMeasureType;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ExceptedQuantity;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.watermill.commons.support.Json;

@ExtendWith(MockitoExtension.class)
public class CargoTransformerTest {
    private final Helper helper = new Helper();
    private ConfirmPendingMessage confirm;

    @BeforeEach
    public void setup() throws Exception {
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
    }

    @Test
    public void shouldMatchCargoCount() {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(2);

        assertEquals(9, confirmationTransaction.getCargoList().size());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackageCount());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackageCount());
    }

    @Test
    public void shouldMatchCargoPackageDetails() throws Exception {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(2);
        PackageDetails packageDetails = cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0).getPackageDetails();

        assertEquals(8, packageDetails.getPackageCount());
        assertEquals("PR", packageDetails.getPackageTypeCode());
        assertEquals("Receptacle, plastic", packageDetails.getPackageTypeDescription());
    }

    @Test
    public void shouldMatchGoodsReferences() {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(0);
        PackageDetails packageDetails = cargoLine.getOuterPackage().getPackageDetails();

        assertEquals(GoodsReferenceType.GOODS_REFERENCE_TYPE_UNIQUE_CONSIGNMENT_NUMBER, packageDetails.getGoodsReferences(0).getReferenceType());
        assertEquals("VALUE_phwxt1jrw", packageDetails.getGoodsReferences(0).getReferenceValue());
    }

    @Test
    public void shouldMatchDangerousGoods() throws Exception {
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer cargoTransformer = new CargoTransformer();
        cargoTransformer.transform(confirmBuilder, confirm.getPackageDetails());
        BookingConfirmationTransaction confirmationTransaction = confirmBuilder.build();
        CargoLine cargoLine = confirmationTransaction.getCargoList().get(2);
        DangerousGoods dangerousGoods = cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0).getPackageDetails().getDangerousGoods(0);

        assertEquals("8", dangerousGoods.getImoClassCode());
        assertEquals(PackageDangerType.DANGER_TYPE_MINOR_DANGER, dangerousGoods.getPackageDangerType());
        assertEquals("<45% SULPHURIC ACID SOLUTION ", dangerousGoods.getTechnicalName());
        assertEquals("3456", dangerousGoods.getUNDGNumber());
        assertEquals("CORROSIVE LIQUID", dangerousGoods.getShippingName());
    }

    @Test
    public void shouldTransformPackageTypeOuter() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);
        packageDetail.setLineNumber(1);
        packageDetail.setCount(10);
        packageDetail.setTypeValue("PL");
        packageDetail.setTypeDescription("Pallet");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        assertEquals(1, builder.getCargoCount());
        CargoLine cargoLine = builder.getCargo(0);
        assertEquals(1, cargoLine.getLineNumber());
        assertEquals(10, cargoLine.getOuterPackage().getPackageDetails().getPackageCount());
        assertEquals("PL", cargoLine.getOuterPackage().getPackageDetails().getPackageTypeCode());
    }

    @Test
    public void shouldTransformPackageTypeSingleLine() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.SINGLELINE);
        packageDetail.setCount(5);
        packageDetail.setTypeValue("CT");
        packageDetail.setTypeDescription("Carton");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        assertEquals(1, builder.getCargoCount());
        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals(5, result.getPackageCount());
        assertEquals("CT", result.getPackageTypeCode());
        assertEquals("Carton", result.getPackageTypeDescription());
    }

    @Test
    public void shouldTransformPackageTypeInner() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.INNER);
        packageDetail.setInCount(20);
        packageDetail.setInTypeValue("BX");
        packageDetail.setInTypeDescription("Box");
        packageDetail.setCount(2);
        packageDetail.setTypeValue("PL");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        assertEquals(1, builder.getCargoCount());
        CargoLine cargoLine = builder.getCargo(0);
        assertEquals(20, cargoLine.getOuterPackage().getInnerPackage(0).getPackageDetails().getPackageCount());
        assertEquals("BX", cargoLine.getOuterPackage().getInnerPackage(0).getPackageDetails().getPackageTypeCode());
    }

    @Test
    public void shouldTransformPackageTypeInnerInner() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.INNERINNER);
        packageDetail.setInInCount(100);
        packageDetail.setInInTypeValue("PC");
        packageDetail.setInInTypeDescription("Piece");
        packageDetail.setInCount(10);
        packageDetail.setInTypeValue("BX");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        assertEquals(1, builder.getCargoCount());
        CargoLine cargoLine = builder.getCargo(0);
        PackageDetails innerInner = cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0).getPackageDetails();
        assertEquals(100, innerInner.getPackageCount());
        assertEquals("PC", innerInner.getPackageTypeCode());
    }

    @Test
    public void shouldTransformPackageWithGoodsClassificationAndDescription() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);
        packageDetail.setGoodsDescription("Electronics and components");
        packageDetail.setGoodsClassificationType(GoodsClassificationType.SchedB);
        packageDetail.setGoodsClassificationValue("8471.30");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals("Electronics and components", result.getGoodsDescription());
        assertEquals(1, result.getGoodsClassificationCount());
        assertEquals("8471.30", result.getGoodsClassification(0).getGoodsClassificationValue());
    }

    @Test
    public void shouldTransformPackageWithWeightAndVolume() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("1250.5");
        packageDetail.setGoodsGrossWeight(weight);

        Volume volume = new Volume();
        volume.setVolumeType(VolumeType.FTQ);
        volume.setVolumeValue("45.75");
        packageDetail.setGoodsGrossVolume(volume);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals(1250.5, result.getGoodsGrossWeight().getValue(), 0.01);
        assertEquals(45.75, result.getGoodsGrossVolume().getValue(), 0.01);
    }

    @Test
    public void shouldFilterGoodsReferencesWithNullTypeOrValue() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        GoodsReference validRef = new GoodsReference();
        validRef.setType(com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType.UniqueConsignmentNumber);
        validRef.setValue("REF-001");
        validRef.setIssueDate("20240115103000");
        validRef.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
        validRef.setExpiryDate("20241231235900");

        GoodsReference nullTypeRef = new GoodsReference();
        nullTypeRef.setType(null);
        nullTypeRef.setValue("REF-002");

        GoodsReference nullValueRef = new GoodsReference();
        nullValueRef.setType(com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType.CanadianCargoControlNumber);
        nullValueRef.setValue(null);

        packageDetail.setGoodsReferences(Arrays.asList(validRef, nullTypeRef, nullValueRef));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals(1, result.getGoodsReferencesCount());
        assertEquals("REF-001", result.getGoodsReferences(0).getReferenceValue());
        assertTrue(result.getGoodsReferences(0).hasIssueDate());
        assertTrue(result.getGoodsReferences(0).hasExpiryDate());
    }

    @Test
    public void shouldTransformGoodsReferencesWithoutDates() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        GoodsReference ref = new GoodsReference();
        ref.setType(com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType.UniqueConsignmentNumber);
        ref.setValue("REF-001");
        ref.setIssueDate(null);
        ref.setExpiryDate(null);

        packageDetail.setGoodsReferences(Collections.singletonList(ref));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals(1, result.getGoodsReferencesCount());
        assertFalse(result.getGoodsReferences(0).hasIssueDate());
        assertFalse(result.getGoodsReferences(0).hasExpiryDate());
    }

    @Test
    public void shouldTransformOutOfGaugeWithAllDimensions() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        OutOfGaugeDetails oog = new OutOfGaugeDetails();

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Meter);
        height.setValue(3.5);
        oog.setHeight(height);

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension length = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        length.setType(DimensionType.Meter);
        length.setValue(12.0);
        oog.setLength(length);

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension width = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        width.setType(DimensionType.Centimeter);
        width.setValue(250.0);
        oog.setWidth(width);

        packageDetail.setOutOfGaugeDetails(oog);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        com.e2open.watermill.proto.logistics.OutOfGaugeDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails().getOutOfGaugeDetails();
        assertTrue(result.hasHeight());
        assertEquals(3.5, result.getHeight().getValue(), 0.01);
        assertTrue(result.hasLength());
        assertEquals(12.0, result.getLength().getValue(), 0.01);
        assertTrue(result.hasWidth());
        assertEquals(250.0, result.getWidth().getValue(), 0.01);
    }

    @Test
    public void shouldTransformOutOfGaugeWithPartialDimensions() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        OutOfGaugeDetails oog = new OutOfGaugeDetails();

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Meter);
        height.setValue(4.0);
        oog.setHeight(height);
        oog.setLength(null);
        oog.setWidth(null);

        packageDetail.setOutOfGaugeDetails(oog);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        com.e2open.watermill.proto.logistics.OutOfGaugeDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails().getOutOfGaugeDetails();
        assertTrue(result.hasHeight());
        assertFalse(result.hasLength());
        assertFalse(result.hasWidth());
    }

    @Test
    public void shouldTransformDangerousGoodsWithAllBasicFields() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setCode("3");
        dg.setImoCode1("3.2");
        dg.setImoCode2("3.3");
        dg.setSubstanceNumber("P001");
        dg.setVersionNumber("39-18");
        dg.setUndgNumber("1203");
        dg.setEmsNumber("F-E S-E");
        dg.setPackageDangerType(DangerType.GreatDanger);
        dg.setTermCardNumber("T001");
        dg.setShippingName("GASOLINE");
        dg.setTechnicalName("PETROLEUM DISTILLATES");
        dg.setAdditionalInformation("Handle with care");
        dg.setHazardInformation("Flammable liquid");
        dg.setRadioActiveAdditionalInformation("N/A");
        dg.setRegulatoryInformation("IMDG Code");
        dg.setPackagingInformation("UN approved");

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertEquals("3", result.getImoClassCode());
        assertEquals("3.2", result.getImoCode2());
        assertEquals("3.3", result.getImoCode3());
        assertEquals("P001", result.getIMDGPageNumber());
        assertEquals("39-18", result.getIMDGVersionNumber());
        assertEquals("1203", result.getUNDGNumber());
        assertEquals("F-E S-E", result.getEmsNumber());
        assertEquals("T001", result.getTremCardNumber());
        assertEquals("GASOLINE", result.getShippingName());
        assertEquals("PETROLEUM DISTILLATES", result.getTechnicalName());
        assertEquals("Handle with care", result.getHazardousGoodsComments());
        assertEquals("Flammable liquid", result.getPlacardInformation());
        assertEquals("N/A", result.getRadioactiveGoodsInformation());
        assertEquals("IMDG Code", result.getRegulatoryInformation());
        assertEquals("UN approved", result.getPackagingInformation());
    }

    @Test
    public void shouldTransformDangerousGoodsWithTemperatures() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();

        Temperature flashPoint = new Temperature();
        flashPoint.setType(TemperatureType.CEL);
        flashPoint.setValue("-5.5");
        dg.setShipmentFlashpoint("-5.5");
        dg.setShipmentFlashPointType(TemperatureType.CEL);

        Temperature emergency = new Temperature();
        emergency.setType(TemperatureType.CEL);
        emergency.setValue("50.0");
        dg.setEmergencyTemperature(emergency);

        Temperature control = new Temperature();
        control.setType(TemperatureType.FAH);
        control.setValue("120.0");
        dg.setControlTemperature(control);

        Temperature sadp = new Temperature();
        sadp.setType(TemperatureType.CEL);
        sadp.setValue("75.0");
        dg.setSadp(sadp);

        Temperature sadt = new Temperature();
        sadt.setType(TemperatureType.CEL);
        sadt.setValue("80.0");
        dg.setSadt(sadt);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.hasFlashPointTemperature());
        assertEquals(-5.5, result.getFlashPointTemperature().getValue(), 0.01);
        assertTrue(result.hasEmergencyTemperature());
        assertEquals(50.0, result.getEmergencyTemperature().getValue(), 0.01);
        assertTrue(result.hasControlTemperature());
        assertEquals(120.0, result.getControlTemperature().getValue(), 0.01);
        assertTrue(result.hasSadp());
        assertEquals(75.0, result.getSadp().getValue(), 0.01);
        assertTrue(result.hasSadt());
        assertEquals(80.0, result.getSadt().getValue(), 0.01);
    }

    @Test
    public void shouldTransformDangerousGoodsWithWeightAndVolume() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();

        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("500.25");
        dg.setNetNetWeight(weight);

        Volume volume = new Volume();
        volume.setVolumeType(VolumeType.FTQ);
        volume.setVolumeValue("750.50");
        dg.setNetVolume(volume);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.hasNetWeight());
        assertEquals(500.25, result.getNetWeight().getValue(), 0.01);
        assertTrue(result.hasNetVolume());
        assertEquals(750.50, result.getNetVolume().getValue(), 0.01);
    }

    @Test
    public void shouldHandleNullWeightAndVolumeInDangerousGoods() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg1 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        Weight weight1 = new Weight();
        weight1.setWeightType(null);
        weight1.setWeightValue("100");
        dg1.setNetNetWeight(weight1);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg2 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        Volume volume2 = new Volume();
        volume2.setVolumeType(VolumeType.FTQ);
        volume2.setVolumeValue(null);
        dg2.setNetVolume(volume2);

        packageDetail.setDangerousGoods(Arrays.asList(dg1, dg2));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result1 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertFalse(result1.hasNetWeight());

        DangerousGoods result2 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(1);
        assertFalse(result2.hasNetVolume());
    }

    @Test
    public void shouldTransformDangerousGoodsWithMarinePollutantAndSubstanceType() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setMarinePollutant(MarinePollutantType.MarinePollutant);
        dg.setSubstanceType(HazMatSubstanceType.Solid);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertNotNull(result.getMarinePollutant());
        assertNotNull(result.getSubstanceType());
    }

    @Test
    public void shouldTransformDangerousGoodsWithBooleanFlags() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setLimitedQuantities(true);
        dg.setEmptyUncleanedReceptacle(true);
        dg.setNaNumberApplicable(true);
        dg.setReportableQuantity(true);
        dg.setWaste(true);
        dg.setHot(true);
        dg.setTechnicalNameRequired(true);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.getLimitedQuantitiesIndicator());
        assertTrue(result.getEmptyUncleanedReceptacleIndicator());
        assertTrue(result.getNaNumberApplicable());
        assertTrue(result.getReportableQuantity());
        assertTrue(result.getWaste());
        assertTrue(result.getHot());
        assertTrue(result.getTechnicalNameRequired());
    }

    @Test
    public void shouldTransformInhalantHazardWithYValue() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setInhalantHazard("Y");

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.getInhalantHazardIndicator());
        assertEquals("Y", result.getInhalantHazardIndicatorCode());
    }

    @Test
    public void shouldTransformInhalantHazardWithTrueValue() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setInhalantHazard("true");

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.getInhalantHazardIndicator());
        assertEquals("true", result.getInhalantHazardIndicatorCode());
    }

    @Test
    public void shouldTransformInhalantHazardWithABCValues() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg1 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg1.setInhalantHazard("A");

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg2 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg2.setInhalantHazard("B");

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg3 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg3.setInhalantHazard("C");

        packageDetail.setDangerousGoods(Arrays.asList(dg1, dg2, dg3));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result1 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result1.getInhalantHazardIndicator());
        assertEquals("A", result1.getInhalantHazardIndicatorCode());

        DangerousGoods result2 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(1);
        assertTrue(result2.getInhalantHazardIndicator());
        assertEquals("B", result2.getInhalantHazardIndicatorCode());

        DangerousGoods result3 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(2);
        assertTrue(result3.getInhalantHazardIndicator());
        assertEquals("C", result3.getInhalantHazardIndicatorCode());
    }

    @Test
    public void shouldTransformInhalantHazardWithFalseValue() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setInhalantHazard("N");

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertFalse(result.getInhalantHazardIndicator());
        assertEquals("N", result.getInhalantHazardIndicatorCode());
    }

    @Test
    public void shouldHandleEmptyInhalantHazard() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setInhalantHazard("");

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertThat(result.getInhalantHazardIndicatorCode()).isEmpty();
    }

    @Test
    public void shouldTransformDangerousGoodsWithContacts() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();

        Contact contact1 = new Contact();
        contact1.setName("John Doe");
        contact1.setEmails(Arrays.asList("john@example.com", null, "john.doe@example.com"));
        contact1.setPhones(Arrays.asList("123-456-7890", null, "098-765-4321"));
        contact1.setFaxes(Arrays.asList("111-222-3333", null));

        Contact contact2 = new Contact();
        contact2.setName("Jane Smith");
        contact2.setEmails(Collections.singletonList("jane@example.com"));

        dg.setContacts(Arrays.asList(contact1, contact2));

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertEquals(2, result.getContactsCount());
        assertEquals("John Doe", result.getContacts(0).getName());
        assertEquals(2, result.getContacts(0).getEmailsCount());
        assertEquals(2, result.getContacts(0).getPhonesCount());
        assertEquals(1, result.getContacts(0).getFaxesCount());
        assertEquals("Jane Smith", result.getContacts(1).getName());
    }

    @Test
    public void shouldTransformDangerousGoodsWithAcidConcentrationAndRadioactivity() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();

        AcidConcentration acidConc = new AcidConcentration();
        acidConc.setType(AcidConcentrationType.PIW);
        acidConc.setValue("45.5");
        dg.setAcidConcentration(acidConc);

        RadioactivityMeasure radioactivity = new RadioactivityMeasure();
        radioactivity.setType(RadioactivityType.MBQ);
        radioactivity.setValue("1000.0");
        dg.setRadioactivity(radioactivity);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.hasAcidConcentration());
        assertEquals("45.5", result.getAcidConcentration().getValue());
        assertTrue(result.hasRadioactivity());
        assertEquals("1000.0", result.getRadioactivity().getValue());
    }

    @Test
    public void shouldTransformDangerousGoodsWithEndOfHoldingTime() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();

        Date endOfHolding = new Date();
        endOfHolding.setDateValue("20240630120000");
        endOfHolding.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
        dg.setEndOfHoldingTime(endOfHolding);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertTrue(result.hasEndOfHoldingTime());
    }

    @Test
    public void shouldHandleNullEndOfHoldingTime() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg1 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg1.setEndOfHoldingTime(null);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg2 = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        Date endOfHolding = new Date();
        endOfHolding.setDateValue(null);
        dg2.setEndOfHoldingTime(endOfHolding);

        packageDetail.setDangerousGoods(Arrays.asList(dg1, dg2));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result1 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertFalse(result1.hasEndOfHoldingTime());

        DangerousGoods result2 = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(1);
        assertFalse(result2.hasEndOfHoldingTime());
    }

    @Test
    public void shouldTransformDangerousGoodsWithSegregationGroup() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setSegregationGroup(SegregationGroup.ACIDS);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertNotNull(result.getSegregationGroup());
    }

    @Test
    public void shouldTransformDangerousGoodsWithSegregationGroups() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setSegregationGroups(Arrays.asList(
                SegregationGroup.ACIDS,
                null,
                SegregationGroup.ALKALIS,
                SegregationGroup.AMMONIUM_COMPOUNDS
        ));

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertEquals(3, result.getSegregationGroupsCount());
    }

    @Test
    public void shouldTransformDangerousGoodsWithAdditionalFields() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);

        com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods dg = new com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods();
        dg.setUndgNumberVariant("A");
        dg.setEmergencyResponseGuideNumber("ERG-123");
        dg.setEmergencySupportContractReference("ESC-456");
        dg.setExceptedQuantity(ExceptedQuantity.E1);

        packageDetail.setDangerousGoods(Collections.singletonList(dg));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        DangerousGoods result = builder.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        assertEquals("A", result.getUndgNumberVariant());
        assertEquals("ERG-123", result.getEmergencyResponseGuideNumber());
        assertEquals("ESC-456", result.getEmergencySupportContractReference());
        assertNotNull(result.getExceptedQuantity());
    }

    @Test
    public void shouldTransformPackageWithNullOptionalFields() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);
        packageDetail.setLineNumber(null);
        packageDetail.setGoodsDescription(null);
        packageDetail.setGoodsClassificationType(null);
        packageDetail.setGoodsGrossWeight(null);
        packageDetail.setGoodsGrossVolume(null);
        packageDetail.setGoodsReferences(null);
        packageDetail.setOutOfGaugeDetails(null);
        packageDetail.setDangerousGoods(null);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        assertEquals(1, builder.getCargoCount());
        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals("", result.getGoodsDescription());
        assertEquals(0, result.getGoodsClassificationCount());
        assertFalse(result.hasGoodsGrossWeight());
        assertFalse(result.hasGoodsGrossVolume());
        assertEquals(0, result.getGoodsReferencesCount());
        assertFalse(result.hasOutOfGaugeDetails());
        assertEquals(0, result.getDangerousGoodsCount());
    }

    @Test
    public void shouldTransformPackageOuterWithInnerAndInnerInnerTypeCodes() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);
        packageDetail.setCount(1);
        packageDetail.setTypeValue("PL");
        packageDetail.setInCount(10);
        packageDetail.setInTypeCode("BX");
        packageDetail.setInTypeValue("BX");
        packageDetail.setInInCount(100);
        packageDetail.setInInTypeCode("PC");
        packageDetail.setInInTypeValue("PC");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        CargoLine cargoLine = builder.getCargo(0);
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackageCount());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackageCount());
    }

    @Test
    public void shouldTransformPackageInnerWithTypeAndInInTypeCodes() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.INNER);
        packageDetail.setCount(5);
        packageDetail.setTypeCode("PL");
        packageDetail.setTypeValue("PL");
        packageDetail.setInCount(20);
        packageDetail.setInTypeValue("BX");
        packageDetail.setInInCount(200);
        packageDetail.setInInTypeCode("PC");
        packageDetail.setInInTypeValue("PC");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        CargoLine cargoLine = builder.getCargo(0);
        assertTrue(cargoLine.getOuterPackage().hasPackageDetails());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackageCount());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackageCount());
    }

    @Test
    public void shouldTransformPackageInnerInnerWithTypeAndInTypeCodes() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.INNERINNER);
        packageDetail.setCount(2);
        packageDetail.setTypeCode("PL");
        packageDetail.setTypeValue("PL");
        packageDetail.setInCount(10);
        packageDetail.setInTypeCode("BX");
        packageDetail.setInTypeValue("BX");
        packageDetail.setInInCount(50);
        packageDetail.setInInTypeValue("PC");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        CargoLine cargoLine = builder.getCargo(0);
        assertTrue(cargoLine.getOuterPackage().hasPackageDetails());
        assertEquals(1, cargoLine.getOuterPackage().getInnerPackageCount());
        assertTrue(cargoLine.getOuterPackage().getInnerPackage(0).hasPackageDetails());
    }

    @Test
    public void shouldHandleGoodsClassificationWithNullTypeOrValue() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = createMinimalPackage();
        packageDetail.setPackageType(PackageType.OUTER);
        packageDetail.setGoodsClassificationType(null);
        packageDetail.setGoodsClassificationValue("12345");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        CargoTransformer transformer = new CargoTransformer();
        transformer.transform(builder, Collections.singletonList(packageDetail));

        PackageDetails result = builder.getCargo(0).getOuterPackage().getPackageDetails();
        assertEquals(0, result.getGoodsClassificationCount());
    }

    // Helper method
    private com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails createMinimalPackage() {
        com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails packageDetail = 
            new com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails();
        return packageDetail;
    }
}
