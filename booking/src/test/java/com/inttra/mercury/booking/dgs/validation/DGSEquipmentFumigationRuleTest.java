package com.inttra.mercury.booking.dgs.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.Test;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static com.inttra.mercury.booking.dgs.validation.DGSEquipmentFumigationRule.ERROR_997003;
import static org.assertj.core.api.Assertions.assertThat;

public class DGSEquipmentFumigationRuleTest {
    
    public static final String TARGET_UNDG_NUMBER = "3359";
    public static final String OTHER_UNDG_NUMBER = "1234";
    
    @Test
    public void testRule_targetUNDG_SingleEquipment(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);
        
        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_OtherUNDG_SingleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        dgs.setUndgNumber(OTHER_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNull(); 
    }
    
    @Test
    public void testRule_targetUNDG_SingleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull(); 
        assertThat(error.getCode()).isEqualTo(ERROR_997003);        
    }
    
    @Test
    public void testRule_targetUNDG_SingleEquipment_incompleteFumigationDetail(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull();
        assertThat(error.getCode()).isEqualTo(ERROR_997003);

        // reset equipment 
        equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationDateAndTime(null);
        error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull();
        assertThat(error.getCode()).isEqualTo(ERROR_997003);
    }

    @Test
    public void testRule_targetUNDG_MultipleEquipment(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(eq1, eq2));
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_TargetUNDG_AtleastOneEquipment_WithFumigation() {
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq2.setFumigationDateAndTime(null);
        eq2.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(eq1, eq2));
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_OtherUNDG_MultipleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithTargetUNDG();
        dgs.setUndgNumber(OTHER_UNDG_NUMBER);
        
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq1.setFumigationTypeAndAmount(null);
        eq1.setFumigationDateAndTime(null);
        
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq2.setFumigationTypeAndAmount(null);
        eq2.setFumigationDateAndTime(null);

        DGSEquipmentRule rule = DGSRulesFactory.getInstance().getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(eq1, eq2));
        assertThat(error).isNull();        
    }

    @NotNull
    private Equipment getEquipmentWithFumigationDateTimeTypeAndAmount() {
        Equipment equipment = new Equipment();
        equipment.setFumigationDateAndTime(new Date(LocalDateTime.parse(LocalDateTime.now().toString())));
        equipment.setFumigationTypeAndAmount("25 ml of Aerosol spray AERO used");
        return equipment;
    }

    @NotNull
    private DangerousGoods getDangerousGoodWithTargetUNDG() {
        DangerousGoods dgs = new DangerousGoods();
        dgs.setCode("11");
        dgs.setUndgNumber(TARGET_UNDG_NUMBER);
        dgs.setShippingName("shippingName");
        return dgs;
    }
}
