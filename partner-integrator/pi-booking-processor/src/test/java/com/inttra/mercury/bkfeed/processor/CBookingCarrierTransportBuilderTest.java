package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.CarriageType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.TransportType;
import com.inttra.mercury.common.schema.bkws.core.v1.VesselType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;

/**
 * Unit tests for CBookingCarrierTransportBuilder class
 * Tests all methods via the public populateTransport method to achieve full Sonar coverage
 */
class CBookingCarrierTransportBuilderTest {

    // Tests for populateTransport method

    @Test
    void testPopulateTransport_WithNullTransport_DoesNotSetTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        bkHarmDetailsType.setTransport(null);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithNullCarriage_DoesNotSetTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithEmptyCarriage_DoesNotSetTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport());
    }

    @Test
    void testPopulateTransport_WithValidCarriage_SetsTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
    }

    // Tests for populateLeg and populateTransportStage methods

    @Test
    void testPopulateLeg_WithMainCarriageStage_SetsMainCarriage() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertEquals(TransportStageTypeValues.MAIN_CARRIAGE, piBCDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateLeg_WithPreCarriageStage_SetsPreCarriage() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("PreCarriage");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertEquals(TransportStageTypeValues.PRE_CARRIAGE, piBCDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateLeg_WithOnCarriageStage_SetsOnCarriage() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("OnCarriage");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertEquals(TransportStageTypeValues.ON_CARRIAGE, piBCDetailsType.getTransport().getLeg().get(0).getTransportStage());
    }

    @Test
    void testPopulateLeg_WithUnknownTransportStage_DoesNotSetStage() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("UnknownStage");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        // When transport stage is unknown, leg is not added (null check on transportStage)
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(0, piBCDetailsType.getTransport().getLeg().size());
    }

    @Test
    void testPopulateLeg_WithNullTransportStage_DoesNotAddLeg() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage(null);
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(0, piBCDetailsType.getTransport().getLeg().size());
    }

    @Test
    void testPopulateLeg_WithEmptyTransportStage_DoesNotAddLeg() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("");
        carriageType.setSequenceNo("1");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(0, piBCDetailsType.getTransport().getLeg().size());
    }

    @Test
    void testPopulateLeg_WithNullSequenceNo_DoesNotAddLeg() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(0, piBCDetailsType.getTransport().getLeg().size());
    }

    @Test
    void testPopulateLeg_WithEmptySequenceNo_DoesNotAddLeg() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(0, piBCDetailsType.getTransport().getLeg().size());
    }

    // Tests for populateCarrierSCAC method

    @Test
    void testPopulateCarrierSCAC_WithValidSCAC_SetsSCAC() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setCarrierSCAC("MAEU");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertEquals("MAEU", piBCDetailsType.getTransport().getLeg().get(0).getCarrierSCAC());
    }

    @Test
    void testPopulateCarrierSCAC_WithNullSCAC_DoesNotSetSCAC() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setCarrierSCAC(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getCarrierSCAC());
    }

    @Test
    void testPopulateCarrierSCAC_WithEmptySCAC_DoesNotSetSCAC() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setCarrierSCAC("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getCarrierSCAC());
    }

    // Tests for populateMode method

    @Test
    void testPopulateMode_WithMaritimeTransport_SetsMaritimeTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("MaritimeTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport());
        assertEquals(1, piBCDetailsType.getTransport().getLeg().size());
        assertEquals(TransportModeTypeValues.MARITIME_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithInlandWaterTransport_SetsInlandWaterTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("InlandWaterTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.INLAND_WATER_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailRoadTransport_SetsRailRoadTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("Rail-RoadTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.RAIL_ROAD_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailTransport_SetsRailTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("RailTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.RAIL_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRailWaterTransport_SetsRailWaterTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("Rail-WaterTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.RAIL_WATER_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRoadTransport_SetsRoadTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("RoadTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.ROAD_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithRoadWaterTransport_SetsRoadWaterTransport() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("Road-WaterTransport");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportModeTypeValues.ROAD_WATER_TRANSPORT, piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithNullMode_DoesNotSetMode() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setMode(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithNullModeCode_DoesNotSetMode() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode(null);
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    @Test
    void testPopulateMode_WithUnknownModeCode_DoesNotSetMode() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType modeType = new StringAttributeCodeType();
        modeType.setCode("UnknownMode");
        carriageType.setMode(modeType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMode());
    }

    // Tests for populateMeans method

    @Test
    void testPopulateMeans_WithBarge_SetsBarge() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("Barge");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.BARGE, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithContainerShip_SetsContainerShip() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("ContainerShip");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.CONTAINER_SHIP, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithOceanVessel_SetsOceanVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("OceanVessel");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.OCEAN_VESSEL, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithShip_SetsShip() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("Ship");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.SHIP, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRail_SetsRail() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("Rail");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.RAIL, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRoad_SetsRoad() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("Road");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.ROAD, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithFeederVessel_SetsFeederVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("FeederVessel");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.FEEDER_VESSEL, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithRailOrRoad_SetsRailOrRoad() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("RailOrRoad");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.RAIL_OR_ROAD, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithBulkCarrier_SetsBulkCarrier() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("BulkCarrier");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals(TransportMeansTypeValues.BULK_CARRIER, piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithNullMeans_DoesNotSetMeans() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setMeans(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithNullMeansCode_DoesNotSetMeans() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode(null);
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    @Test
    void testPopulateMeans_WithUnknownMeansCode_DoesNotSetMeans() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        StringAttributeCodeType meansType = new StringAttributeCodeType();
        meansType.setCode("UnknownMeans");
        carriageType.setMeans(meansType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getMeans());
    }

    // Tests for populateVessel, populateVesselName, populateLloydsCode, populateVesselFlagCountryCode

    @Test
    void testPopulateVessel_WithCompleteVesselDetails_SetsVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        VesselType vesselType = new VesselType();
        vesselType.setVesselName("MAERSK SEALAND");
        vesselType.setLloydsCode("9876543");
        
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("ISO");
        countryCode.setValue("DK");
        countryType.getCode().add(countryCode);
        vesselType.setCountry(countryType);
        
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
        assertEquals("MAERSK SEALAND", piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselName());
        assertEquals("9876543", piBCDetailsType.getTransport().getLeg().get(0).getVessel().getLloydsCode());
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselFlagCountryCode());
        assertEquals("DK", piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselFlagCountryCode().getValue());
        assertEquals(PICountryCodeTypeValues.ISO, piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselFlagCountryCode().getType());
    }

    @Test
    void testPopulateVessel_WithOnlyVesselName_SetsVesselNameOnly() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        VesselType vesselType = new VesselType();
        vesselType.setVesselName("MSC OSCAR");
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
        assertEquals("MSC OSCAR", piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselName());
    }

    @Test
    void testPopulateVessel_WithNullVessel_DoesNotSetVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setVessel(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
    }

    @Test
    void testPopulateVessel_WithNullVesselName_DoesNotSetVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        VesselType vesselType = new VesselType();
        vesselType.setVesselName(null);
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
    }

    @Test
    void testPopulateVessel_WithEmptyVesselName_DoesNotSetVessel() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        VesselType vesselType = new VesselType();
        vesselType.setVesselName("");
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
    }

    @Test
    void testPopulateVesselFlagCountryCode_WithNonISOCountryCode_DoesNotSetType() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        VesselType vesselType = new VesselType();
        vesselType.setVesselName("TEST VESSEL");
        CountryType countryType = new CountryType();
        StringAttributeTypeType countryCode = new StringAttributeTypeType();
        countryCode.setType("UNKNOWN");
        countryCode.setValue("XX");
        countryType.getCode().add(countryCode);
        vesselType.setCountry(countryType);
        
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselFlagCountryCode().getType());
    }

    @Test
    void testPopulateVesselFlagCountryCode_WithNullCountry_DoesNotSetCountryCode() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        
        VesselType vesselType = new VesselType();
        vesselType.setVesselName("TEST VESSEL");
        vesselType.setCountry(null);
        
        carriageType.setVessel(vesselType);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNotNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel());
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getVessel().getVesselFlagCountryCode());
    }

    // Tests for populateConveyanceNumber

    @Test
    void testPopulateConveyanceNumber_WithValidNumber_SetsConveyanceNumber() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setConveyanceNumber("ABC123");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertEquals("ABC123", piBCDetailsType.getTransport().getLeg().get(0).getConveyanceNumber());
    }

    @Test
    void testPopulateConveyanceNumber_WithNullNumber_DoesNotSetConveyanceNumber() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setConveyanceNumber(null);
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getConveyanceNumber());
    }

    @Test
    void testPopulateConveyanceNumber_WithEmptyNumber_DoesNotSetConveyanceNumber() {
        // Arrange
        PIBCDetailsType piBCDetailsType = new PIBCDetailsType();
        DetailsType bkHarmDetailsType = new DetailsType();
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        
        TransportType transportType = new TransportType();
        CarriageType carriageType = new CarriageType();
        carriageType.setTransportStage("MainCarriage");
        carriageType.setSequenceNo("1");
        carriageType.setConveyanceNumber("");
        transportType.getCarriage().add(carriageType);
        bkHarmDetailsType.setTransport(transportType);

        // Act
        CBookingCarrierTransportBuilder.populateTransport(piBCDetailsType, bkHarmDetailsType, bookingVO);

        // Assert
        assertNull(piBCDetailsType.getTransport().getLeg().get(0).getConveyanceNumber());
    }
}
