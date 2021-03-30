package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.HaulageArrangementType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class EquipmentEnrichmentTest {
    private EquipmentEnrichment equipmentEnrichment;
    private ReferenceDataService referenceDataService = Mockito.mock(ReferenceDataService.class);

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

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(equipment.getHaulage().getPoints().size(), 1);
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertEquals(equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole(), PartyRole.ShipTo);
    }

    @Test
    public void dropShipFromForHaulageArrangementCarrierMerchant() {
        Equipment equipment = buildEquipment(HaulageArrangementType.CarrierMerchant);

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(equipment.getHaulage().getPoints().size(), 1);
        Assert.assertNotNull(equipment.getHaulage().getPoints().get(0).getHaulageParty());
        Assert.assertEquals(equipment.getHaulage().getPoints().get(0).getHaulageParty().calcPartyRole(), PartyRole.ShipFrom);
    }

    @Test
    public void dropShipFromForHaulageArrangementMerchantMerchant() {
        Equipment equipment = buildEquipment(HaulageArrangementType.MerchantMerchant);

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals( 0, equipment.getHaulage().getPoints().size());
    }

    @Test
    public void dropShipFromForHaulageArrangementCarrierCarrier() {
        Equipment equipment = buildEquipment(HaulageArrangementType.CarrierCarrier);

        equipmentEnrichment.dropShipFromAndShipToBasedOnHaulageArrangement(equipment, BookingState.REQUEST);
        Assert.assertNotNull(equipment.getHaulage());
        Assert.assertNotNull(equipment.getHaulage().getPoints());
        Assert.assertEquals(2, equipment.getHaulage().getPoints().size());
    }
}
