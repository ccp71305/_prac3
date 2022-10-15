package com.inttra.mercury.booking.dgs.validation.equipment;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Data;

import java.util.List;

@Data
public abstract class DGSEquipmentRule {
    protected String ruleName;
    protected String ruleDescription;

    protected final MessageSupport messages = new MessageSupport("EquipmentValidations");

    public DGSEquipmentRule(String ruleName, String ruleDescription) {
        this.ruleName = ruleName;
        this.ruleDescription = ruleDescription;
    }

    public abstract ValidationError evaluateDGSEquipmentRule(DangerousGoods dangerousGood, List<Equipment> equipmentList);
}
