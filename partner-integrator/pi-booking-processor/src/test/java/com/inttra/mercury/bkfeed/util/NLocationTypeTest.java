package com.inttra.mercury.bkfeed.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.exception.EException;

class NLocationTypeTest {

    @BeforeEach
    void setUp() {
        // Ensure all XML codes are reset before each test
        for (NLocationType locationType : NLocationType.values()) {
            locationType.setXMLCode(null);
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        for (NLocationType locationType : NLocationType.values()) {
            locationType.setXMLCode(null);
        }
    }

    @Test
    void testEnumValues() {
        NLocationType[] values = NLocationType.values();
        assertEquals(14, values.length);
        
        assertEquals(NLocationType.AmsFirstUsPortVisitedAms, values[0]);
        assertEquals(NLocationType.TransportStageStartLocation, values[1]);
        assertEquals(NLocationType.PaymentLocation, values[2]);
        assertEquals(NLocationType.BookingOffice, values[3]);
        assertEquals(NLocationType.AmsLastForeignNonUsPortVisitedAms, values[4]);
        assertEquals(NLocationType.PlaceOfDelivery, values[5]);
        assertEquals(NLocationType.RequestedTransshipmentPort, values[6]);
        assertEquals(NLocationType.AmsForeignPlacePortOfAcceptancePortAms, values[7]);
        assertEquals(NLocationType.ProhibitedTransshipmentPort, values[8]);
        assertEquals(NLocationType.TransportStageEndLocation, values[9]);
        assertEquals(NLocationType.PlaceOfReceipt, values[10]);
        assertEquals(NLocationType.FinalPortofAMSDocumentation, values[11]);
        assertEquals(NLocationType.OriginOfGoods, values[12]);
        assertEquals(NLocationType.PlaceOfIssue, values[13]);
    }

    @Test
    void testGetCode() {
        assertEquals(8, NLocationType.AmsFirstUsPortVisitedAms.getCode());
        assertEquals(10, NLocationType.TransportStageStartLocation.getCode());
        assertEquals(12, NLocationType.PaymentLocation.getCode());
        assertEquals(6, NLocationType.BookingOffice.getCode());
        assertEquals(9, NLocationType.AmsLastForeignNonUsPortVisitedAms.getCode());
        assertEquals(2, NLocationType.PlaceOfDelivery.getCode());
        assertEquals(5, NLocationType.RequestedTransshipmentPort.getCode());
        assertEquals(7, NLocationType.AmsForeignPlacePortOfAcceptancePortAms.getCode());
        assertEquals(3, NLocationType.ProhibitedTransshipmentPort.getCode());
        assertEquals(11, NLocationType.TransportStageEndLocation.getCode());
        assertEquals(1, NLocationType.PlaceOfReceipt.getCode());
        assertEquals(13, NLocationType.FinalPortofAMSDocumentation.getCode());
        assertEquals(14, NLocationType.OriginOfGoods.getCode());
        assertEquals(15, NLocationType.PlaceOfIssue.getCode());
    }

    @Test
    void testGetName() {
        assertEquals("AmsFirstUsPortVisitedAms", NLocationType.AmsFirstUsPortVisitedAms.getName());
        assertEquals("TransportStageStartLocation", NLocationType.TransportStageStartLocation.getName());
        assertEquals("PaymentLocation", NLocationType.PaymentLocation.getName());
        assertEquals("BookingOffice", NLocationType.BookingOffice.getName());
        assertEquals("PlaceOfReceipt", NLocationType.PlaceOfReceipt.getName());
        assertEquals("PlaceOfDelivery", NLocationType.PlaceOfDelivery.getName());
        assertEquals("OriginOfGoods", NLocationType.OriginOfGoods.getName());
        assertEquals("PlaceOfIssue", NLocationType.PlaceOfIssue.getName());
    }

    @Test
    void testResolveWithValidCode() {
        assertEquals(NLocationType.AmsFirstUsPortVisitedAms, NLocationType.resolve(8));
        assertEquals(NLocationType.TransportStageStartLocation, NLocationType.resolve(10));
        assertEquals(NLocationType.PaymentLocation, NLocationType.resolve(12));
        assertEquals(NLocationType.BookingOffice, NLocationType.resolve(6));
        assertEquals(NLocationType.PlaceOfReceipt, NLocationType.resolve(1));
        assertEquals(NLocationType.PlaceOfDelivery, NLocationType.resolve(2));
        assertEquals(NLocationType.ProhibitedTransshipmentPort, NLocationType.resolve(3));
        assertEquals(NLocationType.RequestedTransshipmentPort, NLocationType.resolve(5));
        assertEquals(NLocationType.AmsForeignPlacePortOfAcceptancePortAms, NLocationType.resolve(7));
        assertEquals(NLocationType.AmsLastForeignNonUsPortVisitedAms, NLocationType.resolve(9));
        assertEquals(NLocationType.TransportStageEndLocation, NLocationType.resolve(11));
        assertEquals(NLocationType.FinalPortofAMSDocumentation, NLocationType.resolve(13));
        assertEquals(NLocationType.OriginOfGoods, NLocationType.resolve(14));
        assertEquals(NLocationType.PlaceOfIssue, NLocationType.resolve(15));
    }

    @Test
    void testResolveWithNullCode() {
        assertNull(NLocationType.resolve((Integer) null));
    }

    @Test
    void testResolveWithInvalidCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NLocationType.resolve(999);
        });
        assertTrue(exception.getMessage().contains("NLocationType : Invalid Code:999"));
    }

    @Test
    void testResolveByNameWithValidName() throws EException {
        assertEquals(NLocationType.AmsFirstUsPortVisitedAms, NLocationType.resolve("AmsFirstUsPortVisitedAms"));
        assertEquals(NLocationType.TransportStageStartLocation, NLocationType.resolve("TransportStageStartLocation"));
        assertEquals(NLocationType.PaymentLocation, NLocationType.resolve("PaymentLocation"));
        assertEquals(NLocationType.BookingOffice, NLocationType.resolve("BookingOffice"));
        assertEquals(NLocationType.PlaceOfReceipt, NLocationType.resolve("PlaceOfReceipt"));
        assertEquals(NLocationType.PlaceOfDelivery, NLocationType.resolve("PlaceOfDelivery"));
    }

    @Test
    void testResolveByNameWithNullName() throws EException {
        assertNull(NLocationType.resolve((String) null));
    }

    @Test
    void testResolveByNameWithInvalidName() {
        EException exception = assertThrows(EException.class, () -> {
            NLocationType.resolve("InvalidName");
        });
        assertTrue(exception.getMessage().contains("Unable to resolve NLocationType InvalidName"));
    }

    @Test
    void testGetDescriptionReturnsNull() {
        // Since setDescription is private and never called, description should be null
        assertNull(NLocationType.AmsFirstUsPortVisitedAms.getDescription());
        assertNull(NLocationType.PlaceOfReceipt.getDescription());
        assertNull(NLocationType.PlaceOfDelivery.getDescription());
    }

    @Test
    void testGetEdifactCodeReturnsNull() {
        // Since setEdifactCode is private and never called, edifactCode should be null
        assertNull(NLocationType.AmsFirstUsPortVisitedAms.getEdifactCode());
        assertNull(NLocationType.PlaceOfReceipt.getEdifactCode());
        assertNull(NLocationType.PlaceOfDelivery.getEdifactCode());
    }

    @Test
    void testResolveEdifactCodeWithNull() {
        assertNull(NLocationType.resolveEdifactCode(null));
    }

    @Test
    void testResolveEdifactCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getEdifactCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NLocationType.resolveEdifactCode("SOMECODE");
        });
    }

    @Test
    void testGetXMLCodeReturnsNull() {
        // Since setXMLCode is never called, xmlCode should be null
        assertNull(NLocationType.AmsFirstUsPortVisitedAms.getXMLCode());
        assertNull(NLocationType.PlaceOfReceipt.getXMLCode());
        assertNull(NLocationType.PlaceOfDelivery.getXMLCode());
    }

    @Test
    void testSetXMLCode() {
        // Test that setXMLCode works correctly
        NLocationType.PlaceOfReceipt.setXMLCode("POR");
        assertEquals("POR", NLocationType.PlaceOfReceipt.getXMLCode());
    }

    @Test
    void testResolveXMLCodeWithNull() {
        assertNull(NLocationType.resolveXMLCode(null));
    }

    @Test
    void testResolveXMLCodeWithNonNullThrowsNPE() {
        // The method has a bug - it calls .equals() on null getXMLCode() values
        // This test verifies the actual behavior (NPE) rather than expected behavior
        assertThrows(NullPointerException.class, () -> {
            NLocationType.resolveXMLCode("SOMEXMLCODE");
        });
    }

    @Test
    void testResolveXMLCodeWithMatchingCode() {
        // Set XML codes for ALL enum values to avoid NPE during iteration
        NLocationType.AmsFirstUsPortVisitedAms.setXMLCode("AMS1");
        NLocationType.TransportStageStartLocation.setXMLCode("TSSL");
        NLocationType.PaymentLocation.setXMLCode("PL");
        NLocationType.BookingOffice.setXMLCode("BO");
        NLocationType.AmsLastForeignNonUsPortVisitedAms.setXMLCode("AMS2");
        NLocationType.PlaceOfDelivery.setXMLCode("POD");
        NLocationType.RequestedTransshipmentPort.setXMLCode("RTP");
        NLocationType.AmsForeignPlacePortOfAcceptancePortAms.setXMLCode("AMS3");
        NLocationType.ProhibitedTransshipmentPort.setXMLCode("PTP");
        NLocationType.TransportStageEndLocation.setXMLCode("TSEL");
        NLocationType.PlaceOfReceipt.setXMLCode("POR");
        NLocationType.FinalPortofAMSDocumentation.setXMLCode("FPAMS");
        NLocationType.OriginOfGoods.setXMLCode("OOG");
        NLocationType.PlaceOfIssue.setXMLCode("POI");
        
        assertEquals(NLocationType.PlaceOfReceipt, NLocationType.resolveXMLCode("POR"));
        assertEquals(NLocationType.PlaceOfDelivery, NLocationType.resolveXMLCode("POD"));
        assertEquals(NLocationType.BookingOffice, NLocationType.resolveXMLCode("BO"));
    }

    @Test
    void testValueOfMethod() {
        // Test enum valueOf method
        assertEquals(NLocationType.AmsFirstUsPortVisitedAms, NLocationType.valueOf("AmsFirstUsPortVisitedAms"));
        assertEquals(NLocationType.PlaceOfReceipt, NLocationType.valueOf("PlaceOfReceipt"));
        assertEquals(NLocationType.PlaceOfDelivery, NLocationType.valueOf("PlaceOfDelivery"));
        assertEquals(NLocationType.BookingOffice, NLocationType.valueOf("BookingOffice"));
    }

    @Test
    void testValueOfWithInvalidName() {
        assertThrows(IllegalArgumentException.class, () -> {
            NLocationType.valueOf("InvalidValue");
        });
    }

    @Test
    void testAllEnumConstantsHaveUniqueCode() {
        NLocationType[] values = NLocationType.values();
        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                assertNotEquals(values[i].getCode(), values[j].getCode(),
                        "Duplicate code found: " + values[i].getName() + " and " + values[j].getName());
            }
        }
    }

    @Test
    void testResolveWithZeroCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NLocationType.resolve(0);
        });
        assertTrue(exception.getMessage().contains("NLocationType : Invalid Code:0"));
    }

    @Test
    void testResolveWithNegativeCode() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            NLocationType.resolve(-1);
        });
        assertTrue(exception.getMessage().contains("NLocationType : Invalid Code:-1"));
    }
}
