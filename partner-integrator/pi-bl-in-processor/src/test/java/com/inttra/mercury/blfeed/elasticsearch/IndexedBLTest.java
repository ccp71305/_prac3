package com.inttra.mercury.blfeed.elasticsearch;

import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.Reference;
import com.inttra.mercury.blfeed.model.TransactionParty;
import com.inttra.mercury.blfeed.model.types.CompanyPartyType;
import com.inttra.mercury.blfeed.model.types.ReferenceType;
import com.inttra.mercury.blfeed.model.types.State;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class IndexedBLTest {

    private IndexedBL indexedBL;
    private BLContract mockContract;
    private static final String TEST_SI_ID = "SI12345";
    private static final String TEST_INTTRA_REF = "INTTRA123";
    private static final String TEST_SHIPMENT_ID = "SHIP001";

    @BeforeEach
    public void setUp() {
        indexedBL = new IndexedBL();
        mockContract = createMockBLContract();
    }

    @Test
    public void testDefaultConstructor_Success() {
        // Act
        IndexedBL bl = new IndexedBL();

        // Assert
        assertNotNull(bl);
        assertNull(bl.getInttraReferenceNumber());
        assertNull(bl.getCompaniesWithAccess());
    }

    @Test
    public void testConstructorWithContract_Success() {
        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNotNull(bl);
        assertEquals(TEST_SI_ID, bl.getSiId());
        assertEquals(State.AdvanceNotificationDraft_1.name(), bl.getState());
        assertEquals(TEST_INTTRA_REF, bl.getInttraReferenceNumber());
        assertEquals(TEST_SHIPMENT_ID, bl.getShipmentId());
        assertEquals("System", bl.getLastModifiedBy());
        assertNotNull(bl.getLastModifiedDateUtc());
    }

    @Test
    public void testConstructorWithContract_SetsReferences() {
        // Arrange
        List<Reference> references = createTestReferences();
        mockContract.setReferences(references);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNotNull(bl.getBlReferenceNumbers());
        assertTrue(bl.getBlReferenceNumbers().contains("BL001"));
        assertNotNull(bl.getCarrierBookingNumbers());
        assertTrue(bl.getCarrierBookingNumbers().contains("BOOK001"));
    }

    @Test
    public void testConstructorWithContract_SetsParties() {
        // Arrange
        List<TransactionParty> parties = createTestParties();
        mockContract.setParties(parties);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertEquals("Shipper Company", bl.getShipperName());
        assertEquals("SHIP001", bl.getShipperId());
        assertEquals("Consignee Company", bl.getConsigneeName());
        assertEquals("CONS001", bl.getConsigneeId());
        assertNotNull(bl.getCompaniesWithAccess());
        assertTrue(bl.getCompaniesWithAccess().contains("SHIP001"));
        assertTrue(bl.getCompaniesWithAccess().contains("CONS001"));
    }

    @Test
    public void testGetId_ReturnsInttraReferenceNumber() {
        // Arrange
        indexedBL.setInttraReferenceNumber("REF123");

        // Act
        String id = indexedBL.getId();

        // Assert
        assertEquals("REF123", id);
    }

    @Test
    public void testGetId_WithNullReference() {
        // Act
        String id = indexedBL.getId();

        // Assert
        assertNull(id);
    }

    @Test
    public void testAddCarrierBookingNumbers_WithNullList() {
        // Act
        indexedBL.addCarrierBookingNumbers("BOOK001");

        // Assert
        assertNotNull(indexedBL.getCarrierBookingNumbers());
        assertEquals(1, indexedBL.getCarrierBookingNumbers().size());
        assertTrue(indexedBL.getCarrierBookingNumbers().contains("BOOK001"));
    }

    @Test
    public void testAddCarrierBookingNumbers_WithExistingList() {
        // Arrange
        indexedBL.addCarrierBookingNumbers("BOOK001");

        // Act
        indexedBL.addCarrierBookingNumbers("BOOK002");

        // Assert
        assertEquals(2, indexedBL.getCarrierBookingNumbers().size());
        assertTrue(indexedBL.getCarrierBookingNumbers().contains("BOOK001"));
        assertTrue(indexedBL.getCarrierBookingNumbers().contains("BOOK002"));
    }

    @Test
    public void testAddBlReferenceNumbers_WithNullList() {
        // Act
        indexedBL.addBlReferenceNumbers("BL001");

        // Assert
        assertNotNull(indexedBL.getBlReferenceNumbers());
        assertEquals(1, indexedBL.getBlReferenceNumbers().size());
        assertTrue(indexedBL.getBlReferenceNumbers().contains("BL001"));
    }

    @Test
    public void testAddBlReferenceNumbers_WithExistingList() {
        // Arrange
        indexedBL.addBlReferenceNumbers("BL001");

        // Act
        indexedBL.addBlReferenceNumbers("BL002");

        // Assert
        assertEquals(2, indexedBL.getBlReferenceNumbers().size());
    }

    @Test
    public void testAddForwarderReferenceNumbers_WithNullList() {
        // Act
        indexedBL.addForwarderReferenceNumbers("FWD001");

        // Assert
        assertNotNull(indexedBL.getForwarderReferenceNumbers());
        assertEquals(1, indexedBL.getForwarderReferenceNumbers().size());
        assertTrue(indexedBL.getForwarderReferenceNumbers().contains("FWD001"));
    }

    @Test
    public void testAddForwarderReferenceNumbers_WithExistingList() {
        // Arrange
        indexedBL.addForwarderReferenceNumbers("FWD001");

        // Act
        indexedBL.addForwarderReferenceNumbers("FWD002");

        // Assert
        assertEquals(2, indexedBL.getForwarderReferenceNumbers().size());
    }

    @Test
    public void testAddShipperReferenceNumbers_WithNullList() {
        // Act
        indexedBL.addShipperReferenceNumbers("SHIP001");

        // Assert
        assertNotNull(indexedBL.getShipperReferenceNumbers());
        assertEquals(1, indexedBL.getShipperReferenceNumbers().size());
    }

    @Test
    public void testAddShipperReferenceNumbers_WithExistingList() {
        // Arrange
        indexedBL.addShipperReferenceNumbers("SHIP001");

        // Act
        indexedBL.addShipperReferenceNumbers("SHIP002");

        // Assert
        assertEquals(2, indexedBL.getShipperReferenceNumbers().size());
    }

    @Test
    public void testAddPurchaseOrderNumbers() {
        // Act
        indexedBL.addPurchaseOrderNumbers("PO001");

        // Assert
        assertNotNull(indexedBL.getPurchaseOrderNumbers());
        assertEquals(1, indexedBL.getPurchaseOrderNumbers().size());
        assertTrue(indexedBL.getPurchaseOrderNumbers().contains("PO001"));
    }

    @Test
    public void testAddConsigneeOrderNumbers() {
        // Act
        indexedBL.addConsigneeOrderNumbers("CO001");

        // Assert
        assertNotNull(indexedBL.getConsigneeOrderReferenceNumbers());
        assertEquals(1, indexedBL.getConsigneeOrderReferenceNumbers().size());
        assertTrue(indexedBL.getConsigneeOrderReferenceNumbers().contains("CO001"));
    }

    @Test
    public void testAddContractNumbers() {
        // Act
        indexedBL.addContractNumbers("CONTRACT001");

        // Assert
        assertNotNull(indexedBL.getContractReferenceNumbers());
        assertEquals(1, indexedBL.getContractReferenceNumbers().size());
        assertTrue(indexedBL.getContractReferenceNumbers().contains("CONTRACT001"));
    }

    @Test
    public void testAddTransactionReferenceNumbers() {
        // Act
        indexedBL.addTransactionReferenceNumbers("TXN001");

        // Assert
        assertNotNull(indexedBL.getTransactionReferenceNumbers());
        assertEquals(1, indexedBL.getTransactionReferenceNumbers().size());
        assertTrue(indexedBL.getTransactionReferenceNumbers().contains("TXN001"));
    }

    @Test
    public void testAddExporterReferenceNumbers() {
        // Act
        indexedBL.addExporterReferenceNumbers("EXP001");

        // Assert
        assertNotNull(indexedBL.getExportReferenceNumbers());
        assertEquals(1, indexedBL.getExportReferenceNumbers().size());
        assertTrue(indexedBL.getExportReferenceNumbers().contains("EXP001"));
    }

    @Test
    public void testAddExporterLicenseNumbers() {
        // Act
        indexedBL.addExporterLicenseNumbers("LIC001");

        // Assert
        assertNotNull(indexedBL.getExportLicenseReferenceNumbers());
        assertEquals(1, indexedBL.getExportLicenseReferenceNumbers().size());
        assertTrue(indexedBL.getExportLicenseReferenceNumbers().contains("LIC001"));
    }

    @Test
    public void testAddINTTRASINumbers() {
        // Act
        indexedBL.addINTTRASINumbers("INTTRASI001");

        // Assert
        assertNotNull(indexedBL.getInttraSINumbers());
        assertEquals(1, indexedBL.getInttraSINumbers().size());
        assertTrue(indexedBL.getInttraSINumbers().contains("INTTRASI001"));
    }

    @Test
    public void testAddLetterOfCreditNumbers() {
        // Act
        indexedBL.addLetterOfCreditNumbers("LC001");

        // Assert
        assertNotNull(indexedBL.getLetterOfCreditNumbers());
        assertEquals(1, indexedBL.getLetterOfCreditNumbers().size());
        assertTrue(indexedBL.getLetterOfCreditNumbers().contains("LC001"));
    }

    @Test
    public void testAddBrokerReferenceNumbers() {
        // Act
        indexedBL.addBrokerReferenceNumbers("BROKER001");

        // Assert
        assertNotNull(indexedBL.getBrokerReferenceNumbers());
        assertEquals(1, indexedBL.getBrokerReferenceNumbers().size());
        assertTrue(indexedBL.getBrokerReferenceNumbers().contains("BROKER001"));
    }

    @Test
    public void testAddGovtReferenceNumbers() {
        // Act
        indexedBL.addGovtReferenceNumbers("GOVT001");

        // Assert
        assertNotNull(indexedBL.getGovtReferenceNumbers());
        assertEquals(1, indexedBL.getGovtReferenceNumbers().size());
        assertTrue(indexedBL.getGovtReferenceNumbers().contains("GOVT001"));
    }

    @Test
    public void testAddHouseBillOfLadingNumbers() {
        // Act
        indexedBL.addHouseBillOfLadingNumbers("HBL001");

        // Assert
        assertNotNull(indexedBL.getHouseBillOfLadingNumbers());
        assertEquals(1, indexedBL.getHouseBillOfLadingNumbers().size());
        assertTrue(indexedBL.getHouseBillOfLadingNumbers().contains("HBL001"));
    }

    @Test
    public void testAddVehicleIdentificationNumbers() {
        // Act
        indexedBL.addVehicleIdentificationNumbers("VIN001");

        // Assert
        assertNotNull(indexedBL.getVehicleIdentificationNumbers());
        assertEquals(1, indexedBL.getVehicleIdentificationNumbers().size());
        assertTrue(indexedBL.getVehicleIdentificationNumbers().contains("VIN001"));
    }

    @Test
    public void testAddTariffNumbers() {
        // Act
        indexedBL.addTariffNumbers("TARIFF001");

        // Assert
        assertNotNull(indexedBL.getTariffNumbers());
        assertEquals(1, indexedBL.getTariffNumbers().size());
        assertTrue(indexedBL.getTariffNumbers().contains("TARIFF001"));
    }

    @Test
    public void testAddInvoiceNumbers() {
        // Act
        indexedBL.addInvoiceNumbers("INV001");

        // Assert
        assertNotNull(indexedBL.getInvoiceNumbers());
        assertEquals(1, indexedBL.getInvoiceNumbers().size());
        assertTrue(indexedBL.getInvoiceNumbers().contains("INV001"));
    }

    @Test
    public void testSetReference_WithAllReferenceTypes() {
        // Arrange
        List<Reference> references = createAllReferenceTypes();
        mockContract.setReferences(references);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNotNull(bl.getBlReferenceNumbers());
        assertNotNull(bl.getCarrierBookingNumbers());
        assertNotNull(bl.getForwarderReferenceNumbers());
        assertNotNull(bl.getShipperReferenceNumbers());
        assertNotNull(bl.getPurchaseOrderNumbers());
        assertNotNull(bl.getConsigneeOrderReferenceNumbers());
        assertNotNull(bl.getContractReferenceNumbers());
        assertNotNull(bl.getTransactionReferenceNumbers());
        assertNotNull(bl.getExportReferenceNumbers());
        assertNotNull(bl.getExportLicenseReferenceNumbers());
        assertNotNull(bl.getInttraSINumbers());
        assertNotNull(bl.getLetterOfCreditNumbers());
        assertNotNull(bl.getBrokerReferenceNumbers());
        assertNotNull(bl.getGovtReferenceNumbers());
        assertNotNull(bl.getInvoiceNumbers());
        assertNotNull(bl.getHouseBillOfLadingNumbers());
        assertNotNull(bl.getVehicleIdentificationNumbers());
        assertNotNull(bl.getTariffNumbers());
    }

    @Test
    public void testSetParties_WithAllPartyTypes() {
        // Arrange
        List<TransactionParty> parties = createAllPartyTypes();
        mockContract.setParties(parties);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertEquals("Carrier Name", bl.getCarrierName());
        assertEquals("CARR001", bl.getCarrierId());
        assertEquals("Consignee Name", bl.getConsigneeName());
        assertEquals("CONS001", bl.getConsigneeId());
        assertEquals("Forwarder Name", bl.getForwarderName());
        assertEquals("FWD001", bl.getForwarderId());
        assertEquals("Requestor Name", bl.getRequestorName());
        assertEquals("REQ001", bl.getRequestorId());
        assertEquals("Shipper Name", bl.getShipperName());
        assertEquals("SHIP001", bl.getShipperId());
        assertEquals("Contract Party Name", bl.getContractPartyName());
        assertEquals("CONT001", bl.getContractPartyId());
        assertEquals("Freight Payer Name", bl.getFreightPayerName());
        assertEquals("FPAY001", bl.getFreightPayerId());
        assertEquals("Main Notify Name", bl.getMainNotifyPartyName());
        assertEquals("NOTI001", bl.getMainNotifyPartyId());
        assertEquals("BL Recipient Name", bl.getBillOfLadingRecipientName());
        assertEquals("BLREC001", bl.getBillOfLadingRecipientId());
        assertEquals("Exporter Name", bl.getExporterName());
        assertEquals("EXP001", bl.getExporterId());
        assertEquals("Goods Owner Name", bl.getGoodsOwnerName());
        assertEquals("GOWN001", bl.getGoodsOwnerId());
        assertEquals("To Order Name", bl.getToOrderName());
        assertEquals("ORD001", bl.getToOrderId());
    }

    @Test
    public void testSetParties_WithNullCompanyIds() {
        // Arrange
        TransactionParty party = new TransactionParty();
        party.setPartyRole(CompanyPartyType.Shipper);
        party.setPartyName("Shipper Name");
        party.setPartyINTTRACompanyId(null); // Null company ID
        List<TransactionParty> parties = Arrays.asList(party);
        mockContract.setParties(parties);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertEquals("Shipper Name", bl.getShipperName());
        assertNull(bl.getShipperId());
        assertNotNull(bl.getCompaniesWithAccess());
        // Null company IDs should not be added to companiesWithAccess
    }

    @Test
    public void testSetParties_InitializesCompaniesWithAccess() {
        // Arrange
        TransactionParty party1 = createParty(CompanyPartyType.Shipper, "Shipper", "SHIP001");
        TransactionParty party2 = createParty(CompanyPartyType.Consignee, "Consignee", "CONS001");
        List<TransactionParty> parties = Arrays.asList(party1, party2);
        mockContract.setParties(parties);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNotNull(bl.getCompaniesWithAccess());
        assertEquals(2, bl.getCompaniesWithAccess().size());
        assertTrue(bl.getCompaniesWithAccess().contains("SHIP001"));
        assertTrue(bl.getCompaniesWithAccess().contains("CONS001"));
    }

    @Test
    public void testSetCarrier_WithValidCarrier() {
        // Arrange
        TransactionParty carrier = createParty(CompanyPartyType.Carrier, "Test Carrier", "CARR123");
        carrier.setPartyScac("SCAC123");
        List<TransactionParty> parties = Arrays.asList(carrier);
        mockContract.setParties(parties);

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertEquals("Test Carrier", bl.getCarrierName());
        assertEquals("CARR123", bl.getCarrierId());
        assertEquals("SCAC123", bl.getCarrierScac());
    }

    @Test
    public void testSetReference_WithEmptyList() {
        // Arrange
        mockContract.setReferences(Collections.emptyList());

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNull(bl.getBlReferenceNumbers());
        assertNull(bl.getCarrierBookingNumbers());
    }

    @Test
    public void testSetParties_WithEmptyList() {
        // Arrange
        mockContract.setParties(Collections.emptyList());

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNull(bl.getShipperName());
        assertNull(bl.getConsigneeName());
    }

    @Test
    public void testSetters_AndGetters() {
        // Act & Assert
        indexedBL.setExpiresOn(new Date());
        assertNotNull(indexedBL.getExpiresOn());

        indexedBL.setLastModifiedDateUtc("2024-01-01");
        assertEquals("2024-01-01", indexedBL.getLastModifiedDateUtc());

        indexedBL.setState("Draft");
        assertEquals("Draft", indexedBL.getState());

        indexedBL.setRequestorName("Requestor");
        assertEquals("Requestor", indexedBL.getRequestorName());

        indexedBL.setRequestorId("REQ001");
        assertEquals("REQ001", indexedBL.getRequestorId());

        indexedBL.setShipperName("Shipper");
        assertEquals("Shipper", indexedBL.getShipperName());

        indexedBL.setShipperId("SHIP001");
        assertEquals("SHIP001", indexedBL.getShipperId());

        indexedBL.setForwarderName("Forwarder");
        assertEquals("Forwarder", indexedBL.getForwarderName());

        indexedBL.setForwarderId("FWD001");
        assertEquals("FWD001", indexedBL.getForwarderId());

        indexedBL.setConsigneeName("Consignee");
        assertEquals("Consignee", indexedBL.getConsigneeName());

        indexedBL.setConsigneeId("CONS001");
        assertEquals("CONS001", indexedBL.getConsigneeId());

        indexedBL.setCarrierName("Carrier");
        assertEquals("Carrier", indexedBL.getCarrierName());

        indexedBL.setInttraReferenceNumber("INTTRA123");
        assertEquals("INTTRA123", indexedBL.getInttraReferenceNumber());

        indexedBL.setSiId("SI001");
        assertEquals("SI001", indexedBL.getSiId());

        indexedBL.setSiName("SI Name");
        assertEquals("SI Name", indexedBL.getSiName());

        indexedBL.setCarrierScac("SCAC123");
        assertEquals("SCAC123", indexedBL.getCarrierScac());

        indexedBL.setCarrierId("CARR001");
        assertEquals("CARR001", indexedBL.getCarrierId());

        indexedBL.setCreatedBy("User1");
        assertEquals("User1", indexedBL.getCreatedBy());

        indexedBL.setShipmentId("SHIP001");
        assertEquals("SHIP001", indexedBL.getShipmentId());

        indexedBL.setLastModifiedBy("User2");
        assertEquals("User2", indexedBL.getLastModifiedBy());

        Set<String> companies = new HashSet<>();
        companies.add("COMP001");
        indexedBL.setCompaniesWithAccess(companies);
        assertEquals(1, indexedBL.getCompaniesWithAccess().size());
    }

    @Test
    public void testConstructor_SetsLastModifiedDateUtc() {
        // Arrange
        SimpleDateFormat sdf = new SimpleDateFormat(ElasticsearchSupport.DATE_FORMAT);
        Date beforeCreation = new Date();

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertNotNull(bl.getLastModifiedDateUtc());
        // Verify date format is correct by parsing it
        try {
            Date parsedDate = sdf.parse(bl.getLastModifiedDateUtc());
            assertNotNull(parsedDate);
            // Date should be close to now (within a few seconds)
            assertTrue(parsedDate.getTime() >= beforeCreation.getTime() - 1000);
        } catch (Exception e) {
            fail("Date format should be valid: " + e.getMessage());
        }
    }

    @Test
    public void testMultipleReferencesOfSameType() {
        // Arrange
        Reference ref1 = new Reference();
        ref1.setReferenceType(ReferenceType.BillOfLadingNumber);
        ref1.setReferenceValue("BL001");

        Reference ref2 = new Reference();
        ref2.setReferenceType(ReferenceType.BillOfLadingNumber);
        ref2.setReferenceValue("BL002");

        mockContract.setReferences(Arrays.asList(ref1, ref2));

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        assertEquals(2, bl.getBlReferenceNumbers().size());
        assertTrue(bl.getBlReferenceNumbers().contains("BL001"));
        assertTrue(bl.getBlReferenceNumbers().contains("BL002"));
    }

    @Test
    public void testDuplicateCompanyIdsInParties() {
        // Arrange
        TransactionParty party1 = createParty(CompanyPartyType.Shipper, "Shipper", "COMP001");
        TransactionParty party2 = createParty(CompanyPartyType.Consignee, "Consignee", "COMP001"); // Same company ID
        mockContract.setParties(Arrays.asList(party1, party2));

        // Act
        IndexedBL bl = new IndexedBL(mockContract, TEST_SI_ID);

        // Assert
        // Set should only contain one entry
        assertEquals(1, bl.getCompaniesWithAccess().size());
        assertTrue(bl.getCompaniesWithAccess().contains("COMP001"));
    }

    @Test
    public void testAllSettersForAdditionalFields() {
        // Act & Assert
        indexedBL.setContractPartyName("Contract Party");
        assertEquals("Contract Party", indexedBL.getContractPartyName());

        indexedBL.setContractPartyId("CP001");
        assertEquals("CP001", indexedBL.getContractPartyId());

        indexedBL.setFreightPayerName("Freight Payer");
        assertEquals("Freight Payer", indexedBL.getFreightPayerName());

        indexedBL.setFreightPayerId("FP001");
        assertEquals("FP001", indexedBL.getFreightPayerId());

        indexedBL.setMainNotifyPartyName("Notify Party");
        assertEquals("Notify Party", indexedBL.getMainNotifyPartyName());

        indexedBL.setMainNotifyPartyId("NP001");
        assertEquals("NP001", indexedBL.getMainNotifyPartyId());

        indexedBL.setBillOfLadingRecipientName("BL Recipient");
        assertEquals("BL Recipient", indexedBL.getBillOfLadingRecipientName());

        indexedBL.setBillOfLadingRecipientId("BLR001");
        assertEquals("BLR001", indexedBL.getBillOfLadingRecipientId());

        indexedBL.setExporterName("Exporter");
        assertEquals("Exporter", indexedBL.getExporterName());

        indexedBL.setExporterId("EXP001");
        assertEquals("EXP001", indexedBL.getExporterId());

        indexedBL.setGoodsOwnerName("Goods Owner");
        assertEquals("Goods Owner", indexedBL.getGoodsOwnerName());

        indexedBL.setGoodsOwnerId("GO001");
        assertEquals("GO001", indexedBL.getGoodsOwnerId());

        indexedBL.setToOrderName("To Order");
        assertEquals("To Order", indexedBL.getToOrderName());

        indexedBL.setToOrderId("TO001");
        assertEquals("TO001", indexedBL.getToOrderId());

        indexedBL.setCarrierIdAndName("CarrierIdAndName");
        assertEquals("CarrierIdAndName", indexedBL.getCarrierIdAndName());

        indexedBL.setCreatedByAndFullName("CreatedByAndFullName");
        assertEquals("CreatedByAndFullName", indexedBL.getCreatedByAndFullName());

        indexedBL.setMainCarriageVesselName("Vessel Name");
        assertEquals("Vessel Name", indexedBL.getMainCarriageVesselName());

        indexedBL.setMainCarriageConveyanceNumber("Conveyance123");
        assertEquals("Conveyance123", indexedBL.getMainCarriageConveyanceNumber());
    }

    @Test
    public void testAllListSetters() {
        // Act & Assert
        List<String> list1 = Arrays.asList("PO1", "PO2");
        indexedBL.setPurchaseOrderNumbers(list1);
        assertEquals(2, indexedBL.getPurchaseOrderNumbers().size());

        List<String> list2 = Arrays.asList("CB1");
        indexedBL.setCarrierBookingNumbers(list2);
        assertEquals(1, indexedBL.getCarrierBookingNumbers().size());

        indexedBL.setShipperReferenceNumbers(Arrays.asList("SR1"));
        assertEquals(1, indexedBL.getShipperReferenceNumbers().size());

        indexedBL.setForwarderReferenceNumbers(Arrays.asList("FR1"));
        assertEquals(1, indexedBL.getForwarderReferenceNumbers().size());

        indexedBL.setBlReferenceNumbers(Arrays.asList("BL1"));
        assertEquals(1, indexedBL.getBlReferenceNumbers().size());

        indexedBL.setConsigneeOrderReferenceNumbers(Arrays.asList("CO1"));
        assertEquals(1, indexedBL.getConsigneeOrderReferenceNumbers().size());

        indexedBL.setContractReferenceNumbers(Arrays.asList("CR1"));
        assertEquals(1, indexedBL.getContractReferenceNumbers().size());

        indexedBL.setTransactionReferenceNumbers(Arrays.asList("TR1"));
        assertEquals(1, indexedBL.getTransactionReferenceNumbers().size());

        indexedBL.setExportReferenceNumbers(Arrays.asList("ER1"));
        assertEquals(1, indexedBL.getExportReferenceNumbers().size());

        indexedBL.setExportLicenseReferenceNumbers(Arrays.asList("EL1"));
        assertEquals(1, indexedBL.getExportLicenseReferenceNumbers().size());

        indexedBL.setInttraSINumbers(Arrays.asList("ISI1"));
        assertEquals(1, indexedBL.getInttraSINumbers().size());

        indexedBL.setLetterOfCreditNumbers(Arrays.asList("LC1"));
        assertEquals(1, indexedBL.getLetterOfCreditNumbers().size());

        indexedBL.setBrokerReferenceNumbers(Arrays.asList("BR1"));
        assertEquals(1, indexedBL.getBrokerReferenceNumbers().size());

        indexedBL.setGovtReferenceNumbers(Arrays.asList("GR1"));
        assertEquals(1, indexedBL.getGovtReferenceNumbers().size());

        indexedBL.setHouseBillOfLadingNumbers(Arrays.asList("HBL1"));
        assertEquals(1, indexedBL.getHouseBillOfLadingNumbers().size());

        indexedBL.setVehicleIdentificationNumbers(Arrays.asList("VIN1"));
        assertEquals(1, indexedBL.getVehicleIdentificationNumbers().size());

        indexedBL.setTariffNumbers(Arrays.asList("TN1"));
        assertEquals(1, indexedBL.getTariffNumbers().size());

        indexedBL.setInvoiceNumbers(Arrays.asList("INV1"));
        assertEquals(1, indexedBL.getInvoiceNumbers().size());
    }

    // Helper Methods

    private BLContract createMockBLContract() {
        BLContract contract = new BLContract();
        contract.setState(State.AdvanceNotificationDraft_1);
        contract.setInttraReference(TEST_INTTRA_REF);
        contract.setShipmentId(TEST_SHIPMENT_ID);
        contract.setReferences(new ArrayList<>());
        contract.setParties(new ArrayList<>());
        return contract;
    }

    private List<Reference> createTestReferences() {
        List<Reference> references = new ArrayList<>();

        Reference ref1 = new Reference();
        ref1.setReferenceType(ReferenceType.BillOfLadingNumber);
        ref1.setReferenceValue("BL001");
        references.add(ref1);

        Reference ref2 = new Reference();
        ref2.setReferenceType(ReferenceType.BookingNumber);
        ref2.setReferenceValue("BOOK001");
        references.add(ref2);

        return references;
    }

    private List<TransactionParty> createTestParties() {
        List<TransactionParty> parties = new ArrayList<>();

        TransactionParty shipper = new TransactionParty();
        shipper.setPartyRole(CompanyPartyType.Shipper);
        shipper.setPartyName("Shipper Company");
        shipper.setPartyINTTRACompanyId("SHIP001");
        parties.add(shipper);

        TransactionParty consignee = new TransactionParty();
        consignee.setPartyRole(CompanyPartyType.Consignee);
        consignee.setPartyName("Consignee Company");
        consignee.setPartyINTTRACompanyId("CONS001");
        parties.add(consignee);

        return parties;
    }

    private List<Reference> createAllReferenceTypes() {
        List<Reference> references = new ArrayList<>();
        
        references.add(createReference(ReferenceType.BillOfLadingNumber, "BL001"));
        references.add(createReference(ReferenceType.FreightForwarderRefNumber, "FF001"));
        references.add(createReference(ReferenceType.ShipperReferenceNumber, "SR001"));
        references.add(createReference(ReferenceType.BookingNumber, "BK001"));
        references.add(createReference(ReferenceType.PurchaseOrderNumber, "PO001"));
        references.add(createReference(ReferenceType.ConsigneeOrderNumber, "CO001"));
        references.add(createReference(ReferenceType.ContractNumber, "CN001"));
        references.add(createReference(ReferenceType.TransactionReferenceNumber, "TRN001"));
        references.add(createReference(ReferenceType.ExporterReferenceNumber, "ER001"));
        references.add(createReference(ReferenceType.ExporterLicenseNumber, "EL001"));
        references.add(createReference(ReferenceType.INTTRASINumber, "ISI001"));
        references.add(createReference(ReferenceType.LetterOfCreditNumber, "LC001"));
        references.add(createReference(ReferenceType.BrokerReferenceNumber, "BR001"));
        references.add(createReference(ReferenceType.GovtReferenceNumber, "GR001"));
        references.add(createReference(ReferenceType.InvoiceNumber, "INV001"));
        references.add(createReference(ReferenceType.HouseBillOfLadingNumber, "HBL001"));
        references.add(createReference(ReferenceType.VehicleIdentificationNumber, "VIN001"));
        references.add(createReference(ReferenceType.TariffNumber, "TN001"));

        return references;
    }

    private Reference createReference(ReferenceType type, String value) {
        Reference ref = new Reference();
        ref.setReferenceType(type);
        ref.setReferenceValue(value);
        return ref;
    }

    private List<TransactionParty> createAllPartyTypes() {
        List<TransactionParty> parties = new ArrayList<>();
        
        parties.add(createParty(CompanyPartyType.Carrier, "Carrier Name", "CARR001"));
        parties.add(createParty(CompanyPartyType.Consignee, "Consignee Name", "CONS001"));
        parties.add(createParty(CompanyPartyType.Forwarder, "Forwarder Name", "FWD001"));
        parties.add(createParty(CompanyPartyType.Requestor, "Requestor Name", "REQ001"));
        parties.add(createParty(CompanyPartyType.Shipper, "Shipper Name", "SHIP001"));
        parties.add(createParty(CompanyPartyType.ContractParty, "Contract Party Name", "CONT001"));
        parties.add(createParty(CompanyPartyType.FreightPayer, "Freight Payer Name", "FPAY001"));
        parties.add(createParty(CompanyPartyType.MainNotifyParty, "Main Notify Name", "NOTI001"));
        parties.add(createParty(CompanyPartyType.BillOfLadingRecipient, "BL Recipient Name", "BLREC001"));
        parties.add(createParty(CompanyPartyType.Exporter, "Exporter Name", "EXP001"));
        parties.add(createParty(CompanyPartyType.GoodsOwner, "Goods Owner Name", "GOWN001"));
        parties.add(createParty(CompanyPartyType.ToOrder, "To Order Name", "ORD001"));

        return parties;
    }

    private TransactionParty createParty(CompanyPartyType role, String name, String companyId) {
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role);
        party.setPartyName(name);
        party.setPartyINTTRACompanyId(companyId);
        if (role == CompanyPartyType.Carrier) {
            party.setPartyScac("SCAC" + companyId);
        }
        return party;
    }
}
