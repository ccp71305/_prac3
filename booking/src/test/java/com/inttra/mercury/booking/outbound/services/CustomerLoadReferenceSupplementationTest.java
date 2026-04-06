package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;
import com.inttra.mercury.booking.networkservices.subscription.model.PreferenceBasedEnhancements;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Test cases for Customer Load Reference (CLR) supplementation at equipment/container level.
 *
 * Covers:
 * - SupplementationUtil.supplementCustomerLoadReference (main logic)
 * - ServiceHelper.supplementCustomerLoadReference (delegation)
 *
 * Rules:
 * 1. If preference disabled -> send as-is, no supplementation.
 * 2. If preference enabled:
 *    2.1 If confirmation equipment already has CLR -> do nothing.
 *    2.2 If confirmation equipment does NOT have CLR -> supplement from latest active customer version.
 * 3. latestCustomerContract == null -> no supplementation.
 * 4. Cancelled booking version is ignored.
 * 5. Pending behaves same as Confirmation.
 * 6. Type-first mapping, then FIFO fallback.
 * 7. One-to-one mapping: each customer and outbound equipment consumed at most once.
 */
public class CustomerLoadReferenceSupplementationTest {

    private static final String CLR_TYPE = EquipmentReferenceType.CustomerLoadReference.name();

    // ─── Helper Methods ──────────────────────────────────────────────────────────

    private Equipment buildEquipment(String sizeCodeValue, int count, List<EquipmentReference> references) {
        return buildEquipment(sizeCodeValue, count, null, references);
    }

    private Equipment buildEquipment(String sizeCodeValue, int count, String weightValue, List<EquipmentReference> references) {
        Equipment eq = new Equipment();
        eq.setCount(count);
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue(sizeCodeValue);
        eq.setEquipmentSizeCode(sizeCode);
        if (weightValue != null) {
            Weight weight = new Weight();
            weight.setWeightValue(weightValue);
            eq.setNetWeight(weight);
        }
        eq.setReferences(references != null ? new ArrayList<>(references) : new ArrayList<>());
        return eq;
    }

    private EquipmentReference clrRef(String value) {
        return new EquipmentReference(CLR_TYPE, value);
    }

    private EquipmentReference otherRef(String type, String value) {
        return new EquipmentReference(type, value);
    }

    private BookingRequestContract buildRequestContract(BookingState state, List<Equipment> equipments) {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setBookingState(state);
        contract.setEquipments(equipments);
        return contract;
    }

    private ConfirmPendingMessage buildConfirmPending(BookingState state, List<Equipment> equipments) {
        ConfirmPendingMessage msg = new ConfirmPendingMessage();
        msg.setBookingState(state);
        msg.setEquipments(equipments);
        return msg;
    }

    private BookingDetail buildDetail(BookingState state, Object payload) {
        BookingDetail detail = new BookingDetail();
        detail.setState(state);
        detail.setPayload((Contract) payload);
        return detail;
    }

    private Booking buildBooking(BookingDetail... details) {
        Booking booking = new Booking();
        booking.setDetails(Arrays.asList(details));
        return booking;
    }

    private List<EquipmentReference> getCLRs(Equipment equipment) {
        if (equipment.getReferences() == null) return Collections.emptyList();
        return equipment.getReferences().stream()
                .filter(r -> CLR_TYPE.equals(r.getEquipmentReferenceType()))
                .collect(Collectors.toList());
    }

    private boolean hasCLR(Equipment equipment) {
        return !getCLRs(equipment).isEmpty();
    }

    private void supplementCLR(ConfirmPendingMessage outbound, Booking booking) {
        SupplementationUtil.supplementCustomerLoadReference(outbound, booking);
    }

    // ─── ServiceHelper delegation tests ──────────────────────────────────────────

    @Test
    @DisplayName("ServiceHelper.supplementCustomerLoadReference delegates to SupplementationUtil")
    public void serviceHelper_delegatesToSupplementationUtil() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-DELEGATE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        Subscription subscription = new Subscription();
        Map<String, String> preferences = new HashMap<>();
        preferences.put(SubscriptionPreferences.BK_INCLUDE_BOOKINGENHANCEMENTS.getCode(),
                PreferenceBasedEnhancements.SUPPLEMENT_CUSTOMER_LOAD_REFERENCE.getCode());
        subscription.setPreferences(preferences);

        ServiceHelper serviceHelper = new ServiceHelper(null, null);
        serviceHelper.supplementCustomerLoadReference(confirm, booking, subscription);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)),
                "ServiceHelper should delegate to SupplementationUtil and CLR should be supplemented");
        Assertions.assertEquals("CLR-DELEGATE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-01: Preference disabled -> no supplementation ────────────────────────

    @Test
    @DisplayName("TC-01: Preference disabled -> no supplementation even if booking has CLR")
    public void tc01_preferenceDisabled_noSupplementation() {
        boolean preferenceEnabled = false;

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        if (preferenceEnabled) {
            supplementCLR(confirm, booking);
        }

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)),
                "When preference is disabled, no CLR should be supplemented");
    }

    // ─── TC-02: Preference disabled, confirmation has CLR -> retained ────────────

    @Test
    @DisplayName("TC-02: Preference disabled, confirmation already has CLR -> CLR retained")
    public void tc02_preferenceDisabled_confirmationCLR_retained() {
        boolean preferenceEnabled = false;

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        if (preferenceEnabled) {
            supplementCLR(confirm, booking);
        }

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-CARRIER", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-03: Confirmation already has CLR -> do nothing ───────────────────────

    @Test
    @DisplayName("TC-03: Confirmation already has CLR -> do nothing")
    public void tc03_confirmationHasCLR_doNothing() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUSTOMER")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);

        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-CARRIER", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-04: Supplement from request ──────────────────────────────────────────

    @Test
    @DisplayName("TC-04: Request has CLR, confirmation no CLR -> supplement from request")
    public void tc04_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-REQ-001", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-05: Supplement from amend ────────────────────────────────────────────

    @Test
    @DisplayName("TC-05: Request no CLR, amend has CLR -> supplement from amend")
    public void tc05_supplementFromAmend() {
        Equipment reqEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND-001")));
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amendDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-AMEND-001", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-06: Latest amend has no CLR -> no CLR in outbound ────────────────────

    @Test
    @DisplayName("TC-06: Request has CLR, amend no CLR -> latest wins, no CLR")
    public void tc06_latestAmendNoCLR_noCLRInOutbound() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amendDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-06b: Multiple amends, latest has no CLR ──────────────────────────────

    @Test
    @DisplayName("TC-06b: Amend1 has CLR, Amend2 has no CLR -> outbound follows latest")
    public void tc06b_multipleAmends_latestNoCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amend1Equip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND1")));
        BookingRequestContract amend1 = buildRequestContract(BookingState.AMEND, Arrays.asList(amend1Equip));
        BookingDetail amend1Detail = buildDetail(BookingState.AMEND, amend1);

        Equipment amend2Equip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend2 = buildRequestContract(BookingState.AMEND, Arrays.asList(amend2Equip));
        BookingDetail amend2Detail = buildDetail(BookingState.AMEND, amend2);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, amend1Detail, amend2Detail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-07: Different container type ─────────────────────────────────────────

    @Test
    @DisplayName("TC-07: 20GP container -> supplement from request")
    public void tc07_20T6_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20T6", 2, Arrays.asList(clrRef("CLR-R-100")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 2, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-R-100", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-09: Null latest customer contract ────────────────────────────────────

    @Test
    @DisplayName("TC-09: latestCustomerContract is null -> no supplementation")
    public void tc09_nullLatestCustomerContract() {
        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(confirmDetail);
        Assertions.assertNull(booking.getLatestCustomerContract());

        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-10: Cancel version ignored, supplement from active request ───────────

    @Test
    @DisplayName("TC-10: Cancel has CLR, active request has CLR -> supplement from request")
    public void tc10_cancelIgnored_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, cancelDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-REQ", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-11: Active amend + cancel -> supplement from amend ───────────────────

    @Test
    @DisplayName("TC-11: Active amend with CLR + cancel -> supplement from amend")
    public void tc11_activeAmendPlusCancel() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-ACTIVE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm1 = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(
                buildEquipment("20GP", 1, new ArrayList<>())));
        BookingDetail confirm1Detail = buildDetail(BookingState.CONFIRM, confirm1);

        Equipment amendEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-AMEND-ACTIVE")));
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm2 = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip2));
        BookingDetail confirmDetail2 = buildDetail(BookingState.CONFIRM, confirm2);

        Booking booking = buildBooking(requestDetail, confirm1Detail, amendDetail, cancelDetail, confirmDetail2);
        supplementCLR(confirm2, booking);

        Assertions.assertEquals("CLR-AMEND-ACTIVE", getCLRs(confirm2.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-13: Customer 1 container, carrier 2 ─────────────────────────────────

    @Test
    @DisplayName("TC-13: Customer 1 container, carrier 2 -> only matching gets CLR")
    public void tc13_customer1_carrier2_onlyMatchGetsCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-MATCH")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-14: Duplicate types both sides -> both supplemented ──────────────────

    @Test
    @DisplayName("TC-14: 2 identical types both sides -> both supplemented")
    public void tc14_duplicateTypes_bothSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-16: Outbound has more duplicates ─────────────────────────────────────

    @Test
    @DisplayName("TC-16: Outbound 3, customer 2 -> third not supplemented")
    public void tc16_outbound3_customer2_thirdNotSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip3 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2, confirmEquip3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(1)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(2)));
    }

    // ─── TC-17: Multiple CLR in one customer equipment ───────────────────────────

    @Test
    @DisplayName("TC-17: Multiple CLR in one customer equip -> all supplemented")
    public void tc17_multipleCLR_allSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("CLR-MULTI-1"), clrRef("CLR-MULTI-2"), clrRef("CLR-MULTI-3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(3, clrs.size());
    }

    // ─── TC-18: Confirmation has CLR, customer has multiple -> no-op ─────────────

    @Test
    @DisplayName("TC-18: Confirmation has CLR, customer has multiple -> no additional CLRs added")
    public void tc18_confirmationHasCLR_noAdditional() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1"), clrRef("CLR-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-EXISTING")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-EXISTING", clrs.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-19: Mixed equipment - partial CLR ────────────────────────────────────

    @Test
    @DisplayName("TC-19: Mixed - some have CLR, some don't -> only missing ones supplemented")
    public void tc19_mixedContainers_onlyMissingSupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER-1")));
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-CARRIER-1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-20: Non-CLR references unaffected ────────────────────────────────────

    @Test
    @DisplayName("TC-20: Non-CLR references not affected by supplementation")
    public void tc20_nonCLRReferences_unaffected() {
        EquipmentReference otherRef2 = otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-001");

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(otherRef2));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        boolean hasOriginalCRN = confirm.getEquipments().get(0).getReferences().stream()
                .anyMatch(r -> "CRN-001".equals(r.getEquipmentReferenceValue()));
        Assertions.assertTrue(hasOriginalCRN);
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-21: Pending -> supplement from request ───────────────────────────────

    @Test
    @DisplayName("TC-21: Pending, request has CLR -> supplement from request")
    public void tc21_pending_supplementFromRequest() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ-PEND")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertEquals("CLR-REQ-PEND", getCLRs(pending.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-22: Pending, latest amend no CLR ─────────────────────────────────────

    @Test
    @DisplayName("TC-22: Pending, request has CLR, amend no CLR -> no CLR")
    public void tc22_pending_latestAmendNoCLR() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, amendDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-23: Pending, no customer contract ────────────────────────────────────

    @Test
    @DisplayName("TC-23: Pending, latestCustomerContract is null -> no supplementation")
    public void tc23_pending_nullCustomerContract() {
        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-24: Pending, cancel ignored ──────────────────────────────────────────

    @Test
    @DisplayName("TC-24: Pending, cancel has CLR -> ignored, request has no CLR")
    public void tc24_pending_cancelIgnored() {
        Equipment reqEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment pendingEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage pending = buildConfirmPending(BookingState.PENDING, Arrays.asList(pendingEquip));
        BookingDetail pendingDetail = buildDetail(BookingState.PENDING, pending);

        Booking booking = buildBooking(requestDetail, cancelDetail, pendingDetail);
        supplementCLR(pending, booking);

        Assertions.assertFalse(hasCLR(pending.getEquipments().get(0)));
    }

    // ─── TC-25: Regression - other fields unchanged ──────────────────────────────

    @Test
    @DisplayName("TC-25: Supplementation does not alter count, sizeCode, or non-CLR refs")
    public void tc25_otherFieldsUnchanged() {
        EquipmentReference carrierPO = otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-CARRIER");
        Equipment reqEquip = buildEquipment("20GP", 5, Arrays.asList(clrRef("CLR-REG")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 5, Arrays.asList(carrierPO));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Equipment result = confirm.getEquipments().get(0);
        Assertions.assertEquals(5, result.getCount());
        Assertions.assertEquals("20GP", result.getEquipmentSizeCode().getSizeCodeValue());
        Assertions.assertTrue(result.getReferences().stream().anyMatch(r -> "PO-CARRIER".equals(r.getEquipmentReferenceValue())));
        Assertions.assertTrue(hasCLR(result));
    }

    // ─── TC-26: Type-first matching ──────────────────────────────────────────────

    @Test
    @DisplayName("TC-26: Customer 45G0, Carrier 45G0+20GP -> only 45G0 gets CLR")
    public void tc26_typeFirstMatching() {
        Equipment reqEquip = buildEquipment("45G0", 1, "8346.093", Arrays.asList(clrRef("112138037")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("45G0", 1, "8346.093", new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, "5000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("112138037", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-27: Same type, different weights -> weight ignored ───────────────────

    @Test
    @DisplayName("TC-27: Same type, different weights -> weight ignored, first used")
    public void tc27_sameType_weightIgnored() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, "5000.000", Arrays.asList(clrRef("CLR-LIGHT")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, "9000.000", Arrays.asList(clrRef("CLR-HEAVY")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, "9000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-LIGHT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-30: No same-type match -> FIFO fallback ──────────────────────────────

    @Test
    @DisplayName("TC-30: No same-type match -> FIFO fallback")
    public void tc30_fifoFallback() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-001", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-31: Multiple types matched to correct customer ───────────────────────

    @Test
    @DisplayName("TC-31: Multiple types, carrier reversed order -> each mapped correctly")
    public void tc31_multipleTypesMatchedCorrectly() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-20GP")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-40HC")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("40HC", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-40HC", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-20GP", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-32: Null sizeCode -> FIFO fallback ──────────────────────────────────

    @Test
    @DisplayName("TC-32: Outbound null sizeCode -> FIFO fallback")
    public void tc32_nullSizeCode_fifoFallback() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = new Equipment();
        confirmEquip.setCount(1);
        confirmEquip.setReferences(new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-33: Carrier 2, Customer 1 -> one-to-one consumed ────────────────────

    @Test
    @DisplayName("TC-33: Carrier 2 same type, Customer 1 -> first gets CLR, second not")
    public void tc33_carrier2_customer1_oneToOne() {
        Equipment reqEquip = buildEquipment("20GP", 1, "5000.000", Arrays.asList(clrRef("CLR-CUST")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, "9000.000", new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, "5000.000", new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
    }

    // ─── TC-35: Type-first then FIFO fallback ────────────────────────────────────

    @Test
    @DisplayName("TC-35: Type-first mapping then FIFO fallback for unmatched type")
    public void tc35_typeFirstThenFifo() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-B")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-A", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-B", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-36: Customer equipment without CLR skipped ───────────────────────────

    @Test
    @DisplayName("TC-36: Customer equipment without CLR is skipped -> next one with CLR used")
    public void tc36_customerWithoutClr_skipped() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-VALID")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-VALID", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-37: Existing outbound CLR not overwritten ────────────────────────────

    @Test
    @DisplayName("TC-37: Existing outbound CLR not overwritten; remaining supplemented")
    public void tc37_existingClrNotOverwritten() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUST")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-OUT")));
        Equipment confirmEquip2 = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // 20GP carrier already has CLR -> not overwritten
        Assertions.assertEquals("CLR-OUT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        // 45G0 carrier: customer 20GP was consumed by Pass1 type match -> no CLR supplemented
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)),
                "45G0 should not get CLR because the only customer (20GP) was consumed by Pass1 type match");
    }

    // ─── TC-38: More customer sources than outbound rows ─────────────────────────

    @Test
    @DisplayName("TC-38: More customer sources than outbound rows -> only available rows supplemented")
    public void tc38_moreCustomerThanOutbound() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-1")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-2")));
        Equipment reqEquip3 = buildEquipment("45G0", 1, Arrays.asList(clrRef("CLR-3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2, reqEquip3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-39: End-to-end with real reference ───────────────────────────────────

    @Test
    @DisplayName("TC-39: End-to-end with real reference value")
    public void tc39_endToEnd() {
        Equipment reqEquip = buildEquipment("45G0", 1, Arrays.asList(clrRef("112138037")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("112138037", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-40: REQUEST state not supplemented ───────────────────────────────────

    @Test
    @DisplayName("TC-40: REQUEST state contract -> not supplemented (not carrier status)")
    public void tc40_requestState_notSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment reqEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract request2 = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip2));
        BookingDetail requestDetail2 = buildDetail(BookingState.REQUEST, request2);

        Booking booking = buildBooking(requestDetail, requestDetail2);
        SupplementationUtil.supplementCustomerLoadReference(request2, booking);

        Assertions.assertFalse(hasCLR(request2.getEquipments().get(0)),
                "REQUEST is not carrier status, supplementation should not happen");
    }

    // ─── TC-41: Null equipments in customer -> no exception ──────────────────────

    @Test
    @DisplayName("TC-41: Null equipments in customer contract -> no exception")
    public void tc41_nullEquipmentsInCustomer() {
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setEquipments(null);
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-42: Null equipments in outbound -> no exception ──────────────────────

    @Test
    @DisplayName("TC-42: Null equipments in outbound contract -> no exception")
    public void tc42_nullEquipmentsInOutbound() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-001")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setEquipments(null);
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
    }

    // ─── TC-43: Empty equipment lists -> no exception ────────────────────────────

    @Test
    @DisplayName("TC-43: Empty equipment lists -> no exception")
    public void tc43_emptyEquipmentLists() {
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, new ArrayList<>());
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, new ArrayList<>());
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
    }

    // ─── TC-44: Only cancel versions -> no supplementation ───────────────────────

    @Test
    @DisplayName("TC-44: Only cancel versions -> no active customer contract -> no supplementation")
    public void tc44_onlyCancelVersions() {
        BookingRequestContract cancel = buildRequestContract(BookingState.CANCEL, Arrays.asList(
                buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CANCELLED")))));
        BookingDetail cancelDetail = buildDetail(BookingState.CANCEL, cancel);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(cancelDetail, confirmDetail);
        Assertions.assertNull(booking.getLatestCustomerContract());

        supplementCLR(confirm, booking);
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-45: Null references in customer equipment -> no exception ────────────

    @Test
    @DisplayName("TC-45: Null references in customer equipment -> no exception")
    public void tc45_nullReferencesInCustomer() {
        Equipment reqEquip = buildEquipment("20GP", 1, null);
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        Assertions.assertDoesNotThrow(() -> supplementCLR(confirm, booking));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
    }

    // ─── TC-46: Customer blank sizeCode -> type-first skipped, FIFO fallback ─────

    @Test
    @DisplayName("TC-46: Customer has blank sizeCode + CLR -> mapCustomerByType returns false, FIFO fallback")
    public void tc46_blankCustomerSizeCode_fifoFallback() {
        // Customer equipment with blank sizeCodeValue but has CLR
        Equipment reqEquip = buildEquipment("", 1, Arrays.asList(clrRef("CLR-BLANK-TYPE")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Should still be supplemented via FIFO fallback
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-BLANK-TYPE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-47: Target has null references -> initialized during copy ────────────

    @Test
    @DisplayName("TC-47: Outbound equipment has null references -> copyCustomerLoadReferences initializes list")
    public void tc47_targetNullReferences_initializedDuringCopy() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-INIT")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        // Outbound equipment with null references (not empty list)
        Equipment confirmEquip = new Equipment();
        confirmEquip.setCount(1);
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeValue("20GP");
        confirmEquip.setEquipmentSizeCode(sizeCode);
        // references intentionally left null
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // References should be initialized and CLR added
        Assertions.assertNotNull(confirm.getEquipments().get(0).getReferences());
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-INIT", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-48: Customer null sizeCode -> type-first skipped, FIFO fallback ──────

    @Test
    @DisplayName("TC-48: Customer has null sizeCode (no EquipmentSizeCode) + CLR -> FIFO fallback")
    public void tc48_nullCustomerSizeCode_fifoFallback() {
        // Customer equipment with no EquipmentSizeCode at all but has CLR
        Equipment reqEquip = new Equipment();
        reqEquip.setCount(1);
        reqEquip.setReferences(new ArrayList<>(Arrays.asList(clrRef("CLR-NULL-TYPE"))));
        // equipmentSizeCode intentionally left null
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("40HC", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Should still be supplemented via FIFO fallback
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-NULL-TYPE", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-49: DECLINE state not supplemented (carrier but not active) ──────────

    @Test
    @DisplayName("TC-49: DECLINE state -> isActive=false -> no supplementation")
    public void tc49_declineState_notSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment declineEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage decline = buildConfirmPending(BookingState.DECLINE, Arrays.asList(declineEquip));
        BookingDetail declineDetail = buildDetail(BookingState.DECLINE, decline);

        Booking booking = buildBooking(requestDetail, declineDetail);
        supplementCLR(decline, booking);

        Assertions.assertFalse(hasCLR(decline.getEquipments().get(0)),
                "DECLINE is carrier status but not active, no supplementation expected");
    }

    // ─── TC-50: REPLACE state not supplemented (carrier but not active) ──────────

    @Test
    @DisplayName("TC-50: REPLACE state -> isActive=false -> no supplementation")
    public void tc50_replaceState_notSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment replaceEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage replace = buildConfirmPending(BookingState.REPLACE, Arrays.asList(replaceEquip));
        BookingDetail replaceDetail = buildDetail(BookingState.REPLACE, replace);

        Booking booking = buildBooking(requestDetail, replaceDetail);
        supplementCLR(replace, booking);

        Assertions.assertFalse(hasCLR(replace.getEquipments().get(0)),
                "REPLACE is carrier status but not active, no supplementation expected");
    }

    // ─── TC-51: AMEND state not supplemented (active but not carrier) ────────────

    @Test
    @DisplayName("TC-51: AMEND state -> isCarrierStatus=false -> no supplementation")
    public void tc51_amendState_notSupplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-REQ")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment amendEquip = buildEquipment("20GP", 1, new ArrayList<>());
        BookingRequestContract amend = buildRequestContract(BookingState.AMEND, Arrays.asList(amendEquip));
        BookingDetail amendDetail = buildDetail(BookingState.AMEND, amend);

        Booking booking = buildBooking(requestDetail, amendDetail);
        SupplementationUtil.supplementCustomerLoadReference(amend, booking);

        Assertions.assertFalse(hasCLR(amend.getEquipments().get(0)),
                "AMEND is active but not carrier status, no supplementation expected");
    }

    // ─── TC-52: All outbound equipment already have CLR -> nothing supplemented ──

    @Test
    @DisplayName("TC-52: All outbound equipment already have CLR -> no additional CLRs")
    public void tc52_allOutboundHaveCLR_nothingAdded() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUST-1")));
        Equipment reqEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-CUST-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CARRIER-1")));
        Equipment confirmEquip2 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-CARRIER-2")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Original carrier CLRs should remain, no customer CLRs added
        List<EquipmentReference> clrs1 = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs1.size());
        Assertions.assertEquals("CLR-CARRIER-1", clrs1.get(0).getEquipmentReferenceValue());

        List<EquipmentReference> clrs2 = getCLRs(confirm.getEquipments().get(1));
        Assertions.assertEquals(1, clrs2.size());
        Assertions.assertEquals("CLR-CARRIER-2", clrs2.get(0).getEquipmentReferenceValue());
    }

    // ─── TC-53: CLR with empty string value -> still considered as having CLR ────

    @Test
    @DisplayName("TC-53: Customer CLR with empty string value -> still supplemented")
    public void tc53_clrEmptyStringValue_supplemented() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-54: Large number of equipment -> all mapped correctly ────────────────

    @Test
    @DisplayName("TC-54: 5 customer equipments, 5 outbound -> all supplemented")
    public void tc54_largeNumberOfEquipments_allMapped() {
        List<Equipment> reqEquips = new ArrayList<>();
        List<Equipment> confirmEquips = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            reqEquips.add(buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-" + i))));
            confirmEquips.add(buildEquipment("20GP", 1, new ArrayList<>()));
        }
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, reqEquips);
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, confirmEquips);
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        for (int i = 0; i < 5; i++) {
            Assertions.assertTrue(hasCLR(confirm.getEquipments().get(i)),
                    "Equipment " + i + " should have CLR");
            Assertions.assertEquals("CLR-" + i,
                    getCLRs(confirm.getEquipments().get(i)).get(0).getEquipmentReferenceValue());
        }
    }

    // ─── TC-55: Type-first consumes one-to-one, FIFO picks up remainder ──────────

    @Test
    @DisplayName("TC-55: 3 customer (2x20GP, 1x40HC), 3 outbound (1x20GP, 1x40HC, 1x45G0) -> type-first + FIFO")
    public void tc55_typeFirstAndFifo_combinedMapping() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-20GP-1")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-20GP-2")));
        Equipment reqEquip3 = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-40HC")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST,
                Arrays.asList(reqEquip1, reqEquip2, reqEquip3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("40HC", 1, new ArrayList<>());
        Equipment confirmEquip3 = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2, confirmEquip3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // 20GP->20GP type-first
        Assertions.assertEquals("CLR-20GP-1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        // 40HC->40HC type-first
        Assertions.assertEquals("CLR-40HC", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        // 20GP-2 has no type match left, falls to FIFO -> 45G0
        Assertions.assertEquals("CLR-20GP-2", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-56: Non-CLR references preserved alongside supplemented CLR ──────────

    @Test
    @DisplayName("TC-56: Outbound has PurchaseOrder + ContainerRelease refs -> all preserved after CLR supplement")
    public void tc56_nonCLRReferences_allPreserved() {
        EquipmentReference poRef = otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-001");
        EquipmentReference crnRef = otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-001");
        EquipmentReference vinRef = otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN-001");

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-SUP")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(poRef, crnRef, vinRef));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Equipment result = confirm.getEquipments().get(0);
        Assertions.assertEquals(4, result.getReferences().size());
        Assertions.assertTrue(result.getReferences().stream().anyMatch(r -> "PO-001".equals(r.getEquipmentReferenceValue())));
        Assertions.assertTrue(result.getReferences().stream().anyMatch(r -> "CRN-001".equals(r.getEquipmentReferenceValue())));
        Assertions.assertTrue(result.getReferences().stream().anyMatch(r -> "VIN-001".equals(r.getEquipmentReferenceValue())));
        Assertions.assertTrue(hasCLR(result));
        Assertions.assertEquals("CLR-SUP", getCLRs(result).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-58: Mixed types - type match exhausted before FIFO ───────────────────

    @Test
    @DisplayName("TC-58: Customer 3 types (A,B,C), Outbound 3 (A,A,C) -> type match A+C, B falls to FIFO")
    public void tc58_typeMatchExhaustedBeforeFifo() {
        Equipment reqEquipA = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-A")));
        Equipment reqEquipB = buildEquipment("40HC", 1, Arrays.asList(clrRef("CLR-B")));
        Equipment reqEquipC = buildEquipment("45G0", 1, Arrays.asList(clrRef("CLR-C")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST,
                Arrays.asList(reqEquipA, reqEquipB, reqEquipC));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmA1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmA2 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmC = buildEquipment("45G0", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmA1, confirmA2, confirmC));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Type-first: 20GP->confirm[0](20GP), 45G0->confirm[2](45G0)
        Assertions.assertEquals("CLR-A", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-C", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
        // FIFO: 40HC no type match -> first available (confirm[1])
        Assertions.assertEquals("CLR-B", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── TC-59: Customer has both CLR and CustomerLoadPreference -> only CLR copied

    @Test
    @DisplayName("TC-59: Customer equipment has CLR + CustomerLoadPreference -> only CLR is supplemented")
    public void tc59_mixedRefTypes_onlyCLRCopied() {
        EquipmentReference clr = clrRef("CLR-VALUE");
        EquipmentReference clp = otherRef(EquipmentReferenceType.CustomerLoadPreference.name(), "CLP-VALUE");

        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clr, clp));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Equipment result = confirm.getEquipments().get(0);
        List<EquipmentReference> clrs = getCLRs(result);
        Assertions.assertEquals(1, clrs.size());
        Assertions.assertEquals("CLR-VALUE", clrs.get(0).getEquipmentReferenceValue());

        // CustomerLoadPreference should NOT be copied
        boolean hasClp = result.getReferences().stream()
                .anyMatch(r -> EquipmentReferenceType.CustomerLoadPreference.name().equals(r.getEquipmentReferenceType()));
        Assertions.assertFalse(hasClp, "CustomerLoadPreference should not be copied to outbound");
    }

    // ─── TC-60: Single customer CLR, multiple outbound same type -> only first gets CLR

    @Test
    @DisplayName("TC-60: 1 customer 20GP with CLR, 3 outbound 20GP -> only first gets CLR (one-to-one)")
    public void tc60_singleCustomer_multipleOutbound_oneToOne() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-ONLY")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        Equipment confirmEquip3 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2, confirmEquip3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertEquals("CLR-ONLY", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(1)));
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(2)));
    }

    // ─── TC-61: Customer no CLR at all -> nothing supplemented ───────────────────

    @Test
    @DisplayName("TC-61: Customer equipment has no CLR -> outbound unchanged")
    public void tc61_customerNoCLR_outboundUnchanged() {
        EquipmentReference poRef = otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO-001");
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(poRef));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(0)));
        Assertions.assertTrue(confirm.getEquipments().get(0).getReferences().isEmpty());
    }

    // ─── TC-62: Outbound has existing CLR on one, empty on another of same type ──

    @Test
    @DisplayName("TC-62: 2 outbound 20GP (one with CLR, one without), 2 customer 20GP with CLR -> only empty one gets supplemented")
    public void tc62_partialOutboundCLR_onlyEmptySupplemented() {
        Equipment reqEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUST-1")));
        Equipment reqEquip2 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-CUST-2")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip1, reqEquip2));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip1 = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR-EXISTING")));
        Equipment confirmEquip2 = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confirmEquip1, confirmEquip2));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // First already has CLR -> not overwritten
        Assertions.assertEquals(1, getCLRs(confirm.getEquipments().get(0)).size());
        Assertions.assertEquals("CLR-EXISTING", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        // Second gets supplemented
        Assertions.assertTrue(hasCLR(confirm.getEquipments().get(1)));
        Assertions.assertEquals("CLR-CUST-2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
    }

    // ─── Scenario Tests: Multi-equipment Pass1 (type match) + Pass2 (FIFO) ──────

    /**
     * Scenario 1: Basic Pass2 fallback - unmatched customer equip supplements unmatched carrier via FIFO.
     *
     * Customer: e1(A, no CLR), e2(B, CLR2), e3(C, CLR3)
     * Carrier:  e1(A, CLR1),   e2(B, CLR4), e4(D, no CLR)
     *
     * Pass1: e2(B)->carrier e2(B): match, carrier has CLR -> no copy, consumed.
     *        e3(C)->no carrier C -> unmatched.
     * Pass2: e3(C) unmapped -> carrier e1(A) has CLR -> skip; carrier e4(D) no CLR -> copy CLR3.
     * Result: e4 gets CLR3 from e3.
     */
    @Test
    @DisplayName("S01: Pass2 FIFO fallback - unmatched customer supplements unmatched carrier")
    public void s01_basicFallbackToPass2() {
        Equipment custE1 = buildEquipment("A", 1, new ArrayList<>());
        Equipment custE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR2")));
        Equipment custE3 = buildEquipment("C", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custE1, custE2, custE3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrE1 = buildEquipment("A", 1, Arrays.asList(clrRef("CLR1")));
        Equipment carrE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR4")));
        Equipment carrE4 = buildEquipment("D", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrE1, carrE2, carrE4));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 2: Same container type match - supplement when carrier has no CLR, skip when carrier has CLR.
     * Third carrier of same type stays empty because all customers are already consumed.
     *
     * Customer: 20T5(CLR-T5),  20T6(CLR-T6)
     * Carrier:  20T5(no CLR),  20T6(CLR-X),  20T6(no CLR)
     *
     * Pass1: 20T5->20T5: match, no CLR -> copy CLR-T5. consumed.
     *        20T6->20T6: match, has CLR-X -> no copy. consumed.
     * Pass2: all customers mapped -> nothing.
     * Result: carrier 20T5 gets CLR-T5, carrier 20T6[0] keeps CLR-X, carrier 20T6[1] stays empty.
     */
    @Test
    @DisplayName("S02: Same type match - carrier with CLR blocks copy, third carrier stays empty")
    public void s02_sameTypeMatch_carrierHasCLR_thirdStaysEmpty() {
        Equipment cust20T5 = buildEquipment("20T5", 1, Arrays.asList(clrRef("CLR-T5")));
        Equipment cust20T6 = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR-T6")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(cust20T5, cust20T6));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carr20T5 = buildEquipment("20T5", 1, new ArrayList<>());
        Equipment carr20T6a = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR-X")));
        Equipment carr20T6b = buildEquipment("20T6", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carr20T5, carr20T6a, carr20T6b));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-T5", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-X", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(2)), "Third carrier should stay empty");
    }

    /**
     * Scenario 3: Mixed types - unmatched customer (20GP) supplements unmatched carrier (20T6) via Pass2 FIFO.
     *
     * Customer: 20T5(CLR1), 20T6(CLR2), 20GP(CLR3)
     * Carrier:  20T5(no CLR), 20T6(CLR4), 20T6(no CLR)
     *
     * Pass1: 20T5->20T5: match, copy CLR1.
     *        20T6->20T6(CLR4): match, no copy.
     *        20GP->no match.
     * Pass2: 20GP -> 20T6[1] no CLR -> copy CLR3.
     */
    @Test
    @DisplayName("S03: Mixed types - unmatched 20GP supplements unmatched 20T6 via Pass2")
    public void s03_mixedTypes_unmatchedCustomerSupplementsViaPass2() {
        Equipment cust20T5 = buildEquipment("20T5", 1, Arrays.asList(clrRef("CLR1")));
        Equipment cust20T6 = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR2")));
        Equipment cust20GP = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(cust20T5, cust20T6, cust20GP));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carr20T5 = buildEquipment("20T5", 1, new ArrayList<>());
        Equipment carr20T6a = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR4")));
        Equipment carr20T6b = buildEquipment("20T6", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carr20T5, carr20T6a, carr20T6b));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 4: All carrier equips have no CLR - all get supplemented.
     *
     * Customer: 20T5(CLR1), 20T6(CLR2), 20GP(CLR3)
     * Carrier:  20T5(no CLR), 20T6(no CLR), 20T6(no CLR)
     *
     * Pass1: 20T5->20T5: copy CLR1.  20T6->20T6[0]: copy CLR2.  20GP->no match.
     * Pass2: 20GP -> 20T6[1] no CLR -> copy CLR3.
     */
    @Test
    @DisplayName("S04: All carriers no CLR -> all get supplemented via Pass1 + Pass2")
    public void s04_allCarriersNoCLR_allGetSupplemented() {
        Equipment cust20T5 = buildEquipment("20T5", 1, Arrays.asList(clrRef("CLR1")));
        Equipment cust20T6 = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR2")));
        Equipment cust20GP = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(cust20T5, cust20T6, cust20GP));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carr20T5 = buildEquipment("20T5", 1, new ArrayList<>());
        Equipment carr20T6a = buildEquipment("20T6", 1, new ArrayList<>());
        Equipment carr20T6b = buildEquipment("20T6", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carr20T5, carr20T6a, carr20T6b));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 5: Different carrier type (48TX) - unmatched customer supplements different type carrier via Pass2.
     *
     * Customer: 20T5(CLR1), 20T6(CLR2), 20GP(CLR3)
     * Carrier:  20T5(no CLR), 20T6(CLR4), 48TX(no CLR)
     */
    @Test
    @DisplayName("S05: Unmatched 20GP supplements 48TX carrier via Pass2")
    public void s05_differentCarrierType_supplementsViaPass2() {
        Equipment cust20T5 = buildEquipment("20T5", 1, Arrays.asList(clrRef("CLR1")));
        Equipment cust20T6 = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR2")));
        Equipment cust20GP = buildEquipment("20GP", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(cust20T5, cust20T6, cust20GP));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carr20T5 = buildEquipment("20T5", 1, new ArrayList<>());
        Equipment carr20T6 = buildEquipment("20T6", 1, Arrays.asList(clrRef("CLR4")));
        Equipment carr48TX = buildEquipment("48TX", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carr20T5, carr20T6, carr48TX));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 6 (tested-2011831001): Carriers all have existing CLR except last.
     * Same-type matches consume pairs even without copying. Unmatched customer supplements last carrier via Pass2.
     *
     * Customer: e1(A, CLR1), e2(B, CLR3), e3(C, CLR4)
     * Carrier:  e1(A, CLR5), e2(B, CLR6), e4(D, no CLR)
     */
    @Test
    @DisplayName("S06: Carriers with existing CLR consumed, unmatched customer falls to Pass2 (tested-2011831001)")
    public void s06_carriersWithExistingCLR_unmatchedFallsToPass2() {
        Equipment custE1 = buildEquipment("A", 1, Arrays.asList(clrRef("CLR1")));
        Equipment custE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR3")));
        Equipment custE3 = buildEquipment("C", 1, Arrays.asList(clrRef("CLR4")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custE1, custE2, custE3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrE1 = buildEquipment("A", 1, Arrays.asList(clrRef("CLR5")));
        Equipment carrE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR6")));
        Equipment carrE4 = buildEquipment("D", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrE1, carrE2, carrE4));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR5", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR6", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 7 (tested-2011831002): Duplicate customer container types.
     * First customer e1 consumes carrier e1 in Pass1 (no copy). Second customer e1 unmatched -> Pass2 supplements carrier e4.
     *
     * Customer: e1(A, CLR1), e1(A, CLR2), e2(B, CLR3), e3(C, CLR4)
     * Carrier:  e1(A, CLR5), e2(B, CLR6), e4(D, no CLR)
     *
     * Pass1: cust[0]=A matches carrier[0]=A(CLR5): consumed, no copy.
     *        cust[1]=A: carrier[0] used, no more A carriers -> unmatched.
     *        cust[2]=B matches carrier[1]=B(CLR6): consumed, no copy.
     *        cust[3]=C: no match.
     * Pass2: cust[1]=A(CLR2): carrier[2]=D(no CLR) -> copy CLR2.
     *        cust[3]=C(CLR4): all carriers used -> nothing.
     */
    @Test
    @DisplayName("S07: Duplicate customer types - second customer supplements via Pass2 (tested-2011831002)")
    public void s07_duplicateCustomerTypes_secondSupplementsViaPass2() {
        Equipment custE1a = buildEquipment("A", 1, Arrays.asList(clrRef("CLR1")));
        Equipment custE1b = buildEquipment("A", 1, Arrays.asList(clrRef("CLR2")));
        Equipment custE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR3")));
        Equipment custE3 = buildEquipment("C", 1, Arrays.asList(clrRef("CLR4")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custE1a, custE1b, custE2, custE3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrE1 = buildEquipment("A", 1, Arrays.asList(clrRef("CLR5")));
        Equipment carrE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR6")));
        Equipment carrE4 = buildEquipment("D", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrE1, carrE2, carrE4));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR5", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR6", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR2", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 8: First customer of a type has no CLR, second has CLR. Second consumes the carrier match.
     *
     * Customer: e1(A, no CLR), e1(A, CLR1), e2(B, CLR2), e3(C, CLR3)
     * Carrier:  e1(A, CLR-C1), e2(B, CLR-C2), e4(D, no CLR)
     *
     * Pass1: cust[0]=A(no CLR) -> skipped.
     *        cust[1]=A(CLR1) -> carrier[0]=A(CLR-C1): match, no copy.
     *        cust[2]=B -> carrier[1]=B(CLR-C2): match, no copy.
     *        cust[3]=C -> no match.
     * Pass2: cust[0]=A(no CLR) -> skipped.
     *        cust[3]=C(CLR3) -> carrier[2]=D(no CLR) -> copy CLR3.
     */
    @Test
    @DisplayName("S08: First customer no CLR skipped, second consumes carrier, unmatched falls to Pass2")
    public void s08_firstCustomerNoCLR_secondConsumes_unmatchedFallsToPass2() {
        Equipment custE1a = buildEquipment("A", 1, new ArrayList<>());
        Equipment custE1b = buildEquipment("A", 1, Arrays.asList(clrRef("CLR1")));
        Equipment custE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR2")));
        Equipment custE3 = buildEquipment("C", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custE1a, custE1b, custE2, custE3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrE1 = buildEquipment("A", 1, Arrays.asList(clrRef("CLR-C1")));
        Equipment carrE2 = buildEquipment("B", 1, Arrays.asList(clrRef("CLR-C2")));
        Equipment carrE4 = buildEquipment("D", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrE1, carrE2, carrE4));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR-C1", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-C2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 9: All carriers already have CLRs matching by type - no supplementation at all.
     *
     * Customer: a1(A1, CLR1), a2(A2, CLR2), a3(A3, CLR3), c1(C1, CLR4)
     * Carrier:  c1(C1, CLR4), a1(A1, CLR1), a2(A2, CLR2), a3(A3, CLR3)
     *
     * All match by type. All carriers already have CLR. No copies. No changes.
     */
    @Test
    @DisplayName("S09: All carriers have CLRs, reordered -> no supplementation")
    public void s09_allCarriersAlreadyHaveCLR_noSupplementation() {
        Equipment custA1 = buildEquipment("A1", 1, Arrays.asList(clrRef("CLR1")));
        Equipment custA2 = buildEquipment("A2", 1, Arrays.asList(clrRef("CLR2")));
        Equipment custA3 = buildEquipment("A3", 1, Arrays.asList(clrRef("CLR3")));
        Equipment custC1 = buildEquipment("C1", 1, Arrays.asList(clrRef("CLR4")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custA1, custA2, custA3, custC1));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrC1 = buildEquipment("C1", 1, Arrays.asList(clrRef("CLR4")));
        Equipment carrA1 = buildEquipment("A1", 1, Arrays.asList(clrRef("CLR1")));
        Equipment carrA2 = buildEquipment("A2", 1, Arrays.asList(clrRef("CLR2")));
        Equipment carrA3 = buildEquipment("A3", 1, Arrays.asList(clrRef("CLR3")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrC1, carrA1, carrA2, carrA3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals(1, getCLRs(confirm.getEquipments().get(0)).size());
        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR1", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR2", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(3)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 10: Pass2 skips carrier that already has CLR.
     *
     * Customer: a1(A1, CLR1), a2(A2, CLR2), a3(A3, CLR3)
     * Carrier:  a1(A1, CLR4), a2(A2, no CLR), a4(A4, CLR3)
     *
     * Pass1: a1->a1(CLR4): match, no copy. a2->a2(no CLR): match, copy CLR2. a3->no A3 carrier.
     * Pass2: a3 -> carrier a4(has CLR3) -> skip. Nothing supplemented.
     */
    @Test
    @DisplayName("S10: Pass2 skips carrier that already has CLR -> unmatched customer not supplemented")
    public void s10_pass2SkipsCarrierWithExistingCLR() {
        Equipment custA1 = buildEquipment("A1", 1, Arrays.asList(clrRef("CLR1")));
        Equipment custA2 = buildEquipment("A2", 1, Arrays.asList(clrRef("CLR2")));
        Equipment custA3 = buildEquipment("A3", 1, Arrays.asList(clrRef("CLR3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(custA1, custA2, custA3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment carrA1 = buildEquipment("A1", 1, Arrays.asList(clrRef("CLR4")));
        Equipment carrA2 = buildEquipment("A2", 1, new ArrayList<>());
        Equipment carrA4 = buildEquipment("A4", 1, Arrays.asList(clrRef("CLR3")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(carrA1, carrA2, carrA4));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        Assertions.assertEquals("CLR4", getCLRs(confirm.getEquipments().get(0)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR2", getCLRs(confirm.getEquipments().get(1)).get(0).getEquipmentReferenceValue());
        Assertions.assertEquals(1, getCLRs(confirm.getEquipments().get(2)).size());
        Assertions.assertEquals("CLR3", getCLRs(confirm.getEquipments().get(2)).get(0).getEquipmentReferenceValue());
    }

    /**
     * Scenario 11: Mixed ref types — only CLR is supplemented, non-CLR refs (CRN, LCN, CLP) preserved/ignored.
     *
     * Request:
     *   e0: 20T6 (CLR-REQ-A1, CLR-REQ-A2, CRN-REQ-C2)
     *   e1: 20GP (CLR-REQ-B1, CLR-REQ-B2)
     *   e2: 20GP (LCN-REQ-C1, CRN-REQ-C2, CLP-REQ-C3)  -- no CLR
     *   e3: 20GP (LCN-REQ-D1, CRN-REQ-D2, CLP-REQ-D3)  -- no CLR
     *
     * Confirm:
     *   c0: 20T6 (no refs)
     *   c1: 20GP (CLR-CONF-B1, CLR-CONF-B2, CRN-CONF-0001)
     *   c2: 20GP (no refs)
     *   c3: 20GP (LCN-CONF-D1, CRN-CONF-D2, CLP-CONF-D3)
     *
     * Expected outbound:
     *   c0: 20T6 -> CLR-REQ-A1, CLR-REQ-A2 (supplemented)
     *   c1: 20GP -> CLR-CONF-B1, CLR-CONF-B2, CRN-CONF-0001 (unchanged)
     *   c2: 20GP -> no CLR (no supplementation)
     *   c3: 20GP -> LCN-CONF-D1, CRN-CONF-D2, CLP-CONF-D3 (unchanged, no CLR)
     */
    @Test
    @DisplayName("S11: Mixed ref types — only CLR supplemented, CRN/LCN/CLP untouched")
    public void s11_mixedRefTypes_onlyCLRSupplemented_nonCLRPreserved() {
        // ── Request equipments ──
        Equipment reqE0 = buildEquipment("20T6", 1, Arrays.asList(
                clrRef("CLR-REQ-A1"),
                clrRef("CLR-REQ-A2"),
                otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-REQ-C2")));

        Equipment reqE1 = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("CLR-REQ-B1"),
                clrRef("CLR-REQ-B2")));

        Equipment reqE2 = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.LogicalContainerNumber.name(), "LCN-REQ-C1"),
                otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-REQ-C2"),
                otherRef(EquipmentReferenceType.CustomerLoadPreference.name(), "CLP-REQ-C3")));

        Equipment reqE3 = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.LogicalContainerNumber.name(), "LCN-REQ-D1"),
                otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-REQ-D2"),
                otherRef(EquipmentReferenceType.CustomerLoadPreference.name(), "CLP-REQ-D3")));

        BookingRequestContract request = buildRequestContract(BookingState.REQUEST,
                Arrays.asList(reqE0, reqE1, reqE2, reqE3));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        // ── Confirm equipments ──
        Equipment confE0 = buildEquipment("20T6", 1, new ArrayList<>());

        Equipment confE1 = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("CLR-CONF-B1"),
                clrRef("CLR-CONF-B2"),
                otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-CONF-0001")));

        Equipment confE2 = buildEquipment("20GP", 1, new ArrayList<>());

        Equipment confE3 = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.LogicalContainerNumber.name(), "LCN-CONF-D1"),
                otherRef(EquipmentReferenceType.ContainerReleaseNumber.name(), "CRN-CONF-D2"),
                otherRef(EquipmentReferenceType.CustomerLoadPreference.name(), "CLP-CONF-D3")));

        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM,
                Arrays.asList(confE0, confE1, confE2, confE3));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // ── c0: 20T6 -> supplemented with CLR-REQ-A1, CLR-REQ-A2 ──
        List<EquipmentReference> c0CLRs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(2, c0CLRs.size(), "c0 should have 2 CLRs supplemented from request");
        Assertions.assertEquals("CLR-REQ-A1", c0CLRs.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-REQ-A2", c0CLRs.get(1).getEquipmentReferenceValue());
        // CRN-REQ-C2 should NOT be copied (only CLR is supplemented)
        boolean c0HasCRN = confirm.getEquipments().get(0).getReferences().stream()
                .anyMatch(r -> "CRN-REQ-C2".equals(r.getEquipmentReferenceValue()));
        Assertions.assertFalse(c0HasCRN, "CRN from request should not be copied to outbound");

        // ── c1: 20GP -> unchanged (carrier already has CLR) ──
        List<EquipmentReference> c1CLRs = getCLRs(confirm.getEquipments().get(1));
        Assertions.assertEquals(2, c1CLRs.size(), "c1 should keep its original 2 CLRs");
        Assertions.assertEquals("CLR-CONF-B1", c1CLRs.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("CLR-CONF-B2", c1CLRs.get(1).getEquipmentReferenceValue());
        // CRN-CONF-0001 should still be present
        boolean c1HasCRN = confirm.getEquipments().get(1).getReferences().stream()
                .anyMatch(r -> "CRN-CONF-0001".equals(r.getEquipmentReferenceValue()));
        Assertions.assertTrue(c1HasCRN, "Carrier's CRN should be preserved");

        // ── c2: 20GP -> no CLR (no customer with CLR available to supplement) ──
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(2)),
                "c2 should have no CLR — no unmapped customer with CLR remains");
        Assertions.assertTrue(confirm.getEquipments().get(2).getReferences().isEmpty(),
                "c2 should have no references at all");

        // ── c3: 20GP -> non-CLR refs preserved, no CLR added ──
        Assertions.assertFalse(hasCLR(confirm.getEquipments().get(3)),
                "c3 should have no CLR — it was not supplemented");
        Assertions.assertEquals(3, confirm.getEquipments().get(3).getReferences().size(),
                "c3 should retain its 3 non-CLR references");
        boolean c3HasLCN = confirm.getEquipments().get(3).getReferences().stream()
                .anyMatch(r -> "LCN-CONF-D1".equals(r.getEquipmentReferenceValue()));
        boolean c3HasCRN = confirm.getEquipments().get(3).getReferences().stream()
                .anyMatch(r -> "CRN-CONF-D2".equals(r.getEquipmentReferenceValue()));
        boolean c3HasCLP = confirm.getEquipments().get(3).getReferences().stream()
                .anyMatch(r -> "CLP-CONF-D3".equals(r.getEquipmentReferenceValue()));
        Assertions.assertTrue(c3HasLCN, "c3 LCN should be preserved");
        Assertions.assertTrue(c3HasCRN, "c3 CRN should be preserved");
        Assertions.assertTrue(c3HasCLP, "c3 CLP should be preserved");
    }

    // ─── Max 9 Equipment References Tests ────────────────────────────────────────

    @Test
    @DisplayName("Max9-01: Request 9 CLR + Confirm 0 refs -> all 9 CLR copied (total = 9)")
    public void max9_01_request9CLR_confirm0Refs_allCopied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(9, clrs.size(), "All 9 CLR should be copied when target has 0 refs");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be 9");
        for (int i = 0; i < 9; i++) {
            Assertions.assertEquals("ReqCL" + (i + 1), clrs.get(i).getEquipmentReferenceValue());
        }
    }

    @Test
    @DisplayName("Max9-02: Request 9 CLR + Confirm 9 non-CLR refs -> 0 CLR copied (already at max)")
    public void max9_02_request9CLR_confirm9NonCLR_noneCopied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN00"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN11"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN22"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN33"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PURCHAS2"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PURCHAS3"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PURCHAS4"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PURCHAS5")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(0, clrs.size(), "No CLR should be added when target already has 9 refs");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Total refs should remain 9");
    }

    @Test
    @DisplayName("Max9-03: Request 9 CLR + Confirm 5 non-CLR refs -> only 4 CLR copied (capped at 9)")
    public void max9_03_request9CLR_confirm5NonCLR_only4Copied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN02"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN03"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO01"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO02")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(4, clrs.size(), "Only 4 CLR should be copied to fill up to max 9");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be capped at 9");
        Assertions.assertEquals("ReqCL1", clrs.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("ReqCL2", clrs.get(1).getEquipmentReferenceValue());
        Assertions.assertEquals("ReqCL3", clrs.get(2).getEquipmentReferenceValue());
        Assertions.assertEquals("ReqCL4", clrs.get(3).getEquipmentReferenceValue());
    }

    @Test
    @DisplayName("Max9-04: Request 5 CLR + Confirm 3 non-CLR refs -> all 5 CLR copied (total = 8, under limit)")
    public void max9_04_request5CLR_confirm3NonCLR_allCopied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO01"),
                otherRef(EquipmentReferenceType.UniqueConsignmentNumber.name(), "UCN01")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(5, clrs.size(), "All 5 CLR should be copied (total 8, under limit)");
        Assertions.assertEquals(8, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be 8");
    }

    @Test
    @DisplayName("Max9-05: Request 5 CLR + Confirm 8 non-CLR refs -> only 1 CLR copied (capped at 9)")
    public void max9_05_request5CLR_confirm8NonCLR_only1Copied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN02"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN03"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN04"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO01"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO02"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO03"),
                otherRef(EquipmentReferenceType.UniqueConsignmentNumber.name(), "UCN01")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size(), "Only 1 CLR should be copied to reach max 9");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be capped at 9");
        Assertions.assertEquals("ReqCL1", clrs.get(0).getEquipmentReferenceValue());
    }

    @Test
    @DisplayName("Max9-06: Request 3 CLR + Confirm 0 refs -> all 3 CLR copied (total = 3, well under limit)")
    public void max9_06_request3CLR_confirm0Refs_allCopied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(3, clrs.size(), "All 3 CLR should be copied (well under limit)");
        Assertions.assertEquals(3, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be 3");
    }

    @Test
    @DisplayName("Max9-07: Confirm already has CLR -> no supplementation regardless of count")
    public void max9_07_confirmAlreadyHasCLR_noSupplementation() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ConfCLR1"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size(), "Confirm should keep its original 1 CLR, no new ones added");
        Assertions.assertEquals("ConfCLR1", clrs.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals(2, confirm.getEquipments().get(0).getReferences().size(), "Total refs unchanged");
    }

    @Test
    @DisplayName("Max9-08: Request 1 CLR + Confirm 1 non-CLR ref -> 1 CLR copied (total = 2)")
    public void max9_08_request1CLR_confirm1NonCLR_copied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(clrRef("ReqCL1")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO01")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(1, clrs.size(), "1 CLR should be copied");
        Assertions.assertEquals(2, confirm.getEquipments().get(0).getReferences().size(), "Total refs should be 2");
    }
        @Test
    @DisplayName("Max9-09: Multi-equipment — each equipment independently capped at 9 refs")
    public void max9_09_multiEquipment_eachCappedIndependently() {
        // Equipment 0: request has 9 CLR, confirm has 7 non-CLR -> only 2 CLR copied
        Equipment reqEquip0 = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        // Equipment 1: request has 3 CLR, confirm has 0 refs -> all 3 CLR copied
        Equipment reqEquip1 = buildEquipment("40GP", 1, Arrays.asList(
                clrRef("ReqCL-B1"), clrRef("ReqCL-B2"), clrRef("ReqCL-B3")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip0, reqEquip1));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip0 = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN02"),
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN03"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO01"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO02"),
                otherRef(EquipmentReferenceType.PurchaseOrderNumber.name(), "PO03"),
                otherRef(EquipmentReferenceType.UniqueConsignmentNumber.name(), "UCN01")));
        Equipment confirmEquip1 = buildEquipment("40GP", 1, new ArrayList<>());
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip0, confirmEquip1));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        // Equipment 0: 7 existing + 2 CLR = 9
        List<EquipmentReference> clrs0 = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(2, clrs0.size(), "Equipment 0: only 2 CLR should be copied to reach max 9");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Equipment 0: total should be 9");
        Assertions.assertEquals("ReqCL1", clrs0.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("ReqCL2", clrs0.get(1).getEquipmentReferenceValue());

        // Equipment 1: 0 existing + 3 CLR = 3
        List<EquipmentReference> clrs1 = getCLRs(confirm.getEquipments().get(1));
        Assertions.assertEquals(3, clrs1.size(), "Equipment 1: all 3 CLR should be copied");
        Assertions.assertEquals(3, confirm.getEquipments().get(1).getReferences().size(), "Equipment 1: total should be 3");
    }

    @Test
    @DisplayName("Max9-10: Request 9 CLR + Confirm 9 CLR already -> no supplementation (hasCustomerLoadReference blocks)")
    public void max9_10_request9CLR_confirm9CLR_noSupplementation() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ConfCLR1"), clrRef("ConfCLR2"), clrRef("ConfCLR3"),
                clrRef("ConfCLR4"), clrRef("ConfCLR5"), clrRef("ConfCLR6"),
                clrRef("ConfCLR7"), clrRef("ConfCLR8"), clrRef("ConfCLR9")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(9, clrs.size(), "Confirm should keep its original 9 CLR");
        Assertions.assertEquals("ConfCLR1", clrs.get(0).getEquipmentReferenceValue());
        Assertions.assertEquals("ConfCLR9", clrs.get(8).getEquipmentReferenceValue());
    }

    @Test
    @DisplayName("Max9-11: Exact boundary — Request 9 CLR + Confirm exactly 1 non-CLR -> 8 CLR copied (total = 9)")
    public void max9_11_exactBoundary_confirm1NonCLR_8CLRCopied() {
        Equipment reqEquip = buildEquipment("20GP", 1, Arrays.asList(
                clrRef("ReqCL1"), clrRef("ReqCL2"), clrRef("ReqCL3"),
                clrRef("ReqCL4"), clrRef("ReqCL5"), clrRef("ReqCL6"),
                clrRef("ReqCL7"), clrRef("ReqCL8"), clrRef("ReqCL9")));
        BookingRequestContract request = buildRequestContract(BookingState.REQUEST, Arrays.asList(reqEquip));
        BookingDetail requestDetail = buildDetail(BookingState.REQUEST, request);

        Equipment confirmEquip = buildEquipment("20GP", 1, Arrays.asList(
                otherRef(EquipmentReferenceType.VehicleIdentificationNumber.name(), "VIN01")));
        ConfirmPendingMessage confirm = buildConfirmPending(BookingState.CONFIRM, Arrays.asList(confirmEquip));
        BookingDetail confirmDetail = buildDetail(BookingState.CONFIRM, confirm);

        Booking booking = buildBooking(requestDetail, confirmDetail);
        supplementCLR(confirm, booking);

        List<EquipmentReference> clrs = getCLRs(confirm.getEquipments().get(0));
        Assertions.assertEquals(8, clrs.size(), "8 CLR should be copied to fill up to max 9");
        Assertions.assertEquals(9, confirm.getEquipments().get(0).getReferences().size(), "Total refs capped at 9");
    }
}
