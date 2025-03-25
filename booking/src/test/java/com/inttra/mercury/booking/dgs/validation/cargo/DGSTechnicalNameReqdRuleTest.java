package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.AbstractDGSValidationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSTechnicalNameReqdRule.ERROR_997008;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithTechnicalNameRequired;
import static org.assertj.core.api.Assertions.assertThat;

@Disabled
public class DGSTechnicalNameReqdRuleTest extends AbstractDGSValidationTest {
    
    @Test
    public void testRule_techNicalName_present(){
        DangerousGoods dgs = getDangerousGoodWithTechnicalNameRequired();

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSTechnicalNameReqdRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSTechnicalNameReqdRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_techNicalName_isNull(){
        DangerousGoods dgs = getDangerousGoodWithTechnicalNameRequired();
        dgs.setTechnicalName(null);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSTechnicalNameReqdRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSTechnicalNameReqdRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997008);
    }
}
