package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSMedDangerPackingGrpFlashTempRuleTest {

    private DGSMedDangerPackingGrpFlashTempRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSMedDangerPackingGrpFlashTempRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_MED_DANGER_PK_GRP_FLASH_TEMP_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Flashpoint temperature, less than 23 degree Celsius, must be provided for dangerous goods with IMO Classification Code 3 and Packing Group II. This requirement does not apply to UN Numbers 1123, 1204, 1261, 2059, 3064, 3343, 3357, and 3379.");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonClass3Code_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("2")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonMediumDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.GreatDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withBlankUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("")
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber(null)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber1123_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1123")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber1204_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1204")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber1261_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1261")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber2059_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("2059")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber3064_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("3064")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber3343_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("3343")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber3357_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("3357")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber3379_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("3379")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusBelow23_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("22")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusAt22Point9_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("22.9")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusAt0_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("0")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withInvalidCelsiusAt23_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("23")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withInvalidCelsiusAt25_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withBlankCelsiusFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withValidFahrenheitBelow73Point4_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidFahrenheitAt73_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("73")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withInvalidFahrenheitAt73Point4_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("73.4")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withInvalidFahrenheitAt80_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("80")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withBlankFahrenheitFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withNullFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint(null)
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withNullTemperatureType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNegativeCelsius_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("-10")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNegativeFahrenheit_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("-10")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceCelsiusFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("   ")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceFahrenheitFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("   ")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }

    @Test
    void testEvaluateDGSRule_withNullCodeValue_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code(null)
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullPackageDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(null)
                .undgNumber("1234")
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_allConditionsMetButNoFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997005");
    }
}
