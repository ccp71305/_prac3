package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.DGSRulesFactory;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;


import static com.inttra.mercury.booking.dgs.validation.cargo.DGSMedDangerPackingGrpFlashTempRule.ERROR_997005;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSMedDangerPkGrpFlashTempRuleTest {
    
    public static final List<String> FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST = Arrays.asList("1123", "1204", "1261", "2059", "3343", "3357", "3379");
    public static final String OTHER_UNDG_NUMBER = "1000";
    
    @Test
    public void testRule_undgNotInExclusionList_medDangerPkGrp_imoCode2_tempLesserThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        
        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("71");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_undgNotInExclusionList_medDangerPkGrp_imoCode2_tempLesseerThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("22.9");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.22");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_imoCode2_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_imoCode2_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("40.1");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);       
        
    }
    
    @Test
    public void testRule_unDGInExclusionList_medDangerPkGrp_imoCode2_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_unDGInExclusionList_medDangerPkGrp_imoCode2_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("40.1");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMedDangerPkGrp_imoCode2_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);        
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("24");
        dgs.setPackageDangerType(DangerType.MinorDanger);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMedDangerPkGrp_imoCode2_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("40.11");
        dgs.setPackageDangerType(DangerType.MinorDanger);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.198");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_notIMOCode2_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);        
        dgs.setImoCode2(null);
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_notIMOCode2_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        dgs.setImoCode2(null);
        dgs.setShipmentFlashpoint("90.1");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("194.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
