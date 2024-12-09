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

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSFireworksClassification.ERROR_997002;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDG;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDGAndGeneralComments;
import static org.assertj.core.api.Assertions.assertThat;
@Disabled // TODO re-enable when this DGS rule is activated
public class DGSFWClassificationCargoRuleTest extends AbstractDGSValidationTest {
    public static final List<String> FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST = Arrays.asList("0333", "0334", "0335", "0336", "0337");
    public static final String OTHER_UNDG_NUMBER = "1000";

    @Test
    public void testRule_targetUNDG_random_comments_isNotNull(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDGAndGeneralComments(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSFireworksClassification.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSFireworksClassification.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_targetUNDG_random_comments_isNull(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.get((new Random().nextInt(FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.size()))));

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSFireworksClassification.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSFireworksClassification.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997002);
    }

    @Test
    public void testRule_targetUNDG_each_comments_isNull(){
        List<DangerousGoods> dgsList = new ArrayList<>();
        FWC_CARGORULE_TARGET_UNDG_NUMBER_LIST.forEach(undg -> {
            dgsList.add(getDangerousGoodWithSpecificUNDG(undg));
        }); 
        
        assertThat(dgsList).hasSize(5);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSFireworksClassification.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSFireworksClassification.class);

        dgsList.forEach(dgs -> {
            ValidationError error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997002);
        });
    }
    
    @Test
    public void testRule_otherUNDG_random_comments_isNull(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(OTHER_UNDG_NUMBER);
        assertThat(dgs.getAdditionalInformation()).isNullOrEmpty();

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSFireworksClassification.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSFireworksClassification.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
