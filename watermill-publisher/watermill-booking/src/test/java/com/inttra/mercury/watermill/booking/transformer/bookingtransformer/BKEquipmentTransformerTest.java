package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.VentSettings;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AirFlowType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.AtmosphereSettingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;

class BKEquipmentTransformerTest {

    private BKEquipmentTransformer transformer;
    private BookingTransaction.Builder bookingBuilder;

    @BeforeEach
    void setUp() {
        transformer = new BKEquipmentTransformer();
        bookingBuilder = BookingTransaction.newBuilder();
    }

    @Test
    void testTransform_WithBasicEquipment() {
        Equipment equipment = createBasicEquipment();
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getEquipmentsCount()).isEqualTo(1);
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getEquipmentCount()).isEqualTo(2);
        assertThat(pbEquipment.getIdentifierIsActual()).isTrue();
        assertThat(pbEquipment.getIdentifier()).isEqualTo("CONT123456");
    }

    @Test
    void testTransform_WithEquipmentSizeCode() {
        Equipment equipment = createBasicEquipment();
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeDescription("20 foot standard");
        sizeCode.setSizeCodeValue("20ST");
        sizeCode.setSizeCodeType("ISO");
        equipment.setEquipmentSizeCode(sizeCode);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasEquipmentSizeCode()).isTrue();
        assertThat(pbEquipment.getEquipmentSizeCode().getDescription()).isEqualTo("20 foot standard");
        assertThat(pbEquipment.getEquipmentSizeCode().getValue()).isEqualTo("20ST");
        assertThat(pbEquipment.getEquipmentSizeCode().getType()).isEqualTo("ISO");
    }

    @Test
    void testTransform_WithSupplierServiceAndFullIndicator() {
        Equipment equipment = createBasicEquipment();
        equipment.setSupplierType("COC");
        equipment.setServiceType("FCL");
        equipment.setFullIndicator(Boolean.TRUE);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getSupplierType()).isEqualTo("COC");
        assertThat(pbEquipment.getServiceType()).isEqualTo("FCL");
        assertThat(pbEquipment.getFullIndicator()).isEqualTo(true);
    }

    @Test
    void testTransform_WithNetWeightAndVolume() {
        Equipment equipment = createBasicEquipment();
        
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("25000.5");
        equipment.setNetWeight(weight);
        
        Volume volume = new Volume();
        volume.setVolumeType(VolumeType.FTQ);
        volume.setVolumeValue("33.2");
        equipment.setNetVolume(volume);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasNetWeight()).isTrue();
        assertThat(pbEquipment.getNetWeight().getValue()).isEqualTo(25000.5);
        assertThat(pbEquipment.getNetWeight().getValueString()).isEqualTo("25000.5");
        assertThat(pbEquipment.hasNetVolume()).isTrue();
        assertThat(pbEquipment.getNetVolume().getValue()).isEqualTo(33.2);
    }

    @Test
    void testTransform_WithEquipmentReferences() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentReference ref1 = new EquipmentReference();
        ref1.setEquipmentReferenceType("CanadianCargoControlNumber");
        ref1.setEquipmentReferenceValue("BKG123");
        
        EquipmentReference ref2 = new EquipmentReference();
        ref2.setEquipmentReferenceType("UniqueConsignmentNumber");
        ref2.setEquipmentReferenceValue("UCN456");
        
        equipment.setReferences(Arrays.asList(ref1, ref2));
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReferencesCount()).isEqualTo(2);
        assertThat(pbEquipment.getReferences(0).getReferenceValue()).isEqualTo("BKG123");
        assertThat(pbEquipment.getReferences(1).getReferenceValue()).isEqualTo("UCN456");
    }

    @Test
    void testTransform_WithEquipmentReferences_NullTypeOrValue_Skipped() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentReference ref1 = new EquipmentReference();
        ref1.setEquipmentReferenceType(null);
        ref1.setEquipmentReferenceValue("BKG123");
        
        EquipmentReference ref2 = new EquipmentReference();
        ref2.setEquipmentReferenceType("SealNumber");
        ref2.setEquipmentReferenceValue(null);
        
        equipment.setReferences(Arrays.asList(ref1, ref2));
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReferencesCount()).isEqualTo(0);
    }

    @Test
    void testTransform_WithComments() {
        Equipment equipment = createBasicEquipment();
        equipment.setComments(Arrays.asList("Comment 1", null, "Comment 2", "Comment 3"));
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getCommentsCount()).isEqualTo(3); // null filtered out
        assertThat(pbEquipment.getComments(0)).isEqualTo("Comment 1");
    }

    @Test
    void testTransform_WithReeferHandling_BasicTemperature() {
        Equipment equipment = createBasicEquipment();
        equipment.setNonActiveReefer(false);
        
        Temperature temp = new Temperature();
        temp.setType(TemperatureType.CEL);
        temp.setValue("-18.5");
        equipment.setTemperature(temp);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasReeferHandling()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getInactiveReeferIndicator()).isFalse();
        assertThat(pbEquipment.getReeferHandling().hasTemperature()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getTemperature().getValue()).isEqualTo(-18.5);
    }

    @Test
    void testTransform_WithReeferHandling_AirFlow() {
        Equipment equipment = createBasicEquipment();
        
        AirFlow airFlow = new AirFlow();
        airFlow.setType(AirFlowType.CFT);
        airFlow.setValue(250d);
        equipment.setAirFlow(airFlow);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReeferHandling().hasAirFlow()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getAirFlow().getValue()).isEqualTo(250.0);
    }

    @Test
    void testTransform_WithReeferHandling_HumidityInAtmosphere() {
        Equipment equipment = createBasicEquipment();
        
        Atmosphere humidity = new Atmosphere();
        humidity.setGasType(GasType.HUMIDITY);
        humidity.setAtmosphereSettingType(AtmosphereSettingType.Percent);
        humidity.setSettingValue("85.5");
        
        equipment.setAtmosphere(Collections.singletonList(humidity));
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReeferHandling().getHumidityPercentOfMoistureInAir()).isEqualTo(85.5);
        assertThat(pbEquipment.getReeferHandling().getAtmosphereSettingsCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithReeferHandling_MultipleAtmosphereSettings() {
        Equipment equipment = createBasicEquipment();
        
        Atmosphere oxygen = new Atmosphere();
        oxygen.setGasType(GasType.OXYGEN);
        oxygen.setAtmosphereSettingType(AtmosphereSettingType.Percent);
        oxygen.setSettingValue("21");
        
        Atmosphere co2 = new Atmosphere();
        co2.setGasType(GasType.CARBON_DIOXIDE);
        co2.setAtmosphereSettingType(AtmosphereSettingType.Percent);
        co2.setSettingValue("5");
        
        equipment.setAtmosphere(Arrays.asList(oxygen, co2));
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReeferHandling().getAtmosphereSettingsCount()).isEqualTo(2);
    }

    @Test
    void testTransform_WithReeferHandling_VentOpened() {
        Equipment equipment = createBasicEquipment();
        
        ReeferHandling reeferHandling = new ReeferHandling();
        reeferHandling.setVentOpened(true);
        reeferHandling.setHumidity(true);
        reeferHandling.setGenSetRequired(true);
        reeferHandling.setEquipmentControlledAtmosphere(true);
        reeferHandling.setSuperFreezerService(true);
        reeferHandling.setInTransitColdSterilization(true);
        reeferHandling.setNumberOfUSDProbesForIctService(3);
        reeferHandling.setNumberOfTemperatureProbesRequested(2);
        reeferHandling.setTemperatureVariance("2.5");
        reeferHandling.setComments("Keep temperature stable");
        
        equipment.setReeferHandling(reeferHandling);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReeferHandling().getVentSetting()).isEqualTo(VentSettings.VENT_SETTINGS_OPEN);
        assertThat(pbEquipment.getReeferHandling().getHumidificationRequested()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getGensetRequested()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getControlledAtmosphereRequested()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getSuperFreezerRequested()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getInTransitColdSterilizationRequested()).isTrue();
        assertThat(pbEquipment.getReeferHandling().getUSDProbesCount()).isEqualTo(3);
        assertThat(pbEquipment.getReeferHandling().getReeferProbesCount()).isEqualTo(2);
        assertThat(pbEquipment.getReeferHandling().getTemperatureVariance()).isEqualTo("2.5");
        assertThat(pbEquipment.getReeferHandling().getTemperatureControlInstructions()).isEqualTo("Keep temperature stable");
    }

    @Test
    void testTransform_WithReeferHandling_VentClosed() {
        Equipment equipment = createBasicEquipment();
        
        ReeferHandling reeferHandling = new ReeferHandling();
        reeferHandling.setVentOpened(false);
        equipment.setReeferHandling(reeferHandling);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getReeferHandling().getVentSetting()).isEqualTo(VentSettings.VENT_SETTINGS_CLOSED);
    }

    @Test
    void testTransform_WithSpecialServices_AllFields() {
        Equipment equipment = createBasicEquipment();
        
        SpecialServices specialServices = new SpecialServices();
        specialServices.setEquipmentSubstituted(true);
        specialServices.setCleanEquipmentRequested(true);
        specialServices.setFoodGradeEquipmentRequested(true);
        specialServices.setFumigationRequested(true);
        specialServices.setGarmentOnHangersRequested(true);
        specialServices.setHeavyWeightTestedRequested(true);
        specialServices.setSmartContainer(true);
        specialServices.setSweptEquipmentRequested(true);
        specialServices.setStowage("AboveDeck");
        
        equipment.setSpecialServices(specialServices);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasSpecialServices()).isTrue();
        com.e2open.watermill.proto.logistics.Equipment.SpecialServices pbSpecialServices = pbEquipment.getSpecialServices();
        assertThat(pbSpecialServices.getEquipmentSubstituted()).isTrue();
        assertThat(pbSpecialServices.getCleanEquipmentRequested()).isTrue();
        assertThat(pbSpecialServices.getFoodGradeEquipmentRequested()).isTrue();
        assertThat(pbSpecialServices.getFumigationRequested()).isTrue();
        assertThat(pbSpecialServices.getGarmentOnHangersRequested()).isTrue();
        assertThat(pbSpecialServices.getHeavyWeightTestedRequested()).isTrue();
        assertThat(pbSpecialServices.getSmartContainer()).isTrue();
        assertThat(pbSpecialServices.getSweptEquipmentRequested()).isTrue();
    }

    @Test
    void testTransform_WithOutOfGaugeDetails() {
        Equipment equipment = createBasicEquipment();
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(300.0);
        oogDetails.setHeight(height);
        
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension length = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        length.setType(DimensionType.Meter);
        length.setValue(15.5);
        oogDetails.setLength(length);
        
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension width = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        width.setType(DimensionType.Centimeter);
        width.setValue(250.0);
        oogDetails.setWidth(width);
        
        equipment.setEquipmentOutOfGaugeDetails(oogDetails);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasEquipmentOutOfGaugeDetails()).isTrue();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasHeight()).isTrue();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().getHeight().getValue()).isEqualTo(300.0);
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasLength()).isTrue();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().getLength().getValue()).isEqualTo(15.5);
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasWidth()).isTrue();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().getWidth().getValue()).isEqualTo(250.0);
    }

    @Test
    void testTransform_WithPartialOutOfGaugeDetails() {
        Equipment equipment = createBasicEquipment();
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(300.0);
        oogDetails.setHeight(height);
        oogDetails.setLength(null);
        oogDetails.setWidth(null);
        
        equipment.setEquipmentOutOfGaugeDetails(oogDetails);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasHeight()).isTrue();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasLength()).isFalse();
        assertThat(pbEquipment.getEquipmentOutOfGaugeDetails().hasWidth()).isFalse();
    }

    @Test
    void testTransform_WithEquipmentHaulage() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement("MERCHANT");
        
        HaulagePoint haulagePoint = new HaulagePoint();
        
        TransactionParty party = new TransactionParty();
        party.setPartyName("Haulage Company");
        party.setPartyName1("Test");
        party.setPartyRole("Carrier");
        haulagePoint.setHaulageParty(party);
        
        HaulageDate date1 = new HaulageDate();
        date1.setDateValue("20251221");
        date1.setDateFormat(DateFormat.CCYYMMDD);
        date1.setHaulageDateType("ClosingDate");
        
        HaulageDate date2 = new HaulageDate();
        date2.setDateValue("20250116");
        date2.setDateFormat(DateFormat.CCYYMMDD);
        date2.setHaulageDateType("Delivery");
        
        haulagePoint.setDates(Arrays.asList(date1, date2));
        haulage.setPoints(Collections.singletonList(haulagePoint));
        
        equipment.setHaulage(haulage);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasHaulage()).isTrue();
        assertThat(pbEquipment.getHaulage().getHaulageArrangement()).isEqualTo("MERCHANT");
        assertThat(pbEquipment.getHaulage().getHaulagePointsCount()).isEqualTo(1);
        assertThat(pbEquipment.getHaulage().getHaulagePoints(0).hasHaulageParty()).isTrue();
        assertThat(pbEquipment.getHaulage().getHaulagePoints(0).getHaulageParty().getParty().getPartyName()).isEqualTo("Haulage Company");
        assertThat(pbEquipment.getHaulage().getHaulagePoints(0).getDatesCount()).isEqualTo(2);
    }

    @Test
    void testTransform_WithEquipmentHaulage_NullDateLocalDateTime_Skipped() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentHaulage haulage = new EquipmentHaulage();
        
        HaulagePoint haulagePoint = new HaulagePoint();
        
        HaulageDate date1 = new HaulageDate();
        date1.setDateValue("20250115");
        date1.setDateFormat(DateFormat.CCYYMMDD);
        date1.setHaulageDateType("Pickup");
        
        HaulageDate date2 = new HaulageDate();
        date2.setDateValue(null); // Should be skipped
        date2.setDateFormat(DateFormat.CCYYMMDD);
        date2.setHaulageDateType("Delivery");
        
        haulagePoint.setDates(Arrays.asList(date1, date2));
        haulage.setPoints(Collections.singletonList(haulagePoint));
        
        equipment.setHaulage(haulage);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.getHaulage().getHaulagePoints(0).getDatesCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithFumigationDetails() {
        Equipment equipment = createBasicEquipment();
        
        Date fumigationDate = new Date();
        fumigationDate.setDateValue("20250110");
        fumigationDate.setDateFormat(DateFormat.CCYYMMDD);
        equipment.setFumigationDateAndTime(fumigationDate);
        equipment.setFumigationTypeAndAmount("Methyl Bromide - 50kg");
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasFumigationDateAndTime()).isTrue();
        assertThat(pbEquipment.getFumigationTypeAndAmount()).isEqualTo("Methyl Bromide - 50kg");
    }

    @Test
    void testTransform_WithNullEquipment_Skipped() {
        Equipment equipment1 = createBasicEquipment();
        equipment1.setIdentifierValue("CONT1");
        
        Equipment equipment3 = createBasicEquipment();
        equipment3.setIdentifierValue("CONT3");
        
        transformer.transform(bookingBuilder, Arrays.asList(equipment1, null, equipment3));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getEquipmentsCount()).isEqualTo(2);
        assertThat(booking.getEquipments(0).getIdentifier()).isEqualTo("CONT1");
        assertThat(booking.getEquipments(1).getIdentifier()).isEqualTo("CONT3");
    }

    @Test
    void testTransform_MultipleEquipments() {
        Equipment equipment1 = createBasicEquipment();
        equipment1.setIdentifierValue("CONT123");
        
        Equipment equipment2 = createBasicEquipment();
        equipment2.setIdentifierValue("CONT456");
        equipment2.setCount(5);
        
        transformer.transform(bookingBuilder, Arrays.asList(equipment1, equipment2));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getEquipmentsCount()).isEqualTo(2);
        assertThat(booking.getEquipments(0).getIdentifier()).isEqualTo("CONT123");
        assertThat(booking.getEquipments(1).getIdentifier()).isEqualTo("CONT456");
        assertThat(booking.getEquipments(1).getEquipmentCount()).isEqualTo(5);
    }

    @Test
    void testTransform_WithNullValues() {
        Equipment equipment = new Equipment();
        equipment.setCount(null);
        equipment.setIdentifierIsActual(false);
        equipment.setIdentifierValue(null);
        equipment.setEquipmentSizeCode(null);
        equipment.setSupplierType(null);
        equipment.setServiceType(null);
        equipment.setFullIndicator(null);
        equipment.setNetWeight(null);
        equipment.setNetVolume(null);
        equipment.setReferences(null);
        equipment.setComments(null);
        equipment.setReeferHandling(null);
        equipment.setSpecialServices(null);
        equipment.setEquipmentOutOfGaugeDetails(null);
        equipment.setHaulage(null);
        equipment.setFumigationDateAndTime(null);
        equipment.setFumigationTypeAndAmount(null);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getEquipmentsCount()).isEqualTo(1);
    }

    @Test
    void testTransform_WithNetVolume_NullTypeOrValue_NotAdded() {
        Equipment equipment = createBasicEquipment();
        
        Volume volume = new Volume();
        volume.setVolumeType(null);
        volume.setVolumeValue("33.2");
        equipment.setNetVolume(volume);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasNetVolume()).isFalse();
    }

    @Test
    void testTransform_WithCompleteEquipment() {
        Equipment equipment = createCompleteEquipment();
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        assertThat(booking.getEquipmentsCount()).isEqualTo(1);
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        
        // Verify all sections are present
        assertThat(pbEquipment.hasEquipmentSizeCode()).isTrue();
        assertThat(pbEquipment.hasNetWeight()).isTrue();
        assertThat(pbEquipment.hasNetVolume()).isTrue();
        assertThat(pbEquipment.getReferencesCount()).isGreaterThan(0);
        assertThat(pbEquipment.getCommentsCount()).isGreaterThan(0);
        assertThat(pbEquipment.hasReeferHandling()).isTrue();
        assertThat(pbEquipment.hasSpecialServices()).isTrue();
        assertThat(pbEquipment.hasEquipmentOutOfGaugeDetails()).isTrue();
        assertThat(pbEquipment.hasHaulage()).isTrue();
        assertThat(pbEquipment.hasFumigationDateAndTime()).isTrue();
    }

    @Test
    void testTransformEquipmentReference_PublicMethod() {
        com.e2open.watermill.proto.logistics.Equipment.Builder equipmentBuilder =
                com.e2open.watermill.proto.logistics.Equipment.newBuilder();
        
        EquipmentReference ref = new EquipmentReference();
        ref.setEquipmentReferenceType("PurchaseOrderNumber");
        ref.setEquipmentReferenceValue("BKG789");
        
        transformer.transformEquipmentReference(equipmentBuilder, Collections.singletonList(ref));
        
        com.e2open.watermill.proto.logistics.Equipment equipment = equipmentBuilder.build();
        assertThat(equipment.getReferencesCount()).isEqualTo(1);
        assertThat(equipment.getReferences(0).getReferenceValue()).isEqualTo("BKG789");
    }

    @Test
    void testTransform_WithEquipmentHaulage_NullArrangement() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement(null);
        haulage.setPoints(Collections.emptyList());
        
        equipment.setHaulage(haulage);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasHaulage()).isTrue();
        assertThat(pbEquipment.getHaulage().getHaulageArrangement()).isEmpty();
    }

    @Test
    void testTransform_WithReeferHandling_NullFumigationDateTime() {
        Equipment equipment = createBasicEquipment();
        
        Date fumigationDate = new Date();
        fumigationDate.setDateValue(null);
        equipment.setFumigationDateAndTime(fumigationDate);
        
        transformer.transform(bookingBuilder, Collections.singletonList(equipment));

        BookingTransaction booking = bookingBuilder.build();
        com.e2open.watermill.proto.logistics.Equipment pbEquipment = booking.getEquipments(0);
        assertThat(pbEquipment.hasFumigationDateAndTime()).isFalse();
    }

    private Equipment createBasicEquipment() {
        Equipment equipment = new Equipment();
        equipment.setCount(2);
        equipment.setIdentifierIsActual(true);
        equipment.setIdentifierValue("CONT123456");
        return equipment;
    }

    private Equipment createCompleteEquipment() {
        Equipment equipment = createBasicEquipment();
        
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeType("ISO");
        sizeCode.setSizeCodeValue("40HC");
        sizeCode.setSizeCodeDescription("40 foot high cube");
        equipment.setEquipmentSizeCode(sizeCode);
        
        equipment.setSupplierType("SOC");
        equipment.setServiceType("FCL");
        equipment.setFullIndicator(Boolean.TRUE);
        
        Weight weight = new Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("28000");
        equipment.setNetWeight(weight);
        
        Volume volume = new Volume();
        volume.setVolumeType(VolumeType.MTQ);
        volume.setVolumeValue("67.5");
        equipment.setNetVolume(volume);
        
        EquipmentReference ref = new EquipmentReference();
        ref.setEquipmentReferenceType("UniqueConsignmentNumber");
        ref.setEquipmentReferenceValue("UCN123");
        equipment.setReferences(Collections.singletonList(ref));
        
        equipment.setComments(Collections.singletonList("Handle with care"));
        
        Temperature temp = new Temperature();
        temp.setType(TemperatureType.CEL);
        temp.setValue("-20");
        equipment.setTemperature(temp);
        
        ReeferHandling reeferHandling = new ReeferHandling();
        reeferHandling.setVentOpened(true);
        reeferHandling.setHumidity(true);
        equipment.setReeferHandling(reeferHandling);
        
        SpecialServices specialServices = new SpecialServices();
        specialServices.setSmartContainer(true);
        specialServices.setStowage("ON_DECK");
        equipment.setSpecialServices(specialServices);
        
        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(280.0);
        oogDetails.setHeight(height);
        equipment.setEquipmentOutOfGaugeDetails(oogDetails);
        
        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement("MERCHANT");
        equipment.setHaulage(haulage);
        
        Date fumigationDate = new Date();
        fumigationDate.setDateValue("20250110");
        fumigationDate.setDateFormat(DateFormat.CCYYMMDD);
        equipment.setFumigationDateAndTime(fumigationDate);
        equipment.setFumigationTypeAndAmount("Methyl Bromide");
        
        return equipment;
    }
}
