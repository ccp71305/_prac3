package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.Equipment;
import com.e2open.watermill.proto.logistics.HaulageDateType;
import com.e2open.watermill.proto.logistics.HaulagePartyType;
import com.e2open.watermill.proto.logistics.ReeferHandling;
import com.e2open.watermill.proto.logistics.VentSettings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class EquipmentTransformerTest {
    private final Helper helper = new Helper();
    private ConfirmPendingMessage confirm;
    private Equipment equipment;

    @Before
    public void setup() throws Exception {
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        EquipmentTransformer equipmentTransformer = new EquipmentTransformer();
        equipmentTransformer.transform(confirmBuilder, confirm.getEquipments());
        List<Equipment> equipments = confirmBuilder.build().getEquipmentsList();
        equipment = equipments.get(0);
    }

    @Test
    public void shouldMatchEquipment() {
        Assert.assertEquals(1, equipment.getEquipmentCount());
        Assert.assertEquals("45G1", equipment.getEquipmentSizeCode().getValue());
        Assert.assertEquals("40 High Cube General Purpose (45G1)", equipment.getEquipmentSizeCode().getDescription());
        Assert.assertEquals("AAAAA", equipment.getIdentifier());
        Assert.assertEquals(1, equipment.getReferencesCount());
        Assert.assertEquals("FCLFCL", equipment.getServiceType());
        Assert.assertEquals("MerchantMerchant", equipment.getHaulage().getHaulageArrangement());
        Assert.assertEquals(HaulagePartyType.EMPTY_PICKUP, equipment.getHaulage().getHaulagePoints(0).getHaulageParty().getPartyType());
    }

    @Test
    public void shouldMatchReeferHandling() {
        ReeferHandling reeferHandling = equipment.getReeferHandling();
        Assert.assertEquals(true, reeferHandling.getControlledAtmosphereRequested());
        Assert.assertEquals(true, reeferHandling.getHumidificationRequested());
        Assert.assertEquals(VentSettings.VENT_SETTINGS_CLOSED, reeferHandling.getVentSetting());
    }

    @Test
    public void shouldMatchEquipmentHaulage() {
        Equipment.EquipmentHaulage equipmentHaulage = equipment.getHaulage();

        Assert.assertEquals("MerchantMerchant", equipmentHaulage.getHaulageArrangement());
        Equipment.EquipmentHaulage.HaulagePoint haulagePoint = equipmentHaulage.getHaulagePoints(0);
        Assert.assertEquals("TRANSPORT, INC.", haulagePoint.getHaulageParty().getParty().getPartyName());
        Assert.assertEquals(HaulageDateType.EMPTY_PICKUP_DATE, haulagePoint.getDates(0).getDateType());
    }
}
