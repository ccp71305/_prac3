package com.inttra.mercury.booking.dgs.validation.equipment;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DGSEquipmentFumigationRuleTest {

    private DGSEquipmentFumigationRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSEquipmentFumigationRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_EQUIPMENT_FUMIGATION_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Fumigation details must be provided for UN Number 3359.");
    }

    @Test
    void testEvaluateDGSEquipmentRule_withNullDangerousGoods_returnsNull() {
        List<Equipment> equipmentList = Collections.emptyList();
        ValidationError result = rule.evaluateDGSEquipmentRule(null, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_withBlankUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("")
                .build();
        List<Equipment> equipmentList = Collections.emptyList();

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_withNullUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber(null)
                .build();
        List<Equipment> equipmentList = Collections.emptyList();

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_withNon3359UndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndEmptyEquipmentList_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        List<Equipment> equipmentList = Collections.emptyList();

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndCompleteFumigationDetails_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Methyl Bromide - 50g/m3")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndMissingFumigationDate_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount("Methyl Bromide - 50g/m3")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndBlankFumigationType_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndNullFumigationType_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount(null)
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndWhitespaceFumigationType_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("   ")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndBothFieldsMissing_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount(null)
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndMultipleEquipmentsAllComplete_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A - 50g/m3")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type B - 60g/m3")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndMultipleEquipmentsOneIncomplete_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A - 50g/m3")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount("Type B - 60g/m3")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndMultipleEquipmentsAllIncomplete_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount("Type A")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndFirstEquipmentIncomplete_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type B")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndLastEquipmentIncomplete_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }

    @Test
    void testEvaluateDGSEquipmentRule_withUndgNumber3359WithLeadingZeros_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("03359")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A")
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_withUndgNumberSimilarTo3359_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3358")
                .build();
        Equipment equipment = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount(null)
                .build();
        List<Equipment> equipmentList = Collections.singletonList(equipment);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndThreeEquipmentsAllComplete_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type B")
                .build();
        Equipment equipment3 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type C")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2, equipment3);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSEquipmentRule_with3359AndThreeEquipmentsMiddleIncomplete_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3359")
                .build();
        Equipment equipment1 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type A")
                .build();
        Equipment equipment2 = Equipment.builder()
                .fumigationDateAndTime(null)
                .fumigationTypeAndAmount("Type B")
                .build();
        Equipment equipment3 = Equipment.builder()
                .fumigationDateAndTime(new Date())
                .fumigationTypeAndAmount("Type C")
                .build();
        List<Equipment> equipmentList = Arrays.asList(equipment1, equipment2, equipment3);

        ValidationError result = rule.evaluateDGSEquipmentRule(dgs, equipmentList);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997003");
    }
}
