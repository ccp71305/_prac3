package com.inttra.mercury.booking.outbound.email.converter;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import jdk.nashorn.internal.ir.annotations.Ignore;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HaulagePointsSortUtil {

    private static Map<String, Integer> haulagePointOrder = new HashMap() {{
        put(PartyRole.ShipFrom.name(), 1);
        put(PartyRole.ShipTo.name(), 2);
        put(PartyRole.EmptyPickUp.name(), 3);
        put(PartyRole.IntermediateStopOff.name(), 4);
        put(PartyRole.FullDropOFF.name(), 5);
    }};

    public static void sortHaulagePoints(List<Equipment> equipments) {
        if (equipments != null) {
            for (Equipment equipment : equipments) {
                if (equipment.getHaulage() != null) {
                    List<HaulagePoint> points = equipment.getHaulage().getPoints();
                    if (points != null) {
                        points.sort(Comparator.comparingInt(a -> {
                                if (a.getHaulageParty() != null) {
                                    return haulagePointOrder.getOrDefault(a.getHaulageParty().getPartyRole(), Integer.MAX_VALUE);
                                }
                                return Integer.MAX_VALUE;
                            }
                        ));
                    }
                }
            }
        }
    }
}
