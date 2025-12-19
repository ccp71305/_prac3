package com.inttra.mercury.watermill.booking.transformer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.Equipment;
import com.e2open.watermill.proto.logistics.HaulageDateType;
import com.e2open.watermill.proto.logistics.HaulagePartyType;
import com.e2open.watermill.proto.logistics.ReeferHandling;
import com.e2open.watermill.proto.logistics.VentSettings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulageDate;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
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
import com.inttra.mercury.booking.model.INTTRACommon.Types.GasType;
import com.inttra.mercury.watermill.commons.support.Json;

@ExtendWith(MockitoExtension.class)
public class EquipmentTransformerTest {
    private final Helper helper = new Helper();
    private ConfirmPendingMessage confirm;
    private Equipment equipment;

    @BeforeEach
    public void setup() throws Exception {
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer equipmentTransformer = new EquipmentTransformer();
        equipmentTransformer.transform(confirmBuilder, confirm.getEquipments());
        List<Equipment> equipments = confirmBuilder.build().getEquipmentsList();
        equipment = equipments.get(0);
    }

    @Test
    public void shouldMatchEquipment() {
        assertEquals(1, equipment.getEquipmentCount());
        assertEquals("45G1", equipment.getEquipmentSizeCode().getValue());
        assertEquals("40 High Cube General Purpose (45G1)", equipment.getEquipmentSizeCode().getDescription());
        assertEquals("AAAAA", equipment.getIdentifier());
        assertEquals(1, equipment.getReferencesCount());
        assertEquals("FCLFCL", equipment.getServiceType());
        assertEquals("MerchantMerchant", equipment.getHaulage().getHaulageArrangement());
        assertEquals(HaulagePartyType.EMPTY_PICKUP, equipment.getHaulage().getHaulagePoints(0).getHaulageParty().getPartyType());
    }

    @Test
    public void shouldMatchReeferHandling() {
        ReeferHandling reeferHandling = equipment.getReeferHandling();
        assertEquals(true, reeferHandling.getControlledAtmosphereRequested());
        assertEquals(true, reeferHandling.getHumidificationRequested());
        assertEquals(VentSettings.VENT_SETTINGS_CLOSED, reeferHandling.getVentSetting());
    }

    @Test
    public void shouldMatchEquipmentHaulage() {
        Equipment.EquipmentHaulage equipmentHaulage = equipment.getHaulage();

        assertEquals("MerchantMerchant", equipmentHaulage.getHaulageArrangement());
        Equipment.EquipmentHaulage.HaulagePoint haulagePoint = equipmentHaulage.getHaulagePoints(0);
        assertEquals("TRANSPORT, INC.", haulagePoint.getHaulageParty().getParty().getPartyName());
        assertEquals(HaulageDateType.EMPTY_PICKUP_DATE, haulagePoint.getDates(0).getDateType());
    }

    @Test
    public void shouldTransformNullEquipmentInList() {
        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        List<com.inttra.mercury.booking.model.Common.Artifacts.Equipment> equipments = new ArrayList<>();
        equipments.add(null);
        equipments.add(createMinimalEquipment());

        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, equipments);

        assertEquals(1, builder.getEquipmentsCount());
    }

    @Test
    public void shouldTransformEquipmentWithAllFieldsPopulated() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        equipment.setCount(5);
        equipment.setIdentifierIsActual(true);
        equipment.setIdentifierValue("EQUIP-123");
        equipment.setSupplierType("SupplierType");
        equipment.setServiceType("ServiceType");
        equipment.setFullIndicator(Boolean.TRUE);

        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue("20GP");
        sizeCode.setSizeCodeDescription("20 ft General Purpose");
        equipment.setEquipmentSizeCode(sizeCode);

        com.inttra.mercury.booking.model.Common.Artifacts.Weight weight = new com.inttra.mercury.booking.model.Common.Artifacts.Weight();
        weight.setWeightType(WeightType.KGM);
        weight.setWeightValue("1000.5");
        equipment.setNetWeight(weight);

        com.inttra.mercury.booking.model.Common.Artifacts.Volume volume = new com.inttra.mercury.booking.model.Common.Artifacts.Volume();
        volume.setVolumeType(VolumeType.MTQ);
        volume.setVolumeValue("50.25");
        equipment.setNetVolume(volume);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertEquals(5, result.getEquipmentCount());
        assertTrue(result.getIdentifierIsActual());
        assertEquals("EQUIP-123", result.getIdentifier());
        assertEquals("20GP", result.getEquipmentSizeCode().getValue());
        assertEquals("20 ft General Purpose", result.getEquipmentSizeCode().getDescription());
        assertEquals("SupplierType", result.getSupplierType());
        assertEquals("ServiceType", result.getServiceType());
        assertTrue(result.getFullIndicator());
        assertEquals(1000.5, result.getNetWeight().getValue(), 0.01);
        assertEquals(50.25, result.getNetVolume().getValue(), 0.01);
    }

    @Test
    public void shouldTransformEquipmentWithNullOptionalFields() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = new com.inttra.mercury.booking.model.Common.Artifacts.Equipment();
        equipment.setCount(null);
        equipment.setEquipmentSizeCode(null);
        equipment.setSupplierType(null);
        equipment.setServiceType(null);
        equipment.setFullIndicator(null);
        equipment.setNetWeight(null);
        equipment.setNetVolume(null);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        assertEquals(1, builder.getEquipmentsCount());
        Equipment result = builder.getEquipments(0);
        assertFalse(result.hasNetWeight());
        assertFalse(result.hasNetVolume());
    }

    @Test
    public void shouldTransformEquipmentWithNullVolumeValues() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        
        com.inttra.mercury.booking.model.Common.Artifacts.Volume volume1 = new com.inttra.mercury.booking.model.Common.Artifacts.Volume();
        volume1.setVolumeType(null);
        volume1.setVolumeValue("50");
        equipment.setNetVolume(volume1);

        BookingConfirmationTransaction.Builder builder1 = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder1, Collections.singletonList(equipment));
        assertFalse(builder1.getEquipments(0).hasNetVolume());

        com.inttra.mercury.booking.model.Common.Artifacts.Volume volume2 = new com.inttra.mercury.booking.model.Common.Artifacts.Volume();
        volume2.setVolumeType(VolumeType.MTQ);
        volume2.setVolumeValue(null);
        equipment.setNetVolume(volume2);

        BookingConfirmationTransaction.Builder builder2 = BookingConfirmationTransaction.newBuilder();
        transformer.transform(builder2, Collections.singletonList(equipment));
        assertFalse(builder2.getEquipments(0).hasNetVolume());
    }

    @Test
    public void shouldTransformEquipmentReferencesWithFilteringNullValues() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        
        EquipmentReference validRef = new EquipmentReference();
        validRef.setEquipmentReferenceType("CanadianCargoControlNumber");
        validRef.setEquipmentReferenceValue("REF-001");

        EquipmentReference nullTypeRef = new EquipmentReference();
        nullTypeRef.setEquipmentReferenceType(null);
        nullTypeRef.setEquipmentReferenceValue("REF-002");

        EquipmentReference nullValueRef = new EquipmentReference();
        nullValueRef.setEquipmentReferenceType("ContainerNumber");
        nullValueRef.setEquipmentReferenceValue(null);

        equipment.setReferences(Arrays.asList(validRef, nullTypeRef, nullValueRef));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertEquals(1, result.getReferencesCount());
        assertEquals("REF-001", result.getReferences(0).getReferenceValue());
    }

    @Test
    public void shouldFilterNullCommentsInEquipment() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        equipment.setComments(Arrays.asList("Comment1", null, "Comment2", null, "Comment3"));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertEquals(3, result.getCommentsCount());
        assertEquals("Comment1", result.getComments(0));
        assertEquals("Comment2", result.getComments(1));
        assertEquals("Comment3", result.getComments(2));
    }

    @Test
    public void shouldTransformReeferHandlingWithAllFields() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        equipment.setNonActiveReefer(true);

        Temperature temp = new Temperature();
        temp.setType(TemperatureType.CEL);
        temp.setValue("-18.5");
        equipment.setTemperature(temp);

        AirFlow airFlow = new AirFlow();
        airFlow.setType(AirFlowType.CBM);
        airFlow.setValue(250d);
        equipment.setAirFlow(airFlow);

        com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling reeferHandling = new com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling();
        reeferHandling.setVentOpened(true);
        reeferHandling.setHumidity(true);
        reeferHandling.setGenSetRequired(true);
        reeferHandling.setEquipmentControlledAtmosphere(true);
        reeferHandling.setSuperFreezerService(true);
        reeferHandling.setInTransitColdSterilization(true);
        reeferHandling.setNumberOfUSDProbesForIctService(3);
        reeferHandling.setNumberOfTemperatureProbesRequested(5);
        reeferHandling.setTemperatureVariance("2.5");
        reeferHandling.setComments("Special temperature instructions");
        equipment.setReeferHandling(reeferHandling);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        ReeferHandling resultReefer = result.getReeferHandling();
        assertTrue(resultReefer.getInactiveReeferIndicator());
        assertEquals(-18.5, resultReefer.getTemperature().getValue(), 0.01);
        assertEquals(250.0, resultReefer.getAirFlow().getValue(), 0.01);
        assertEquals(VentSettings.VENT_SETTINGS_OPEN, resultReefer.getVentSetting());
        assertTrue(resultReefer.getHumidificationRequested());
        assertTrue(resultReefer.getGensetRequested());
        assertTrue(resultReefer.getControlledAtmosphereRequested());
        assertTrue(resultReefer.getSuperFreezerRequested());
        assertTrue(resultReefer.getInTransitColdSterilizationRequested());
        assertEquals(3, resultReefer.getUSDProbesCount());
        assertEquals(5, resultReefer.getReeferProbesCount());
        assertEquals("2.5", resultReefer.getTemperatureVariance());
        assertEquals("Special temperature instructions", resultReefer.getTemperatureControlInstructions());
    }

    @Test
    public void shouldTransformReeferHandlingWithVentClosed() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        
        com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling reeferHandling = new com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling();
        reeferHandling.setVentOpened(false);
        equipment.setReeferHandling(reeferHandling);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertEquals(VentSettings.VENT_SETTINGS_CLOSED, result.getReeferHandling().getVentSetting());
    }

    @Test
    public void shouldTransformAtmosphereSettingsExcludingHumidity() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        Atmosphere atmosphere1 = new Atmosphere();
        atmosphere1.setGasType(GasType.OXYGEN);
        atmosphere1.setAtmosphereSettingType(AtmosphereSettingType.Percent);
        atmosphere1.setSettingValue("21.5");

        Atmosphere atmosphere2 = new Atmosphere();
        atmosphere2.setGasType(GasType.HUMIDITY);
        atmosphere2.setSettingValue("75.0");

        Atmosphere atmosphere3 = new Atmosphere();
        atmosphere3.setGasType(GasType.CARBON_DIOXIDE);
        atmosphere3.setAtmosphereSettingType(AtmosphereSettingType.Percent);
        atmosphere3.setSettingValue("5.0");

        equipment.setAtmosphere(Arrays.asList(atmosphere1, atmosphere2, atmosphere3));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        ReeferHandling reeferHandling = result.getReeferHandling();
        assertEquals(2, reeferHandling.getAtmosphereSettingsCount());
        assertEquals(75.0, reeferHandling.getHumidityPercentOfMoistureInAir(), 0.01);
    }

    @Test
    public void shouldTransformAtmosphereWithNullFields() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        Atmosphere atmosphere = new Atmosphere();
        atmosphere.setGasType(null);
        atmosphere.setAtmosphereSettingType(null);
        atmosphere.setSettingValue(null);

        equipment.setAtmosphere(Collections.singletonList(atmosphere));

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertNotNull(result.getReeferHandling());
    }

    @Test
    public void shouldTransformSpecialServicesWithAllFields() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        SpecialServices specialServices = 
            new SpecialServices();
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

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        Equipment.SpecialServices resultServices = result.getSpecialServices();
        assertTrue(resultServices.getEquipmentSubstituted());
        assertTrue(resultServices.getCleanEquipmentRequested());
        assertTrue(resultServices.getFoodGradeEquipmentRequested());
        assertTrue(resultServices.getFumigationRequested());
        assertTrue(resultServices.getGarmentOnHangersRequested());
        assertTrue(resultServices.getHeavyWeightTestedRequested());
        assertTrue(resultServices.getSmartContainer());
        assertTrue(resultServices.getSweptEquipmentRequested());
        assertNotNull(resultServices.getStowage());
    }

    @Test
    public void shouldTransformSpecialServicesWithNullFields() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        SpecialServices specialServices = new SpecialServices();
        specialServices.setEquipmentSubstituted(null);
        specialServices.setCleanEquipmentRequested(null);
        specialServices.setFoodGradeEquipmentRequested(null);
        specialServices.setFumigationRequested(null);
        specialServices.setGarmentOnHangersRequested(null);
        specialServices.setHeavyWeightTestedRequested(null);
        specialServices.setSmartContainer(false);
        specialServices.setSweptEquipmentRequested(null);
        specialServices.setStowage(null);

        equipment.setSpecialServices(specialServices);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        Equipment.SpecialServices resultServices = result.getSpecialServices();
        assertFalse(resultServices.getSmartContainer());
    }

    @Test
    public void shouldTransformOutOfGaugeDetailsWithAllDimensions() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Centimeter);
        height.setValue(250.5);
        oogDetails.setHeight(height);

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension length = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        length.setType(DimensionType.Meter);
        length.setValue(12.0);
        oogDetails.setLength(length);

        com.inttra.mercury.booking.model.Common.Artifacts.Dimension width = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        width.setType(DimensionType.Inch);
        width.setValue(100.0);
        oogDetails.setWidth(width);

        equipment.setEquipmentOutOfGaugeDetails(oogDetails);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        com.e2open.watermill.proto.logistics.OutOfGaugeDetails resultOog = result.getEquipmentOutOfGaugeDetails();
        assertEquals(250.5, resultOog.getHeight().getValue(), 0.01);
        assertEquals(12.0, resultOog.getLength().getValue(), 0.01);
        assertEquals(100.0, resultOog.getWidth().getValue(), 0.01);
    }

    @Test
    public void shouldTransformOutOfGaugeDetailsWithPartialDimensions() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        OutOfGaugeDetails oogDetails = new OutOfGaugeDetails();
        
        com.inttra.mercury.booking.model.Common.Artifacts.Dimension height = new com.inttra.mercury.booking.model.Common.Artifacts.Dimension();
        height.setType(DimensionType.Meter);
        height.setValue(3.0);
        oogDetails.setHeight(height);
        oogDetails.setLength(null);
        oogDetails.setWidth(null);

        equipment.setEquipmentOutOfGaugeDetails(oogDetails);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        com.e2open.watermill.proto.logistics.OutOfGaugeDetails resultOog = result.getEquipmentOutOfGaugeDetails();
        assertTrue(resultOog.hasHeight());
        assertFalse(resultOog.hasLength());
        assertFalse(resultOog.hasWidth());
    }

    @Test
    public void shouldTransformEquipmentHaulageWithMultiplePointsAndDates() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement("CarrierMerchant");

        HaulagePoint point1 = new HaulagePoint();
        com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty party1 = new com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty();
        party1.setPartyName("Haulage Company 1");
        party1.setPartyRole("EmptyPickUp");
        point1.setHaulageParty(party1);

        HaulageDate date1 = new HaulageDate();
        date1.setHaulageDateType("EmptyPickupDate");
        date1.setDateValue("202401151030");
        date1.setDateFormat(DateFormat.CCYYMMDDHHMM);

        HaulageDate date2 = new HaulageDate();
        date2.setHaulageDateType("EarliestDropOffDate");
        date2.setDateValue("202401201400");
        date2.setDateFormat(DateFormat.CCYYMMDDHHMM);


        point1.setDates(Arrays.asList(date1, date2));

        HaulagePoint point2 = new HaulagePoint();
        com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty party2 = new com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty();
        party2.setPartyName("Haulage Company 2");
        party2.setPartyRole("FullDropOFF");
        point2.setHaulageParty(party2);

        HaulageDate date3 = new HaulageDate();
        date3.setHaulageDateType("FullPickUpDateTime");
        date3.setDateValue("202401250900");
        date3.setDateFormat(DateFormat.CCYYMMDDHHMM);
        point2.setDates(Collections.singletonList(date3));

        haulage.setPoints(Arrays.asList(point1, point2));
        equipment.setHaulage(haulage);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        Equipment.EquipmentHaulage resultHaulage = result.getHaulage();
        assertEquals("CarrierMerchant", resultHaulage.getHaulageArrangement());
        assertEquals(2, resultHaulage.getHaulagePointsCount());
        
        Equipment.EquipmentHaulage.HaulagePoint resultPoint1 = resultHaulage.getHaulagePoints(0);
        assertEquals("Haulage Company 1", resultPoint1.getHaulageParty().getParty().getPartyName());
        assertEquals(2, resultPoint1.getDatesCount());

        Equipment.EquipmentHaulage.HaulagePoint resultPoint2 = resultHaulage.getHaulagePoints(1);
        assertEquals("Haulage Company 2", resultPoint2.getHaulageParty().getParty().getPartyName());
        assertEquals(1, resultPoint2.getDatesCount());
    }

    @Test
    public void shouldFilterHaulageDatesWithNullLocalDateTime() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement("Merchant");

        HaulagePoint point = new HaulagePoint();
        com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty party = new com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty();
        party.setPartyName("Test Company");
        party.setPartyRole("EmptyPickUp");
        point.setHaulageParty(party);

        HaulageDate validDate = new HaulageDate();
        validDate.setHaulageDateType("EmptyPickupDate");
        validDate.setDateValue("202401151000");
        validDate.setDateFormat(DateFormat.CCYYMMDDHHMM);

        HaulageDate nullDate = new HaulageDate();
        nullDate.setHaulageDateType("EarliestDropOffDate");
        nullDate.setDateValue(null);
        nullDate.setDateFormat(null);   

        point.setDates(Arrays.asList(validDate, nullDate));
        haulage.setPoints(Collections.singletonList(point));
        equipment.setHaulage(haulage);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        Equipment.EquipmentHaulage.HaulagePoint resultPoint = result.getHaulage().getHaulagePoints(0);
        assertEquals(1, resultPoint.getDatesCount());
    }

    @Test
    public void shouldTransformEquipmentHaulageWithNullArrangement() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        EquipmentHaulage haulage = new EquipmentHaulage();
        haulage.setArrangement(null);
        haulage.setPoints(Collections.emptyList());
        equipment.setHaulage(haulage);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertTrue(result.hasHaulage());
        assertEquals("", result.getHaulage().getHaulageArrangement());
    }

    @Test
    public void shouldTransformFumigationDateAndType() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        Date fumigationDate = new Date();
        fumigationDate.setDateValue("20240115103000");
        fumigationDate.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
        equipment.setFumigationDateAndTime(fumigationDate);
        equipment.setFumigationTypeAndAmount("Methyl Bromide 100g");

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertNotNull(result.getFumigationDateAndTime());
        assertEquals(2024, result.getFumigationDateAndTime().getYear());
        assertEquals(1, result.getFumigationDateAndTime().getMonth());
        assertEquals(15, result.getFumigationDateAndTime().getDay());
        assertEquals("Methyl Bromide 100g", result.getFumigationTypeAndAmount());
    }

    @Test
    public void shouldHandleNullFumigationDateAndType() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();
        equipment.setFumigationDateAndTime(null);
        equipment.setFumigationTypeAndAmount(null);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertFalse(result.hasFumigationDateAndTime());
        assertEquals("", result.getFumigationTypeAndAmount());
    }

    @Test
    public void shouldHandleFumigationDateWithNullLocalDateTime() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = createMinimalEquipment();

        Date fumigationDate = new Date();
        fumigationDate.setDateValue(null);
        fumigationDate.setDateFormat(null);
        equipment.setFumigationDateAndTime(fumigationDate);

        BookingConfirmationTransaction.Builder builder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer transformer = new EquipmentTransformer();
        transformer.transform(builder, Collections.singletonList(equipment));

        Equipment result = builder.getEquipments(0);
        assertFalse(result.hasFumigationDateAndTime());
    }

    // Helper method
    private com.inttra.mercury.booking.model.Common.Artifacts.Equipment createMinimalEquipment() {
        com.inttra.mercury.booking.model.Common.Artifacts.Equipment equipment = new com.inttra.mercury.booking.model.Common.Artifacts.Equipment();
        equipment.setCount(1);
        return equipment;
    }
}
