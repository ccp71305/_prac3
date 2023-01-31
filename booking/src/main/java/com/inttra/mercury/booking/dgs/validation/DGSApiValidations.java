package com.inttra.mercury.booking.dgs.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.dgs.validation.cargo.DGSCargoRule;
import com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentRule;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.List;
import java.util.stream.Stream;

@Singleton
public class DGSApiValidations {
    
    private final DGSService dgService;
    private final DGSRulesFactory factory;

    @Inject
    public DGSApiValidations(DGSService dgService, DGSRulesFactory dgsRulesFactory) {        
        this.dgService = dgService;
        this.factory = dgsRulesFactory;
    }

    public void validate(List<DangerousGoods> dgs, List<ValidationError> errors, Channel channel, List<Equipment> equipmentList) {
        if (channel == Channel.API || channel == Channel.WEB || channel == Channel.EDI) {
            Stream<DGSCargoRule>  dgsCargoRuleList = factory.getDgsRuleList();
            Stream<DGSEquipmentRule> dgsEquipmentRuleList = factory.getDgsEquipmentRuleList();

            dgs.forEach(dangerousGoods -> {
                // execute all DGS cargo rules 
                dgsCargoRuleList.forEach(rule -> {
                    ValidationError error = rule.evaluateDGSRule(dangerousGoods);
                    if (error != null) errors.add(error);
                });

                // execute all DGS equipment rules 
                dgsEquipmentRuleList.forEach(equipmentRule -> {
                    ValidationError error = equipmentRule.evaluateDGSEquipmentRule(dangerousGoods, equipmentList);
                    if (error != null) errors.add(error);
                });
                
            });
        }
    }
}
