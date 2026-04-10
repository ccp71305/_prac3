package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class ConfirmPendingEmailVariablesConverterTest {

    @Mock
    private BookingEmailConfig mockEmailSenderConfig;

    @Mock
    private Clock mockClock;

    private ConfirmPendingEmailVariablesConverter converter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mockClock.instant()).thenReturn(java.time.Instant.now());
        when(mockClock.getZone()).thenReturn(java.time.ZoneId.systemDefault());
        converter = new ConfirmPendingEmailVariablesConverter(mockEmailSenderConfig, mockClock);
    }

    @Test
    void testConvert_AddsBookingTotalsToVars() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-001", 1,true);

        // Then
        assertTrue(vars.containsKey("BookingControlTotals"), "Vars should contain BookingControlTotals");
        assertNotNull(vars.get("BookingControlTotals"), "BookingControlTotals should not be null");
        assertTrue(vars.get("BookingControlTotals") instanceof BookingControlTotals,
                "BookingControlTotals should be of correct type");
    }

    @Test
    void testConvert_BookingTotalsWithEquipments() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        List<Equipment> equipments = new ArrayList<>();

        Equipment eq1 = new Equipment();
        eq1.setCount(3);
        equipments.add(eq1);

        Equipment eq2 = new Equipment();
        eq2.setCount(5);
        equipments.add(eq2);

        contract.setEquipments(equipments);
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-002", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(8, totals.getTotalContainerCount());
    }

    @Test
    void testConvert_BookingTotalsWithPackages() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();

        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setCount(10);
        packages.add(pkg1);

        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.OUTER);
        pkg2.setCount(20);
        packages.add(pkg2);

        contract.setPackageDetails(packages);
        Channel channel = Channel.API;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-003", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(30, totals.getTotalPackageCount()); // 10 + 20
    }

    @Test
    void testConvert_BookingTotalsWithWeights() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();

        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setGoodsGrossWeight(createWeight("500", WeightType.KGM));
        packages.add(pkg1);

        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.OUTER);
        pkg2.setGoodsGrossWeight(createWeight("300", WeightType.KGM));
        packages.add(pkg2);

        contract.setPackageDetails(packages);
        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-004", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals("800.000", totals.getTotalWeight());
        assertEquals("Kilograms", totals.getTotalWeightUnit());
    }

    @Test
    void testConvert_BookingTotalsWithVolumes() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();

        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setGoodsGrossVolume(createVolume("10.5", VolumeType.MTQ));
        packages.add(pkg1);

        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.SINGLELINE);
        pkg2.setGoodsGrossVolume(createVolume("5.25", VolumeType.MTQ));
        packages.add(pkg2);

        contract.setPackageDetails(packages);
        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-005", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals("15.7500", totals.getTotalVolume());
        assertEquals("Cubic Meters", totals.getTotalVolumeUnit());
    }

    @Test
    void testConvert_BookingTotalsWithEmptyContract() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        Channel channel = Channel.API;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-006", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(0, totals.getTotalContainerCount());
        assertEquals(0, totals.getTotalPackageCount());
        assertEquals("0.000", totals.getTotalWeight());
        assertEquals("Kilograms", totals.getTotalWeightUnit());
        assertEquals("0.0000", totals.getTotalVolume());
        assertEquals("Cubic Meters", totals.getTotalVolumeUnit());
    }

    @Test
    void testConvert_BookingTotalsNullWhenNotRoRoOrBreakBulk() {
        // Given - contract with neither RoRo nor BreakBulk flag set
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setCargoRoRoIndicator(false);
        contract.setCargoBreakBulkIndicator(false);
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-007", 1,true);

        // Then - BookingControlTotals key should still be present (with null value when neither flag is set)
        assertTrue(vars.containsKey("BookingControlTotals"),
                "Vars should contain BookingControlTotals key even when totals are null");
    }

    @Test
    void testConvert_BookingTotalsWithBreakBulkIndicator() {
        // Given
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setCargoRoRoIndicator(false);
        contract.setCargoBreakBulkIndicator(true);

        List<Equipment> equipments = new ArrayList<>();
        Equipment eq = new Equipment();
        eq.setCount(2);
        equipments.add(eq);
        contract.setEquipments(equipments);

        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-008", 1,true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(2, totals.getTotalContainerCount());
    }

    @Test
    void testConvert_BookingControlTotalsNotIncludedWhenSendTotalsFalse() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-010", 1, false);

        // Then - BookingControlTotals must be absent when sendTotals is false
        assertFalse(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should not be present in vars when sendTotals is false");
    }

    @Test
    void testConvert_BookingControlTotalsIncludedWhenSendTotalsTrue() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-011", 1, true);

        // Then - BookingControlTotals must be present when sendTotals is true
        assertTrue(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should be present in vars when sendTotals is true");
        assertNotNull(vars.get("BookingControlTotals"),
                "BookingControlTotals should not be null when sendTotals is true");
    }

    @Test
    void testConvert_OtherVarsStillPopulatedWhenSendTotalsFalse() {
        // Given
        ConfirmPendingMessage contract = createRealContract();
        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, "ORIG-REF-012", 2, false);

        // Then - other variables should still be populated regardless of sendTotals
        assertFalse(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should not be present when sendTotals is false");
        assertTrue(vars.containsKey("Contract"), "Contract should always be present");
        assertTrue(vars.containsKey("Channel"), "Channel should always be present");
        assertEquals("ORIG-REF-012", vars.get("OriginalInttraReferenceNumber"));
        assertEquals(2, vars.get("Version"));
    }

    // Helper methods
    private ConfirmPendingMessage createRealContract() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);
        contract.setCargoRoRoIndicator(true);
        return contract;
    }

    private Weight createWeight(String value, WeightType type) {
        Weight weight = new Weight();
        weight.setWeightValue(value);
        weight.setWeightType(type);
        return weight;
    }

    private Volume createVolume(String value, VolumeType type) {
        Volume volume = new Volume();
        volume.setVolumeValue(value);
        volume.setVolumeType(type);
        return volume;
    }
}
