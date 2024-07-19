package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipmentEnrichmentTest {

    private final ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);
    private EquipmentEnrichment equipmentEnrichment;

    @Before
    public void setUp() throws Exception {
        equipmentEnrichment = new EquipmentEnrichment(referenceDataService);
    }

    private Equipment buildEquipment(HaulageArrangementType haulageArrangementType) {
        List<HaulagePoint> points = new ArrayList<>();

        HaulagePoint shipFromPoint = HaulagePoint.builder()
                .haulageParty(TransactionParty.builder()
                        .partyRole(PartyRole.ShipFrom.toString())
                        .partyName1("Ship From Name")
                        .build())
                .build();

        HaulagePoint shipToPoint = HaulagePoint.builder()
                .haulageParty(TransactionParty.builder()
                        .partyRole(PartyRole.ShipTo.toString())
                        .partyName1("Ship To Name")
                        .build())
                .build();

        points.add(shipFromPoint);
        points.add(shipToPoint);

        EquipmentHaulage haulage = EquipmentHaulage.builder()
                .arrangement(haulageArrangementType.toString())
                .points(points)
                .build();

        return Equipment.builder()
                .identifierValue("ABCD1234567")
                .haulage(haulage)
                .build();
    }

    @Test
    public void dropShipFromForHaulageArrangementMerchantCarrier() {
        Equipment equipment = buildEquipment(HaulageArrangementType.MerchantCarrier);
        Subscription subscription = getSubscription("true");

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(1, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipTo, equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());

        equipment = buildEquipment(HaulageArrangementType.MerchantCarrier);
        subscription = getSubscription("false");
        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(1).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipFrom,
                equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());
        Assert.assertEquals(PartyRole.ShipTo,
                equipment.getHaulage().getPoints().get(1).getHaulageParty().calcPartyRole());
    }

    private Subscription getSubscription(String dropMerchantHaulage) {
        Action action = Action.builder().actionType(ActionType.EDI).build();
        Map<String, String> preferences = new HashMap<>();
        preferences.put(SubscriptionPreferences.DROP_SHIPFROM_SHIPTO_FROM_MERCHANT_HAULAGE.getCode(),
                dropMerchantHaulage);
        return Subscription.builder().actions(Collections.singletonList(action)).preferences(preferences).build();
    }

    @Test
    public void dropShipFromForHaulageArrangementCarrierMerchant() {
        Equipment equipment = buildEquipment(HaulageArrangementType.CarrierMerchant);
        Subscription subscription = getSubscription("true");

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(1, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipFrom, equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());

        equipment = buildEquipment(HaulageArrangementType.CarrierMerchant);
        subscription = getSubscription("false");
        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(1).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipFrom, equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());
        Assert.assertEquals(PartyRole.ShipTo,
                equipment.getHaulage().getPoints().get(1).getHaulageParty().calcPartyRole());
    }

    @Test
    public void dropShipFromForHaulageArrangementMerchantMerchant() {
        Equipment equipment = buildEquipment(HaulageArrangementType.MerchantMerchant);
        Subscription subscription = getSubscription("true");

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(0, equipment.getHaulage().getPoints().size());

        equipment = buildEquipment(HaulageArrangementType.CarrierMerchant);
        subscription = getSubscription("false");
        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(1).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipFrom, equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());
        Assert.assertEquals(PartyRole.ShipTo,
                equipment.getHaulage().getPoints().get(1).getHaulageParty().calcPartyRole());
    }

    @Test
    public void dropShipFromForHaulageArrangementCarrierCarrier() {
        Equipment equipment = buildEquipment(HaulageArrangementType.CarrierCarrier);
        Subscription subscription = getSubscription("true");

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());

        equipment = buildEquipment(HaulageArrangementType.CarrierMerchant);
        subscription = getSubscription("false");
        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST, subscription);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(1).getHaulageParty());
        Assert.assertEquals(PartyRole.ShipFrom, equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole());
        Assert.assertEquals(PartyRole.ShipTo,
                equipment.getHaulage().getPoints().get(1).getHaulageParty().calcPartyRole());
    }
}
