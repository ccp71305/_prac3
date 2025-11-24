package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICarriage;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SITransport;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIStateType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link IndexedSI} following custom-instructions
 * patterns.
 * Covers: constructor validation, all reference type mappings, party role
 * mappings,
 * add methods, object methods, performance, concurrency, and edge cases.
 */
class IndexedSITest {

    private SIContract baseContract;

    @BeforeEach
    void setUp() {
        baseContract = createMinimalContract("INTTRA-BASE", SIStateType.ORIGINAL);
    }

    // ========== Constructor Tests ==========

    @Test
    @DisplayName("Test no-args constructor creates empty IndexedSI")
    void testNoArgsConstructor() {
        IndexedSI indexed = new IndexedSI();
        assertNotNull(indexed);
        assertNull(indexed.getInttraReferenceNumber());
    }

    @Test
    @DisplayName("Test constructor with minimal contract sets basic fields")
    void testConstructorMinimal() {
        IndexedSI indexed = new IndexedSI(baseContract, "SI-123");
        assertAll(
                () -> assertEquals("SI-123", indexed.getSiId()),
                () -> assertEquals("ORIGINAL", indexed.getState()),
                () -> assertEquals("INTTRA-BASE", indexed.getInttraReferenceNumber()),
                () -> assertEquals("INTTRA-BASE", indexed.getId()),
                () -> assertEquals("System", indexed.getLastModifiedBy()),
                () -> assertNotNull(indexed.getLastModifiedDateUtc()));
    }

    @Test
    @DisplayName("Test constructor with parties populates party fields")
    void testConstructorWithParties() {
        baseContract.setParties(createTestParties());
        IndexedSI indexed = new IndexedSI(baseContract, "SI-PARTY");
        assertAll(
                () -> assertEquals("Carrier Co", indexed.getCarrierName()),
                () -> assertEquals("CARR", indexed.getCarrierScac()),
                () -> assertEquals("100", indexed.getCarrierId()),
                () -> assertEquals("Requestor Co", indexed.getRequestorName()),
                () -> assertEquals("101", indexed.getRequestorId()),
                () -> assertEquals("Consignee Co", indexed.getConsigneeName()),
                () -> assertEquals("Forwarder Co", indexed.getForwarderName()),
                () -> assertEquals("Shipper Co", indexed.getShipperName()),
                () -> assertEquals("Contract Co", indexed.getContractPartyName()),
                () -> assertNotNull(indexed.getCompaniesWithAccess()),
                () -> assertEquals(6, indexed.getCompaniesWithAccess().size()));
    }

    @Test
    @DisplayName("Test constructor with transport sets vessel fields")
    void testConstructorWithTransport() {
        SICarriage carriage = SICarriage.builder()
                .vesselName("MV PACIFIC")
                .conveyanceNumber("V123")
                .build();
        baseContract.setTransport(SITransport.builder().carriage(carriage).build());
        IndexedSI indexed = new IndexedSI(baseContract, "SI-VESSEL");
        assertAll(
                () -> assertEquals("MV PACIFIC", indexed.getMainCarriageVesselName()),
                () -> assertEquals("V123", indexed.getMainCarriageConveyanceNumber()));
    }

    // ========== Reference Type Mapping Tests ==========

    @ParameterizedTest
    @EnumSource(SIReferenceType.class)
    @DisplayName("Test all SIReferenceType enum values map correctly")
    void testAllReferenceTypesMapping(SIReferenceType refType) {
        List<SIReference> refs = Collections.singletonList(
                SIReference.builder()
                        .referenceType(refType)
                        .referenceValue("REF-" + refType.name())
                        .build());
        baseContract.setReferences(refs);
        IndexedSI indexed = new IndexedSI(baseContract, "SI-REF");

        switch (refType) {
            case BillOfLadingNumber:
                assertNotNull(indexed.getBlReferenceNumbers());
                assertTrue(indexed.getBlReferenceNumbers().contains("REF-BillOfLadingNumber"));
                break;
            case FreightForwarderRefNumber:
                assertNotNull(indexed.getForwarderReferenceNumbers());
                assertTrue(indexed.getForwarderReferenceNumbers().contains("REF-FreightForwarderRefNumber"));
                break;
            case ShipmentID:
                assertEquals("REF-ShipmentID", indexed.getShipmentId());
                break;
            case ShipperReferenceNumber:
                assertNotNull(indexed.getShipperReferenceNumbers());
                assertTrue(indexed.getShipperReferenceNumbers().contains("REF-ShipperReferenceNumber"));
                break;
            case BookingNumber:
                assertNotNull(indexed.getCarrierBookingNumbers());
                assertTrue(indexed.getCarrierBookingNumbers().contains("REF-BookingNumber"));
                break;
            case ContractNumber:
                assertNotNull(indexed.getContractReferenceNumbers());
                assertTrue(indexed.getContractReferenceNumbers().contains("REF-ContractNumber"));
                break;
            case LetterOfCreditNumber:
                assertNotNull(indexed.getLetterOfCreditNumbers());
                assertTrue(indexed.getLetterOfCreditNumbers().contains("REF-LetterOfCreditNumber"));
                break;
            case InternalTransactionNumber:
                assertNotNull(indexed.getTransactionReferenceNumbers());
                assertTrue(indexed.getTransactionReferenceNumbers().contains("REF-InternalTransactionNumber"));
                break;
            case BrokerReferenceNumber:
                assertNotNull(indexed.getBrokerReferenceNumbers());
                assertTrue(indexed.getBrokerReferenceNumbers().contains("REF-BrokerReferenceNumber"));
                break;
            case ConsigneeOrderNumber:
                assertNotNull(indexed.getConsigneeOrderReferenceNumbers());
                assertTrue(indexed.getConsigneeOrderReferenceNumbers().contains("REF-ConsigneeOrderNumber"));
                break;
            case ExportersReferenceNumber:
                assertNotNull(indexed.getExportReferenceNumbers());
                assertTrue(indexed.getExportReferenceNumbers().contains("REF-ExportersReferenceNumber"));
                break;
            case ExportLicenseNumber:
                assertNotNull(indexed.getExportLicenseReferenceNumbers());
                assertTrue(indexed.getExportLicenseReferenceNumbers().contains("REF-ExportLicenseNumber"));
                break;
            case GovtAssignedIdentifier:
                assertNotNull(indexed.getGovtReferenceNumbers());
                assertTrue(indexed.getGovtReferenceNumbers().contains("REF-GovtAssignedIdentifier"));
                break;
            case InvoiceNumber:
                assertNotNull(indexed.getInvoiceNumbers());
                assertTrue(indexed.getInvoiceNumbers().contains("REF-InvoiceNumber"));
                break;
            case PurchaseOrderNumber:
                assertNotNull(indexed.getPurchaseOrderNumbers());
                assertTrue(indexed.getPurchaseOrderNumbers().contains("REF-PurchaseOrderNumber"));
                break;
        }
    }

    @Test
    @DisplayName("Test multiple references of same type accumulate")
    void testMultipleReferencesAccumulate() {
        List<SIReference> refs = Arrays.asList(
                SIReference.builder().referenceType(SIReferenceType.BookingNumber).referenceValue("BK-1").build(),
                SIReference.builder().referenceType(SIReferenceType.BookingNumber).referenceValue("BK-2").build(),
                SIReference.builder().referenceType(SIReferenceType.BookingNumber).referenceValue("BK-3").build());
        baseContract.setReferences(refs);
        IndexedSI indexed = new IndexedSI(baseContract, "SI-MULTI");
        assertAll(
                () -> assertNotNull(indexed.getCarrierBookingNumbers()),
                () -> assertEquals(3, indexed.getCarrierBookingNumbers().size()),
                () -> assertTrue(indexed.getCarrierBookingNumbers().contains("BK-1")),
                () -> assertTrue(indexed.getCarrierBookingNumbers().contains("BK-2")),
                () -> assertTrue(indexed.getCarrierBookingNumbers().contains("BK-3")));
    }

    // ========== Add Method Tests ==========

    @Test
    @DisplayName("Test addContractReferenceNumbers initializes list and adds value")
    void testAddContractReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addContractReferenceNumbers("CTR-1");
        indexed.addContractReferenceNumbers("CTR-2");
        assertAll(
                () -> assertNotNull(indexed.getContractReferenceNumbers()),
                () -> assertEquals(2, indexed.getContractReferenceNumbers().size()),
                () -> assertTrue(indexed.getContractReferenceNumbers().contains("CTR-1")));
    }

    @Test
    @DisplayName("Test addLetterOfCreditNumbers initializes list and adds value")
    void testAddLetterOfCreditNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addLetterOfCreditNumbers("LC-1");
        assertNotNull(indexed.getLetterOfCreditNumbers());
        assertEquals(1, indexed.getLetterOfCreditNumbers().size());
    }

    @Test
    @DisplayName("Test addTransactionReferenceNumbers initializes list and adds value")
    void testAddTransactionReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addTransactionReferenceNumbers("TXN-1");
        assertNotNull(indexed.getTransactionReferenceNumbers());
        assertTrue(indexed.getTransactionReferenceNumbers().contains("TXN-1"));
    }

    @Test
    @DisplayName("Test addBrokerReferenceNumbers initializes list and adds value")
    void testAddBrokerReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addBrokerReferenceNumbers("BRK-1");
        assertNotNull(indexed.getBrokerReferenceNumbers());
        assertTrue(indexed.getBrokerReferenceNumbers().contains("BRK-1"));
    }

    @Test
    @DisplayName("Test addConsigneeOrderReferenceNumbers initializes list and adds value")
    void testAddConsigneeOrderReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addConsigneeOrderReferenceNumbers("CNS-1");
        assertNotNull(indexed.getConsigneeOrderReferenceNumbers());
        assertTrue(indexed.getConsigneeOrderReferenceNumbers().contains("CNS-1"));
    }

    @Test
    @DisplayName("Test addExportReferenceNumbers initializes list and adds value")
    void testAddExportReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addExportReferenceNumbers("EXP-1");
        assertNotNull(indexed.getExportReferenceNumbers());
        assertTrue(indexed.getExportReferenceNumbers().contains("EXP-1"));
    }

    @Test
    @DisplayName("Test addExportLicenseReferenceNumbers initializes list and adds value")
    void testAddExportLicenseReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addExportLicenseReferenceNumbers("LIC-1");
        assertNotNull(indexed.getExportLicenseReferenceNumbers());
        assertTrue(indexed.getExportLicenseReferenceNumbers().contains("LIC-1"));
    }

    @Test
    @DisplayName("Test addGovtReferenceNumbers initializes list and adds value")
    void testAddGovtReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addGovtReferenceNumbers("GOV-1");
        assertNotNull(indexed.getGovtReferenceNumbers());
        assertTrue(indexed.getGovtReferenceNumbers().contains("GOV-1"));
    }

    @Test
    @DisplayName("Test addIinvoiceNumbers initializes list and adds value")
    void testAddInvoiceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addIinvoiceNumbers("INV-1");
        assertNotNull(indexed.getInvoiceNumbers());
        assertTrue(indexed.getInvoiceNumbers().contains("INV-1"));
    }

    @Test
    @DisplayName("Test addPurchaseOrderNumbers initializes list and adds value")
    void testAddPurchaseOrderNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addPurchaseOrderNumbers("PO-1");
        assertNotNull(indexed.getPurchaseOrderNumbers());
        assertTrue(indexed.getPurchaseOrderNumbers().contains("PO-1"));
    }

    @Test
    @DisplayName("Test addCarrierBookingNumbers initializes list and adds value")
    void testAddCarrierBookingNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addCarrierBookingNumbers("BK-1");
        assertNotNull(indexed.getCarrierBookingNumbers());
        assertTrue(indexed.getCarrierBookingNumbers().contains("BK-1"));
    }

    @Test
    @DisplayName("Test addBlReferenceNumbers initializes list and adds value")
    void testAddBlReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addBlReferenceNumbers("BL-1");
        assertNotNull(indexed.getBlReferenceNumbers());
        assertTrue(indexed.getBlReferenceNumbers().contains("BL-1"));
    }

    @Test
    @DisplayName("Test addForwarderReferenceNumbers initializes list and adds value")
    void testAddForwarderReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addForwarderReferenceNumbers("FWD-1");
        assertNotNull(indexed.getForwarderReferenceNumbers());
        assertTrue(indexed.getForwarderReferenceNumbers().contains("FWD-1"));
    }

    @Test
    @DisplayName("Test addShipperReferenceNumbers initializes list and adds value")
    void testAddShipperReferenceNumbers() {
        IndexedSI indexed = new IndexedSI();
        indexed.addShipperReferenceNumbers("SHP-1");
        assertNotNull(indexed.getShipperReferenceNumbers());
        assertTrue(indexed.getShipperReferenceNumbers().contains("SHP-1"));
    }

    // ========== Party Mapping Tests ==========

    @Test
    @DisplayName("Test party with null company ID is handled gracefully")
    void testPartyWithNullCompanyId() {
        List<TransactionParty> parties = Collections.singletonList(
                TransactionParty.builder()
                        .partyRole("Carrier")
                        .partyName1("Carrier Co")
                        .partyINTTRACompanyId(null)
                        .build());
        baseContract.setParties(parties);
        IndexedSI indexed = new IndexedSI(baseContract, "SI-NULL");
        assertAll(
                () -> assertEquals("Carrier Co", indexed.getCarrierName()),
                () -> assertNotNull(indexed.getCompaniesWithAccess()),
                () -> assertEquals(0, indexed.getCompaniesWithAccess().size()));
    }

    @Test
    @DisplayName("Test multiple parties of different roles populate correctly")
    void testMultiplePartyRoles() {
        baseContract.setParties(createTestParties());
        IndexedSI indexed = new IndexedSI(baseContract, "SI-ROLES");
        assertAll(
                () -> assertEquals("Carrier Co", indexed.getCarrierName()),
                () -> assertEquals("Requestor Co", indexed.getRequestorName()),
                () -> assertEquals("Consignee Co", indexed.getConsigneeName()),
                () -> assertEquals("Forwarder Co", indexed.getForwarderName()),
                () -> assertEquals("Shipper Co", indexed.getShipperName()),
                () -> assertEquals("Contract Co", indexed.getContractPartyName()));
    }

    // ========== Edge Case Tests ==========

    @Test
    @DisplayName("Test empty references list")
    void testEmptyReferencesList() {
        baseContract.setReferences(Collections.emptyList());
        IndexedSI indexed = new IndexedSI(baseContract, "SI-EMPTY");
        assertAll(
                () -> assertNull(indexed.getCarrierBookingNumbers()),
                () -> assertNull(indexed.getShipperReferenceNumbers()),
                () -> assertNull(indexed.getShipmentId()));
    }

    @Test
    @DisplayName("Test empty parties list")
    void testEmptyPartiesList() {
        baseContract.setParties(Collections.emptyList());
        IndexedSI indexed = new IndexedSI(baseContract, "SI-NOPARTY");
        assertAll(
                () -> assertNull(indexed.getCarrierName()),
                () -> assertNull(indexed.getRequestorName()),
                () -> assertNull(indexed.getCompaniesWithAccess()));
    }

    @Test
    @DisplayName("Test getId returns inttraReferenceNumber")
    void testGetIdReturnsInttraRef() {
        IndexedSI indexed = new IndexedSI();
        indexed.setInttraReferenceNumber("TEST-REF-123");
        assertEquals("TEST-REF-123", indexed.getId());
    }

    // ========== Object Methods Tests ==========

    @Test
    @DisplayName("Test equals, hashCode, toString for Lombok @Data")
    void testObjectMethods() {
        IndexedSI indexed1 = new IndexedSI(baseContract, "SI-OBJ");
        IndexedSI indexed2 = new IndexedSI(baseContract, "SI-OBJ");
        assertAll(
                () -> assertEquals(indexed1, indexed2),
                () -> assertEquals(indexed1.hashCode(), indexed2.hashCode()),
                () -> assertTrue(indexed1.toString().contains("INTTRA-BASE")));
    }

    @Test
    @DisplayName("Test equals with different values")
    void testObjectMethodsDifferentValues() {
        IndexedSI indexed1 = new IndexedSI(baseContract, "SI-1");
        SIContract contract2 = createMinimalContract("INTTRA-DIFF", SIStateType.REPLACE);
        IndexedSI indexed2 = new IndexedSI(contract2, "SI-2");
        assertTrue(!indexed1.equals(indexed2));
    }

    // ========== Performance Tests ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 IndexedSI constructions")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testPerformanceConstruction() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;

        for (int i = 0; i < iterations; i++) {
            SIContract contract = createVariedContract(i);
            IndexedSI indexed = new IndexedSI(contract, "SI-" + i);
            assertNotNull(indexed.getId());
        }

        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000, "1000 constructions should complete within 2 seconds");
    }

    // ========== Concurrency Tests ==========

    @Test
    @DisplayName("Concurrent IndexedSI construction with 15 threads")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testConcurrentConstruction() throws InterruptedException {
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    SIContract contract = createVariedContract(threadId);
                    IndexedSI indexed = new IndexedSI(contract, "SI-THREAD-" + threadId);
                    if (indexed.getId() != null) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
    }

    // ========== Helper Methods ==========

    private SIContract createMinimalContract(String inttraRef, SIStateType state) {
        SIContract contract = new SIContract();
        contract.setSiStateType(state);
        contract.setInttraReference(inttraRef);
        contract.setReferences(Collections.emptyList());
        contract.setParties(Collections.emptyList());
        SICarriage carriage = SICarriage.builder()
                .vesselName("VESSEL-" + inttraRef)
                .conveyanceNumber("CONV-" + inttraRef)
                .build();
        contract.setTransport(SITransport.builder().carriage(carriage).build());
        contract.setMessageDatetime(new Date(LocalDateTime.now()));
        return contract;
    }

    private SIContract createVariedContract(int iteration) {
        SIStateType[] states = SIStateType.values();
        return createMinimalContract("INTTRA-" + iteration, states[iteration % states.length]);
    }

    private List<TransactionParty> createTestParties() {
        return Arrays.asList(
                TransactionParty.builder()
                        .partyRole("Carrier")
                        .partyName1("Carrier Co")
                        .partyScac("CARR")
                        .partyINTTRACompanyId("100")
                        .build(),
                TransactionParty.builder()
                        .partyRole("Requestor")
                        .partyName1("Requestor Co")
                        .partyINTTRACompanyId("101")
                        .build(),
                TransactionParty.builder()
                        .partyRole("Consignee")
                        .partyName1("Consignee Co")
                        .partyINTTRACompanyId("102")
                        .build(),
                TransactionParty.builder()
                        .partyRole("Forwarder")
                        .partyName1("Forwarder Co")
                        .partyINTTRACompanyId("103")
                        .build(),
                TransactionParty.builder()
                        .partyRole("Shipper")
                        .partyName1("Shipper Co")
                        .partyINTTRACompanyId("104")
                        .build(),
                TransactionParty.builder()
                        .partyRole("ContractParty")
                        .partyName1("Contract Co")
                        .partyINTTRACompanyId("105")
                        .build());
    }
}
