package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RequestAmendEmailVariablesConverterTest {

    @Mock
    private BookingEmailConfig mockBookingEmailConfig;

    @Mock
    private Clock mockClock;

    private RequestAmendEmailVariablesConverter converter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mockClock.instant()).thenReturn(java.time.Instant.now()); // Ensure Clock has a valid Instant
        when(mockClock.getZone()).thenReturn(java.time.ZoneId.systemDefault()); // Ensure Clock has a valid ZoneId
        converter = new RequestAmendEmailVariablesConverter(mockBookingEmailConfig, mockClock);
    }

    @Test
    void testConstructor() {
        assertNotNull(converter);
    }

    @Test
    void testConvert_ValidInputs() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        BookingState mockBookingState = mock(BookingState.class);
        List<TranslatedDiff> mockDiff = new ArrayList<>();

        when(mockBookingEmailConfig.getSourceEmail()).thenReturn("test@example.com");
        when(mockContract.getTransactionContact()).thenReturn(Contact.builder().name("test").emails(Collections.singletonList("test@example.com")).build());
        when(mockContract.isPerContainerReleaseFlag()).thenReturn(true);
        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, mockDiff,false);

        assertNotNull(result);
        assertEquals("test@example.com", result.get("sourceEmail"));
        assertTrue((Boolean) result.get("ShowCustomerPreference"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

   
    @Test
    void  testConvert_EmptyDiff() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        BookingState mockBookingState = mock(BookingState.class);

        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, new ArrayList<>(),false);

        assertNotNull(result);
        assertTrue(result.containsKey("SubjectTitle"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

    @Test
    void testConvert_WithTransportLegs() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        Channel mockChannel = mock(Channel.class);
        Leg mockLeg = mock(Leg.class);
        BookingState mockBookingState = mock(BookingState.class);

        when(mockLeg.getStage()).thenReturn(TransportStageType.MainCarriage);
        when(mockContract.getTransportLegs()).thenReturn(List.of(mockLeg));
        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject

        Map<String, Object> result = converter.convert(mockContract, mockChannel, 1, new ArrayList<>(),false);

        assertNotNull(result);
        assertEquals(mockLeg, result.get("FirstMainCarriage"));
        assertEquals(mockLeg, result.get("LastMainCarriage"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

    @Test
    void testConvert_WithReferences() {
        BookingRequestContract mockContract = mock(BookingRequestContract.class);
        BookingState mockBookingState = mock(BookingState.class);
        BRReference mockReference = mock(BRReference.class);

        when(mockContract.getBookingStateValue()).thenReturn(mockBookingState); // Mock BookingState
        when(mockBookingState.getEmailSubject()).thenReturn("Test Subject"); // Mock EmailSubject
        when(mockReference.getReferenceType()).thenReturn(BRReferenceType.BillOfLadingNumber);
        when(mockReference.getReferenceValue()).thenReturn("123");
        when(mockContract.getReferences()).thenReturn(List.of(mockReference));

        Map<String, Object> result = converter.convert(mockContract, null, null, null,false);

        assertNotNull(result);
        assertTrue(result.containsKey("BillOfLadingNumber"));
        assertEquals("Test Subject", result.get("SubjectTitle"));
    }

    @Test
    void testConvert_AddsBookingTotalsToVars() {
        // Given
        BookingRequestContract contract = createRealContract();
        Channel channel = Channel.EDI;
        List<TranslatedDiff> diff = new ArrayList<>();

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, diff,true);

        // Then
        assertTrue(vars.containsKey("BookingControlTotals"), "Vars should contain BookingControlTotals");
        assertNotNull(vars.get("BookingControlTotals"), "BookingControlTotals should not be null");
        assertTrue(vars.get("BookingControlTotals") instanceof BookingControlTotals, "BookingControlTotals should be of correct type");
    }

    @Test
    void testConvert_BookingTotalsWithEquipments() {
        // Given
        BookingRequestContract contract = createRealContract();
        List<Equipment> equipments = new ArrayList<>();
        
        Equipment eq1 = new Equipment();
        eq1.setCount(2);
        equipments.add(eq1);
        
        Equipment eq2 = new Equipment();
        eq2.setCount(4);
        equipments.add(eq2);
        
        contract.setEquipments(equipments);
        Channel channel = Channel.EDI;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, new ArrayList<>(),true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(6, totals.getTotalContainerCount());
    }

    @Test
    void testConvert_BookingTotalsWithPackages() {
        // Given
        BookingRequestContract contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();
        
        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setCount(15);
        packages.add(pkg1);
        
        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.OUTER);
        pkg2.setCount(25);
        pkg2.setInCount(75);
        packages.add(pkg2);
        
        contract.setPackageDetails(packages);
        Channel channel = Channel.API;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, new ArrayList<>(),true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals(40, totals.getTotalPackageCount()); // 15 + 25
    }

    @Test
    void testConvert_BookingTotalsWithWeights() {
        // Given
        BookingRequestContract contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();
        
        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setGoodsGrossWeight(createWeight("750", WeightType.KGM));
        packages.add(pkg1);
        
        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.OUTER);
        pkg2.setGoodsGrossWeight(createWeight("250", WeightType.KGM));
        packages.add(pkg2);
        
        contract.setPackageDetails(packages);
        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, new ArrayList<>(),true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals("1000.000", totals.getTotalWeight());
        assertEquals("Kilograms", totals.getTotalWeightUnit());
    }

    @Test
    void testConvert_BookingTotalsWithVolumes() {
        // Given
        BookingRequestContract contract = createRealContract();
        List<PackageDetails> packages = new ArrayList<>();
        
        PackageDetails pkg1 = new PackageDetails();
        pkg1.setPackageType(PackageType.OUTER);
        pkg1.setGoodsGrossVolume(createVolume("12.5", VolumeType.MTQ));
        packages.add(pkg1);
        
        PackageDetails pkg2 = new PackageDetails();
        pkg2.setPackageType(PackageType.SINGLELINE);
        pkg2.setGoodsGrossVolume(createVolume("18.75", VolumeType.MTQ));
        packages.add(pkg2);
        
        contract.setPackageDetails(packages);
        Channel channel = Channel.WEB;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, new ArrayList<>(),true);
        BookingControlTotals totals = (BookingControlTotals) vars.get("BookingControlTotals");

        // Then
        assertNotNull(totals);
        assertEquals("31.2500", totals.getTotalVolume());
        assertEquals("Cubic Meters", totals.getTotalVolumeUnit());
    }

    @Test
    void testConvert_BookingTotalsWithEmptyContract() {
        // Given
        BookingRequestContract contract = createRealContract();
        Channel channel = Channel.API;

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, new ArrayList<>(),true);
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
    void testConvert_BookingControlTotalsNotIncludedWhenSendTotalsFalse() {
        // Given
        BookingRequestContract contract = createRealContract();
        Channel channel = Channel.EDI;
        List<TranslatedDiff> diff = new ArrayList<>();

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, diff, false);

        // Then - BookingControlTotals must be absent when sendTotals is false
        assertFalse(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should not be present in vars when sendTotals is false");
    }

    @Test
    void testConvert_BookingControlTotalsIncludedWhenSendTotalsTrue() {
        // Given
        BookingRequestContract contract = createRealContract();
        Channel channel = Channel.EDI;
        List<TranslatedDiff> diff = new ArrayList<>();

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 1, diff, true);

        // Then - BookingControlTotals must be present when sendTotals is true
        assertTrue(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should be present in vars when sendTotals is true");
        assertNotNull(vars.get("BookingControlTotals"),
                "BookingControlTotals should not be null when sendTotals is true");
    }

    @Test
    void testConvert_OtherVarsStillPopulatedWhenSendTotalsFalse() {
        // Given
        BookingRequestContract contract = createRealContract();
        Channel channel = Channel.WEB;
        List<TranslatedDiff> diff = new ArrayList<>();

        // When
        Map<String, Object> vars = converter.convert(contract, channel, 2, diff, false);

        // Then - other variables should still be populated regardless of sendTotals
        assertFalse(vars.containsKey("BookingControlTotals"),
                "BookingControlTotals should not be present when sendTotals is false");
        assertTrue(vars.containsKey("Contract"), "Contract should always be present");
        assertTrue(vars.containsKey("Channel"), "Channel should always be present");
        assertEquals(2, vars.get("Version"));
    }

    // Helper methods
    private BookingRequestContract createRealContract() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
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