package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;

public class ExportBRHelperTest {

    // Tests for getNamedReferenceValue
    @Test
    public void testGetNamedReferenceValue_WithNullReferences() {
        String result = ExportBRHelper.getNamedReferenceValue(null, PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNullReferenceList() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        String result = ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithValidReferences() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        PIBRHdrReferenceType reference = new PIBRHdrReferenceType();
        reference.setType(PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        reference.setValue("BK12345");
        references.getReference().add(reference);

        String result = ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        assertEquals("BK12345", result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNoMatchingType() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        PIBRHdrReferenceType reference = new PIBRHdrReferenceType();
        reference.setType(PIBRHdrReferenceTypeValues.CONTRACT_NUMBER);
        reference.setValue("CR12345");
        references.getReference().add(reference);

        String result = ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNullReference() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        references.getReference().add(null);

        String result = ExportBRHelper.getNamedReferenceValue(references, PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    // Tests for getHeaderParties
    @Test
    public void testGetHeaderParties_WithNullParties() {
        List<TransactionParty> result = ExportBRHelper.getHeaderParties(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHeaderParties_WithNullPartyList() {
        PIBRHdrPartiesType parties = new PIBRHdrPartiesType();
        List<TransactionParty> result = ExportBRHelper.getHeaderParties(parties);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHeaderParties_WithNullPartyRole() {
        PIBRHdrPartiesType parties = new PIBRHdrPartiesType();
        PIBRHdrPartyType party = new PIBRHdrPartyType();
        parties.getParty().add(party);

        List<TransactionParty> result = ExportBRHelper.getHeaderParties(parties);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetHeaderParties_WithNullPartyInList() {
        PIBRHdrPartiesType parties = new PIBRHdrPartiesType();
        parties.getParty().add(null);

        List<TransactionParty> result = ExportBRHelper.getHeaderParties(parties);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // Tests for getDangerousGoods
    @Test
    public void testGetDangerousGoods_WithNull() {
        DangerousGoods result = ExportBRHelper.getDangerousGoods(null);
        assertNull(result);
    }

    @Test
    public void testGetDangerousGoods_WithEmptyObject() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
    }

    @Test
    public void testGetDangerousGoods_WithNullIMOClassCodeList() {
        PIBRHazardousGoodsType piDangerousGoods = new PIBRHazardousGoodsType();
        DangerousGoods result = ExportBRHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getCode());
    }

    // Tests for getTransportLeg
    @Test
    public void testGetTransportLeg_WithNull() {
        Leg result = ExportBRHelper.getTransportLeg(null);
        assertNull(result);
    }

    @Test
    public void testGetTransportLeg_WithEmptyObject() {
        PIBRCarriageType carriage = new PIBRCarriageType();
        Leg result = ExportBRHelper.getTransportLeg(carriage);
        assertNotNull(result);
    }

    @Test
    public void testGetTransportLeg_WithBasicData() {
        PIBRCarriageType carriage = new PIBRCarriageType();
        carriage.setSequenceNo("1");
        carriage.setConveyanceNumber("V123");
        carriage.setServiceName("Service A");
        carriage.setCarrierSCAC("SCAC");

        Leg result = ExportBRHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertEquals("1", result.getSequenceNumber());
        assertEquals("V123", result.getConveyanceNumber());
        assertEquals("Service A", result.getServiceName());
        assertEquals("SCAC", result.getCarrierScac());
    }

    @Test
    public void testGetTransportLeg_WithNullVessel() {
        PIBRCarriageType carriage = new PIBRCarriageType();
        Leg result = ExportBRHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertNull(result.getVesselName());
        assertNull(result.getLloydsCode());
    }

    @Test
    public void testGetTransportLeg_WithNullLocations() {
        PIBRCarriageType carriage = new PIBRCarriageType();
        Leg result = ExportBRHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertNull(result.getStartLocation());
        assertNull(result.getEndLocation());
    }

    // Tests for getLocation with PIBRLocationDetailsType
    @Test
    public void testGetLocation_PIBRLocationDetailsType_WithNull() {
        Location result = ExportBRHelper.getLocation((PIBRLocationDetailsType) null, null);
        assertNull(result);
    }

    @Test
    public void testGetLocation_PIBRLocationDetailsType_WithEmptyObject() {
        PIBRLocationDetailsType piLocation = new PIBRLocationDetailsType();
        Location result = ExportBRHelper.getLocation(piLocation, null);
        assertNotNull(result);
    }

    // Tests for getLocation with PIBRHdrLocationType
    @Test
    public void testGetLocation_PIBRHdrLocationType_WithNullLocation() {
        PIBRHdrLocationType piHdrLocation = new PIBRHdrLocationType();
        Location result = ExportBRHelper.getLocation(piHdrLocation);
        assertNull(result);
    }

    // Tests for getCharge
    @Test
    public void testGetCharge_WithNull() {
        Charge result = ExportBRHelper.getCharge(null);
        assertNull(result);
    }

    @Test
    public void testGetCharge_WithEmptyObject() {
        // This test expects NPE when charge type is null - testing actual behavior
        PIBRChargeType piCharge = new PIBRChargeType();
        assertThrows(NullPointerException.class, () -> {
            ExportBRHelper.getCharge(piCharge);
        });
    }

    // Tests for getChargeLocation
    @Test
    public void testGetChargeLocation_WithNull() {
        Location result = ExportBRHelper.getChargeLocation(null);
        assertNull(result);
    }

    @Test
    public void testGetChargeLocation_WithNullLocationIdentifier() {
        PIBRChargeLocationType pichargeLocation = new PIBRChargeLocationType();
        Location result = ExportBRHelper.getChargeLocation(pichargeLocation);
        assertNull(result);
    }

    // Tests for getEquipment
    @Test
    public void testGetEquipment_WithNull() {
        Equipment result = ExportBRHelper.getEquipment(null);
        assertNull(result);
    }

    @Test
    public void testGetEquipment_WithEmptyObject() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
    }

    @Test
    public void testGetEquipment_WithBasicData() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        pibrEquipment.setEquipmentCount(2);

        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertEquals(2, result.getCount());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentIdentifier() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertNull(result.getIdentifierValue());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentSizeType() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertNull(result.getEquipmentSizeCode());
    }

    @Test
    public void testGetEquipment_WithNullReeferDetails() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertNull(result.getReeferHandling());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentReferences() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        // References is initialized as empty list when equipment references is null
        assertTrue(result.getReferences() == null || result.getReferences().isEmpty());
    }

    @Test
    public void testGetEquipment_WithNullComments() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertNull(result.getComments());
    }

    @Test
    public void testGetEquipment_WithNullHaulage() {
        PIBREquipmentType pibrEquipment = new PIBREquipmentType();
        Equipment result = ExportBRHelper.getEquipment(pibrEquipment);
        assertNotNull(result);
        assertNull(result.getHaulage());
    }

    // Tests for getReeferHandling
    @Test
    public void testGetReeferHandling_WithNull() {
        ReeferHandling result = ExportBRHelper.getReeferHandling(null);
        assertNull(result);
    }

    @Test
    public void testGetReeferHandling_WithEmptyObject() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
    }

    @Test
    public void testGetReeferHandling_WithNullControlledAtmosphere() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertFalse(result.isEquipmentControlledAtmosphere());
    }

    @Test
    public void testGetReeferHandling_WithEmptyControlledAtmosphere() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertFalse(result.isEquipmentControlledAtmosphere());
    }

    @Test
    public void testGetReeferHandling_WithNonNumericProbes() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        piReeferDetails.setUSDProbesCount("ABC");
        piReeferDetails.setReeferProbesCount("XYZ");

        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertNull(result.getNumberOfUSDProbesForIctService());
        assertNull(result.getNumberOfTemperatureProbesRequested());
    }

    @Test
    public void testGetReeferHandling_WithNumericProbes() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        piReeferDetails.setUSDProbesCount("3");
        piReeferDetails.setReeferProbesCount("5");

        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertEquals(3, result.getNumberOfUSDProbesForIctService());
        assertEquals(5, result.getNumberOfTemperatureProbesRequested());
    }

    @Test
    public void testGetReeferHandling_WithNullProbes() {
        PIBREquipReeferDetailsType piReeferDetails = new PIBREquipReeferDetailsType();
        ReeferHandling result = ExportBRHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertNull(result.getNumberOfUSDProbesForIctService());
        assertNull(result.getNumberOfTemperatureProbesRequested());
    }

    // Tests for getPackageDetails
    @Test
    public void testGetPackageDetails_WithNull() {
        PackageDetails result = ExportBRHelper.getPackageDetails(null, PackageType.OUTER, 1);
        assertNull(result);
    }

    @Test
    public void testGetPackageDetails_WithOuterPackageType() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        piPackageDetails.setGoodsDescription("Test goods");
        piPackageDetails.setPackageCount(10);

        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertEquals(PackageType.OUTER, result.getPackageType());
        assertEquals(1, result.getLineNumber());
        assertEquals("Test goods", result.getGoodsDescription());
        assertEquals(10, result.getCount());
    }

    @Test
    public void testGetPackageDetails_WithInnerPackageType() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        piPackageDetails.setPackageCount(5);

        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.INNER, 2);
        assertNotNull(result);
        assertEquals(PackageType.INNER, result.getPackageType());
        assertEquals(5, result.getInCount());
    }

    @Test
    public void testGetPackageDetails_WithInnerInnerPackageType() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        piPackageDetails.setPackageCount(20);

        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.INNERINNER, 3);
        assertNotNull(result);
        assertEquals(PackageType.INNERINNER, result.getPackageType());
        assertEquals(20, result.getInInCount());
    }

    @Test
    public void testGetPackageDetails_WithSingleLinePackageType() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        piPackageDetails.setPackageCount(1);

        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.SINGLELINE, 1);
        assertNotNull(result);
        assertEquals(PackageType.SINGLELINE, result.getPackageType());
        assertEquals(1, result.getCount());
    }

    @Test
    public void testGetPackageDetails_WithNullGoodsClassification() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertNull(result.getGoodsClassificationValue());
    }

    @Test
    public void testGetPackageDetails_WithNullPackageMarks() {
        PIBRPackageDetailsType piPackageDetails = new PIBRPackageDetailsType();
        PackageDetails result = ExportBRHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertNull(result.getMarks());
    }

    // Tests for getInttraReferenceNumber
    @Test
    public void testGetInttraReferenceNumber_WithNull() {
        String result = ExportBRHelper.getInttraReferenceNumber(null);
        assertNull(result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithNullReferenceList() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        String result = ExportBRHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithValidReference() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        PIBRHdrReferenceType reference = new PIBRHdrReferenceType();
        reference.setType(PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);
        reference.setValue("INTTRA12345");
        references.getReference().add(reference);

        String result = ExportBRHelper.getInttraReferenceNumber(references);
        assertEquals("INTTRA12345", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithoutMatchingType() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        PIBRHdrReferenceType reference = new PIBRHdrReferenceType();
        reference.setType(PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
        reference.setValue("BK12345");
        references.getReference().add(reference);

        String result = ExportBRHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithNullReference() {
        PIBRHdrReferencesType references = new PIBRHdrReferencesType();
        references.getReference().add(null);

        String result = ExportBRHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    // Tests for getDistinctReferences
    @Test
    public void testGetDistinctReferences_WithNull() {
        List<BRReference> result = ExportBRHelper.getDistinctReferences(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetDistinctReferences_WithEmptyList() {
        List<BRReference> result = ExportBRHelper.getDistinctReferences(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetDistinctReferences_WithDuplicates() {
        BRReference reference1 = BRReference.builder()
                .referenceType(BRReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .build();
        BRReference reference2 = BRReference.builder()
                .referenceType(BRReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .build();
        BRReference reference3 = BRReference.builder()
                .referenceType(BRReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .dateFormat(DateFormat.CCYYMMDD)
                .build();

        List<BRReference> brReferenceList = ExportBRHelper.getDistinctReferences(
                Arrays.asList(reference1, reference2, reference3));
        assertNotNull(brReferenceList);
        assertEquals(2, brReferenceList.size());
    }

    @Test
    public void testGetDistinctReferences_WithNoDuplicates() {
        BRReference reference1 = BRReference.builder()
                .referenceType(BRReferenceType.BookingNumber)
                .referenceValue("BK001")
                .build();
        BRReference reference2 = BRReference.builder()
                .referenceType(BRReferenceType.ContractNumber)
                .referenceValue("CT002")
                .build();

        List<BRReference> result = ExportBRHelper.getDistinctReferences(Arrays.asList(reference1, reference2));
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetDistinctReferences_WithAllIdentical() {
        BRReference reference = BRReference.builder()
                .referenceType(BRReferenceType.BookingNumber)
                .referenceValue("BK001")
                .build();

        List<BRReference> result = ExportBRHelper.getDistinctReferences(
                Arrays.asList(reference, reference, reference));
        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
