package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.DGSRulesFactory;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Test;


import static com.inttra.mercury.booking.dgs.validation.cargo.DGSExplosiveCargoRule.ERROR_997001;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithIMOCodeAndNetExplosiveWt;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSExplosiveCargoRuleTest {
    public static final String EXPLOSIVE_TYPE_IMO_CODE = "1";
    public static final String NON_EXPLOSIVE_TYPE_IMO_CODE = "3";
    
    @Test
    public void testRule_targetIMOCode_WithValidNetExplosiveWt(){
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSExplosiveCargoRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSExplosiveCargoRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_targetIMOCode_NullNetExplosiveWeight(){
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        dgs.setNetNetWeight(null);
       
        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSExplosiveCargoRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSExplosiveCargoRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997001);
    }
    
    @Test
    public void testRule_targetIMOCode_EmptyNetExplosiveWtValue(){
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        dgs.setNetNetWeight((Weight.builder().weightValue(" ").build()));

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSExplosiveCargoRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSExplosiveCargoRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997001);
    }
    
    @Test
    public void testRule_otherIMOCode_NullOrEmptyNetExplosiveWt(){
        DangerousGoods dgs = getDGSWithIMOCodeAndNetExplosiveWt(EXPLOSIVE_TYPE_IMO_CODE);
        dgs.setCode(NON_EXPLOSIVE_TYPE_IMO_CODE);
        dgs.setNetNetWeight(null);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSExplosiveCargoRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSExplosiveCargoRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setNetNetWeight((Weight.builder().weightValue(" ").build()));
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
