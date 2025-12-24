package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link TransportDetail}.
 * Covers constructor, builder, field assignment, and edge cases.
 */
class TransportDetailTest {

    @Test
    @DisplayName("AllArgsConstructor and field assignment")
    void testAllArgsConstructor() {
        Location origin = createLocation("Origin");
        Location receipt = createLocation("Receipt");
        Location pol = createLocation("POL");
        Location pod = createLocation("POD");
        Location delivery = createLocation("Delivery");
        TransportDetail td = new TransportDetail(
            MoveType.DoorToDoor,
            origin,
            receipt,
            pol,
            pod,
            delivery,
            "VesselName",
            "IMO1234567",
            "VY123",
            "SCAC1"
        );
        assertEquals(MoveType.DoorToDoor, td.getMoveType());
        assertEquals(origin, td.getOriginOfGoods());
        assertEquals(receipt, td.getPlaceOfReceipt());
        assertEquals(pol, td.getPortOfLoading());
        assertEquals(pod, td.getPortOfDischarge());
        assertEquals(delivery, td.getPlaceOfCarrierDelivery());
        assertEquals("VesselName", td.getVessel());
        assertEquals("IMO1234567", td.getImoNumber());
        assertEquals("VY123", td.getVoyageNumber());
        assertEquals("SCAC1", td.getCarrierSCAC());
    }

    @Test
    @DisplayName("NoArgsConstructor and setters")
    void testNoArgsConstructorAndSetters() {
        TransportDetail td = new TransportDetail();
        td.setMoveType(MoveType.PortToPort);
        td.setOriginOfGoods(createLocation("Origin"));
        td.setPlaceOfReceipt(createLocation("Receipt"));
        td.setPortOfLoading(createLocation("POL"));
        td.setPortOfDischarge(createLocation("POD"));
        td.setPlaceOfCarrierDelivery(createLocation("Delivery"));
        td.setVessel("VesselName");
        td.setImoNumber("IMO7654321");
        td.setVoyageNumber("VY321");
        td.setCarrierSCAC("SCAC2");
        assertEquals(MoveType.PortToPort, td.getMoveType());
        assertEquals("VesselName", td.getVessel());
        assertEquals("IMO7654321", td.getImoNumber());
        assertEquals("VY321", td.getVoyageNumber());
        assertEquals("SCAC2", td.getCarrierSCAC());
    }

    @Test
    @DisplayName("Builder pattern creates correct object")
    void testBuilderPattern() {
        TransportDetail td = TransportDetail.builder()
            .moveType(MoveType.DoorToPort)
                .originOfGoods(createLocation("Origin"))
                .placeOfReceipt(createLocation("Receipt"))
                .portOfLoading(createLocation("POL"))
                .portOfDischarge(createLocation("POD"))
                .placeOfCarrierDelivery(createLocation("Delivery"))
                .vessel("VesselX")
                .imoNumber("IMO0000001")
                .voyageNumber("VY0001")
                .carrierSCAC("SCAC3")
                .build();
        assertEquals(MoveType.DoorToPort, td.getMoveType());
        assertEquals("VesselX", td.getVessel());
        assertEquals("IMO0000001", td.getImoNumber());
        assertEquals("VY0001", td.getVoyageNumber());
        assertEquals("SCAC3", td.getCarrierSCAC());
    }

    @ParameterizedTest
    @EnumSource(MoveType.class)
    @DisplayName("All MoveType enum values are assignable")
    void testAllMoveTypeEnumValues(MoveType moveType) {
        TransportDetail td = new TransportDetail();
        td.setMoveType(moveType);
        assertEquals(moveType, td.getMoveType());
    }

    @Test
    @DisplayName("Null and empty string handling")
    void testNullAndEmptyFields() {
        TransportDetail td = new TransportDetail();
        td.setVessel(null);
        td.setImoNumber("");
        td.setVoyageNumber(null);
        td.setCarrierSCAC("");
        assertNull(td.getVessel());
        assertEquals("", td.getImoNumber());
        assertNull(td.getVoyageNumber());
        assertEquals("", td.getCarrierSCAC());
    }

    @Test
    @DisplayName("Equals, hashCode, toString contract")
    void testObjectMethods() {
        TransportDetail td1 = TransportDetail.builder()
            .moveType(MoveType.DoorToDoor)
                .vessel("VesselA")
                .imoNumber("IMO1")
                .voyageNumber("VY1")
                .carrierSCAC("SCAC1")
                .build();
        TransportDetail td2 = TransportDetail.builder()
            .moveType(MoveType.DoorToDoor)
                .vessel("VesselA")
                .imoNumber("IMO1")
                .voyageNumber("VY1")
                .carrierSCAC("SCAC1")
                .build();
        assertEquals(td1, td2);
        assertEquals(td1.hashCode(), td2.hashCode());
        assertTrue(td1.toString().contains("VesselA"));
        assertTrue(td1.toString().contains("DoorToDoor"));
    }

    private Location createLocation(String name) {
        Location loc = new Location();
        loc.setLocationName(name);
        return loc;
    }
}
