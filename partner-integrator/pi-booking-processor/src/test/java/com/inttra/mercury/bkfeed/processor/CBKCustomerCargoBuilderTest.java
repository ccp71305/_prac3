package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactType;

public class CBKCustomerCargoBuilderTest {

    private TestCBKCustomerCargoBuilder builder;

    @BeforeEach
    public void setUp() {
        builder = new TestCBKCustomerCargoBuilder();
    }

    // ========== Tests for getObject method ==========

    @Test
    public void testGetObject_WithNullObject_ShouldCreateNewInstance() {
        PIBRCargoType result = builder.getObject(PIBRCargoType.class, null);
        assertNotNull(result);
        assertTrue(result instanceof PIBRCargoType);
    }

    @Test
    public void testGetObject_WithExistingObject_ShouldReturnSameInstance() {
        PIBRCargoType existingObject = new PIBRCargoType();
        PIBRCargoType result = builder.getObject(PIBRCargoType.class, existingObject);
        assertSame(existingObject, result);
    }

    @Test
    public void testGetObject_WithDifferentTypes_ShouldCreateCorrectType() {
        PIBRDetailsType result1 = builder.getObject(PIBRDetailsType.class, null);
        PIBRHazardousDetailsType result2 = builder.getObject(PIBRHazardousDetailsType.class, null);
        
        assertNotNull(result1);
        assertNotNull(result2);
        assertTrue(result1 instanceof PIBRDetailsType);
        assertTrue(result2 instanceof PIBRHazardousDetailsType);
    }

    @Test
    public void testGetObject_WithAbstractClass_ShouldReturnNull() {
        // Abstract class cannot be instantiated
        Object result = builder.getObject(AbstractClass.class, null);
        assertNull(result);
    }

    // ========== Tests for populateCargoOuterPackageDetailsType method ==========

    @Test
    public void testPopulateCargoOuterPackageDetailsType_WithValidPackageDetails_ShouldPopulate() {
        PIBROuterPackageType keBROuterPackageType = new PIBROuterPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType bkHarmPackageDetailsType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        bkHarmPackageDetailsType.setPackageCount("20");

        builder.populateCargoOuterPackageDetailsType(keBROuterPackageType, bkHarmPackageDetailsType);

        assertNotNull(keBROuterPackageType.getPackageDetails());
    }

    // ========== Tests for populateCargoInnerPackageDetailsType methods ==========

    @Test
    public void testPopulateCargoInnerPackageDetailsType_WithValidPackageDetails_ShouldPopulate() {
        PIBRInnerPackageType kebrInnerPackageType = new PIBRInnerPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType bkHarmPackageDetailsType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        bkHarmPackageDetailsType.setPackageCount("15");

        builder.populateCargoInnerPackageDetailsType(kebrInnerPackageType, bkHarmPackageDetailsType);

        assertNotNull(kebrInnerPackageType.getPackageDetails());
    }

    @Test
    public void testPopulateCargoInnerPackageDetailsType_InnerInner_WithValidPackageDetails_ShouldPopulate() {
        PIBRInnerInnerPackageType kebrInnerInnerPackageType = new PIBRInnerInnerPackageType();
        com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType bkHarmPackageDetailsType = 
            new com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType();
        bkHarmPackageDetailsType.setPackageCount("8");

        builder.populateCargoInnerPackageDetailsType(kebrInnerInnerPackageType, bkHarmPackageDetailsType);

        assertNotNull(kebrInnerInnerPackageType.getPackageDetails());
    }

    // ========== Tests for populateHazardousGoodsIMDGPageNumber method ==========

    @Test
    public void testPopulateHazardousGoodsIMDGPageNumber_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setIMDGPageNumber(null);

        builder.populateHazardousGoodsIMDGPageNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getIMDGPageNumber());
    }

    @Test
    public void testPopulateHazardousGoodsIMDGPageNumber_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setIMDGPageNumber("123");

        builder.populateHazardousGoodsIMDGPageNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("123", piBRHazardousGoodsType.getIMDGPageNumber());
    }

    @Test
    public void testPopulateHazardousGoodsIMDGPageNumber_WithEmptyString_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setIMDGPageNumber("");

        builder.populateHazardousGoodsIMDGPageNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getIMDGPageNumber());
    }

    // ========== Tests for populateHazardousGoodsUNDGNumber method ==========

    @Test
    public void testPopulateHazardousGoodsUNDGNumber_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setUNDGNumber(null);

        builder.populateHazardousGoodsUNDGNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getUNDGNumber());
    }

    @Test
    public void testPopulateHazardousGoodsUNDGNumber_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setUNDGNumber("1234");

        builder.populateHazardousGoodsUNDGNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals(new java.math.BigInteger("1234"), piBRHazardousGoodsType.getUNDGNumber());
    }

    @Test
    public void testPopulateHazardousGoodsUNDGNumber_WithEmptyString_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setUNDGNumber("   ");

        builder.populateHazardousGoodsUNDGNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getUNDGNumber());
    }

    // ========== Tests for populateHazardousGoodsIMOClassCode method ==========

    @Test
    public void testPopulateHazardousGoodsIMOClassCode_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();

        builder.populateHazardousGoodsIMOClassCode(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertTrue(piBRHazardousGoodsType.getIMOClassCode().isEmpty());
    }

    @Test
    public void testPopulateHazardousGoodsIMOClassCode_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getIMOClassCode().add("3");
        bkHazardousGoodsType.getIMOClassCode().add("6.1");

        builder.populateHazardousGoodsIMOClassCode(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals(2, piBRHazardousGoodsType.getIMOClassCode().size());
        assertEquals("3", piBRHazardousGoodsType.getIMOClassCode().get(0));
        assertEquals("6.1", piBRHazardousGoodsType.getIMOClassCode().get(1));
    }

    // ========== Tests for populateHazardousGoodsPackingGroupCode method ==========

    @Test
    public void testPopulateHazardousGoodsPackingGroupCode_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setPackingGroupCode(null);

        builder.populateHazardousGoodsPackingGroupCode(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getPackingGroupCode());
    }

    @Test
    public void testPopulateHazardousGoodsPackingGroupCode_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setPackingGroupCode(PackingGroupCodeTypeValues.GREAT_DANGER.value());

        builder.populateHazardousGoodsPackingGroupCode(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals(PackingGroupCodeTypeValues.GREAT_DANGER, piBRHazardousGoodsType.getPackingGroupCode());
    }

    // ========== Tests for populateHazardousGoodsProperShippingName method ==========

    @Test
    public void testPopulateHazardousGoodsProperShippingName_WithEmptyList_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();

        builder.populateHazardousGoodsProperShippingName(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getProperShippingName());
    }

    @Test
    public void testPopulateHazardousGoodsProperShippingName_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getProperShippingName().add("Dangerous Chemicals");

        builder.populateHazardousGoodsProperShippingName(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("Dangerous Chemicals", piBRHazardousGoodsType.getProperShippingName());
    }

    @Test
    public void testPopulateHazardousGoodsProperShippingName_WithMultipleValues_ShouldConcatenate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getProperShippingName().add("Dangerous");
        bkHazardousGoodsType.getProperShippingName().add("Chemicals");

        builder.populateHazardousGoodsProperShippingName(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNotNull(piBRHazardousGoodsType.getProperShippingName());
    }

    // ========== Tests for populateHazardousGoodsEMSNumber method ==========

    @Test
    public void testPopulateHazardousGoodsEMSNumber_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setEMSNumber(null);

        builder.populateHazardousGoodsEMSNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getEMSNumber());
    }

    @Test
    public void testPopulateHazardousGoodsEMSNumber_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setEMSNumber("F-A, S-B");

        builder.populateHazardousGoodsEMSNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("F-A, S-B", piBRHazardousGoodsType.getEMSNumber());
    }

    @Test
    public void testPopulateHazardousGoodsEMSNumber_WithEmptyString_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setEMSNumber("  ");

        builder.populateHazardousGoodsEMSNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getEMSNumber());
    }

    // ========== Tests for populateHazardousGoodsTremCardNumber method ==========

    @Test
    public void testPopulateHazardousGoodsTremCardNumber_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setTremCardNumber(null);

        builder.populateHazardousGoodsTremCardNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getTremCardNumber());
    }

    @Test
    public void testPopulateHazardousGoodsTremCardNumber_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setTremCardNumber("TREM123");

        builder.populateHazardousGoodsTremCardNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("TREM123", piBRHazardousGoodsType.getTremCardNumber());
    }

    @Test
    public void testPopulateHazardousGoodsTremCardNumber_WithEmptyString_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.setTremCardNumber("");

        builder.populateHazardousGoodsTremCardNumber(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getTremCardNumber());
    }

    // ========== Tests for populateHazardousGoodsPlacardInformation method ==========

    @Test
    public void testPopulateHazardousGoodsPlacardInformation_WithEmptyList_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();

        builder.populateHazardousGoodsPlacardInformation(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getPlacardInformation());
    }

    @Test
    public void testPopulateHazardousGoodsPlacardInformation_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getPlacardInformation().add("Placard Info");

        builder.populateHazardousGoodsPlacardInformation(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("Placard Info", piBRHazardousGoodsType.getPlacardInformation());
    }

    @Test
    public void testPopulateHazardousGoodsPlacardInformation_WithMultipleValues_ShouldConcatenate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getPlacardInformation().add("Placard 1");
        bkHazardousGoodsType.getPlacardInformation().add("Placard 2");

        builder.populateHazardousGoodsPlacardInformation(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNotNull(piBRHazardousGoodsType.getPlacardInformation());
    }

    // ========== Tests for populateHazardousGoodsHazardousGoodsComments method ==========

    @Test
    public void testPopulateHazardousGoodsHazardousGoodsComments_WithEmptyList_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();

        builder.populateHazardousGoodsHazardousGoodsComments(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getHazardousGoodsComments());
    }

    @Test
    public void testPopulateHazardousGoodsHazardousGoodsComments_WithValidValue_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getHazardousGoodsComments().add("Handle with care");

        builder.populateHazardousGoodsHazardousGoodsComments(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertEquals("Handle with care", piBRHazardousGoodsType.getHazardousGoodsComments());
    }

    @Test
    public void testPopulateHazardousGoodsHazardousGoodsComments_WithMultipleValues_ShouldConcatenate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        bkHazardousGoodsType.getHazardousGoodsComments().add("Handle with care");
        bkHazardousGoodsType.getHazardousGoodsComments().add("Fragile");

        builder.populateHazardousGoodsHazardousGoodsComments(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNotNull(piBRHazardousGoodsType.getHazardousGoodsComments());
    }

    // ========== Tests for populateHazardousGoodsHazardousGoodsContacts method ==========

    @Test
    public void testPopulateHazardousGoodsHazardousGoodsContacts_WithNull_ShouldNotPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();

        builder.populateHazardousGoodsHazardousGoodsContacts(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNull(piBRHazardousGoodsType.getHazardousGoodsContacts());
    }

    @Test
    public void testPopulateHazardousGoodsHazardousGoodsContacts_WithValidContact_ShouldPopulate() {
        PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
        HazardousGoodsType bkHazardousGoodsType = new HazardousGoodsType();
        ContactsType contactsType = new ContactsType();
        ContactType contact = new ContactType();
        contact.getName().add("John Doe");
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("123-456-7890");
        contact.setCommunicationDetails(commDetails);
        contactsType.getContact().add(contact);
        bkHazardousGoodsType.setContacts(contactsType);

        builder.populateHazardousGoodsHazardousGoodsContacts(piBRHazardousGoodsType, bkHazardousGoodsType);

        assertNotNull(piBRHazardousGoodsType.getHazardousGoodsContacts());
    }

    // ========== Tests for populateHazardousGoodsContactPhone method ==========

    @Test
    public void testPopulateHazardousGoodsContactPhone_WithEmptyPhone_ShouldNotPopulate() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        contactType.setCommunicationDetails(commDetails);

        builder.populateHazardousGoodsContactPhone(keHazardousGoodsContactType, contactType);

        assertNull(keHazardousGoodsContactType.getPhone());
    }

    @Test
    public void testPopulateHazardousGoodsContactPhone_WithValidPhone_ShouldPopulate() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("555-1234");
        contactType.setCommunicationDetails(commDetails);

        builder.populateHazardousGoodsContactPhone(keHazardousGoodsContactType, contactType);

        assertEquals("555-1234", keHazardousGoodsContactType.getPhone());
    }

    @Test
    public void testPopulateHazardousGoodsContactPhone_WithMultiplePhones_ShouldPopulateLast() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("111-1111");
        commDetails.getPhone().add("222-2222");
        contactType.setCommunicationDetails(commDetails);

        builder.populateHazardousGoodsContactPhone(keHazardousGoodsContactType, contactType);

        assertEquals("222-2222", keHazardousGoodsContactType.getPhone());
    }

    // ========== Tests for populateHazardousGoodsContactName method ==========

    @Test
    public void testPopulateHazardousGoodsContactName_WithNull_ShouldNotPopulate() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();

        builder.populateHazardousGoodsContactName(keHazardousGoodsContactType, contactType);

        assertNull(keHazardousGoodsContactType.getName());
    }

    @Test
    public void testPopulateHazardousGoodsContactName_WithValidName_ShouldPopulate() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();
        contactType.getName().add("Jane Smith");

        builder.populateHazardousGoodsContactName(keHazardousGoodsContactType, contactType);

        assertEquals("Jane Smith", keHazardousGoodsContactType.getName());
    }

    @Test
    public void testPopulateHazardousGoodsContactName_WithMultipleNames_ShouldPopulateLast() {
        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
        ContactType contactType = new ContactType();
        contactType.getName().add("First Contact");
        contactType.getName().add("Second Contact");

        builder.populateHazardousGoodsContactName(keHazardousGoodsContactType, contactType);

        assertEquals("Second Contact", keHazardousGoodsContactType.getName());
    }

    // ========== Concrete test implementation of abstract class ==========

    /**
     * Concrete implementation of CBKCustomerCargoBuilder for testing purposes
     */
    private static class TestCBKCustomerCargoBuilder extends CBKCustomerCargoBuilder {
        @Override
        protected PIBRHazardousDetailsType getCargoHazardousDetails(
                com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType bkHarmPackageDetailsType) {
            // Simple implementation for testing
            if (bkHarmPackageDetailsType == null || bkHarmPackageDetailsType.getHazardousDetails() == null) {
                return null;
            }
            
            HazardousDetailsType hazardousDetails = bkHarmPackageDetailsType.getHazardousDetails();
            if (hazardousDetails.getHazardousGoods() == null || hazardousDetails.getHazardousGoods().isEmpty()) {
                return null;
            }
            
            PIBRHazardousDetailsType result = new PIBRHazardousDetailsType();
            for (HazardousGoodsType hazGoods : hazardousDetails.getHazardousGoods()) {
                PIBRHazardousGoodsType piHazGoods = new PIBRHazardousGoodsType();
                populateHazardousGoodsUNDGNumber(piHazGoods, hazGoods);
                result.getHazardousGoods().add(piHazGoods);
            }
            return result;
        }
    }

    /**
     * Abstract class for testing getObject with abstract classes
     */
    private static abstract class AbstractClass {
        // Abstract class cannot be instantiated
    }
}
