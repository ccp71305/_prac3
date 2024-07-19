package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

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

    @NotNull
    public static DangerousGoods getDangerousGoodWithSpecificUNDG(String undg) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("22");
        dgs.setUndgNumber(undg);
        dgs.setShippingName("shippingName");
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime(String undg) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("11");
        dgs.setUndgNumber(undg);
        dgs.setShippingName("shippingName");
        dgs.setNetNetWeight(Weight.builder().weightValue("123.4242").build());
        dgs.setEndOfHoldingTime(new Date(LocalDateTime.parse(LocalDateTime.now().toString()), DateFormat.CCYYMMDD));
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDangerousGoodWithSpecificUNDGAndGeneralComments(String undg) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("3");
        dgs.setUndgNumber(undg);
        dgs.setShippingName("shippingName");
        dgs.setAdditionalInformation("General comments entered");
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(String undg) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("3");
        dgs.setUndgNumber(undg);
        dgs.setShippingName("shippingName");
        dgs.setPackageDangerType(DangerType.MediumDanger);
        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("22");
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(String undg) {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("3");
        dgs.setUndgNumber(undg);
        dgs.setShippingName("shippingName");
        dgs.setPackageDangerType(DangerType.MinorDanger);
        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("50");
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo() {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("3");        
        dgs.setUndgNumber("1212");
        dgs.setShippingName("shippingName");
        dgs.setPackageDangerType(DangerType.MinorDanger);
        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("20");
        dgs.setAdditionalInformation("Viscous information in general comments");
        return dgs;
    }

    @NotNull
    public static DangerousGoods getDangerousGoodWithTechnicalNameRequired() {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("3");
        dgs.setUndgNumber("2345");
        dgs.setShippingName("shippingName");
        dgs.setTechnicalName("Technical Name present");
        dgs.setTechnicalNameRequired(true);
        return dgs;
    }

    @NotNull
    public static Equipment getEquipmentWithFumigationDateTimeTypeAndAmount() {
        Equipment equipment = new Equipment();
        equipment.setFumigationDateAndTime(new Date(LocalDateTime.parse(LocalDateTime.now().toString())));
        equipment.setFumigationTypeAndAmount("25 ml of Aerosol spray AERO used");
        return equipment;
    }
}
