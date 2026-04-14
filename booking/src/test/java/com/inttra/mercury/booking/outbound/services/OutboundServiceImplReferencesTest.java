package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.common.event.Event;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.config.WatermillConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.booking.networkservices.format.FormatService;
import com.inttra.mercury.booking.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.booking.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.webhook.WebHookService;
import com.inttra.mercury.booking.outbound.custom.CustomizationHandler;
import com.inttra.mercury.booking.outbound.email.OutboundEmailSender;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.config.BookingEmailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for reference sanitization (trim whitespace, remove null/blank values)
 * in OutboundServiceImpl and SupplementationUtil outbound flows.
 */
class OutboundServiceImplReferencesTest {

    private OutboundServiceImpl outboundService;
    private SubscriptionService subscriptionService;
    private EventLogger eventLogger;
    private CustomizationHandler customizationHandler;

    @BeforeEach
    void setUp() {
        subscriptionService = mock(SubscriptionService.class);
        eventLogger = mock(EventLogger.class);
        customizationHandler = mock(CustomizationHandler.class);

        outboundService = new OutboundServiceImpl(
                mock(EnrichmentService.class),
                subscriptionService,
                mock(TransformerService.class),
                mock(NetworkParticipantService.class),
                mock(IntegrationProfileService.class),
                mock(FormatService.class),
                mock(OutboundEmailSender.class),
                mock(BlacklistEmailService.class),
                eventLogger,
                mock(SubscriptionConditionEvaluator.class),
                customizationHandler,
                mock(BookingDetailDao.class),
                mock(ExecutorService.class),
                mock(MigrationLogic.class),
                mock(WebHookService.class),
                mock(IntegrationProfileFormatService.class),
                mock(BookingEmailConfig.class),
                mock(PartyNameAddressFormatter.class),
                mock(ServiceHelper.class),
                mock(WatermillConfig.class),
                mock(WatermillService.class),
                mock(OutboundEmailService.class)
        );
    }

    // ====================== trimAndFilterReferences — BookingRequestContract ======================

    @Test
    void trimAndFilterReferences_shouldTrimWhitespaceFromCustomerRefs() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.PurchaseOrderNumber, "  PO123  "),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "  FF-001 ")
        ));
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(2, refs.size());
        assertEquals("PO123", refs.get(0).getReferenceValue());
        assertEquals("FF-001", refs.get(1).getReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldRemoveNullAndBlankCustomerRefs() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                null,
                new BRReference(BRReferenceType.PurchaseOrderNumber, ""),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "   "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null),
                new BRReference(BRReferenceType.ContractPartyReferenceNumber, "VALID-001")
        ));
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, refs.size());
        assertEquals("VALID-001", refs.get(0).getReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleEmptyCustomerRefList() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        List<BRReference> refs = new ArrayList<>();
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertTrue(refs.isEmpty());
    }

    @Test
    void trimAndFilterReferences_shouldHandleNullCustomerRefList() {
        BookingRequestContract contract = mock(BookingRequestContract.class);
        when(contract.getReferences()).thenReturn(null);
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        SupplementationUtil.trimAndFilterReferences(contract);
        // Should not throw NPE
    }

    // ====================== trimAndFilterReferences — ConfirmPendingMessage ======================

    @Test
    void trimAndFilterReferences_shouldTrimWhitespaceFromCarrierConfirmRefs() {
        ConfirmPendingMessage contract = mock(ConfirmPendingMessage.class);
        List<BCReference> refs = new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "  BKG-001  "),
                new BCReference(BCReferenceType.ShipmentID, "\tSI-002\n")
        ));
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(2, refs.size());
        assertEquals("BKG-001", refs.get(0).getReferenceValue());
        assertEquals("SI-002", refs.get(1).getReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldRemoveNullAndBlankCarrierConfirmRefs() {
        ConfirmPendingMessage contract = mock(ConfirmPendingMessage.class);
        List<BCReference> refs = new ArrayList<>(Arrays.asList(
                null,
                new BCReference(BCReferenceType.BookingNumber, null),
                new BCReference(BCReferenceType.ShipmentID, ""),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "  "),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "  VAL-002 \n\t")
        ));
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, refs.size());
        assertEquals("VAL-002", refs.get(0).getReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleEmptyCarrierConfirmRefList() {
        ConfirmPendingMessage contract = mock(ConfirmPendingMessage.class);
        List<BCReference> refs = new ArrayList<>();
        when(contract.getReferences()).thenReturn(refs);
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);

        SupplementationUtil.trimAndFilterReferences(contract);

        assertTrue(refs.isEmpty());
    }

    // ====================== trimAndFilterCustomerReferences ======================

    @Test
    void trimAndFilterCustomerReferences_shouldTrimAndFilter() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.PurchaseOrderNumber, "  PO123  "),
                null,
                new BRReference(BRReferenceType.FreightForwarderRefNumber, ""),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null),
                new BRReference(BRReferenceType.ContractPartyReferenceNumber, "  VAL-002 \n\t")
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        assertEquals(2, result.size());
        assertEquals("PO123", result.get(0).getReferenceValue());
        assertEquals("VAL-002", result.get(1).getReferenceValue());
    }

    @Test
    void trimAndFilterCustomerReferences_shouldReturnEmptyListForNull() {
        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void trimAndFilterCustomerReferences_shouldReturnEmptyListWhenAllBlank() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.PurchaseOrderNumber, ""),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "   "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null)
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        assertTrue(result.isEmpty());
    }

    @Test
    void trimAndFilterCustomerReferences_shouldPreserveValidRefsUnchanged() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.PurchaseOrderNumber, "PO-001"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FF-002")
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        assertEquals(2, result.size());
        assertEquals("PO-001", result.get(0).getReferenceValue());
        assertEquals("FF-002", result.get(1).getReferenceValue());
    }

    // ====================== supplementCarrierReferences stream filtering ======================

    @Test
    void supplementCarrierReferences_shouldFilterBlankAndTrimInStream() {
        // Set up a real ConfirmPendingMessage with references containing whitespace/blanks
        ConfirmPendingMessage copyOfContract = new ConfirmPendingMessage();
        copyOfContract.setBookingState(BookingState.CONFIRM);
        copyOfContract.setReferences(new ArrayList<>());

        BookingRequestContract customerContract = new BookingRequestContract();
        customerContract.setBookingState(BookingState.REQUEST);
        List<BRReference> customerRefs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "  FF-REF  "),
                new BRReference(BRReferenceType.PurchaseOrderNumber, ""),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null)
        ));
        customerContract.setReferences(customerRefs);

        Booking booking = mock(Booking.class);
        when(booking.getLatestCustomerContract()).thenReturn(customerContract);
        when(booking.getLatestCarrierContract()).thenReturn(null);

        SupplementationUtil.supplementCarrierReferences(copyOfContract, booking);
        SupplementationUtil.trimAndFilterReferences(copyOfContract);

        List<BCReference> resultRefs = copyOfContract.getReferences();
        // Only the FF-REF with trimmed value should survive
        boolean hasFF = resultRefs.stream()
                .anyMatch(r -> BCReferenceType.FreightForwarderRefNumber.equals(r.getReferenceType())
                        && "FF-REF".equals(r.getReferenceValue()));
        assertTrue(hasFF, "Should contain trimmed FF reference");

        // Blank and null refs should NOT appear
        boolean hasBlank = resultRefs.stream()
                .anyMatch(r -> r.getReferenceValue() == null || r.getReferenceValue().isBlank());
        assertFalse(hasBlank, "Should not contain blank or null reference values");
    }

    @Test
    void supplementCarrierReferences_shouldHandleAllBlankCustomerRefs() {
        ConfirmPendingMessage copyOfContract = new ConfirmPendingMessage();
        copyOfContract.setBookingState(BookingState.CONFIRM);
        copyOfContract.setReferences(new ArrayList<>());

        BookingRequestContract customerContract = new BookingRequestContract();
        customerContract.setBookingState(BookingState.REQUEST);
        List<BRReference> customerRefs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, ""),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "   "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null)
        ));
        customerContract.setReferences(customerRefs);

        Booking booking = mock(Booking.class);
        when(booking.getLatestCustomerContract()).thenReturn(customerContract);
        when(booking.getLatestCarrierContract()).thenReturn(null);

        SupplementationUtil.supplementCarrierReferences(copyOfContract, booking);
        SupplementationUtil.trimAndFilterReferences(copyOfContract);

        // No supplemented references should appear since all are blank/null
        List<BCReference> resultRefs = copyOfContract.getReferences();
        boolean hasBlank = resultRefs.stream()
                .anyMatch(r -> r.getReferenceValue() == null || r.getReferenceValue().isBlank());
        assertFalse(hasBlank, "Should not contain blank or null reference values");
    }

    // ====================== trimAndFilterReferences — Cargo (GoodsReference) ======================

    @Test
    void trimAndFilterReferences_shouldTrimWhitespaceFromCargoRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        GoodsReference gr1 = new GoodsReference();
        gr1.setType(GoodsReferenceType.PurchaseOrderNumber);
        gr1.setValue("  PO-CARGO-001  ");

        GoodsReference gr2 = new GoodsReference();
        gr2.setType(GoodsReferenceType.StockKeepingUnit);
        gr2.setValue("\tSKU-002\n");

        PackageDetails pkg = new PackageDetails();
        pkg.setGoodsReferences(new ArrayList<>(Arrays.asList(gr1, gr2)));
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(2, pkg.getGoodsReferences().size());
        assertEquals("PO-CARGO-001", pkg.getGoodsReferences().get(0).getValue());
        assertEquals("SKU-002", pkg.getGoodsReferences().get(1).getValue());
    }

    @Test
    void trimAndFilterReferences_shouldRemoveNullAndBlankCargoRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        GoodsReference grBlank = new GoodsReference();
        grBlank.setType(GoodsReferenceType.PurchaseOrderNumber);
        grBlank.setValue("");

        GoodsReference grNull = new GoodsReference();
        grNull.setType(GoodsReferenceType.StockKeepingUnit);
        grNull.setValue(null);

        GoodsReference grSpaces = new GoodsReference();
        grSpaces.setType(GoodsReferenceType.ExportLicenseNumber);
        grSpaces.setValue("   ");

        GoodsReference grValid = new GoodsReference();
        grValid.setType(GoodsReferenceType.VehicleIdentificationNumber);
        grValid.setValue("VIN-VALID");

        PackageDetails pkg = new PackageDetails();
        pkg.setGoodsReferences(new ArrayList<>(Arrays.asList(null, grBlank, grNull, grSpaces, grValid)));
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, pkg.getGoodsReferences().size());
        assertEquals("VIN-VALID", pkg.getGoodsReferences().get(0).getValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleMultiplePackageDetailsWithCargoRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        GoodsReference gr1 = new GoodsReference();
        gr1.setType(GoodsReferenceType.PurchaseOrderNumber);
        gr1.setValue("  PO-1  ");

        PackageDetails pkg1 = new PackageDetails();
        pkg1.setGoodsReferences(new ArrayList<>(List.of(gr1)));

        GoodsReference gr2Blank = new GoodsReference();
        gr2Blank.setType(GoodsReferenceType.StockKeepingUnit);
        gr2Blank.setValue("");

        GoodsReference gr2Valid = new GoodsReference();
        gr2Valid.setType(GoodsReferenceType.VehicleIdentificationNumber);
        gr2Valid.setValue(" VIN-2 ");

        PackageDetails pkg2 = new PackageDetails();
        pkg2.setGoodsReferences(new ArrayList<>(Arrays.asList(gr2Blank, gr2Valid)));

        contract.setPackageDetails(new ArrayList<>(Arrays.asList(pkg1, pkg2)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, pkg1.getGoodsReferences().size());
        assertEquals("PO-1", pkg1.getGoodsReferences().get(0).getValue());

        assertEquals(1, pkg2.getGoodsReferences().size());
        assertEquals("VIN-2", pkg2.getGoodsReferences().get(0).getValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleNullGoodsReferencesList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        PackageDetails pkg = new PackageDetails();
        pkg.setGoodsReferences(null);
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);
        // Should not throw NPE
    }

    @Test
    void trimAndFilterReferences_shouldHandleEmptyPackageDetailsList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>());

        SupplementationUtil.trimAndFilterReferences(contract);
        // Should not throw
    }

    // ====================== trimAndFilterReferences — Equipment (EquipmentReference) ======================

    @Test
    void trimAndFilterReferences_shouldTrimWhitespaceFromEquipmentRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        EquipmentReference er1 = new EquipmentReference("BookingReference", "  BKG-EQ-001  ");
        EquipmentReference er2 = new EquipmentReference("SealNumber", "\tSEAL-002\n");

        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(er1, er2)))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(2, equip.getReferences().size());
        assertEquals("BKG-EQ-001", equip.getReferences().get(0).getEquipmentReferenceValue());
        assertEquals("SEAL-002", equip.getReferences().get(1).getEquipmentReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldRemoveNullAndBlankEquipmentRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        EquipmentReference erBlank = new EquipmentReference("BookingReference", "");
        EquipmentReference erNull = new EquipmentReference("SealNumber", null);
        EquipmentReference erSpaces = new EquipmentReference("ContainerNumber", "   ");
        EquipmentReference erValid = new EquipmentReference("BookingReference", "  VALID-EQ  ");

        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(null, erBlank, erNull, erSpaces, erValid)))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, equip.getReferences().size());
        assertEquals("VALID-EQ", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleMultipleEquipmentsWithRefs() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        EquipmentReference er1 = new EquipmentReference("BookingReference", "  REF-1  ");
        Equipment equip1 = Equipment.builder()
                .references(new ArrayList<>(List.of(er1)))
                .build();

        EquipmentReference er2Blank = new EquipmentReference("SealNumber", "");
        EquipmentReference er2Valid = new EquipmentReference("ContainerNumber", " CNT-2 ");
        Equipment equip2 = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(er2Blank, er2Valid)))
                .build();

        contract.setEquipments(new ArrayList<>(Arrays.asList(equip1, equip2)));

        SupplementationUtil.trimAndFilterReferences(contract);

        assertEquals(1, equip1.getReferences().size());
        assertEquals("REF-1", equip1.getReferences().get(0).getEquipmentReferenceValue());

        assertEquals(1, equip2.getReferences().size());
        assertEquals("CNT-2", equip2.getReferences().get(0).getEquipmentReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldHandleNullEquipmentRefsList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        Equipment equip = Equipment.builder()
                .references(null)
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);
        // Should not throw NPE
    }

    @Test
    void trimAndFilterReferences_shouldHandleEmptyEquipmentList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>());

        SupplementationUtil.trimAndFilterReferences(contract);
        // Should not throw
    }

    // ====================== trimAndFilterReferences — All three levels combined ======================

    @Test
    void trimAndFilterReferences_shouldSanitizeAllThreeLevelsTogether() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);

        // Header refs
        List<BRReference> headerRefs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.PurchaseOrderNumber, "  PO-HDR  "),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "")
        ));
        contract.setReferences(headerRefs);

        // Cargo refs
        GoodsReference gr = new GoodsReference();
        gr.setType(GoodsReferenceType.PurchaseOrderNumber);
        gr.setValue("  PO-CARGO  ");
        GoodsReference grBlank = new GoodsReference();
        grBlank.setType(GoodsReferenceType.StockKeepingUnit);
        grBlank.setValue(null);
        PackageDetails pkg = new PackageDetails();
        pkg.setGoodsReferences(new ArrayList<>(Arrays.asList(gr, grBlank)));
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        // Equipment refs
        EquipmentReference er = new EquipmentReference("BookingReference", "  REF-EQ  ");
        EquipmentReference erBlank = new EquipmentReference("SealNumber", "   ");
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(er, erBlank)))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        // Header: blank removed, valid trimmed
        assertEquals(1, contract.getReferences().size());
        assertEquals("PO-HDR", contract.getReferences().get(0).getReferenceValue());

        // Cargo: null-value removed, valid trimmed
        assertEquals(1, pkg.getGoodsReferences().size());
        assertEquals("PO-CARGO", pkg.getGoodsReferences().get(0).getValue());

        // Equipment: blank removed, valid trimmed
        assertEquals(1, equip.getReferences().size());
        assertEquals("REF-EQ", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    @Test
    void trimAndFilterReferences_shouldSanitizeCargoAndEquipmentForConfirmMessage() {
        ConfirmPendingMessage contract = new ConfirmPendingMessage();
        contract.setBookingState(BookingState.CONFIRM);

        // Header refs
        List<BCReference> headerRefs = new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "  BKG-001  "),
                new BCReference(BCReferenceType.ShipmentID, "")
        ));
        contract.setReferences(headerRefs);

        // Cargo refs
        GoodsReference gr = new GoodsReference();
        gr.setType(GoodsReferenceType.PurchaseOrderNumber);
        gr.setValue("  CARGO-CONFIRM  ");
        PackageDetails pkg = new PackageDetails();
        pkg.setGoodsReferences(new ArrayList<>(List.of(gr)));
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        // Equipment refs
        EquipmentReference er = new EquipmentReference("SealNumber", "  SEAL-CONFIRM  ");
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(List.of(er)))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        // Header
        assertEquals(1, contract.getReferences().size());
        assertEquals("BKG-001", contract.getReferences().get(0).getReferenceValue());

        // Cargo
        assertEquals(1, pkg.getGoodsReferences().size());
        assertEquals("CARGO-CONFIRM", pkg.getGoodsReferences().get(0).getValue());

        // Equipment
        assertEquals(1, equip.getReferences().size());
        assertEquals("SEAL-CONFIRM", equip.getReferences().get(0).getEquipmentReferenceValue());
    }
}
