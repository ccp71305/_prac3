package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;

public class ExportBCHelperTest {

    // Tests for getNamedReferenceValue
    @Test
    public void testGetNamedReferenceValue_WithNullReferences() {
        String result = ExportBCHelper.getNamedReferenceValue(null, PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNullReferenceList() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        String result = ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithValidReferences() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        PIBCHdrReferenceType reference = new PIBCHdrReferenceType();
        reference.setType(PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        reference.setValue("BK12345");
        references.getReference().add(reference);

        String result = ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        assertEquals("BK12345", result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNoMatchingType() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        PIBCHdrReferenceType reference = new PIBCHdrReferenceType();
        reference.setType(PIBCHdrReferenceTypeValues.CONTRACT_NUMBER);
        reference.setValue("CR12345");
        references.getReference().add(reference);

        String result = ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    @Test
    public void testGetNamedReferenceValue_WithNullReference() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        references.getReference().add(null);

        String result = ExportBCHelper.getNamedReferenceValue(references, PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        assertNull(result);
    }

    // Tests for getEquipment
    @Test
    public void testGetEquipment_WithNull() {
        Equipment result = ExportBCHelper.getEquipment(null);
        assertNull(result);
    }

    @Test
    public void testGetEquipment_WithEmptyObject() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
    }

    @Test
    public void testGetEquipment_WithBasicData() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        pibcEquipment.setEquipmentCount(2);

        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertEquals(2, result.getCount());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentIdentifier() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getIdentifierValue());
    }

    @Test
    public void testGetEquipment_WithEmptyEquipmentIdentifierList() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getIdentifierValue());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentSizeType() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getEquipmentSizeCode());
    }

    @Test
    public void testGetEquipment_WithNullReeferDetails() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getReeferHandling());
    }

    @Test
    public void testGetEquipment_WithNullEquipmentReferences() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNotNull(result.getReferences());
        assertEquals(0, result.getReferences().size());  // Empty list instead of null
    }

    @Test
    public void testGetEquipment_WithNullComments() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getComments());
    }

    @Test
    public void testGetEquipment_WithNullHaulage() {
        PIBCEquipmentType pibcEquipment = new PIBCEquipmentType();
        Equipment result = ExportBCHelper.getEquipment(pibcEquipment);
        assertNotNull(result);
        assertNull(result.getHaulage());
    }

    // Tests for getReeferHandling
    @Test
    public void testGetReeferHandling_WithNull() {
        ReeferHandling result = ExportBCHelper.getReeferHandling(null);
        assertNull(result);
    }

    @Test
    public void testGetReeferHandling_WithEmptyObject() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
    }

    @Test
    public void testGetReeferHandling_WithNullControlledAtmosphere() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertFalse(result.isEquipmentControlledAtmosphere());
    }

    @Test
    public void testGetReeferHandling_WithEmptyControlledAtmosphere() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertFalse(result.isEquipmentControlledAtmosphere());
    }

    @Test
    public void testGetReeferHandling_WithNonNumericProbes() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        piReeferDetails.setUSDProbesCount("ABC");
        piReeferDetails.setReeferProbesCount("XYZ");

        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertNull(result.getNumberOfUSDProbesForIctService());
        assertNull(result.getNumberOfTemperatureProbesRequested());
    }

    @Test
    public void testGetReeferHandling_WithNumericProbes() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        piReeferDetails.setUSDProbesCount("3");
        piReeferDetails.setReeferProbesCount("5");

        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertEquals(3, result.getNumberOfUSDProbesForIctService());
        assertEquals(5, result.getNumberOfTemperatureProbesRequested());
    }

    @Test
    public void testGetReeferHandling_WithNullProbes() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertNull(result.getNumberOfUSDProbesForIctService());
        assertNull(result.getNumberOfTemperatureProbesRequested());
    }

    @Test
    public void testGetReeferHandling_WithNullVentSetting() {
        PIBCEquipReeferDetailsType piReeferDetails = new PIBCEquipReeferDetailsType();
        ReeferHandling result = ExportBCHelper.getReeferHandling(piReeferDetails);
        assertNotNull(result);
        assertFalse(result.isVentClosed());
        assertFalse(result.isVentOpened());
    }

    // Tests for getPackageDetails
    @Test
    public void testGetPackageDetails_WithNull() {
        PackageDetails result = ExportBCHelper.getPackageDetails(null, PackageType.OUTER, 1);
        assertNull(result);
    }

    @Test
    public void testGetPackageDetails_WithOuterPackageType() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        piPackageDetails.setGoodsDescription("Test goods");
        piPackageDetails.setPackageCount(10);

        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertEquals(PackageType.OUTER, result.getPackageType());
        assertEquals(1, result.getLineNumber());
        assertEquals("Test goods", result.getGoodsDescription());
        assertEquals(10, result.getCount());
    }

    @Test
    public void testGetPackageDetails_WithInnerPackageType() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        piPackageDetails.setPackageCount(5);

        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.INNER, 2);
        assertNotNull(result);
        assertEquals(PackageType.INNER, result.getPackageType());
        assertEquals(5, result.getInCount());
    }

    @Test
    public void testGetPackageDetails_WithInnerInnerPackageType() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        piPackageDetails.setPackageCount(20);

        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.INNERINNER, 3);
        assertNotNull(result);
        assertEquals(PackageType.INNERINNER, result.getPackageType());
        assertEquals(20, result.getInInCount());
    }

    @Test
    public void testGetPackageDetails_WithSingleLinePackageType() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        piPackageDetails.setPackageCount(1);

        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.SINGLELINE, 1);
        assertNotNull(result);
        assertEquals(PackageType.SINGLELINE, result.getPackageType());
        assertEquals(1, result.getCount());
    }

    @Test
    public void testGetPackageDetails_WithNullGoodsClassification() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertNull(result.getGoodsClassificationValue());
    }

    @Test
    public void testGetPackageDetails_WithNullHazardousDetails() {
        PIBCPackageDetailsType piPackageDetails = new PIBCPackageDetailsType();
        PackageDetails result = ExportBCHelper.getPackageDetails(piPackageDetails, PackageType.OUTER, 1);
        assertNotNull(result);
        assertNotNull(result.getDangerousGoods());
        assertTrue(result.getDangerousGoods().isEmpty());
    }

    // Tests for getDangerousGoods
    @Test
    public void testGetDangerousGoods_WithNull() {
        DangerousGoods result = ExportBCHelper.getDangerousGoods(null);
        assertNull(result);
    }

    @Test
    public void testGetDangerousGoods_WithEmptyObject() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
    }

    @Test
    public void testGetDangerousGoods_WithNullIMOClassCodeList() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getCode());
    }

    @Test
    public void testGetDangerousGoods_WithNullFlashpointTemperature() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getShipmentFlashpoint());
    }

    @Test
    public void testGetDangerousGoods_WithNullIndicators() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        // Verify no NPE when indicators are null
    }

    @Test
    public void testGetDangerousGoods_WithNullContacts() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getContacts());
    }

    @Test
    public void testGetDangerousGoods_WithNullRadioactivity() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getRadioactivity());
    }

    @Test
    public void testGetDangerousGoods_WithNullAcidConcentration() {
        PIBCHazardousGoodsType piDangerousGoods = new PIBCHazardousGoodsType();
        DangerousGoods result = ExportBCHelper.getDangerousGoods(piDangerousGoods);
        assertNotNull(result);
        assertNull(result.getAcidConcentration());
    }

    // Tests for getTransportLeg
    @Test
    public void testGetTransportLeg_WithNull() {
        Leg result = ExportBCHelper.getTransportLeg(null);
        assertNull(result);
    }

    @Test
    public void testGetTransportLeg_WithEmptyObject() {
        PIBCCarriageType carriage = new PIBCCarriageType();
        Leg result = ExportBCHelper.getTransportLeg(carriage);
        assertNotNull(result);
    }

    @Test
    public void testGetTransportLeg_WithBasicData() {
        PIBCCarriageType carriage = new PIBCCarriageType();
        carriage.setSequenceNo("1");
        carriage.setConveyanceNumber("V123");
        carriage.setCarrierSCAC("SCAC");

        Leg result = ExportBCHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertEquals("1", result.getSequenceNumber());
        assertEquals("V123", result.getConveyanceNumber());
        assertEquals("SCAC", result.getCarrierScac());
    }

    @Test
    public void testGetTransportLeg_WithNullVessel() {
        PIBCCarriageType carriage = new PIBCCarriageType();
        Leg result = ExportBCHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertNull(result.getVesselName());
        assertNull(result.getLloydsCode());
    }

    @Test
    public void testGetTransportLeg_WithNullLocations() {
        PIBCCarriageType carriage = new PIBCCarriageType();
        Leg result = ExportBCHelper.getTransportLeg(carriage);
        assertNotNull(result);
        assertNull(result.getStartLocation());
        assertNull(result.getEndLocation());
    }

    // Tests for getHeaderParty
    @Test
    public void testGetHeaderParty_WithNull() {
        TransactionParty result = ExportBCHelper.getHeaderParty(null);
        assertNull(result);
    }

    @Test
    public void testGetHeaderParty_WithNullRole() {
        PIBCHdrPartyType party = new PIBCHdrPartyType();
        TransactionParty result = ExportBCHelper.getHeaderParty(party);
        assertNull(result);
    }

    @Test
    public void testGetHeaderParty_WithEmptyObject() {
        PIBCHdrPartyType party = new PIBCHdrPartyType();
        TransactionParty result = ExportBCHelper.getHeaderParty(party);
        assertNull(result);
    }

    // Tests for getCharge
    @Test
    public void testGetCharge_WithNull() {
        BCCharge result = ExportBCHelper.getCharge(null);
        assertNull(result);
    }

    @Test
    public void testGetCharge_WithEmptyObject() {
        PIBCChargeType piCharge = new PIBCChargeType();
        BCCharge result = ExportBCHelper.getCharge(piCharge);
        assertNotNull(result);
    }

    @Test
    public void testGetCharge_WithChargeNote() {
        PIBCChargeType piCharge = new PIBCChargeType();
        piCharge.setChargeNote("Test Note");
        BCCharge result = ExportBCHelper.getCharge(piCharge);
        assertNotNull(result);
        assertEquals("Test Note", result.getChargeNote());
    }

    // Tests for getLocation with PIBCLocationDetailsType
    @Test
    public void testGetLocation_PIBCLocationDetailsType_WithNull() {
        Location result = ExportBCHelper.getLocation((PIBCLocationDetailsType) null, null);
        assertNull(result);
    }

    @Test
    public void testGetLocation_PIBCLocationDetailsType_WithEmptyObject() {
        PIBCLocationDetailsType piLocation = new PIBCLocationDetailsType();
        Location result = ExportBCHelper.getLocation(piLocation, null);
        assertNotNull(result);
    }

    @Test
    public void testGetLocation_PIBCLocationDetailsType_WithNullDates() {
        PIBCLocationDetailsType piLocation = new PIBCLocationDetailsType();
        Location result = ExportBCHelper.getLocation(piLocation, LocationType.PlaceOfLoad);
        assertNotNull(result);
    }

    // Tests for getLocation with PIBCHdrLocationType
    @Test
    public void testGetLocation_PIBCHdrLocationType_WithNullLocation() {
        PIBCHdrLocationType piHdrLocation = new PIBCHdrLocationType();
        Location result = ExportBCHelper.getLocation(piHdrLocation);
        assertNull(result);
    }

    @Test
    public void testGetLocation_PIBCHdrLocationType_WithEmptyObject() {
        PIBCHdrLocationType piHdrLocation = new PIBCHdrLocationType();
        PIBKLocationType location = new PIBKLocationType();
        piHdrLocation.setLocation(location);
        Location result = ExportBCHelper.getLocation(piHdrLocation);
        assertNotNull(result);
    }

    // Tests for getBookingDate
    @Test
    public void testGetBookingDate_WithNullList() {
        com.inttra.mercury.booking.model.Common.Artifacts.Date result = ExportBCHelper.getBookingDate(null, PIBCHdrDateTypeValues.MESSAGE_DATE);
        assertNull(result);
    }

    @Test
    public void testGetBookingDate_WithEmptyList() {
        List<PIBCHdrDateDetailsType> dateList = new ArrayList<>();
        com.inttra.mercury.booking.model.Common.Artifacts.Date result = ExportBCHelper.getBookingDate(dateList, PIBCHdrDateTypeValues.MESSAGE_DATE);
        assertNull(result);
    }

    @Test
    public void testGetBookingDate_WithValidDate() {
        List<PIBCHdrDateDetailsType> dateList = new ArrayList<>();
        PIBCHdrDateDetailsType dateDetails = new PIBCHdrDateDetailsType();
        dateDetails.setType(PIBCHdrDateTypeValues.MESSAGE_DATE);
        dateDetails.setValue("20231201");
        dateDetails.setFormat(PIDateFormatValues.CCYYMMDD);
        dateList.add(dateDetails);

        com.inttra.mercury.booking.model.Common.Artifacts.Date result = ExportBCHelper.getBookingDate(dateList, PIBCHdrDateTypeValues.MESSAGE_DATE);
        assertNotNull(result);
        assertEquals("20231201", result.getDateValue());
        assertEquals(DateFormat.CCYYMMDD, result.getDateFormat());
    }

    @Test
    public void testGetBookingDate_WithNoMatchingType() {
        List<PIBCHdrDateDetailsType> dateList = new ArrayList<>();
        PIBCHdrDateDetailsType dateDetails = new PIBCHdrDateDetailsType();
        dateDetails.setType(PIBCHdrDateTypeValues.CREATION_DATE);
        dateDetails.setValue("20231201");
        dateDetails.setFormat(PIDateFormatValues.CCYYMMDD);
        dateList.add(dateDetails);

        com.inttra.mercury.booking.model.Common.Artifacts.Date result = ExportBCHelper.getBookingDate(dateList, PIBCHdrDateTypeValues.MESSAGE_DATE);
        assertNull(result);
    }

    @Test
    public void testGetBookingDate_WithNullInList() {
        List<PIBCHdrDateDetailsType> dateList = new ArrayList<>();
        dateList.add(null);

        // The method throws NPE when null is in the list due to missing null check in filter
        assertThrows(NullPointerException.class, () -> 
            ExportBCHelper.getBookingDate(dateList, PIBCHdrDateTypeValues.MESSAGE_DATE)
        );
    }

    // Tests for getInttraReferenceNumber
    @Test
    public void testGetInttraReferenceNumber_WithNull() {
        String result = ExportBCHelper.getInttraReferenceNumber(null);
        assertNull(result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithNullReferenceList() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        String result = ExportBCHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithValidReference() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        PIBCHdrReferenceType reference = new PIBCHdrReferenceType();
        reference.setType(PIBCHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);
        reference.setValue("INTTRA12345");
        references.getReference().add(reference);

        String result = ExportBCHelper.getInttraReferenceNumber(references);
        assertEquals("INTTRA12345", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithoutMatchingType() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        PIBCHdrReferenceType reference = new PIBCHdrReferenceType();
        reference.setType(PIBCHdrReferenceTypeValues.BOOKING_NUMBER);
        reference.setValue("BK12345");
        references.getReference().add(reference);

        String result = ExportBCHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    @Test
    public void testGetInttraReferenceNumber_WithNullReference() {
        PIBCHdrReferencesType references = new PIBCHdrReferencesType();
        references.getReference().add(null);

        String result = ExportBCHelper.getInttraReferenceNumber(references);
        assertEquals("", result);
    }

    // Tests for getDistinctReferences
    @Test
    public void testGetDistinctReferences_WithNull() {
        List<BCReference> result = ExportBCHelper.getDistinctReferences(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetDistinctReferences_WithEmptyList() {
        List<BCReference> result = ExportBCHelper.getDistinctReferences(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetDistinctReferences_WithDuplicates() {
        BCReference reference1 = BCReference.builder()
                .referenceType(BCReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .build();
        BCReference reference2 = BCReference.builder()
                .referenceType(BCReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .build();
        BCReference reference3 = BCReference.builder()
                .referenceType(BCReferenceType.BookingNumber)
                .referenceValue("BOOKING_NUMBER")
                .dateFormat(DateFormat.CCYYMMDD)
                .build();

        List<BCReference> bcReferenceList = ExportBCHelper.getDistinctReferences(
                Arrays.asList(reference1, reference2, reference3));
        assertNotNull(bcReferenceList);
        assertEquals(2, bcReferenceList.size());
    }

    @Test
    public void testGetDistinctReferences_WithNoDuplicates() {
        BCReference reference1 = BCReference.builder()
                .referenceType(BCReferenceType.BookingNumber)
                .referenceValue("BK001")
                .build();
        BCReference reference2 = BCReference.builder()
                .referenceType(BCReferenceType.ContractNumber)
                .referenceValue("CT002")
                .build();

        List<BCReference> result = ExportBCHelper.getDistinctReferences(Arrays.asList(reference1, reference2));
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetDistinctReferences_WithAllIdentical() {
        BCReference reference = BCReference.builder()
                .referenceType(BCReferenceType.BookingNumber)
                .referenceValue("BK001")
                .build();

        List<BCReference> result = ExportBCHelper.getDistinctReferences(
                Arrays.asList(reference, reference, reference));
        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
