package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;

import javax.validation.constraints.NotNull;

public class TestDataCreator {

    @NotNull
    public static DangerousGoods getDGSWithIMOCodeAndNetExplosiveWt(String code) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode(code);
        dgs.setUndgNumber("1234");
        dgs.setShippingName("shippingName");
        dgs.setNetNetWeight(Weight.builder().weightValue("123.4242").build());
        return dgs;
    }
}
