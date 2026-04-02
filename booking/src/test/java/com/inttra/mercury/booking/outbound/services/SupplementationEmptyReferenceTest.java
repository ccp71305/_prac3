package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.util.CollectionSupport;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for SupplementationUtil.trimAndFilterReferences() and supplementCarrierReferences().
 *
 * trimAndFilterReferences handles three levels:
 *   1. Header references  — BRReference (customer) / BCReference (carrier)
 *   2. Cargo references   — GoodsReference inside PackageDetails
 *   3. Equipment references — EquipmentReference inside Equipment
 *
 * Each level: removes null elements, removes refs with blank values, trims valid values.
 */
public class SupplementationEmptyReferenceTest {

    // ========================================================================================
    // 1. Header — BookingRequestContract (BRReference)
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_customer_mixedNullEmptyWhitespaceValid_keepsOnlyValid() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.ContractNumber, "21-4815"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null),
                new BRReference(BRReferenceType.ShipperReferenceNumber, ""),
                new BRReference(BRReferenceType.OutboundBookingAgentRefNumber, "   "),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "\t"),
                new BRReference(BRReferenceType.BookingNumber, "  BN-001  ")
        )));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(2, contract.getReferences().size());
        Assertions.assertEquals("21-4815", contract.getReferences().get(0).getReferenceValue());
        Assertions.assertEquals("BN-001", contract.getReferences().get(1).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_customer_allInvalid_resultsInEmptyList() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null),
                new BRReference(BRReferenceType.ShipperReferenceNumber, ""),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "  ")
        )));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertTrue(contract.getReferences().isEmpty());
    }

    @Test
    public void trimAndFilterReferences_customer_nullAndEmptyListSafe() {
        BookingRequestContract nullListContract = new BookingRequestContract();
        nullListContract.setBookingState(BookingState.REQUEST);
        nullListContract.setReferences(null);
        SupplementationUtil.trimAndFilterReferences(nullListContract);
        Assertions.assertNull(nullListContract.getReferences());

        BookingRequestContract emptyListContract = new BookingRequestContract();
        emptyListContract.setBookingState(BookingState.REQUEST);
        emptyListContract.setReferences(new ArrayList<>());
        SupplementationUtil.trimAndFilterReferences(emptyListContract);
        Assertions.assertTrue(emptyListContract.getReferences().isEmpty());
    }

    @Test
    public void trimAndFilterReferences_customer_allValidPreservedAndTrimmed() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FF-001"),
                new BRReference(BRReferenceType.ShipperReferenceNumber, " SI-001 "),
                new BRReference(BRReferenceType.BookingNumber, "BN-001")
        )));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(3, contract.getReferences().size());
        Assertions.assertEquals("SI-001", contract.getReferences().get(1).getReferenceValue());
    }

    // ========================================================================================
    // 2. Header — ConfirmPendingMessage (BCReference)
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_carrierConfirm_mixedNullEmptyWhitespaceValid() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "BN-001"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null),
                new BCReference(BCReferenceType.ShipperReferenceNumber, ""),
                new BCReference(BCReferenceType.ConsigneeReferenceNumber, "   "),
                new BCReference(BCReferenceType.PurchaseOrderNumber, " PO-001 ")
        )));

        SupplementationUtil.trimAndFilterReferences(confirm);

        Assertions.assertEquals(2, confirm.getReferences().size());
        Assertions.assertEquals("BN-001", confirm.getReferences().get(0).getReferenceValue());
        Assertions.assertEquals("PO-001", confirm.getReferences().get(1).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_carrierConfirm_nullListSafe() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(null);

        SupplementationUtil.trimAndFilterReferences(confirm);

        Assertions.assertNull(confirm.getReferences());
    }

    // ========================================================================================
    // 3. Header — DeclineReplaceMessage (BCReference)
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_decline_mixedNullEmptyValid() {
        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, " BN-001 "),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null),
                new BCReference(BCReferenceType.PurchaseOrderNumber, "")
        )));

        SupplementationUtil.trimAndFilterReferences(decline);

        Assertions.assertEquals(1, decline.getReferences().size());
        Assertions.assertEquals("BN-001", decline.getReferences().get(0).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_decline_nullListSafe() {
        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setReferences(null);

        SupplementationUtil.trimAndFilterReferences(decline);

        Assertions.assertNull(decline.getReferences());
    }

    // ========================================================================================
    // 4. Cargo — GoodsReference in PackageDetails
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_cargo_removesNullEmptyBlankAndTrimsValid() {
        GoodsReference valid = new GoodsReference();
        valid.setType(GoodsReferenceType.PurchaseOrderNumber);
        valid.setValue("  PO-001  ");

        GoodsReference nullValue = new GoodsReference();
        nullValue.setType(GoodsReferenceType.VehicleIdentificationNumber);
        nullValue.setValue(null);

        GoodsReference emptyValue = new GoodsReference();
        emptyValue.setType(GoodsReferenceType.ExportLicenseNumber);
        emptyValue.setValue("");

        GoodsReference whitespace = new GoodsReference();
        whitespace.setType(GoodsReferenceType.StockKeepingUnit);
        whitespace.setValue("   ");

        PackageDetails pkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(Arrays.asList(valid, nullValue, emptyValue, whitespace)))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, pkg.getGoodsReferences().size());
        Assertions.assertEquals("PO-001", pkg.getGoodsReferences().get(0).getValue());
    }

    @Test
    public void trimAndFilterReferences_cargo_allInvalid_resultsInEmptyList() {
        GoodsReference nullRef = new GoodsReference();
        nullRef.setType(GoodsReferenceType.PurchaseOrderNumber);
        nullRef.setValue(null);

        GoodsReference emptyRef = new GoodsReference();
        emptyRef.setType(GoodsReferenceType.VehicleIdentificationNumber);
        emptyRef.setValue("");

        PackageDetails pkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(Arrays.asList(nullRef, emptyRef)))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertTrue(pkg.getGoodsReferences().isEmpty());
    }

    @Test
    public void trimAndFilterReferences_cargo_nullGoodsReferenceListSafe() {
        PackageDetails pkg = PackageDetails.builder().goodsReferences(null).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertNull(pkg.getGoodsReferences());
    }

    @Test
    public void trimAndFilterReferences_cargo_multiplePackages_eachSanitizedIndependently() {
        GoodsReference valid1 = new GoodsReference();
        valid1.setType(GoodsReferenceType.PurchaseOrderNumber);
        valid1.setValue("PO-001");
        GoodsReference invalid1 = new GoodsReference();
        invalid1.setType(GoodsReferenceType.StockKeepingUnit);
        invalid1.setValue(null);
        PackageDetails pkg1 = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(Arrays.asList(valid1, invalid1)))
                .build();

        GoodsReference invalid2 = new GoodsReference();
        invalid2.setType(GoodsReferenceType.ExportLicenseNumber);
        invalid2.setValue("");
        PackageDetails pkg2 = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(List.of(invalid2)))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>(Arrays.asList(pkg1, pkg2)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, pkg1.getGoodsReferences().size());
        Assertions.assertEquals("PO-001", pkg1.getGoodsReferences().get(0).getValue());
        Assertions.assertTrue(pkg2.getGoodsReferences().isEmpty());
    }

    @Test
    public void trimAndFilterReferences_cargo_confirmPending_removesAndTrims() {
        GoodsReference valid = new GoodsReference();
        valid.setType(GoodsReferenceType.PurchaseOrderNumber);
        valid.setValue(" PO-CARRIER ");

        GoodsReference blank = new GoodsReference();
        blank.setType(GoodsReferenceType.StockKeepingUnit);
        blank.setValue("  ");

        PackageDetails pkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(Arrays.asList(valid, blank)))
                .build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(confirm);

        Assertions.assertEquals(1, pkg.getGoodsReferences().size());
        Assertions.assertEquals("PO-CARRIER", pkg.getGoodsReferences().get(0).getValue());
    }

    // ========================================================================================
    // 5. Equipment — EquipmentReference in Equipment
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_equipment_removesNullEmptyBlankAndTrimsValid() {
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), "  PO-001  "),
                        new EquipmentReference(EquipmentReferenceType.VehicleIdentificationNumber.name(), null),
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), ""),
                        new EquipmentReference(EquipmentReferenceType.UniqueConsignmentNumber.name(), "   ")
                )))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, equip.getReferences().size());
        Assertions.assertEquals("PO-001", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_equipment_allInvalid_resultsInEmptyList() {
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), null),
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), ""),
                        new EquipmentReference(EquipmentReferenceType.UniqueConsignmentNumber.name(), "\t")
                )))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertTrue(equip.getReferences().isEmpty());
    }

    @Test
    public void trimAndFilterReferences_equipment_nullReferenceListSafe() {
        Equipment equip = Equipment.builder().references(null).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertNull(equip.getReferences());
    }

    @Test
    public void trimAndFilterReferences_equipment_multipleEquipments_eachSanitizedIndependently() {
        Equipment equip1 = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-001"),
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), null)
                )))
                .build();

        Equipment equip2 = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.VehicleIdentificationNumber.name(), ""),
                        new EquipmentReference(EquipmentReferenceType.UniqueConsignmentNumber.name(), "UCN-002")
                )))
                .build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>(Arrays.asList(equip1, equip2)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, equip1.getReferences().size());
        Assertions.assertEquals("PO-001", equip1.getReferences().get(0).getEquipmentReferenceValue());
        Assertions.assertEquals(1, equip2.getReferences().size());
        Assertions.assertEquals("UCN-002", equip2.getReferences().get(0).getEquipmentReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_equipment_confirmPending_removesAndTrims() {
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), " CLR-001 "),
                        new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), null)
                )))
                .build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(confirm);

        Assertions.assertEquals(1, equip.getReferences().size());
        Assertions.assertEquals("CLR-001", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    // ========================================================================================
    // 6. All levels combined — header + cargo + equipment sanitized together
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_allLevels_headerCargoEquipment() {
        // Header: mixed valid and invalid
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.ContractNumber, "CT-001"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null)
        )));

        // Cargo: mixed valid and invalid
        GoodsReference validGoods = new GoodsReference();
        validGoods.setType(GoodsReferenceType.PurchaseOrderNumber);
        validGoods.setValue(" GOODS-PO ");
        GoodsReference invalidGoods = new GoodsReference();
        invalidGoods.setType(GoodsReferenceType.StockKeepingUnit);
        invalidGoods.setValue("");
        PackageDetails pkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(Arrays.asList(validGoods, invalidGoods)))
                .build();
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        // Equipment: mixed valid and invalid
        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(Arrays.asList(
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), " CLR-001 "),
                        new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), null)
                )))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        // Header
        Assertions.assertEquals(1, contract.getReferences().size());
        Assertions.assertEquals("CT-001", contract.getReferences().get(0).getReferenceValue());

        // Cargo
        Assertions.assertEquals(1, pkg.getGoodsReferences().size());
        Assertions.assertEquals("GOODS-PO", pkg.getGoodsReferences().get(0).getValue());

        // Equipment
        Assertions.assertEquals(1, equip.getReferences().size());
        Assertions.assertEquals("CLR-001", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    // ========================================================================================
    // 7. supplementCarrierReferences — blank customer refs not propagated to carrier
    // ========================================================================================

    @Test
    public void supplementCarrierReferences_nullEmptyCustomerRefs_notInCarrierConfirm() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.ContractNumber, "21-4815"),
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null),
                new BRReference(BRReferenceType.ShipperReferenceNumber, ""),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "   ")
        ));
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(new ArrayList<>(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "BN-001")
        )));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1));
        SupplementationUtil.supplementCarrierReferences(confirm, booking);
        SupplementationUtil.trimAndFilterReferences(confirm);

        for (BCReference ref : confirm.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value in OB");
        }
    }

    @Test
    public void supplementCarrierReferences_carrierBlankRefs_filteredOut() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(new ArrayList<>());
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "BN-001"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null),
                new BCReference(BCReferenceType.ShipperReferenceNumber, ""),
                new BCReference(BCReferenceType.ConsigneeReferenceNumber, "VALID-ANT")
        )));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1));
        SupplementationUtil.supplementCarrierReferences(confirm, booking);
        SupplementationUtil.trimAndFilterReferences(confirm);

        for (BCReference ref : confirm.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value in OB");
        }
    }

    @Test
    public void supplementCarrierReferences_decline_blankCustomerRefs_notPropagated() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "PO-VALID")
        ));
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "BN-001")
        ));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        BookingDetail detail2 = new BookingDetail();
        detail2.setState(BookingState.DECLINE);
        detail2.setPayload(decline);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1, detail2));
        SupplementationUtil.supplementCarrierReferences(decline, booking);
        SupplementationUtil.trimAndFilterReferences(decline);

        for (BCReference ref : decline.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value in decline OB");
        }
    }

    @Test
    public void supplementCarrierReferences_bothSidesNull_noBlankRefInOB() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null)
        ));
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(new ArrayList<>(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "BN-001"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null)
        )));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1));
        SupplementationUtil.supplementCarrierReferences(confirm, booking);
        SupplementationUtil.trimAndFilterReferences(confirm);

        for (BCReference ref : confirm.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value");
        }
    }

    // ========================================================================================
    // 8. Header — AMEND state (customer) and PENDING state (carrier)
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_customer_amend_removesBlankAndTrims() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.AMEND);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, " FF-AMENDED "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "")
        )));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, contract.getReferences().size());
        Assertions.assertEquals("FF-AMENDED", contract.getReferences().get(0).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_carrierPending_removesBlankAndTrims() {
        ConfirmPendingMessage pending = new ConfirmPendingMessage();
        pending.setBookingState(BookingState.PENDING);
        pending.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, " BN-PENDING "),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null),
                new BCReference(BCReferenceType.ShipperReferenceNumber, "  ")
        )));

        SupplementationUtil.trimAndFilterReferences(pending);

        Assertions.assertEquals(1, pending.getReferences().size());
        Assertions.assertEquals("BN-PENDING", pending.getReferences().get(0).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_replace_removesBlankAndTrims() {
        DeclineReplaceMessage replace = new DeclineReplaceMessage();
        replace.setBookingState(BookingState.REPLACE);
        replace.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, " BN-REPLACE "),
                new BCReference(BCReferenceType.PurchaseOrderNumber, null),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, "")
        )));

        SupplementationUtil.trimAndFilterReferences(replace);

        Assertions.assertEquals(1, replace.getReferences().size());
        Assertions.assertEquals("BN-REPLACE", replace.getReferences().get(0).getReferenceValue());
    }

    // ========================================================================================
    // 9. Null element in reference list (null object, not null value)
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_customer_nullElementInList_removed() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        ArrayList<BRReference> refs = new ArrayList<>();
        refs.add(null);
        refs.add(new BRReference(BRReferenceType.BookingNumber, "BN-001"));
        refs.add(null);
        contract.setReferences(refs);

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, contract.getReferences().size());
        Assertions.assertEquals("BN-001", contract.getReferences().get(0).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_carrierConfirm_nullElementInList_removed() {
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        ArrayList<BCReference> refs = new ArrayList<>();
        refs.add(null);
        refs.add(new BCReference(BCReferenceType.BookingNumber, "BN-001"));
        refs.add(null);
        confirm.setReferences(refs);

        SupplementationUtil.trimAndFilterReferences(confirm);

        Assertions.assertEquals(1, confirm.getReferences().size());
        Assertions.assertEquals("BN-001", confirm.getReferences().get(0).getReferenceValue());
    }

    @Test
    public void trimAndFilterReferences_cargo_nullGoodsReferenceElement_removed() {
        GoodsReference valid = new GoodsReference();
        valid.setType(GoodsReferenceType.PurchaseOrderNumber);
        valid.setValue("PO-001");

        ArrayList<GoodsReference> goodsRefs = new ArrayList<>();
        goodsRefs.add(null);
        goodsRefs.add(valid);
        goodsRefs.add(null);

        PackageDetails pkg = PackageDetails.builder().goodsReferences(goodsRefs).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, pkg.getGoodsReferences().size());
        Assertions.assertEquals("PO-001", pkg.getGoodsReferences().get(0).getValue());
    }

    @Test
    public void trimAndFilterReferences_equipment_nullEquipmentReferenceElement_removed() {
        ArrayList<EquipmentReference> eqRefs = new ArrayList<>();
        eqRefs.add(null);
        eqRefs.add(new EquipmentReference(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-001"));
        eqRefs.add(null);

        Equipment equip = Equipment.builder().references(eqRefs).build();

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, equip.getReferences().size());
        Assertions.assertEquals("PO-001", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    // ========================================================================================
    // 10. Null PackageDetails / Equipment element in list
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_cargo_nullPackageDetailsElement_safe() {
        GoodsReference valid = new GoodsReference();
        valid.setType(GoodsReferenceType.PurchaseOrderNumber);
        valid.setValue(" PO-001 ");

        PackageDetails validPkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(List.of(valid)))
                .build();

        ArrayList<PackageDetails> pkgList = new ArrayList<>();
        pkgList.add(null);
        pkgList.add(validPkg);
        pkgList.add(null);

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setPackageDetails(pkgList);

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, validPkg.getGoodsReferences().size());
        Assertions.assertEquals("PO-001", validPkg.getGoodsReferences().get(0).getValue());
    }

    @Test
    public void trimAndFilterReferences_equipment_nullEquipmentElement_safe() {
        Equipment validEquip = Equipment.builder()
                .references(new ArrayList<>(List.of(
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), " CLR-001 ")
                )))
                .build();

        ArrayList<Equipment> equipList = new ArrayList<>();
        equipList.add(null);
        equipList.add(validEquip);
        equipList.add(null);

        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setEquipments(equipList);

        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, validEquip.getReferences().size());
        Assertions.assertEquals("CLR-001", validEquip.getReferences().get(0).getEquipmentReferenceValue());
    }

    // ========================================================================================
    // 11. trimAndFilterCustomerReferences (standalone utility)
    // ========================================================================================

    @Test
    public void trimAndFilterCustomerReferences_nullInput_returnsEmptyList() {
        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(null);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void trimAndFilterCustomerReferences_mixedInput_filtersAndTrims() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "  FF-001  "),
                null,
                new BRReference(BRReferenceType.ShipperReferenceNumber, null),
                new BRReference(BRReferenceType.PurchaseOrderNumber, ""),
                new BRReference(BRReferenceType.BookingNumber, "   "),
                new BRReference(BRReferenceType.ContractNumber, "CT-001")
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("FF-001", result.get(0).getReferenceValue());
        Assertions.assertEquals("CT-001", result.get(1).getReferenceValue());
    }

    @Test
    public void trimAndFilterCustomerReferences_allBlank_returnsEmptyList() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, null),
                new BRReference(BRReferenceType.ShipperReferenceNumber, ""),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "   ")
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void trimAndFilterCustomerReferences_allValid_allPreservedAndTrimmed() {
        List<BRReference> refs = new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FF-001"),
                new BRReference(BRReferenceType.ShipperReferenceNumber, " SI-001 ")
        ));

        List<BRReference> result = SupplementationUtil.trimAndFilterCustomerReferences(refs);

        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("FF-001", result.get(0).getReferenceValue());
        Assertions.assertEquals("SI-001", result.get(1).getReferenceValue());
    }

    // ========================================================================================
    // 12. Idempotency — calling trimAndFilterReferences twice produces same result
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_idempotent_callingTwiceIsSafe() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(BookingState.REQUEST);
        contract.setReferences(new ArrayList<>(Arrays.asList(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, " FF-001 "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, null),
                new BRReference(BRReferenceType.PurchaseOrderNumber, "")
        )));

        GoodsReference gr = new GoodsReference();
        gr.setType(GoodsReferenceType.PurchaseOrderNumber);
        gr.setValue(" PO-CARGO ");
        PackageDetails pkg = PackageDetails.builder()
                .goodsReferences(new ArrayList<>(List.of(gr)))
                .build();
        contract.setPackageDetails(new ArrayList<>(List.of(pkg)));

        Equipment equip = Equipment.builder()
                .references(new ArrayList<>(List.of(
                        new EquipmentReference(EquipmentReferenceType.CustomerLoadReference.name(), " CLR-001 ")
                )))
                .build();
        contract.setEquipments(new ArrayList<>(List.of(equip)));

        SupplementationUtil.trimAndFilterReferences(contract);
        // Call again
        SupplementationUtil.trimAndFilterReferences(contract);

        Assertions.assertEquals(1, contract.getReferences().size());
        Assertions.assertEquals("FF-001", contract.getReferences().get(0).getReferenceValue());
        Assertions.assertEquals(1, pkg.getGoodsReferences().size());
        Assertions.assertEquals("PO-CARGO", pkg.getGoodsReferences().get(0).getValue());
        Assertions.assertEquals(1, equip.getReferences().size());
        Assertions.assertEquals("CLR-001", equip.getReferences().get(0).getEquipmentReferenceValue());
    }

    // ========================================================================================
    // 13. supplementCarrierReferences — valid customer refs survive and get trimmed
    // ========================================================================================

    @Test
    public void supplementCarrierReferences_validCustomerRefs_supplementedAndTrimmed() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, " FF-VALID "),
                new BRReference(BRReferenceType.PurchaseOrderNumber, " PO-VALID "),
                new BRReference(BRReferenceType.ShipperReferenceNumber, " SI-VALID ")
        ));
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(new ArrayList<>(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "BN-001")
        )));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1));
        SupplementationUtil.supplementCarrierReferences(confirm, booking);
        SupplementationUtil.trimAndFilterReferences(confirm);

        // Valid customer refs should be supplemented into carrier confirm
        Assertions.assertTrue(confirm.getReferences().stream()
                .anyMatch(r -> r.getReferenceType() == BCReferenceType.FreightForwarderRefNumber));
        Assertions.assertTrue(confirm.getReferences().stream()
                .anyMatch(r -> r.getReferenceType() == BCReferenceType.PurchaseOrderNumber));
        Assertions.assertTrue(confirm.getReferences().stream()
                .anyMatch(r -> r.getReferenceType() == BCReferenceType.ShipperReferenceNumber));

        // All values should be non-blank after trimAndFilter
        for (BCReference ref : confirm.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value");
        }
    }

    @Test
    public void supplementCarrierReferences_replace_validCustomerRefs_supplemented() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setReferences(CollectionSupport.list(
                new BRReference(BRReferenceType.FreightForwarderRefNumber, "FF-001"),
                new BRReference(BRReferenceType.PurchaseOrderNumber, null)
        ));
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setPayload(request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(CollectionSupport.list(
                new BCReference(BCReferenceType.BookingNumber, "BN-001")
        ));
        BookingDetail detail1 = new BookingDetail();
        detail1.setState(BookingState.CONFIRM);
        detail1.setPayload(confirm);

        DeclineReplaceMessage replace = new DeclineReplaceMessage();
        replace.setBookingState(BookingState.REPLACE);
        BookingDetail detail2 = new BookingDetail();
        detail2.setState(BookingState.REPLACE);
        detail2.setPayload(replace);

        Booking booking = new Booking();
        booking.setDetails(CollectionSupport.list(detail0, detail1, detail2));
        SupplementationUtil.supplementCarrierReferences(replace, booking);
        SupplementationUtil.trimAndFilterReferences(replace);

        // FF should be supplemented, PO (null) should not
        Assertions.assertTrue(replace.getReferences().stream()
                .anyMatch(r -> r.getReferenceType() == BCReferenceType.FreightForwarderRefNumber
                        && "FF-001".equals(r.getReferenceValue())));

        for (BCReference ref : replace.getReferences()) {
            Assertions.assertTrue(StringUtils.isNotBlank(ref.getReferenceValue()),
                    ref.getReferenceType() + " has blank value in replace OB");
        }
    }

    // ========================================================================================
    // 14. DeclineReplaceMessage — no cargo/equipment, safe to call
    // ========================================================================================

    @Test
    public void trimAndFilterReferences_decline_noCargo_noEquipment_safe() {
        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setReferences(new ArrayList<>(Arrays.asList(
                new BCReference(BCReferenceType.BookingNumber, "BN-001"),
                new BCReference(BCReferenceType.FreightForwarderRefNumber, null)
        )));

        // DeclineReplaceMessage has no cargo/equipment — should not throw
        SupplementationUtil.trimAndFilterReferences(decline);

        Assertions.assertEquals(1, decline.getReferences().size());
        Assertions.assertEquals("BN-001", decline.getReferences().get(0).getReferenceValue());
    }
}
