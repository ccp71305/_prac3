package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;

/**
 * Unit tests for CBKCustomerDetailsBuilder to achieve full Sonar coverage.
 * Tests getObject static method and populateReferences protected method.
 */
class CBKCustomerDetailsBuilderTest {

    private TestCBKCustomerDetailsBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new TestCBKCustomerDetailsBuilder();
    }

    // ==================== getObject Tests ====================

    @Test
    void testGetObject_WithNullObject_CreatesNewInstance() {
        PIBRHdrReferencesType result = CBKCustomerDetailsBuilder.getObject(PIBRHdrReferencesType.class, null);
        
        assertNotNull(result);
        assertInstanceOf(PIBRHdrReferencesType.class, result);
    }

    @Test
    void testGetObject_WithExistingObject_ReturnsSameObject() {
        PIBRHdrReferencesType existing = new PIBRHdrReferencesType();
        existing.getReference().add(new PIBRHdrReferenceType());
        
        PIBRHdrReferencesType result = CBKCustomerDetailsBuilder.getObject(PIBRHdrReferencesType.class, existing);
        
        assertSame(existing, result);
        assertEquals(1, result.getReference().size());
    }

    @Test
    void testGetObject_WithAbstractClass_ReturnsNullOnInstantiationError() {
        AbstractTestClass result = CBKCustomerDetailsBuilder.getObject(AbstractTestClass.class, null);
        
        assertNull(result);
    }

    @Test
    void testGetObject_WithClassWithoutDefaultConstructor_ReturnsNullOnInstantiationError() {
        ClassWithoutDefaultConstructor result = CBKCustomerDetailsBuilder.getObject(ClassWithoutDefaultConstructor.class, null);
        
        assertNull(result);
    }

    // ==================== populateReferences Tests ====================

    @Test
    void testPopulateReferences_WithNullReferences_OnlyAddsInttraReference() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        detailsType.setReferences(null);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA123456");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals(PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER, 
                     piBRDetailsType.getReferences().getReference().get(0).getType());
        assertEquals("INTTRA123456", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    @Test
    void testPopulateReferences_WithEmptyReferenceList_OnlyAddsInttraReference() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA789012");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals("INTTRA789012", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    @Test
    void testPopulateReferences_WithValidReferences_AddsAllReferences() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType1 = new ReferenceType();
        refType1.setType("BOOKING_REF");
        refType1.setValue("BK123");
        referencesType.getReference().add(refType1);
        
        ReferenceType refType2 = new ReferenceType();
        refType2.setType("PO_NUMBER");
        refType2.setValue("PO456");
        referencesType.getReference().add(refType2);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA999");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        // Should have 2 from getDetailsReferenceTypes + 1 Inttra reference
        assertEquals(3, piBRDetailsType.getReferences().getReference().size());
        
        // Verify Inttra reference is added
        boolean foundInttraRef = piBRDetailsType.getReferences().getReference().stream()
            .anyMatch(ref -> ref.getType() == PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER 
                          && "INTTRA999".equals(ref.getValue()));
        assertTrue(foundInttraRef);
    }

    @Test
    void testPopulateReferences_WithNullInttraReference_DoesNotAddInttraReference() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType = new ReferenceType();
        refType.setType("BOOKING_REF");
        refType.setValue("BK789");
        referencesType.getReference().add(refType);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference(null);

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        // Should only have references from getDetailsReferenceTypes, no Inttra reference
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals("BK789", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    @Test
    void testPopulateReferences_WithEmptyInttraReference_DoesNotAddInttraReference() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType = new ReferenceType();
        refType.setType("BOOKING_REF");
        refType.setValue("BK456");
        referencesType.getReference().add(refType);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
    }

    @Test
    void testPopulateReferences_WithWhitespaceInttraReference_DoesNotAddInttraReference() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType = new ReferenceType();
        refType.setType("BOOKING_REF");
        refType.setValue("BK111");
        referencesType.getReference().add(refType);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("   ");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
    }

    @Test
    void testPopulateReferences_WithGetDetailsReferenceTypesReturningNull_OnlyAddsInttraReference() {
        TestCBKCustomerDetailsBuilder customBuilder = new TestCBKCustomerDetailsBuilder() {
            @Override
            protected List<PIBRHdrReferenceType> getDetailsReferenceTypes(ReferencesType bkHarmReferencesType) {
                return null;
            }
        };
        
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType = new ReferenceType();
        refType.setType("BOOKING_REF");
        refType.setValue("BK333");
        referencesType.getReference().add(refType);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA555");

        customBuilder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals("INTTRA555", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    @Test
    void testPopulateReferences_WithGetDetailsReferenceTypesReturningEmptyList_OnlyAddsInttraReference() {
        TestCBKCustomerDetailsBuilder customBuilder = new TestCBKCustomerDetailsBuilder() {
            @Override
            protected List<PIBRHdrReferenceType> getDetailsReferenceTypes(ReferencesType bkHarmReferencesType) {
                return new ArrayList<>();
            }
        };
        
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType refType = new ReferenceType();
        refType.setType("BOOKING_REF");
        refType.setValue("BK444");
        referencesType.getReference().add(refType);
        
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA666");

        customBuilder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals("INTTRA666", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    @Test
    void testPopulateReferences_WithNoReferencesAndNoInttraReference_DoesNotSetReferences() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        detailsType.setReferences(null);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference(null);

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNull(piBRDetailsType.getReferences());
    }

    @Test
    void testPopulateReferences_WithOnlyEmptyReferencesAndNoInttraReference_DoesNotSetReferences() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        ReferencesType referencesType = new ReferencesType();
        detailsType.setReferences(referencesType);
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNull(piBRDetailsType.getReferences());
    }

    @Test
    void testPopulateReferences_WithInttraReferenceOnly_CreatesNewReferencesType() {
        PIBRDetailsType piBRDetailsType = new PIBRDetailsType();
        DetailsType detailsType = new DetailsType();
        // No references set on detailsType
        
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setInttraReference("INTTRA777");

        builder.populateReferences(piBRDetailsType, detailsType, bookingVO);

        assertNotNull(piBRDetailsType.getReferences());
        assertEquals(1, piBRDetailsType.getReferences().getReference().size());
        assertEquals(PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER, 
                     piBRDetailsType.getReferences().getReference().get(0).getType());
        assertEquals("INTTRA777", piBRDetailsType.getReferences().getReference().get(0).getValue());
    }

    // ========== Test helper classes ==========

    /**
     * Concrete implementation of CBKCustomerDetailsBuilder for testing purposes
     */
    private static class TestCBKCustomerDetailsBuilder extends CBKCustomerDetailsBuilder {
        
        @Override
        protected List<PIBRHdrReferenceType> getDetailsReferenceTypes(ReferencesType bkHarmReferencesType) {
            // Simple test implementation that converts references
            if (bkHarmReferencesType == null || bkHarmReferencesType.getReference() == null || 
                bkHarmReferencesType.getReference().isEmpty()) {
                return null;
            }
            
            List<PIBRHdrReferenceType> result = new ArrayList<>();
            for (ReferenceType refType : bkHarmReferencesType.getReference()) {
                PIBRHdrReferenceType piRef = new PIBRHdrReferenceType();
                piRef.setValue(refType.getValue());
                // Map type string to enum - simplified for testing
                piRef.setType(PIBRHdrReferenceTypeValues.BOOKING_NUMBER);
                result.add(piRef);
            }
            return result;
        }

        @Override
        protected void populateParties(PIBRDetailsType keBRDetailsType, DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
            // Not tested in this class
        }

        @Override
        protected void populateCargo(PIBRDetailsType keBRDetailsType, DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
            // Not tested in this class
        }

        @Override
        protected void populateEquipments(PIBRDetailsType keBRDetailsType, DetailsType bkHarmDetailsType, CBookingVO bookingVO) {
            // Not tested in this class
        }
    }

    /**
     * Abstract class for testing getObject with classes that cannot be instantiated
     */
    private static abstract class AbstractTestClass {
        public abstract void testMethod();
    }

    /**
     * Class without default constructor for testing getObject error handling
     */
    private static class ClassWithoutDefaultConstructor {
        private final String value;
        
        public ClassWithoutDefaultConstructor(String value) {
            this.value = value;
        }
    }
}
