package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.AbstractDGSValidationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSEndOfHoldingRule.ERROR_997004;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDG;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime;
import static org.assertj.core.api.Assertions.assertThat;
@Disabled // TODO re-enable when this DGS rule is activated
public class DGSEndOfHoldingCargoRuleTest extends AbstractDGSValidationTest {

    public static final List<String> EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST = Arrays.asList("1003", "1038", "1073", "1913", "1951", "1961", "1963", "1966", "1966", "1970", "1972", "2186", "2201", "2591", "3136", "3138", "3311", "3312");
    public static final String OTHER_UNDG_NUMBER = "1000";
    
    @Test
    public void testRule_targetUNDG_random_endOfHolding_isNotNull(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime(EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));
        
        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSEndOfHoldingRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEndOfHoldingRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_targetUNDG_each_endOfHolding_isNotNull(){
        List<DangerousGoods> dgsList = new ArrayList<>();
        EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.forEach(undg -> {
            dgsList.add(getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime(undg));
        });
        assertThat(dgsList).hasSize(18);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSEndOfHoldingRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEndOfHoldingRule.class);
        
        dgsList.forEach(dgs -> {
            ValidationError error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();
        });
    }
    
    @Test
    public void testRule_targetUNDG_each_endOfHolding_isNull(){
        List<DangerousGoods> dgsList = new ArrayList<>();
        EOH_CARGORULE_TARGET_UNDG_NUMBER_LIST.forEach(undg -> {
            dgsList.add(getDangerousGoodWithSpecificUNDG(undg)); // end of holding time is not set in this creator
        });
        assertThat(dgsList).hasSize(18);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSEndOfHoldingRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEndOfHoldingRule.class);

        dgsList.forEach(dgs -> {
            ValidationError error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997004);
        });
    }
    
    @Test
    public void testRule_otherUNDG_random_endOfHolding_isNotNull(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDGAndEndOfHoldingTime(OTHER_UNDG_NUMBER);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSEndOfHoldingRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEndOfHoldingRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
