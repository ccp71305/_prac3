package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.HazmatSubstanceType;
import com.e2open.watermill.proto.logistics.PackageDangerType;
import com.e2open.watermill.proto.logistics.RadioactivityMeasureType;
import com.inttra.mercury.booking.model.Common.Artifacts.AcidConcentration;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.RadioactivityMeasure;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Common.Types.RadioactivityType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.MarksAndNumber;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AcidConcentrationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ExceptedQuantity;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HazMatSubstanceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MarinePollutantType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.SegregationGroup;
import com.inttra.mercury.watermill.booking.type.AcidConcentrationTypeMap;
import com.inttra.mercury.watermill.booking.type.HazmatSubstanceTypeMap;

class BKCargoTransformerTest {

    private BKCargoTransformer transformer;
    private BookingTransaction.Builder bookingBuilder;

    @BeforeEach
    void setUp() {
        transformer = new BKCargoTransformer();
        bookingBuilder = BookingTransaction.newBuilder();
    }

    @Test
    void testTransform_WithOuterPackageType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        packageDetails.setLineNumber(1);
        packageDetails.setCount(10);
        packageDetails.setTypeCode("CTN");
        packageDetails.setTypeValue("CARTON");
        packageDetails.setTypeDescription("Carton");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        assertThat(cargoLine.getLineNumber()).isEqualTo(1);
        assertThat(cargoLine.getOuterPackage().getPackageDetails().getPackageCount()).isEqualTo(10);
        assertThat(cargoLine.getOuterPackage().getPackageDetails().getPackageTypeCode()).isEqualTo("CTN");
    }

    @Test
    void testTransform_WithSingleLinePackageType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.SINGLELINE);
        packageDetails.setCount(5);
        packageDetails.setTypeCode("PLT");
        packageDetails.setTypeValue("PALLET");
        packageDetails.setTypeDescription("Pallet");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        assertThat(cargoLine.getOuterPackage().getPackageDetails().getPackageCount()).isEqualTo(5);
        assertThat(cargoLine.getOuterPackage().getPackageDetails().getPackageTypeCode()).isEqualTo("PLT");
    }

    @Test
    void testTransform_WithInnerPackageType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.INNER);
        packageDetails.setInCount(20);
        packageDetails.setInTypeCode("BOX");
        packageDetails.setInTypeValue("BOX");
        packageDetails.setInTypeDescription("Box");
        packageDetails.setCount(2);
        packageDetails.setTypeCode("CTN");
        packageDetails.setTypeValue("CARTON");
        packageDetails.setTypeDescription("Carton");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        assertThat(cargoLine.getOuterPackage().getInnerPackage(0).getPackageDetails().getPackageCount()).isEqualTo(20);
        assertThat(cargoLine.getOuterPackage().getInnerPackage(0).getPackageDetails().getPackageTypeCode()).isEqualTo("BOX");
    }

    @Test
    void testTransform_WithInnerInnerPackageType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.INNERINNER);
        packageDetails.setInInCount(100);
        packageDetails.setInInTypeCode("BAG");
        packageDetails.setInInTypeValue("BAG");
        packageDetails.setInInTypeDescription("Bag");
        packageDetails.setInCount(20);
        packageDetails.setInTypeCode("BOX");
        packageDetails.setInTypeValue("BOX");
        packageDetails.setInTypeDescription("Box");
        packageDetails.setCount(2);
        packageDetails.setTypeCode("CTN");
        packageDetails.setTypeValue("CARTON");
        packageDetails.setTypeDescription("Carton");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        assertThat(cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackage(0)
                .getPackageDetails().getPackageCount()).isEqualTo(100);
    }

    @Test
    void testTransform_WithNullPackageType_DefaultsToOuter() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(null);
        packageDetails.setCount(5);
        packageDetails.setTypeCode("CTN");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithInnerAndInnerInnerPackages_OuterType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        packageDetails.setCount(1);
        packageDetails.setTypeCode("CTN");
        packageDetails.setInCount(10);
        packageDetails.setInTypeCode("BOX");
        packageDetails.setInInCount(50);
        packageDetails.setInInTypeCode("BAG");

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        assertThat(cargoLine.getOuterPackage().getInnerPackageCount()).isEqualTo(1);
        assertThat(cargoLine.getOuterPackage().getInnerPackage(0).getInnerInnerPackageCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithCompletePackageDetails() {
        PackageDetails packageDetails = createCompletePackageDetails();
        
        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        CargoLine cargoLine = booking.getCargo(0);
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                cargoLine.getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getGoodsDescription()).isEqualTo("Test goods");
        assertThat(pbPackageDetails.getGoodsGrossWeight().getValue()).isEqualTo(1000.0);
        assertThat(pbPackageDetails.getGoodsGrossVolume().getValue()).isEqualTo(10.5);
        assertThat(pbPackageDetails.getGoodsNetWeight().getValue()).isEqualTo(950.0);
        assertThat(pbPackageDetails.getGoodsClassificationCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getGoodsReferencesCount()).isEqualTo(1);
        assertThat(pbPackageDetails.hasOutOfGaugeDetails()).isTrue();
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getMarksAndNumbersCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithGoodsReferences() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        GoodsReference goodsRef = new GoodsReference();
        goodsRef.setType(GoodsReferenceType.CanadianCargoControlNumber);
        goodsRef.setValue("BKG123");
        goodsRef.setIssueDate("2025-11-12");
        goodsRef.setExpiryDate("2025-12-31");
        packageDetails.setGoodsReferences(Collections.singletonList(goodsRef));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getGoodsReferencesCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getGoodsReferences(0).getReferenceValue()).isEqualTo("BKG123");
    }

    @Test
    void testTransform_WithOutOfGaugeDetails() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        Dimension height = new Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(250.0);
        oogDetails.setHeight(height);
        
        Dimension length = new Dimension();
        length.setType(DimensionType.Centimeter);
        length.setValue(600.0);
        oogDetails.setLength(length);
        
        Dimension width = new Dimension();
        width.setType(DimensionType.Centimeter);
        width.setValue(240.0);
        oogDetails.setWidth(width);
        
        packageDetails.setOutOfGaugeDetails(oogDetails);

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertNotNull(pbPackageDetails.getOutOfGaugeDetails());
        assertThat(pbPackageDetails.getOutOfGaugeDetails().getHeight().getValue()).isEqualTo(250.0);
        assertThat(pbPackageDetails.getOutOfGaugeDetails().getLength().getValue()).isEqualTo(600.0);
        assertThat(pbPackageDetails.getOutOfGaugeDetails().getWidth().getValue()).isEqualTo(240.0);
    }

    @Test
    void testTransform_WithDangerousGoods_AllFields() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        DangerousGoods dg = createCompleteDangerousGoods();
        packageDetails.setDangerousGoods(Collections.singletonList(dg));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(1);
        com.e2open.watermill.proto.logistics.DangerousGoods pbDg = pbPackageDetails.getDangerousGoods(0);
        
        assertThat(pbDg.getImoClassCode()).isEqualTo("3");
        assertThat(pbDg.getUNDGNumber()).isEqualTo("1234");
        assertThat(pbDg.getShippingName()).isEqualTo("Flammable Liquid");
        assertThat(pbDg.hasFlashPointTemperature()).isTrue();
        assertThat(pbDg.getTechnicalNameRequired()).isTrue();
        assertThat(pbDg.getLimitedQuantitiesIndicator()).isTrue();
        assertThat(pbDg.getInhalantHazardIndicator()).isTrue();
        assertThat(pbDg.getInhalantHazardIndicatorCode()).isEqualTo("Y");
        assertThat(pbDg.getEmptyUncleanedReceptacleIndicator()).isTrue();
        assertThat(pbDg.hasNetWeight()).isTrue();
        assertThat(pbDg.hasNetVolume()).isTrue();
        assertThat(pbDg.getContactsCount()).isEqualTo(1);
        assertThat(pbDg.getNaNumberApplicable()).isTrue();
        assertThat(pbDg.getReportableQuantity()).isTrue();
        assertThat(pbDg.getWaste()).isTrue();
        assertThat(pbDg.getHot()).isTrue();
        assertThat(pbDg.getSplitGoodDetailsCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithDangerousGoods_InhalantHazardVariations() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        // Test "A" value
        DangerousGoods dgA = new DangerousGoods();
        dgA.setInhalantHazard("A");
        
        // Test "B" value
        DangerousGoods dgB = new DangerousGoods();
        dgB.setInhalantHazard("B");
        
        // Test "C" value
        DangerousGoods dgC = new DangerousGoods();
        dgC.setInhalantHazard("C");
        
        // Test "true" value
        DangerousGoods dgTrue = new DangerousGoods();
        dgTrue.setInhalantHazard("true");
        
        // Test "N" value (false)
        DangerousGoods dgFalse = new DangerousGoods();
        dgFalse.setInhalantHazard("N");
        
        packageDetails.setDangerousGoods(Arrays.asList(dgA, dgB, dgC, dgTrue, dgFalse));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(5);
        assertThat(pbPackageDetails.getDangerousGoods(0).getInhalantHazardIndicator()).isTrue();
        assertThat(pbPackageDetails.getDangerousGoods(1).getInhalantHazardIndicator()).isTrue();
        assertThat(pbPackageDetails.getDangerousGoods(2).getInhalantHazardIndicator()).isTrue();
        assertThat(pbPackageDetails.getDangerousGoods(3).getInhalantHazardIndicator()).isTrue();
        assertThat(pbPackageDetails.getDangerousGoods(4).getInhalantHazardIndicator()).isFalse();
    }

    @Test
    void testTransform_WithDangerousGoods_MultipleSegregationGroups() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        DangerousGoods dg = new DangerousGoods();
        dg.setSegregationGroup(SegregationGroup.ACIDS);
        dg.setSegregationGroups(Arrays.asList(SegregationGroup.ACIDS, SegregationGroup.ALKALIS));

        packageDetails.setDangerousGoods(Collections.singletonList(dg));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getDangerousGoods(0).getSegregationGroupsCount()).isEqualTo(2);
    }

    @Test
    void testTransform_WithDangerousGoods_Contacts() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        DangerousGoods dg = new DangerousGoods();
        Contact contact = new Contact();
        contact.setName("Emergency Contact");
        contact.setContactType(ContactType.InformationContact);
        contact.setEmails(Arrays.asList("emergency@test.com", null, "backup@test.com"));
        contact.setPhones(Arrays.asList("123-456-7890", null));
        contact.setFaxes(Arrays.asList("098-765-4321"));
        
        dg.setContacts(Collections.singletonList(contact));
        packageDetails.setDangerousGoods(Collections.singletonList(dg));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(1);
        com.e2open.watermill.proto.logistics.DangerousGoods pbDg = pbPackageDetails.getDangerousGoods(0);
        assertThat(pbDg.getContactsCount()).isEqualTo(1);
        assertThat(pbDg.getContacts(0).getName()).isEqualTo("Emergency Contact");
        assertThat(pbDg.getContacts(0).getEmailsCount()).isEqualTo(2); // null filtered out
        assertThat(pbDg.getContacts(0).getPhonesCount()).isEqualTo(1); // null filtered out
    }

    @Test
    void testTransform_WithSplitGoodsDetails() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        DangerousGoods dg = new DangerousGoods();
        SplitGoodsDetails splitGoods = new SplitGoodsDetails();
        splitGoods.setEquipmentIdentifier("CONT123");
        splitGoods.setPackageCount(50);
        
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("500.5");
        splitGoods.setGrossWeight(weight);
        
        Volume volume = new Volume();
        volume.setVolumeType(VolumeType.FTQ);
        volume.setVolumeValue("5.25");
        splitGoods.setGrossVolume(volume);
        
        dg.setSplitGoodsDetails(Collections.singletonList(splitGoods));
        packageDetails.setDangerousGoods(Collections.singletonList(dg));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getDangerousGoodsCount()).isEqualTo(1);
        com.e2open.watermill.proto.logistics.DangerousGoods pbDg = pbPackageDetails.getDangerousGoods(0);
        assertThat(pbDg.getSplitGoodDetailsCount()).isEqualTo(1);
        assertThat(pbDg.getSplitGoodDetails(0).getEquipmentIdentifier()).isEqualTo("CONT123");
        assertThat(pbDg.getSplitGoodDetails(0).getPackageCount()).isEqualTo("50");
        assertThat(pbDg.getSplitGoodDetails(0).getGrossWeight().getValue()).isEqualTo(500.5);
        assertThat(pbDg.getSplitGoodDetails(0).getGrossVolume().getValue()).isEqualTo(5.25);
    }

    @Test
    void testTransform_WithMarksAndNumbers() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        MarksAndNumber marksAndNumber = new MarksAndNumber();
        marksAndNumber.setMarks(Arrays.asList("MARK1", "MARK2", "MARK3"));
        
        packageDetails.setMarksAndNumbers(Collections.singletonList(marksAndNumber));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getMarksAndNumbersCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getMarksAndNumbers(0).getMarksCount()).isEqualTo(3);
    }

    @Test
    void testTransform_WithEmptyMarksAndNumbers() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        MarksAndNumber emptyMarks = new MarksAndNumber();
        emptyMarks.setMarks(Collections.emptyList());
        
        packageDetails.setMarksAndNumbers(Collections.singletonList(emptyMarks));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        // Should not add empty marks
        assertThat(pbPackageDetails.getMarksAndNumbersCount()).isEqualTo(0);
    }

    @Test
    void testTransform_MultiplePackages() {
        PackageDetails pkg1 = createBasicPackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setLineNumber(1);
        
        PackageDetails pkg2 = createBasicPackageDetails();
        pkg2.setPackageType(PackageType.INNER);
        pkg2.setLineNumber(2);
        
        PackageDetails pkg3 = createBasicPackageDetails();
        pkg3.setPackageType(PackageType.INNERINNER);
        pkg3.setLineNumber(3);

        transformer.transform(bookingBuilder, Arrays.asList(pkg1, pkg2, pkg3));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(3);
    }

    @Test
    void testTransform_WithNullValues() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        packageDetails.setCount(null);
        packageDetails.setTypeCode(null);
        packageDetails.setTypeValue(null);
        packageDetails.setTypeDescription(null);
        packageDetails.setGoodsDescription(null);
        packageDetails.setGoodsGrossWeight(null);
        packageDetails.setGoodsGrossVolume(null);
        packageDetails.setGoodsNetWeight(null);
        packageDetails.setGoodsReferences(null);
        packageDetails.setOutOfGaugeDetails(null);
        packageDetails.setDangerousGoods(null);
        packageDetails.setMarksAndNumbers(null);

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithGoodsReferenceWithoutDates() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        GoodsReference goodsRef = new GoodsReference();
        goodsRef.setType(GoodsReferenceType.CanadianCargoControlNumber);
        goodsRef.setValue("BKG123");
        goodsRef.setIssueDate(null);
        goodsRef.setExpiryDate(null);
        packageDetails.setGoodsReferences(Collections.singletonList(goodsRef));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.getGoodsReferencesCount()).isEqualTo(1);
        assertThat(pbPackageDetails.getGoodsReferences(0).hasIssueDate()).isFalse();
        assertThat(pbPackageDetails.getGoodsReferences(0).hasExpiryDate()).isFalse();
    }

    @Test
    void testTransform_WithPartialOutOfGaugeDetails() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        Dimension height = new Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(250.0);
        oogDetails.setHeight(height);
        oogDetails.setLength(null);
        oogDetails.setWidth(null);
        
        packageDetails.setOutOfGaugeDetails(oogDetails);

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        assertThat(pbPackageDetails.hasOutOfGaugeDetails()).isTrue();
        assertThat(pbPackageDetails.getOutOfGaugeDetails().hasHeight()).isTrue();
        assertThat(pbPackageDetails.getOutOfGaugeDetails().hasLength()).isFalse();
        assertThat(pbPackageDetails.getOutOfGaugeDetails().hasWidth()).isFalse();
    }

    @Test
    void testTransform_WithInnerPackageOnly_OuterType() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        packageDetails.setInCount(10);
        packageDetails.setInTypeCode("BOX");
        packageDetails.setInTypeDescription("Box");
        // No outer type codes set

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getCargoCount()).isEqualTo(1);
        assertThat(booking.getCargo(0).getOuterPackage().getInnerPackageCount()).isEqualTo(1);
    }

    @Test
    void testTransform_GoodsReferenceWithNullTypeOrValue_Skipped() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        GoodsReference goodsRef1 = new GoodsReference();
        goodsRef1.setType(null);
        goodsRef1.setValue("BKG123");
        
        GoodsReference goodsRef2 = new GoodsReference();
        goodsRef2.setType(GoodsReferenceType.ExportLicenseNumber);
        goodsRef2.setValue(null);
        
        packageDetails.setGoodsReferences(Arrays.asList(goodsRef1, goodsRef2));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.PackageDetails pbPackageDetails = 
                booking.getCargo(0).getOuterPackage().getPackageDetails();
        
        // Both should be skipped
        assertThat(pbPackageDetails.getGoodsReferencesCount()).isEqualTo(0);
    }

    @Test
    void testTransform_WithDangerousGoods_AllTemperatureFields() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        
        DangerousGoods dg = new DangerousGoods();
        
        Temperature flashpoint = new Temperature();
        flashpoint.setType(TemperatureType.CEL);
        flashpoint.setValue("25.5");
        dg.setShipmentFlashpoint("25.5");
        dg.setShipmentFlashPointType(TemperatureType.CEL);
        
        Temperature emergency = new Temperature();
        emergency.setType(TemperatureType.CEL);
        emergency.setValue("30.0");
        dg.setEmergencyTemperature(emergency);
        
        Temperature control = new Temperature();
        control.setType(TemperatureType.FAH);
        control.setValue("86.0");
        dg.setControlTemperature(control);
        
        Temperature sadp = new Temperature();
        sadp.setType(TemperatureType.CEL);
        sadp.setValue("40.0");
        dg.setSadp(sadp);
        
        Temperature sadt = new Temperature();
        sadt.setType(TemperatureType.CEL);
        sadt.setValue("50.0");
        dg.setSadt(sadt);
        
        packageDetails.setDangerousGoods(Collections.singletonList(dg));

        transformer.transform(bookingBuilder, Collections.singletonList(packageDetails));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.DangerousGoods pbDg = 
                booking.getCargo(0).getOuterPackage().getPackageDetails().getDangerousGoods(0);
        
        assertThat(pbDg.hasFlashPointTemperature()).isTrue();
        assertThat(pbDg.hasEmergencyTemperature()).isTrue();
        assertThat(pbDg.hasControlTemperature()).isTrue();
        assertThat(pbDg.hasSadp()).isTrue();
        assertThat(pbDg.hasSadt()).isTrue();
    }

    private PackageDetails createBasicPackageDetails() {
        PackageDetails packageDetails = new PackageDetails();
        packageDetails.setCount(1);
        packageDetails.setTypeCode("CTN");
        packageDetails.setTypeValue("CARTON");
        packageDetails.setTypeDescription("Carton");
        return packageDetails;
    }

    private PackageDetails createCompletePackageDetails() {
        PackageDetails packageDetails = createBasicPackageDetails();
        packageDetails.setPackageType(PackageType.OUTER);
        packageDetails.setLineNumber(1);
        packageDetails.setGoodsDescription("Test goods");
        packageDetails.setGoodsClassificationType(GoodsClassificationType.SchedB);
        packageDetails.setGoodsClassificationValue("123456");
        packageDetails.setGoodsClassificationSchedBValue("SCHEDB123");
        
        Weight grossWeight = new Weight();
        grossWeight.setWeightType(WeightType.KGM);
        grossWeight.setWeightValue("1000.0");
        packageDetails.setGoodsGrossWeight(grossWeight);
        
        Volume grossVolume = new Volume();
        grossVolume.setVolumeType(VolumeType.MTQ);
        grossVolume.setVolumeValue("10.5");
        packageDetails.setGoodsGrossVolume(grossVolume);
        
        Weight netWeight = new Weight();
        netWeight.setWeightType(WeightType.KGM);
        netWeight.setWeightValue("950.0");
        packageDetails.setGoodsNetWeight(netWeight);
        
        GoodsReference goodsRef = new GoodsReference();
        goodsRef.setType(GoodsReferenceType.UniqueConsignmentNumber);
        goodsRef.setValue("BKG123");
        packageDetails.setGoodsReferences(Collections.singletonList(goodsRef));
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        Dimension height = new Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(250.0);
        oogDetails.setHeight(height);
        packageDetails.setOutOfGaugeDetails(oogDetails);
        
        DangerousGoods dg = new DangerousGoods();
        dg.setCode("3");
        packageDetails.setDangerousGoods(Collections.singletonList(dg));
        
        MarksAndNumber marksAndNumber = new MarksAndNumber();
        marksAndNumber.setMarks(Collections.singletonList("MARK1"));
        packageDetails.setMarksAndNumbers(Collections.singletonList(marksAndNumber));
        
        return packageDetails;
    }

    private DangerousGoods createCompleteDangerousGoods() {
        DangerousGoods dg = new DangerousGoods();
        dg.setCode("3");
        dg.setImoCode1("3.1");
        dg.setImoCode2("3.2");
        dg.setSubstanceNumber("SUB123");
        dg.setVersionNumber("V1");
        dg.setUndgNumber("1234");
        dg.setEmsNumber("F-E");
        dg.setPackageDangerType(DangerType.GreatDanger);
        dg.setTermCardNumber("TREM123");
        dg.setShippingName("Flammable Liquid");
        dg.setShipmentFlashpoint("23.0");
        dg.setShipmentFlashPointType(TemperatureType.CEL);
        dg.setMarinePollutant(MarinePollutantType.MarinePollutant);
        dg.setSubstanceType(HazMatSubstanceType.Liquid);
        dg.setLimitedQuantities(true);
        dg.setInhalantHazard("Y");
        dg.setEmptyUncleanedReceptacle(true);
        dg.setTechnicalName("Technical Name");
        dg.setTechnicalNameRequired(true);
        
        Weight netWeight = new Weight();
        netWeight.setWeightType(WeightType.KGM);
        netWeight.setWeightValue("100.0");
        dg.setNetNetWeight(netWeight);
        
        Volume netVolume = new Volume();
        netVolume.setVolumeType(VolumeType.LTR);
        netVolume.setVolumeValue("50.0");
        dg.setNetVolume(netVolume);
        
        dg.setAdditionalInformation("Additional info");
        dg.setHazardInformation("Hazard info");
        dg.setRadioActiveAdditionalInformation("Radioactive info");
        dg.setRegulatoryInformation("Regulatory info");
        dg.setPackagingInformation("Packaging info");
        
        AcidConcentration acidConc = new AcidConcentration();
        acidConc.setType(AcidConcentrationType.PIW);
        acidConc.setValue("25.5");
        dg.setAcidConcentration(acidConc);
        
        RadioactivityMeasure radioactivity = new RadioactivityMeasure();
        radioactivity.setType(RadioactivityType.MBQ);
        radioactivity.setValue("100.0");
        dg.setRadioactivity(radioactivity);
        
        Contact contact = new Contact();
        contact.setName("Emergency Contact");
        contact.setContactType(ContactType.InformationContact);
        contact.setEmails(Collections.singletonList("emergency@test.com"));
        contact.setPhones(Collections.singletonList("123-456-7890"));
        contact.setFaxes(Collections.singletonList("098-765-4321"));
        dg.setContacts(Collections.singletonList(contact));
        
        dg.setUndgNumberVariant("1234A");
        
        Temperature emergencyTemp = new Temperature();
        emergencyTemp.setType(TemperatureType.CEL);
        emergencyTemp.setValue("30.0");
        dg.setEmergencyTemperature(emergencyTemp);
        
        com.inttra.mercury.booking.model.Common.Artifacts.Date endOfHoldingTime = 
                new com.inttra.mercury.booking.model.Common.Artifacts.Date();
        endOfHoldingTime.setDateValue("20251231235959");
        endOfHoldingTime.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
        dg.setEndOfHoldingTime(endOfHoldingTime);
        
        dg.setSegregationGroup(SegregationGroup.ACIDS);
        dg.setSegregationGroups(Collections.singletonList(SegregationGroup.ACIDS));
        dg.setNaNumberApplicable(true);
        dg.setReportableQuantity(true);
        dg.setEmergencyResponseGuideNumber("ERG123");
        dg.setEmergencySupportContractReference("ESC123");
        dg.setExceptedQuantity(ExceptedQuantity.E1);
        dg.setWaste(true);
        dg.setHot(true);
        
        SplitGoodsDetails splitGoods = new SplitGoodsDetails();
        splitGoods.setEquipmentIdentifier("CONT123");
        splitGoods.setPackageCount(10);
        dg.setSplitGoodsDetails(Collections.singletonList(splitGoods));
        
        return dg;
    }
}
