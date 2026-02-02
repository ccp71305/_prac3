package com.inttra.mercury.pi.elasticsearch;

import com.inttra.mercury.pi.model.BLContract;
import com.inttra.mercury.pi.model.Reference;
import com.inttra.mercury.pi.model.TransactionParty;
import com.inttra.mercury.pi.model.types.CompanyPartyType;
import com.inttra.mercury.pi.model.types.ReferenceType;
import com.inttra.mercury.pi.model.types.State;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@DisplayName("IndexedBL Tests")
class IndexedBLTest {

    private static final String TEST_SI_ID = "SI-12345";
    private static final String TEST_INTTRA_REF = "INTTRA-REF-123";
    private static final String TEST_SHIPMENT_ID = "SHIPMENT-456";
    private static final String TEST_COMPANY_ID_1 = "COMP-001";
    private static final String TEST_COMPANY_ID_2 = "COMP-002";
    private static final String TEST_PARTY_NAME = "Test Party Name";
    private static final String TEST_SCAC = "TEST";

    private IndexedBL indexedBL;
    private BLContract blContract;

    @BeforeEach
    void setUp() {
        indexedBL = new IndexedBL();
        blContract = new BLContract();
    }

    @Test
    @DisplayName("Should initialize IndexedBL with default constructor")
    void shouldInitializeWithDefaultConstructor() {
        // Then
        assertNotNull(indexedBL);
        assertNull(indexedBL.getInttraReferenceNumber());
        assertNull(indexedBL.getState());
    }

    @Test
    @DisplayName("Should create IndexedBL from BLContract with all fields")
    void shouldCreateFromBLContract() {
        // Given
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setReferences(createAllReferences());
        blContract.setParties(createAllParties());

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals(TEST_SI_ID, result.getSiId());
        assertEquals("FinalTransmission", result.getState());
        assertEquals(TEST_INTTRA_REF, result.getInttraReferenceNumber());
        assertEquals(TEST_SHIPMENT_ID, result.getShipmentId());
        assertEquals("System", result.getLastModifiedBy());
        assertNotNull(result.getLastModifiedDateUtc());
        assertNotNull(result.getCompaniesWithAccess());
        assertTrue(result.getCompaniesWithAccess().contains(TEST_COMPANY_ID_1));
    }

    @Test
    @DisplayName("Should add carrier booking number")
    void shouldAddCarrierBookingNumber() {
        // When
        indexedBL.addCarrierBookingNumbers("BOOKING-001");
        indexedBL.addCarrierBookingNumbers("BOOKING-002");

        // Then
        assertNotNull(indexedBL.getCarrierBookingNumbers());
        assertEquals(2, indexedBL.getCarrierBookingNumbers().size());
        assertTrue(indexedBL.getCarrierBookingNumbers().contains("BOOKING-001"));
        assertTrue(indexedBL.getCarrierBookingNumbers().contains("BOOKING-002"));
    }

    @Test
    @DisplayName("Should add BL reference number")
    void shouldAddBlReferenceNumber() {
        // When
        indexedBL.addBlReferenceNumbers("BL-001");
        indexedBL.addBlReferenceNumbers("BL-002");

        // Then
        assertNotNull(indexedBL.getBlReferenceNumbers());
        assertEquals(2, indexedBL.getBlReferenceNumbers().size());
        assertTrue(indexedBL.getBlReferenceNumbers().contains("BL-001"));
    }

    @Test
    @DisplayName("Should add forwarder reference number")
    void shouldAddForwarderReferenceNumber() {
        // When
        indexedBL.addForwarderReferenceNumbers("FWD-001");

        // Then
        assertNotNull(indexedBL.getForwarderReferenceNumbers());
        assertEquals(1, indexedBL.getForwarderReferenceNumbers().size());
        assertEquals("FWD-001", indexedBL.getForwarderReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add shipper reference number")
    void shouldAddShipperReferenceNumber() {
        // When
        indexedBL.addShipperReferenceNumbers("SHIP-001");

        // Then
        assertNotNull(indexedBL.getShipperReferenceNumbers());
        assertEquals(1, indexedBL.getShipperReferenceNumbers().size());
        assertEquals("SHIP-001", indexedBL.getShipperReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add purchase order number")
    void shouldAddPurchaseOrderNumber() {
        // When
        indexedBL.addPurchaseOrderNumbers("PO-001");

        // Then
        assertNotNull(indexedBL.getPurchaseOrderNumbers());
        assertEquals(1, indexedBL.getPurchaseOrderNumbers().size());
        assertEquals("PO-001", indexedBL.getPurchaseOrderNumbers().get(0));
    }

    @Test
    @DisplayName("Should add consignee order number")
    void shouldAddConsigneeOrderNumber() {
        // When
        indexedBL.addConsigneeOrderNumbers("CO-001");

        // Then
        assertNotNull(indexedBL.getConsigneeOrderReferenceNumbers());
        assertEquals(1, indexedBL.getConsigneeOrderReferenceNumbers().size());
        assertEquals("CO-001", indexedBL.getConsigneeOrderReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add contract number")
    void shouldAddContractNumber() {
        // When
        indexedBL.addContractNumbers("CONTRACT-001");

        // Then
        assertNotNull(indexedBL.getContractReferenceNumbers());
        assertEquals(1, indexedBL.getContractReferenceNumbers().size());
        assertEquals("CONTRACT-001", indexedBL.getContractReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add transaction reference number")
    void shouldAddTransactionReferenceNumber() {
        // When
        indexedBL.addTransactionReferenceNumbers("TRX-001");

        // Then
        assertNotNull(indexedBL.getTransactionReferenceNumbers());
        assertEquals(1, indexedBL.getTransactionReferenceNumbers().size());
        assertEquals("TRX-001", indexedBL.getTransactionReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add exporter reference number")
    void shouldAddExporterReferenceNumber() {
        // When
        indexedBL.addExporterReferenceNumbers("EXP-001");

        // Then
        assertNotNull(indexedBL.getExportReferenceNumbers());
        assertEquals(1, indexedBL.getExportReferenceNumbers().size());
        assertEquals("EXP-001", indexedBL.getExportReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add exporter license number")
    void shouldAddExporterLicenseNumber() {
        // When
        indexedBL.addExporterLicenseNumbers("LIC-001");

        // Then
        assertNotNull(indexedBL.getExportLicenseReferenceNumbers());
        assertEquals(1, indexedBL.getExportLicenseReferenceNumbers().size());
        assertEquals("LIC-001", indexedBL.getExportLicenseReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add INTTRA SI number")
    void shouldAddInttraSiNumber() {
        // When
        indexedBL.addINTTRASINumbers("SI-001");

        // Then
        assertNotNull(indexedBL.getInttraSINumbers());
        assertEquals(1, indexedBL.getInttraSINumbers().size());
        assertEquals("SI-001", indexedBL.getInttraSINumbers().get(0));
    }

    @Test
    @DisplayName("Should add letter of credit number")
    void shouldAddLetterOfCreditNumber() {
        // When
        indexedBL.addLetterOfCreditNumbers("LC-001");

        // Then
        assertNotNull(indexedBL.getLetterOfCreditNumbers());
        assertEquals(1, indexedBL.getLetterOfCreditNumbers().size());
        assertEquals("LC-001", indexedBL.getLetterOfCreditNumbers().get(0));
    }

    @Test
    @DisplayName("Should add broker reference number")
    void shouldAddBrokerReferenceNumber() {
        // When
        indexedBL.addBrokerReferenceNumbers("BROKER-001");

        // Then
        assertNotNull(indexedBL.getBrokerReferenceNumbers());
        assertEquals(1, indexedBL.getBrokerReferenceNumbers().size());
        assertEquals("BROKER-001", indexedBL.getBrokerReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add government reference number")
    void shouldAddGovtReferenceNumber() {
        // When
        indexedBL.addGovtReferenceNumbers("GOVT-001");

        // Then
        assertNotNull(indexedBL.getGovtReferenceNumbers());
        assertEquals(1, indexedBL.getGovtReferenceNumbers().size());
        assertEquals("GOVT-001", indexedBL.getGovtReferenceNumbers().get(0));
    }

    @Test
    @DisplayName("Should add house bill of lading number")
    void shouldAddHouseBillOfLadingNumber() {
        // When
        indexedBL.addHouseBillOfLadingNumbers("HOUSE-001");

        // Then
        assertNotNull(indexedBL.getHouseBillOfLadingNumbers());
        assertEquals(1, indexedBL.getHouseBillOfLadingNumbers().size());
        assertEquals("HOUSE-001", indexedBL.getHouseBillOfLadingNumbers().get(0));
    }

    @Test
    @DisplayName("Should add vehicle identification number")
    void shouldAddVehicleIdentificationNumber() {
        // When
        indexedBL.addVehicleIdentificationNumbers("VIN-001");

        // Then
        assertNotNull(indexedBL.getVehicleIdentificationNumbers());
        assertEquals(1, indexedBL.getVehicleIdentificationNumbers().size());
        assertEquals("VIN-001", indexedBL.getVehicleIdentificationNumbers().get(0));
    }

    @Test
    @DisplayName("Should add tariff number")
    void shouldAddTariffNumber() {
        // When
        indexedBL.addTariffNumbers("TARIFF-001");

        // Then
        assertNotNull(indexedBL.getTariffNumbers());
        assertEquals(1, indexedBL.getTariffNumbers().size());
        assertEquals("TARIFF-001", indexedBL.getTariffNumbers().get(0));
    }

    @Test
    @DisplayName("Should add invoice number")
    void shouldAddInvoiceNumber() {
        // When
        indexedBL.addInvoiceNumbers("INV-001");

        // Then
        assertNotNull(indexedBL.getInvoiceNumbers());
        assertEquals(1, indexedBL.getInvoiceNumbers().size());
        assertEquals("INV-001", indexedBL.getInvoiceNumbers().get(0));
    }

    @Test
    @DisplayName("Should set carrier party")
    void shouldSetCarrierParty() {
        // Given
        TransactionParty carrier = createParty(CompanyPartyType.Carrier, TEST_COMPANY_ID_1, "Carrier Name", TEST_SCAC);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(carrier));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Carrier Name", result.getCarrierName());
        assertEquals(TEST_COMPANY_ID_1, result.getCarrierId());
        assertEquals(TEST_SCAC, result.getCarrierScac());
    }

    @Test
    @DisplayName("Should set requestor party")
    void shouldSetRequestorParty() {
        // Given
        TransactionParty requestor = createParty(CompanyPartyType.Requestor, TEST_COMPANY_ID_1, "Requestor Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(requestor));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Requestor Name", result.getRequestorName());
        assertEquals(TEST_COMPANY_ID_1, result.getRequestorId());
    }

    @Test
    @DisplayName("Should set consignee party")
    void shouldSetConsigneeParty() {
        // Given
        TransactionParty consignee = createParty(CompanyPartyType.Consignee, TEST_COMPANY_ID_1, "Consignee Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(consignee));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Consignee Name", result.getConsigneeName());
        assertEquals(TEST_COMPANY_ID_1, result.getConsigneeId());
    }

    @Test
    @DisplayName("Should set forwarder party")
    void shouldSetForwarderParty() {
        // Given
        TransactionParty forwarder = createParty(CompanyPartyType.Forwarder, TEST_COMPANY_ID_1, "Forwarder Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(forwarder));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Forwarder Name", result.getForwarderName());
        assertEquals(TEST_COMPANY_ID_1, result.getForwarderId());
    }

    @Test
    @DisplayName("Should set shipper party")
    void shouldSetShipperParty() {
        // Given
        TransactionParty shipper = createParty(CompanyPartyType.Shipper, TEST_COMPANY_ID_1, "Shipper Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(shipper));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Shipper Name", result.getShipperName());
        assertEquals(TEST_COMPANY_ID_1, result.getShipperId());
    }

    @Test
    @DisplayName("Should set contract party")
    void shouldSetContractParty() {
        // Given
        TransactionParty contractParty = createParty(CompanyPartyType.ContractParty, TEST_COMPANY_ID_1, "Contract Party Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(contractParty));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Contract Party Name", result.getContractPartyName());
        assertEquals(TEST_COMPANY_ID_1, result.getContractPartyId());
    }

    @Test
    @DisplayName("Should set freight payer party")
    void shouldSetFreightPayerParty() {
        // Given
        TransactionParty freightPayer = createParty(CompanyPartyType.FreightPayer, TEST_COMPANY_ID_1, "Freight Payer Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(freightPayer));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Freight Payer Name", result.getFreightPayerName());
        assertEquals(TEST_COMPANY_ID_1, result.getFreightPayerId());
    }

    @Test
    @DisplayName("Should set main notify party")
    void shouldSetMainNotifyParty() {
        // Given
        TransactionParty mainNotify = createParty(CompanyPartyType.MainNotifyParty, TEST_COMPANY_ID_1, "Main Notify Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(mainNotify));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Main Notify Name", result.getMainNotifyPartyName());
        assertEquals(TEST_COMPANY_ID_1, result.getMainNotifyPartyId());
    }

    @Test
    @DisplayName("Should set bill of lading recipient party")
    void shouldSetBillOfLadingRecipientParty() {
        // Given
        TransactionParty blRecipient = createParty(CompanyPartyType.BillOfLadingRecipient, TEST_COMPANY_ID_1, "BL Recipient Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(blRecipient));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("BL Recipient Name", result.getBillOfLadingRecipientName());
        assertEquals(TEST_COMPANY_ID_1, result.getBillOfLadingRecipientId());
    }

    @Test
    @DisplayName("Should set exporter party")
    void shouldSetExporterParty() {
        // Given
        TransactionParty exporter = createParty(CompanyPartyType.Exporter, TEST_COMPANY_ID_1, "Exporter Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(exporter));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Exporter Name", result.getExporterName());
        assertEquals(TEST_COMPANY_ID_1, result.getExporterId());
    }

    @Test
    @DisplayName("Should set goods owner party")
    void shouldSetGoodsOwnerParty() {
        // Given
        TransactionParty goodsOwner = createParty(CompanyPartyType.GoodsOwner, TEST_COMPANY_ID_1, "Goods Owner Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(goodsOwner));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("Goods Owner Name", result.getGoodsOwnerName());
        assertEquals(TEST_COMPANY_ID_1, result.getGoodsOwnerId());
    }

    @Test
    @DisplayName("Should set to order party")
    void shouldSetToOrderParty() {
        // Given
        TransactionParty toOrder = createParty(CompanyPartyType.ToOrder, TEST_COMPANY_ID_1, "To Order Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(toOrder));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertEquals("To Order Name", result.getToOrderName());
        assertEquals(TEST_COMPANY_ID_1, result.getToOrderId());
    }

    @Test
    @DisplayName("Should collect companies with access from all parties")
    void shouldCollectCompaniesWithAccess() {
        // Given
        TransactionParty party1 = createParty(CompanyPartyType.Shipper, TEST_COMPANY_ID_1, "Party 1", null);
        TransactionParty party2 = createParty(CompanyPartyType.Consignee, TEST_COMPANY_ID_2, "Party 2", null);
        TransactionParty party3 = createParty(CompanyPartyType.Carrier, null, "Party 3", null);
        
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(party1, party2, party3));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertNotNull(result.getCompaniesWithAccess());
        assertEquals(2, result.getCompaniesWithAccess().size());
        assertTrue(result.getCompaniesWithAccess().contains(TEST_COMPANY_ID_1));
        assertTrue(result.getCompaniesWithAccess().contains(TEST_COMPANY_ID_2));
        assertFalse(result.getCompaniesWithAccess().contains(null));
    }

    @Test
    @DisplayName("Should return inttra reference number as ID")
    void shouldReturnInttraReferenceAsId() {
        // Given
        indexedBL.setInttraReferenceNumber(TEST_INTTRA_REF);

        // When
        String id = indexedBL.getId();

        // Then
        assertEquals(TEST_INTTRA_REF, id);
    }

    @Test
    @DisplayName("Should handle empty references list")
    void shouldHandleEmptyReferencesList() {
        // Given
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setReferences(new ArrayList<>());
        blContract.setParties(new ArrayList<>());

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertNull(result.getBlReferenceNumbers());
        assertNull(result.getCarrierBookingNumbers());
        assertNull(result.getPurchaseOrderNumbers());
    }

    @Test
    @DisplayName("Should handle empty parties list")
    void shouldHandleEmptyPartiesList() {
        // Given
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setReferences(new ArrayList<>());
        blContract.setParties(new ArrayList<>());

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertNull(result.getCarrierName());
        assertNull(result.getShipperName());
        assertNull(result.getConsigneeName());
        assertTrue(result.getCompaniesWithAccess() == null || result.getCompaniesWithAccess().isEmpty());
    }

    @Test
    @DisplayName("Should process all reference types from BLContract")
    void shouldProcessAllReferenceTypes() {
        // Given
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setReferences(createAllReferences());
        blContract.setParties(new ArrayList<>());

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertNotNull(result.getBlReferenceNumbers());
        assertNotNull(result.getForwarderReferenceNumbers());
        assertNotNull(result.getShipperReferenceNumbers());
        assertNotNull(result.getCarrierBookingNumbers());
        assertNotNull(result.getPurchaseOrderNumbers());
        assertNotNull(result.getConsigneeOrderReferenceNumbers());
        assertNotNull(result.getContractReferenceNumbers());
        assertNotNull(result.getTransactionReferenceNumbers());
        assertNotNull(result.getExportReferenceNumbers());
        assertNotNull(result.getExportLicenseReferenceNumbers());
        assertNotNull(result.getInttraSINumbers());
        assertNotNull(result.getLetterOfCreditNumbers());
        assertNotNull(result.getBrokerReferenceNumbers());
        assertNotNull(result.getGovtReferenceNumbers());
        assertNotNull(result.getInvoiceNumbers());
        assertNotNull(result.getHouseBillOfLadingNumbers());
        assertNotNull(result.getVehicleIdentificationNumbers());
        assertNotNull(result.getTariffNumbers());
    }

    @Test
    @DisplayName("Should ignore party types not handled in setParties")
    void shouldIgnoreUnhandledPartyTypes() {
        // Given
        TransactionParty unhandledParty = createParty(CompanyPartyType.Supplier, TEST_COMPANY_ID_1, "Supplier Name", null);
        blContract.setState(State.FinalTransmission);
        blContract.setInttraReference(TEST_INTTRA_REF);
        blContract.setShipmentId(TEST_SHIPMENT_ID);
        blContract.setParties(Arrays.asList(unhandledParty));

        // When
        IndexedBL result = new IndexedBL(blContract, TEST_SI_ID);

        // Then
        assertNull(result.getCarrierName());
        assertNull(result.getShipperName());
        assertNull(result.getConsigneeName());
        // But company ID should still be collected
        assertTrue(result.getCompaniesWithAccess().contains(TEST_COMPANY_ID_1));
    }

    // Helper methods

    private TransactionParty createParty(CompanyPartyType role, String companyId, String name, String scac) {
        TransactionParty party = new TransactionParty();
        party.setPartyRole(role);
        party.setPartyINTTRACompanyId(companyId);
        party.setPartyName(name);
        party.setPartyScac(scac);
        return party;
    }

    private List<Reference> createAllReferences() {
        List<Reference> references = new ArrayList<>();
        references.add(createReference(ReferenceType.BillOfLadingNumber, "BL-001"));
        references.add(createReference(ReferenceType.FreightForwarderRefNumber, "FF-001"));
        references.add(createReference(ReferenceType.ShipperReferenceNumber, "SH-001"));
        references.add(createReference(ReferenceType.BookingNumber, "BK-001"));
        references.add(createReference(ReferenceType.PurchaseOrderNumber, "PO-001"));
        references.add(createReference(ReferenceType.ConsigneeOrderNumber, "CO-001"));
        references.add(createReference(ReferenceType.ContractNumber, "CT-001"));
        references.add(createReference(ReferenceType.TransactionReferenceNumber, "TR-001"));
        references.add(createReference(ReferenceType.ExporterReferenceNumber, "EX-001"));
        references.add(createReference(ReferenceType.ExporterLicenseNumber, "EL-001"));
        references.add(createReference(ReferenceType.INTTRASINumber, "SI-001"));
        references.add(createReference(ReferenceType.LetterOfCreditNumber, "LC-001"));
        references.add(createReference(ReferenceType.BrokerReferenceNumber, "BR-001"));
        references.add(createReference(ReferenceType.GovtReferenceNumber, "GV-001"));
        references.add(createReference(ReferenceType.InvoiceNumber, "IN-001"));
        references.add(createReference(ReferenceType.HouseBillOfLadingNumber, "HB-001"));
        references.add(createReference(ReferenceType.VehicleIdentificationNumber, "VI-001"));
        references.add(createReference(ReferenceType.TariffNumber, "TA-001"));
        return references;
    }

    private List<TransactionParty> createAllParties() {
        List<TransactionParty> parties = new ArrayList<>();
        parties.add(createParty(CompanyPartyType.Carrier, TEST_COMPANY_ID_1, "Carrier", TEST_SCAC));
        parties.add(createParty(CompanyPartyType.Requestor, TEST_COMPANY_ID_2, "Requestor", null));
        parties.add(createParty(CompanyPartyType.Shipper, "COMP-003", "Shipper", null));
        parties.add(createParty(CompanyPartyType.Consignee, "COMP-004", "Consignee", null));
        parties.add(createParty(CompanyPartyType.Forwarder, "COMP-005", "Forwarder", null));
        parties.add(createParty(CompanyPartyType.ContractParty, "COMP-006", "Contract Party", null));
        parties.add(createParty(CompanyPartyType.FreightPayer, "COMP-007", "Freight Payer", null));
        parties.add(createParty(CompanyPartyType.MainNotifyParty, "COMP-008", "Main Notify", null));
        parties.add(createParty(CompanyPartyType.BillOfLadingRecipient, "COMP-009", "BL Recipient", null));
        parties.add(createParty(CompanyPartyType.Exporter, "COMP-010", "Exporter", null));
        parties.add(createParty(CompanyPartyType.GoodsOwner, "COMP-011", "Goods Owner", null));
        parties.add(createParty(CompanyPartyType.ToOrder, "COMP-012", "To Order", null));
        return parties;
    }

    private Reference createReference(ReferenceType type, String value) {
        Reference reference = new Reference();
        reference.setReferenceType(type);
        reference.setReferenceValue(value);
        return reference;
    }
}
