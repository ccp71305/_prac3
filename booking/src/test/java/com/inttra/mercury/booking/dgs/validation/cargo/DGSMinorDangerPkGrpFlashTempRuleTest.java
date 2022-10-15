package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.DGSRulesFactory;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSMinorDangerPackingGrpFlashTempRule.ERROR_997006;

import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSMinorDangerPkGrpFlashTempRuleTest {
    
    public static final List<String> FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST = Arrays.asList("1123", "1204", "1261", "2059", "3343", "3357", "3379");
    public static final String OTHER_UNDG_NUMBER = "1000";

    @Test
    public void testRule_undgNotInExclusionList_minorDangerPkGrp_imoCode2_tempBetween23to60C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_imoCode2_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("61");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
        
        dgs.setShipmentFlashpoint("22");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
    }

    @Test
    public void testRule_unDGInExclusionList_minorDangerPkGrp_imoCode2_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("61");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMinorDangerPkGrp_imoCode2_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("21");
        dgs.setPackageDangerType(DangerType.MediumDanger);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_notIMOCode2_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        dgs.setImoCode2(null);
        dgs.setShipmentFlashpoint("75");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
