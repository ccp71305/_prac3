package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CarriageType;
import com.inttra.mercury.common.schema.bkws.core.v1.TransportType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;

/**
 * Unit tests for CBKCustomerTransportBuilder class
 * Tests populateTransport method to achieve full Sonar coverage
 */
class CBKCustomerTransportBuilderTest {

    private CBKCustomerTransportBuilder builder;
    private PIBRDetailsType keBRDetailsType;
    private DetailsType bkHarmDetailsType;
    private CBookingVO bookingVO;

    @BeforeEach
    void setUp() {
        builder = new CBKCustomerTransportBuilder();
        keBRDetailsType = new PIBRDetailsType();
        bkHarmDetailsType = new DetailsType();
        bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
    }

    // Tests for populateTransport method

    @Test
    void testPopulateTransport_WithNullTransport_DoesNotSetTransport() {
        bkHarmDetailsType.setTransport(null);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNull(keBRDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithNullCarriage_DoesNotSetTransport() {
        TransportType transportType = new TransportType();
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNull(keBRDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithEmptyCarriageList_DoesNotSetTransport() {
        TransportType transportType = new TransportType();
        // getCarriage() returns empty list by default
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNull(keBRDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithValidCarriageButNullTransportStage_DoesNotAddLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertTrue(keBRDetailsType.getTransport().getLeg().isEmpty());
    }

    @Test
    void testPopulateTransport_WithValidCarriageButEmptyTransportStage_DoesNotAddLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertTrue(keBRDetailsType.getTransport().getLeg().isEmpty());
    }

    @Test
    void testPopulateTransport_WithValidCarriageAndMainCarriageStage_AddsLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNotNull(keBRDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateTransport_WithValidCarriageAndPreCarriageStage_AddsLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("PreCarriage");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNotNull(keBRDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateTransport_WithValidCarriageAndOnCarriageStage_AddsLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("OnCarriage");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNotNull(keBRDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateTransport_WithUnknownTransportStage_DoesNotAddLeg() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("UnknownStage");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertTrue(keBRDetailsType.getTransport().getLeg().isEmpty());
    }

    @Test
    void testPopulateTransport_WithMultipleCarriages_AddsMultipleLegs() {
        TransportType transportType = new TransportType();
        
        CarriageType carriageType1 = new CarriageType();
        carriageType1.setTransportStage("MainCarriage");
        carriageType1.setSequenceNo("1");
        
        CarriageType carriageType2 = new CarriageType();
        carriageType2.setTransportStage("PreCarriage");
        carriageType2.setSequenceNo("2");
        
        transportType.getCarriage().add(carriageType1);
        transportType.getCarriage().add(carriageType2);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(2, keBRDetailsType.getTransport().getLeg().size());
    }

    @Test
    void testPopulateTransport_WithSequenceNumber_SetsSequenceNumber() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("123");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals("123", keBRDetailsType.getTransport().getLeg().get(0).getSequenceNo());
    }

    @Test
    void testPopulateTransport_WithNullSequenceNumber_DoesNotSetSequenceNumber() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getSequenceNo());
    }

    @Test
    void testPopulateTransport_WithEmptySequenceNumber_DoesNotSetSequenceNumber() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getSequenceNo());
    }

    @Test
    void testPopulateTransport_WithServiceName_SetsServiceName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.getServiceName().add("Express Service");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals("Express Service", keBRDetailsType.getTransport().getLeg().get(0).getServiceName());
    }

    @Test
    void testPopulateTransport_WithEmptyServiceNameList_DoesNotSetServiceName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        // Empty list - no service names added
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getServiceName());
    }

    @Test
    void testPopulateTransport_WithNullServiceNameInList_DoesNotSetServiceName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.getServiceName().add(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getServiceName());
    }

    @Test
    void testPopulateTransport_WithEmptyServiceNameString_DoesNotSetServiceName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.getServiceName().add("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getServiceName());
    }

    @Test
    void testPopulateTransport_WithWhitespaceServiceName_DoesNotSetServiceName() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.getServiceName().add("   ");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getServiceName());
    }

    // Tests for getObject method

    @Test
    void testGetObject_WithNullObject_CreatesNewInstance() {
        PIBRDetailsType result = builder.getObject(PIBRDetailsType.class, null);

        assertNotNull(result);
    }

    @Test
    void testGetObject_WithExistingObject_ReturnsExistingObject() {
        PIBRDetailsType existing = new PIBRDetailsType();

        PIBRDetailsType result = builder.getObject(PIBRDetailsType.class, existing);

        assertSame(existing, result);
    }

    // Tests for populateMode method (tested via populateTransport)

    @Test
    void testPopulateMode_WithNullMode_DoesNotSetMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setMode(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithNullModeCode_DoesNotSetMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode(null);
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithEmptyModeCode_DoesNotSetMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithMaritimeTransport_SetsMaritimeTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("MaritimeTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.MARITIME_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithInlandWaterTransport_SetsInlandWaterTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("InlandWaterTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.INLAND_WATER_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailRoadTransport_SetsRailRoadTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("Rail-RoadTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.RAIL_ROAD_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailTransport_SetsRailTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("RailTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.RAIL_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailWaterTransport_SetsRailWaterTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("Rail-WaterTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.RAIL_WATER_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRoadTransport_SetsRoadTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("RoadTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.ROAD_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRoadWaterTransport_SetsRoadWaterTransportMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("Road-WaterTransport");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.ROAD_WATER_TRANSPORT, 
                keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithUnknownModeValue_DoesNotSetMode() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType mode = new StringAttributeCodeType();
        mode.setCode("UnknownTransportMode");
        carriageType.setMode(mode);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMode());
    }

    // Tests for populateMeans method

    @Test
    void testPopulateMeans_WithNullMeans_DoesNotSetMeans() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setMeans(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithNullMeansCode_DoesNotSetMeans() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode(null);
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithEmptyMeansCode_DoesNotSetMeans() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithBarge_SetsMeansToBarge() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("Barge");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.BARGE, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithContainerShip_SetsMeansToContainerShip() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("ContainerShip");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.CONTAINER_SHIP, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithOceanVessel_SetsMeansToOceanVessel() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("OceanVessel");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.OCEAN_VESSEL, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithShip_SetsMeansToShip() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("Ship");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.SHIP, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRail_SetsMeansToRail() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("Rail");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.RAIL, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRoad_SetsMeansToRoad() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("Road");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.ROAD, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithFeederVessel_SetsMeansToFeederVessel() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("FeederVessel");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.FEEDER_VESSEL, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithBulkCarrier_SetsMeansToBulkCarrier() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("BulkCarrier");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.BULK_CARRIER, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRailOrRoad_SetsMeansToRailOrRoad() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("RailOrRoad");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertEquals(TransportMeansTypeValues.RAIL_OR_ROAD, 
                keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithUnknownMeansValue_DoesNotSetMeans() {
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        StringAttributeCodeType means = new StringAttributeCodeType();
        means.setCode("UnknownMeansType");
        carriageType.setMeans(means);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        builder.populateTransport(keBRDetailsType, bkHarmDetailsType, bookingVO);

        assertNotNull(keBRDetailsType.getTransport());
        assertEquals(1, keBRDetailsType.getTransport().getLeg().size());
        assertNull(keBRDetailsType.getTransport().getLeg().get(0).getMeans());
    }
}
