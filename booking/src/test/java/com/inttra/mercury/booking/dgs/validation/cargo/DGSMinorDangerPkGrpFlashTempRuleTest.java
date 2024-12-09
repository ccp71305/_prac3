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

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSMinorDangerPackingGrpFlashTempRule.ERROR_997006;

import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp;
import static org.assertj.core.api.Assertions.assertThat;
@Disabled // TODO re-enable when this DGS rule is activated
public class DGSMinorDangerPkGrpFlashTempRuleTest extends AbstractDGSValidationTest {
    
    public static final List<String> FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST = Arrays.asList("1123", "1204", "1261", "2059", "3064", "3343", "3357", "3379");
    public static final String OTHER_UNDG_NUMBER = "1000";

    @Test
    public void testRule_undgNotInExclusionList_minorDangerPkGrp_imoClass3_tempBetween23to60C(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("122");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("23");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.CEL);
        dgs.setShipmentFlashpoint("60");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_undgNotInExclusionList_minorDangerPkGrp_imoClass3_tempBetween23to60C_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("50.2");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("122.36");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_imoClass3_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("61");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
        
        dgs.setShipmentFlashpoint("22");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("141"); // upper range
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);

        dgs.setShipmentFlashpoint("71"); // lower range
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
    }

    @Test
    public void testRule_allUnDGInExclusionList_minorDangerPkGrp_imoClass3_tempOutOfRange(){
        for(String undg : FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST) {
            DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(undg);
            assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
            assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
            dgs.setShipmentFlashpoint("61");

            DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
            assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

            ValidationError error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashpoint("22");
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashPointType(TemperatureType.FAH);
            dgs.setShipmentFlashpoint("141"); // upper range
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();

            dgs.setShipmentFlashpoint("71"); // lower range
            error = rule.evaluateDGSRule(dgs);
            assertThat(error).isNull();
        }
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_imoClass3_tempOutOfRange_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("100.23");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);

        dgs.setShipmentFlashpoint("-61.3");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("212.414"); // upper range
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);

        dgs.setShipmentFlashpoint("-78.34"); // lower range
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
    }

    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_imoClass3_flashPointEmptyOrNull(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint(null);
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997006);
    }
    
    @Test
    public void testRule_unDGInExclusionList_minorDangerPkGrp_imoClass3_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("61");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("142");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGInExclusionList_minorDangerPkGrp_imoClass3_tempOutOfRange_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.get((new Random().nextInt(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST.size()))));
        assertThat(FT_CARGORULE_EXCLUSION_UNDG_NUMBER_LIST).contains(dgs.getUndgNumber());
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("61.9");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("143.42");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_notMinorDangerPkGrp_imoClass3_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("21");
        dgs.setPackageDangerType(DangerType.MediumDanger);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("70");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_unDGNotInExclusionList_notMinorDangerPkGrp_imoClass3_tempOutOfRange_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getCode()).isNotNull().isNotEmpty().isEqualTo("3");
        dgs.setShipmentFlashpoint("22.999");
        dgs.setPackageDangerType(DangerType.MediumDanger);

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.3982");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_notImoClass3_tempOutOfRange(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        dgs.setCode("2");
        dgs.setShipmentFlashpoint("75");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("167");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_unDGNotInExclusionList_minorDangerPkGrp_notImoClass3_tempOutOfRange_decimal(){
        DangerousGoods dgs = getDGSWithSpecificUNDGAndMinorDangerPkGrpAndFlashpointTemp(OTHER_UNDG_NUMBER);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        dgs.setCode("2");
        dgs.setShipmentFlashpoint("75.9999");

        DGSCargoRule rule = factory.getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("168.79982");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
