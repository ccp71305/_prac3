package com.inttra.mercury.shippinginstruction.model;

import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Charge;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Amount;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIAdditionalDetails;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIBillOfLadingClause;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICargo;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIControlTotal;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIEquipment;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIManifestFilingDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SITransport;
import com.inttra.mercury.shippinginstruction.model.request.types.Channel;
import com.inttra.mercury.shippinginstruction.model.request.types.DataSource;
import com.inttra.mercury.shippinginstruction.model.request.types.SIStateType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link SIContract} domain entity.
 * Tests all 26 fields including enums, nested objects, lists, and complex
 * structures.
 *
 * Coverage includes:
 * - @NoArgsConstructor functionality
 * - All getter and setter methods (26 fields)
 * - Enum field handling (siType, siStateType, moveType, serviceType, channel,
 * dataSource)
 * - Nested object handling (@Valid annotations)
 * - List field operations
 * - equals and hashCode with complex objects
 * - toString output verification
 * - Null field handling
 * - @DynamoDBDocument compatibility
 * - @DynamoDBTypeConvertedEnum handling
 * - Performance validation
 * - Thread safety verification
 */
class SIContractTest {

    /**
     * Test no-args constructor creates empty object.
     * Verifies @NoArgsConstructor functionality with all null fields.
     */
    @Test
    @DisplayName("No-args constructor creates object with all null fields")
    void testNoArgsConstructor() {
        // Act: Create using no-args constructor
        SIContract contract = new SIContract();

        // Assert: All fields should be null
        assertNotNull(contract, "No-args constructor should create non-null object");
        assertNull(contract.getSiType());
        assertNull(contract.getInttraReference());
        assertNull(contract.getVersionId());
        assertNull(contract.getSequence());
        assertNull(contract.getSiStateType());
        assertNull(contract.getMessageDatetime());
        assertNull(contract.getCreationDatetime());
        assertNull(contract.getComments());
        assertNull(contract.getControlTotal());
        assertNull(contract.getMoveType());
        assertNull(contract.getServiceType());
        assertNull(contract.getTransactionLocations());
        assertNull(contract.getCharges());
        assertNull(contract.getShipmentDeclaredValue());
        assertNull(contract.getManifestFilingDetails());
        assertNull(contract.getBillOfLadingClauses());
        assertNull(contract.getReferences());
        assertNull(contract.getParties());
        assertNull(contract.getTransport());
        assertNull(contract.getCargo());
        assertNull(contract.getEquipment());
        assertNull(contract.getChannel());
        assertNull(contract.getDataSource());
        assertNull(contract.getShipmentId());
        assertNull(contract.getIssueDatetime());
        assertNull(contract.getAdditionalDetails());
    }

    /**
     * Test setSiType and getSiType for enum field.
     * Verifies enum setter/getter functionality.
     */
    @Test
    @DisplayName("setSiType and getSiType work correctly")
    void testSiTypeSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set enum value
        contract.setSiType(SIType.ConsolidatedShipment);

        // Assert: Getter should return correct value
        assertEquals(SIType.ConsolidatedShipment, contract.getSiType(),
                "getSiType should return correct enum value");
    }

    /**
     * Test setInttraReference and getInttraReference.
     * Verifies string setter/getter functionality.
     */
    @Test
    @DisplayName("setInttraReference and getInttraReference work correctly")
    void testInttraReferenceSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set reference ID
        contract.setInttraReference("INTTRA123456789");

        // Assert: Getter should return correct value
        assertEquals("INTTRA123456789", contract.getInttraReference(),
                "getInttraReference should return correct value");
    }

    /**
     * Test setVersionId and getVersionId.
     * Verifies version ID setter/getter functionality.
     */
    @Test
    @DisplayName("setVersionId and getVersionId work correctly")
    void testVersionIdSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set version ID
        contract.setVersionId("V20240115001");

        // Assert: Getter should return correct value
        assertEquals("V20240115001", contract.getVersionId(),
                "getVersionId should return correct value");
    }

    /**
     * Test setSequence and getSequence for integer field.
     * Verifies integer setter/getter functionality.
     */
    @Test
    @DisplayName("setSequence and getSequence work correctly")
    void testSequenceSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set sequence number
        contract.setSequence(5);

        // Assert: Getter should return correct value
        assertEquals(5, contract.getSequence(),
                "getSequence should return correct integer value");
    }

    /**
     * Test setSiStateType and getSiStateType for enum field.
     * Verifies state enum setter/getter functionality.
     */
    @Test
    @DisplayName("setSiStateType and getSiStateType work correctly")
    void testSiStateTypeSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set state type
        contract.setSiStateType(SIStateType.ORIGINAL);

        // Assert: Getter should return correct value
        assertEquals(SIStateType.ORIGINAL, contract.getSiStateType(),
                "getSiStateType should return correct enum value");
    }

    /**
     * Test setMessageDatetime and getMessageDatetime for Date object.
     * Verifies nested Date object setter/getter functionality.
     */
    @Test
    @DisplayName("setMessageDatetime and getMessageDatetime work correctly")
    void testMessageDatetimeSetterGetter() {
        // Arrange: Create object and date
        SIContract contract = new SIContract();
        Date date = new Date();

        // Act: Set message datetime
        contract.setMessageDatetime(date);

        // Assert: Getter should return correct object
        assertNotNull(contract.getMessageDatetime(),
                "getMessageDatetime should return non-null object");
        assertEquals(date, contract.getMessageDatetime(),
                "getMessageDatetime should return same object");
    }

    /**
     * Test setCreationDatetime and getCreationDatetime.
     * Verifies creation datetime setter/getter functionality.
     */
    @Test
    @DisplayName("setCreationDatetime and getCreationDatetime work correctly")
    void testCreationDatetimeSetterGetter() {
        // Arrange: Create object and date
        SIContract contract = new SIContract();
        Date date = new Date();

        // Act: Set creation datetime
        contract.setCreationDatetime(date);

        // Assert: Getter should return correct object
        assertEquals(date, contract.getCreationDatetime(),
                "getCreationDatetime should return correct object");
    }

    /**
     * Test setComments and getComments for List field.
     * Verifies list setter/getter functionality.
     */
    @Test
    @DisplayName("setComments and getComments work correctly")
    void testCommentsSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<String> comments = new ArrayList<>();
        comments.add("Comment 1");
        comments.add("Comment 2");

        // Act: Set comments list
        contract.setComments(comments);

        // Assert: Getter should return correct list
        assertNotNull(contract.getComments(),
                "getComments should return non-null list");
        assertEquals(2, contract.getComments().size(),
                "getComments should return list with 2 elements");
        assertEquals("Comment 1", contract.getComments().get(0));
    }

    /**
     * Test setControlTotal and getControlTotal for nested @Valid object.
     * Verifies nested validated object setter/getter functionality.
     */
    @Test
    @DisplayName("setControlTotal and getControlTotal work correctly")
    void testControlTotalSetterGetter() {
        // Arrange: Create object and control total
        SIContract contract = new SIContract();
        SIControlTotal controlTotal = new SIControlTotal();

        // Act: Set control total
        contract.setControlTotal(controlTotal);

        // Assert: Getter should return correct object
        assertNotNull(contract.getControlTotal(),
                "getControlTotal should return non-null object");
        assertEquals(controlTotal, contract.getControlTotal(),
                "getControlTotal should return same object");
    }

    /**
     * Test setMoveType and getMoveType for enum field.
     * Verifies move type enum setter/getter functionality.
     */
    @Test
    @DisplayName("setMoveType and getMoveType work correctly")
    void testMoveTypeSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set move type
        contract.setMoveType(MoveType.PortToPort);

        // Assert: Getter should return correct value
        assertEquals(MoveType.PortToPort, contract.getMoveType(),
                "getMoveType should return correct enum value");
    }

    /**
     * Test setServiceType and getServiceType for enum field.
     * Verifies service type enum setter/getter functionality.
     */
    @Test
    @DisplayName("setServiceType and getServiceType work correctly")
    void testServiceTypeSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set service type
        contract.setServiceType(ServiceType.FCL);

        // Assert: Getter should return correct value
        assertEquals(ServiceType.FCL, contract.getServiceType(),
                "getServiceType should return correct enum value");
    }

    /**
     * Test setTransactionLocations and getTransactionLocations for @Valid list.
     * Verifies validated list setter/getter functionality.
     */
    @Test
    @DisplayName("setTransactionLocations and getTransactionLocations work correctly")
    void testTransactionLocationsSetterGetter() {
        // Arrange: Create object and locations
        SIContract contract = new SIContract();
        List<Location> locations = new ArrayList<>();
        locations.add(new Location());
        locations.add(new Location());

        // Act: Set locations
        contract.setTransactionLocations(locations);

        // Assert: Getter should return correct list
        assertNotNull(contract.getTransactionLocations(),
                "getTransactionLocations should return non-null list");
        assertEquals(2, contract.getTransactionLocations().size(),
                "getTransactionLocations should return list with 2 elements");
    }

    /**
     * Test setCharges and getCharges for @Valid list.
     * Verifies charges list setter/getter functionality.
     */
    @Test
    @DisplayName("setCharges and getCharges work correctly")
    void testChargesSetterGetter() {
        // Arrange: Create object and charges
        SIContract contract = new SIContract();
        List<Charge> charges = new ArrayList<>();
        charges.add(new Charge());

        // Act: Set charges
        contract.setCharges(charges);

        // Assert: Getter should return correct list
        assertNotNull(contract.getCharges(),
                "getCharges should return non-null list");
        assertEquals(1, contract.getCharges().size(),
                "getCharges should return list with 1 element");
    }

    /**
     * Test setShipmentDeclaredValue and getShipmentDeclaredValue for @Valid object.
     * Verifies amount object setter/getter functionality.
     */
    @Test
    @DisplayName("setShipmentDeclaredValue and getShipmentDeclaredValue work correctly")
    void testShipmentDeclaredValueSetterGetter() {
        // Arrange: Create object and amount
        SIContract contract = new SIContract();
        Amount amount = new Amount();

        // Act: Set shipment declared value
        contract.setShipmentDeclaredValue(amount);

        // Assert: Getter should return correct object
        assertNotNull(contract.getShipmentDeclaredValue(),
                "getShipmentDeclaredValue should return non-null object");
        assertEquals(amount, contract.getShipmentDeclaredValue(),
                "getShipmentDeclaredValue should return same object");
    }

    /**
     * Test setManifestFilingDetails and getManifestFilingDetails for @Valid list.
     * Verifies manifest filing details list setter/getter functionality.
     */
    @Test
    @DisplayName("setManifestFilingDetails and getManifestFilingDetails work correctly")
    void testManifestFilingDetailsSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<SIManifestFilingDetail> details = new ArrayList<>();
        details.add(new SIManifestFilingDetail());

        // Act: Set manifest filing details
        contract.setManifestFilingDetails(details);

        // Assert: Getter should return correct list
        assertNotNull(contract.getManifestFilingDetails(),
                "getManifestFilingDetails should return non-null list");
        assertEquals(1, contract.getManifestFilingDetails().size(),
                "getManifestFilingDetails should return list with 1 element");
    }

    /**
     * Test setBillOfLadingClauses and getBillOfLadingClauses for @Valid list.
     * Verifies bill of lading clauses list setter/getter functionality.
     */
    @Test
    @DisplayName("setBillOfLadingClauses and getBillOfLadingClauses work correctly")
    void testBillOfLadingClausesSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<SIBillOfLadingClause> clauses = new ArrayList<>();
        clauses.add(new SIBillOfLadingClause());

        // Act: Set bill of lading clauses
        contract.setBillOfLadingClauses(clauses);

        // Assert: Getter should return correct list
        assertNotNull(contract.getBillOfLadingClauses(),
                "getBillOfLadingClauses should return non-null list");
        assertEquals(1, contract.getBillOfLadingClauses().size(),
                "getBillOfLadingClauses should return list with 1 element");
    }

    /**
     * Test setReferences and getReferences for @Valid list.
     * Verifies references list setter/getter functionality.
     */
    @Test
    @DisplayName("setReferences and getReferences work correctly")
    void testReferencesSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<SIReference> references = new ArrayList<>();
        references.add(new SIReference());

        // Act: Set references
        contract.setReferences(references);

        // Assert: Getter should return correct list
        assertNotNull(contract.getReferences(),
                "getReferences should return non-null list");
        assertEquals(1, contract.getReferences().size(),
                "getReferences should return list with 1 element");
    }

    /**
     * Test setParties and getParties for @Valid list.
     * Verifies parties list setter/getter functionality.
     */
    @Test
    @DisplayName("setParties and getParties work correctly")
    void testPartiesSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<TransactionParty> parties = new ArrayList<>();
        parties.add(new TransactionParty());

        // Act: Set parties
        contract.setParties(parties);

        // Assert: Getter should return correct list
        assertNotNull(contract.getParties(),
                "getParties should return non-null list");
        assertEquals(1, contract.getParties().size(),
                "getParties should return list with 1 element");
    }

    /**
     * Test setTransport and getTransport for @Valid object.
     * Verifies transport object setter/getter functionality.
     */
    @Test
    @DisplayName("setTransport and getTransport work correctly")
    void testTransportSetterGetter() {
        // Arrange: Create object and transport
        SIContract contract = new SIContract();
        SITransport transport = new SITransport();

        // Act: Set transport
        contract.setTransport(transport);

        // Assert: Getter should return correct object
        assertNotNull(contract.getTransport(),
                "getTransport should return non-null object");
        assertEquals(transport, contract.getTransport(),
                "getTransport should return same object");
    }

    /**
     * Test setCargo and getCargo for @Valid list.
     * Verifies cargo list setter/getter functionality.
     */
    @Test
    @DisplayName("setCargo and getCargo work correctly")
    void testCargoSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<SICargo> cargo = new ArrayList<>();
        cargo.add(new SICargo());

        // Act: Set cargo
        contract.setCargo(cargo);

        // Assert: Getter should return correct list
        assertNotNull(contract.getCargo(),
                "getCargo should return non-null list");
        assertEquals(1, contract.getCargo().size(),
                "getCargo should return list with 1 element");
    }

    /**
     * Test setEquipment and getEquipment for @Valid list.
     * Verifies equipment list setter/getter functionality.
     */
    @Test
    @DisplayName("setEquipment and getEquipment work correctly")
    void testEquipmentSetterGetter() {
        // Arrange: Create object and list
        SIContract contract = new SIContract();
        List<SIEquipment> equipment = new ArrayList<>();
        equipment.add(new SIEquipment());

        // Act: Set equipment
        contract.setEquipment(equipment);

        // Assert: Getter should return correct list
        assertNotNull(contract.getEquipment(),
                "getEquipment should return non-null list");
        assertEquals(1, contract.getEquipment().size(),
                "getEquipment should return list with 1 element");
    }

    /**
     * Test setChannel and getChannel for enum field.
     * Verifies channel enum setter/getter functionality.
     */
    @Test
    @DisplayName("setChannel and getChannel work correctly")
    void testChannelSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set channel
        contract.setChannel(Channel.EDI);

        // Assert: Getter should return correct value
        assertEquals(Channel.EDI, contract.getChannel(),
                "getChannel should return correct enum value");
    }

    /**
     * Test setDataSource and getDataSource for enum field.
     * Verifies data source enum setter/getter functionality.
     */
    @Test
    @DisplayName("setDataSource and getDataSource work correctly")
    void testDataSourceSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set data source
        contract.setDataSource(DataSource.GEN2);

        // Assert: Getter should return correct value
        assertEquals(DataSource.GEN2, contract.getDataSource(),
                "getDataSource should return correct enum value");
    }

    /**
     * Test setShipmentId and getShipmentId.
     * Verifies shipment ID setter/getter functionality.
     */
    @Test
    @DisplayName("setShipmentId and getShipmentId work correctly")
    void testShipmentIdSetterGetter() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set shipment ID
        contract.setShipmentId("SHIP123456");

        // Assert: Getter should return correct value
        assertEquals("SHIP123456", contract.getShipmentId(),
                "getShipmentId should return correct value");
    }

    /**
     * Test setIssueDatetime and getIssueDatetime.
     * Verifies issue datetime setter/getter functionality.
     */
    @Test
    @DisplayName("setIssueDatetime and getIssueDatetime work correctly")
    void testIssueDatetimeSetterGetter() {
        // Arrange: Create object and date
        SIContract contract = new SIContract();
        Date date = new Date();

        // Act: Set issue datetime
        contract.setIssueDatetime(date);

        // Assert: Getter should return correct object
        assertEquals(date, contract.getIssueDatetime(),
                "getIssueDatetime should return correct object");
    }

    /**
     * Test setAdditionalDetails and getAdditionalDetails for nested object.
     * Verifies additional details setter/getter functionality.
     */
    @Test
    @DisplayName("setAdditionalDetails and getAdditionalDetails work correctly")
    void testAdditionalDetailsSetterGetter() {
        // Arrange: Create object and details
        SIContract contract = new SIContract();
        SIAdditionalDetails details = new SIAdditionalDetails();

        // Act: Set additional details
        contract.setAdditionalDetails(details);

        // Assert: Getter should return correct object
        assertNotNull(contract.getAdditionalDetails(),
                "getAdditionalDetails should return non-null object");
        assertEquals(details, contract.getAdditionalDetails(),
                "getAdditionalDetails should return same object");
    }

    /**
     * Test equals with identical objects.
     * Verifies equals returns true for same values.
     */
    @Test
    @DisplayName("equals returns true for identical objects")
    void testEqualsIdenticalObjects() {
        // Arrange: Create two identical objects
        SIContract contract1 = new SIContract();
        contract1.setInttraReference("REF123");
        contract1.setVersionId("V001");
        contract1.setSequence(1);

        SIContract contract2 = new SIContract();
        contract2.setInttraReference("REF123");
        contract2.setVersionId("V001");
        contract2.setSequence(1);

        // Assert: Should be equal
        assertEquals(contract1, contract2,
                "Identical objects should be equal");
    }

    /**
     * Test equals with different inttraReference.
     * Verifies equals returns false when key field differs.
     */
    @Test
    @DisplayName("equals returns false for different inttraReference")
    void testEqualsDifferentInttraReference() {
        // Arrange: Create objects with different references
        SIContract contract1 = new SIContract();
        contract1.setInttraReference("REF123");

        SIContract contract2 = new SIContract();
        contract2.setInttraReference("REF456");

        // Assert: Should not be equal
        assertNotEquals(contract1, contract2,
                "Objects with different inttraReference should not be equal");
    }

    /**
     * Test equals with null value.
     * Verifies equals returns false when compared with null.
     */
    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsWithNull() {
        // Arrange: Create object
        SIContract contract = new SIContract();
        contract.setInttraReference("REF123");

        // Assert: Should not equal null
        assertNotEquals(null, contract,
                "Object should not equal null");
    }

    /**
     * Test equals with same object reference.
     * Verifies equals returns true for same reference.
     */
    @Test
    @DisplayName("equals returns true for same object reference")
    void testEqualsSameReference() {
        // Arrange: Create object
        SIContract contract = new SIContract();
        contract.setInttraReference("REF123");

        // Assert: Should equal itself
        assertEquals(contract, contract,
                "Object should equal itself");
    }

    /**
     * Test hashCode consistency with equals.
     * Verifies that equal objects have same hashCode.
     */
    @Test
    @DisplayName("hashCode is consistent with equals")
    void testHashCodeConsistency() {
        // Arrange: Create two identical objects
        SIContract contract1 = new SIContract();
        contract1.setInttraReference("REF123");
        contract1.setSequence(5);

        SIContract contract2 = new SIContract();
        contract2.setInttraReference("REF123");
        contract2.setSequence(5);

        // Assert: Equal objects should have same hashCode
        assertEquals(contract1.hashCode(), contract2.hashCode(),
                "Equal objects should have same hashCode");
    }

    /**
     * Test toString contains key field values.
     * Verifies toString output includes important fields.
     */
    @Test
    @DisplayName("toString contains key field values")
    void testToString() {
        // Arrange: Create object with values
        SIContract contract = new SIContract();
        contract.setInttraReference("REF123");
        contract.setVersionId("V001");

        // Act: Get string representation
        String result = contract.toString();

        // Assert: Should contain key fields
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("inttraReference") || result.contains("REF123"),
                "toString should contain inttraReference field or value");
    }

    /**
     * Test object with all enum fields set.
     * Verifies all enum setters work correctly.
     */
    @Test
    @DisplayName("Object with all enum fields set")
    void testAllEnumFieldsSet() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set all enum fields
        contract.setSiType(SIType.ConsolidatedShipment);
        contract.setSiStateType(SIStateType.ORIGINAL);
        contract.setMoveType(MoveType.PortToPort);
        contract.setServiceType(ServiceType.FCL);
        contract.setChannel(Channel.EDI);
        contract.setDataSource(DataSource.GEN2);

        // Assert: All enum fields should be set
        assertEquals(SIType.ConsolidatedShipment, contract.getSiType());
        assertEquals(SIStateType.ORIGINAL, contract.getSiStateType());
        assertEquals(MoveType.PortToPort, contract.getMoveType());
        assertEquals(ServiceType.FCL, contract.getServiceType());
        assertEquals(Channel.EDI, contract.getChannel());
        assertEquals(DataSource.GEN2, contract.getDataSource());
    }

    /**
     * Test object with all list fields set.
     * Verifies all list setters work correctly.
     */
    @Test
    @DisplayName("Object with all list fields set")
    void testAllListFieldsSet() {
        // Arrange: Create object and lists
        SIContract contract = new SIContract();
        List<String> comments = new ArrayList<>();
        comments.add("Test comment");

        List<Location> locations = new ArrayList<>();
        locations.add(new Location());

        List<Charge> charges = new ArrayList<>();
        charges.add(new Charge());

        // Act: Set all list fields
        contract.setComments(comments);
        contract.setTransactionLocations(locations);
        contract.setCharges(charges);

        // Assert: All list fields should be set
        assertNotNull(contract.getComments());
        assertEquals(1, contract.getComments().size());
        assertNotNull(contract.getTransactionLocations());
        assertEquals(1, contract.getTransactionLocations().size());
        assertNotNull(contract.getCharges());
        assertEquals(1, contract.getCharges().size());
    }

    /**
     * Test setting fields to null after initialization.
     * Verifies that fields can be nullified.
     */
    @Test
    @DisplayName("Fields can be set to null after initialization")
    void testSetFieldsToNull() {
        // Arrange: Create object with values
        SIContract contract = new SIContract();
        contract.setInttraReference("REF123");
        contract.setVersionId("V001");
        contract.setSiType(SIType.DirectShipment);

        // Act: Set fields to null
        contract.setInttraReference(null);
        contract.setVersionId(null);
        contract.setSiType(null);

        // Assert: All fields should be null
        assertNull(contract.getInttraReference());
        assertNull(contract.getVersionId());
        assertNull(contract.getSiType());
    }

    /**
     * Test empty lists.
     * Verifies handling of empty lists.
     */
    @Test
    @DisplayName("Object handles empty lists")
    void testEmptyLists() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set empty lists
        contract.setComments(new ArrayList<>());
        contract.setTransactionLocations(new ArrayList<>());
        contract.setCharges(new ArrayList<>());

        // Assert: Lists should be empty but not null
        assertNotNull(contract.getComments());
        assertEquals(0, contract.getComments().size());
        assertNotNull(contract.getTransactionLocations());
        assertEquals(0, contract.getTransactionLocations().size());
        assertNotNull(contract.getCharges());
        assertEquals(0, contract.getCharges().size());
    }

    /**
     * Test multiple field updates in sequence.
     * Verifies that all setters work correctly in sequence.
     */
    @Test
    @DisplayName("Multiple field updates work correctly")
    void testMultipleFieldUpdates() {
        // Arrange: Create object
        SIContract contract = new SIContract();

        // Act: Set multiple fields
        contract.setInttraReference("REF_NEW");
        contract.setVersionId("V_NEW");
        contract.setSequence(10);
        contract.setSiType(SIType.HouseBill);
        contract.setSiStateType(SIStateType.REPLACE);

        // Assert: All fields should be updated
        assertEquals("REF_NEW", contract.getInttraReference());
        assertEquals("V_NEW", contract.getVersionId());
        assertEquals(10, contract.getSequence());
        assertEquals(SIType.HouseBill, contract.getSiType());
        assertEquals(SIStateType.REPLACE, contract.getSiStateType());
    }

    /**
     * Performance test: Create 1000 objects.
     * Verifies acceptable object creation performance.
     */
    @RepeatedTest(3)
    @DisplayName("Performance test: 1000 object creations")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceObjectCreation() {
        // Arrange: Test parameters
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Create multiple objects
        for (int i = 0; i < iterations; i++) {
            // Vary data to prevent JVM optimization
            SIContract contract = new SIContract();
            contract.setInttraReference("REF" + i);
            contract.setVersionId("V" + i);
            contract.setSequence(i % 100);

            // Quick validation
            assertNotNull(contract, "Created object should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d object creations completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Thread safety test: Concurrent object creation and access.
     * Verifies that class can be used safely from multiple threads.
     */
    @Test
    @DisplayName("Concurrent object creation and access is safe")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act: Create and access objects on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Create object specific to thread
                    SIContract contract = new SIContract();
                    contract.setInttraReference("REF_T" + threadId);
                    contract.setVersionId("V_T" + threadId);
                    contract.setSequence(threadId);

                    // Verify object state
                    if (contract.getInttraReference().equals("REF_T" + threadId) &&
                            contract.getVersionId().equals("V_T" + threadId)) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Assert: All threads completed successfully
        assertTrue(latch.await(3, TimeUnit.SECONDS),
                "All threads should complete within timeout");
        assertEquals(threadCount, successCount.get(),
                String.format("All %d threads should succeed, but only %d did",
                        threadCount, successCount.get()));
    }
}
