package com.inttra.mercury.booking.dgs.validation.equipment;

import com.inttra.mercury.booking.dgs.validation.AbstractDGSValidationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;

import static com.inttra.mercury.booking.dgs.validation.equipment.DGSEquipmentFumigationRule.ERROR_997003;
import static com.inttra.mercury.booking.util.TestDataCreator.getDangerousGoodWithSpecificUNDG;
import static org.assertj.core.api.Assertions.assertThat;

@Disabled
public class DGSEquipmentFumigationRuleTest extends AbstractDGSValidationTest {
    public static final String TARGET_UNDG_NUMBER = "3359";
    public static final String OTHER_UNDG_NUMBER = "1234";
    
    @Test
    public void testRule_targetUNDG_SingleEquipment(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);
        
        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_OtherUNDG_SingleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        dgs.setUndgNumber(OTHER_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNull(); 
    }
    
    @Test
    public void testRule_targetUNDG_SingleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997003);
    }
    
    @Test
    public void testRule_targetUNDG_SingleEquipment_incompleteFumigationDetail(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull();
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997003);

        // reset equipment 
        equipment = getEquipmentWithFumigationDateTimeTypeAndAmount();
        equipment.setFumigationDateAndTime(null);
        error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(equipment));
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997003);
    }

    @Test
    public void testRule_targetUNDG_MultipleEquipment(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(eq1, eq2));
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_TargetUNDG_MultiEquipment_With_and_Without_Fumigation() {
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq2.setFumigationDateAndTime(null);
        eq2.setFumigationTypeAndAmount(null);

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, CollectionSupport.list(eq1, eq2));
        assertThat(error).isNotNull();
        assertThat(error).isNotNull().hasFieldOrPropertyWithValue("code",ERROR_997003);
    }
    
    @Test
    public void testRule_TargetUNDG_EmptyEquipmentList(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        
        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
        assertThat(rule).isNotNull().isInstanceOf(DGSEquipmentFumigationRule.class);

        ValidationError error = rule.evaluateDGSEquipmentRule(dgs, Collections.EMPTY_LIST);
        assertThat(error).isNull();
    }
    
    @Test
    public void testRule_OtherUNDG_MultipleEquipment_NoFumigation(){
        DangerousGoods dgs = getDangerousGoodWithSpecificUNDG(TARGET_UNDG_NUMBER);
        dgs.setUndgNumber(OTHER_UNDG_NUMBER);
        
        Equipment eq1 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq1.setFumigationTypeAndAmount(null);
        eq1.setFumigationDateAndTime(null);
        
        Equipment eq2 = getEquipmentWithFumigationDateTimeTypeAndAmount();
        eq2.setFumigationTypeAndAmount(null);
        eq2.setFumigationDateAndTime(null);

        DGSEquipmentRule rule = factory.getDgsEquipmentRuleMap().get(DGSEquipmentFumigationRule.class.getCanonicalName());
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
}
