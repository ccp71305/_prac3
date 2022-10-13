package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationError;
import lombok.Data;

@Data
public abstract class DGSCargoRule {
    protected String ruleName;
    protected String ruleDescription;

    protected final MessageSupport messages = new MessageSupport("CargoValidations");
    
    public DGSCargoRule(String ruleName, String ruleDescription) {
        this.ruleName = ruleName;
        this.ruleDescription = ruleDescription;
    }
    
    public abstract ValidationError evaluateDGSRule(DangerousGoods dgs);
    
    // TODO : add method to be implemented by subclasses to return mapping rules to UI
    
}
