package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.validation.DGSRulesFactory;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.Test;

import static com.inttra.mercury.booking.dgs.validation.cargo.DGSMinorDangerPackingGrpFlashTempViscousRule.ERROR_997007;
import static com.inttra.mercury.booking.util.TestDataCreator.getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSMinorDangerPkGrpFlashTempViscousRuleTest {

    @Test
    public void testRule_minorDangerPkGrp_imoCode2_tempLessThan23C_viscousInfoPresent(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        assertThat(dgs.getAdditionalInformation()).isNotNull().isNotEmpty();

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
        
        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("68");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_minorDangerPkGrp_imoCode2_tempLessThan23C_viscousInfoIsNull(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setAdditionalInformation(null);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997007);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("68");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997007);
    }

    @Test
    public void testRule_minorDangerPkGrp_imoCode2_tempLessThan23C_viscousInfoIsNull_decimal(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setAdditionalInformation(null);
        dgs.setShipmentFlashpoint("22.99");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997007);

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.382");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code", ERROR_997007);
    }
    
    @Test
    public void testRule_notMinorDangerPkGrp_imoCode2_tempLessThan23C_viscousInfoIsNull(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();                
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setPackageDangerType(DangerType.MediumDanger);
        dgs.setAdditionalInformation(null);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("68");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }


    @Test
    public void testRule_notMinorDangerPkGrp_imoCode2_tempLessThan23C_viscousInfoIsNull_decimal(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();
        dgs.setPackageDangerType(DangerType.MediumDanger);
        dgs.setAdditionalInformation(null);
        dgs.setAdditionalInformation("-10.2");

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("13.64");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_minorDangerPkGrp_notIMOCode2_tempLessThan23C_viscousInfoIsNull(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        dgs.setImoCode2(null);
        dgs.setAdditionalInformation(null);
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("68");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();        
    }

    @Test
    public void testRule_minorDangerPkGrp_notIMOCode2_tempLessThan23C_viscousInfoIsNull_decimal(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        dgs.setImoCode2(null);
        dgs.setAdditionalInformation(null);
        dgs.setShipmentFlashpoint("22.9");
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getShipmentFlashpoint()).isNotNull().isNotEmpty();

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("73.22");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_minorDangerPkGrp_imoCode2_tempGreaterThan23C(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("24");
        dgs.setAdditionalInformation(null);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("76");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }

    @Test
    public void testRule_minorDangerPkGrp_imoCode2_tempGreaterThan23C_decimal(){
        DangerousGoods dgs = getDGSWithMinorDangerPkGrpAndFlashpointTempAndViscousInfo();
        assertThat(dgs.getPackageDangerType()).isNotNull().isEqualTo(DangerType.MinorDanger);
        assertThat(dgs.getImoCode2()).isNotNull().isNotEmpty();
        dgs.setShipmentFlashpoint("24.22");
        dgs.setAdditionalInformation(null);

        DGSCargoRule rule = DGSRulesFactory.getInstance().getDgsCargoRuleMap().get(DGSMinorDangerPackingGrpFlashTempViscousRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSMinorDangerPackingGrpFlashTempViscousRule.class);

        ValidationError error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();

        dgs.setShipmentFlashPointType(TemperatureType.FAH);
        dgs.setShipmentFlashpoint("75.596");
        error = rule.evaluateDGSRule(dgs);
        assertThat(error).isNull();
    }
}
