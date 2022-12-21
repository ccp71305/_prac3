package com.inttra.mercury.booking.dgs.validation.cargo;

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
    
    protected float toCelsius(String temp) {
        return (float)((Float.parseFloat(temp) -32)/1.8);
    }
    
    // TODO : add method to be implemented by subclasses to provide mapping rule as needed by UI when UI is ready.
    
}
