package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.AbstractDGSValidationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;


import static com.inttra.mercury.booking.dgs.validation.cargo.DGSMedDangerPackingGrpFlashTempRule.ERROR_997005;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp;
import static org.assertj.core.api.Assertions.assertThat;
@Disabled // TODO re-enable when this DGS rule is activated
public class DGSMedDangerPkGrpFlashTempRuleTest extends AbstractDGSValidationTest {
    
    public static final List<String> FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST = Arrays.asList("1123", "1204", "1261", "2059", "3064", "3343", "3357", "3379");
    public static final String OTHER_UNDG_NUMBER = "1000";
    
    @Test
    public void testRule_undgNotInExclusionList_medDangerPkGrp_imoClass3_tempLesserThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        
        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("71");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("23");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.4");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);
    }

    @Test
    public void testRule_allUndgInExclusionList_medDangerPkGrp_imoClass3_tempLesserThan23C(){
        for(String undg : FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST) {
            DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(undg);
            assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
            assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
            assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();

            DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
            assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

            ValidationError error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashPointType(TemperatureType.FAH);
            dgs.setShipmentFlashpoint("71");
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashPointType(TemperatureType.CEL);
            dgs.setShipmentFlashpoint("23");
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashPointType(TemperatureType.FAH);
            dgs.setShipmentFlashpoint("73.4");
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();
        }
    }
    
    @Test
    public void testRule_undgNotInExclusionList_medDangerPkGrp_imoClass3_tempLesseerThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("22.9");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.22");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_imoClass3_flashPointEmptyOrNull(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint(null);
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_imoClass3_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_imoClass3_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("40.1");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997005);       
        
    }
    
    @Test
    public void testRule_unDGInExclusionList_medDangerPkGrp_imoClass3_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_unDGInExclusionList_medDangerPkGrp_imoClass3_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("40.1");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMedDangerPkGrp_imoClass3_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("24");
        dgs.setPackageDangerType(DangerType.MinorDanger);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMedDangerPkGrp_imoClass3_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("40.11");
        dgs.setPackageDangerType(DangerType.MinorDanger);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("104.198");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_notImoClass3_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);        
        dgs.setCode("2");
        dgs.setShipmentFlashpoint("24");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_medDangerPkGrp_notImoClass3_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMedDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MediumDanger);
        dgs.setCode("2");
        dgs.setShipmentFlashpoint("90.1");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMedDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMedDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("194.18");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
