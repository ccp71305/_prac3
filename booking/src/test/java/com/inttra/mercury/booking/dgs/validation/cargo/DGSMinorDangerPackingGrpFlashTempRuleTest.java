package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSMinorDangerPackingGrpFlashTempRuleTest {

    private DGSMinorDangerPackingGrpFlashTempRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSMinorDangerPackingGrpFlashTempRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_MINOR_DANGER_PK_GRP_FLASH_TEMP_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Flashpoint temperatures, in 23-60 degrees Celsius range, must be provided for dangerous goods with IMO Classification Code 3 and Packing Group III. This requirement does not apply to UN Numbers 1123, 1204, 1261, 2059, 3064, 3343, 3357, and 3379.");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonClass3Code_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("4")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("30")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonMinorDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MediumDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("30")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withBlankUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("")
                .shipmentFlashpoint("30")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumber1123_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1123")
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withExcludedUndgNumbers_returnsNull() {
        String[] excludedNumbers = {"1123", "1204", "1261", "2059", "3064", "3343", "3357", "3379"};
        
        for (String undgNumber : excludedNumbers) {
            DangerousGoods dgs = DangerousGoods.builder()
                    .code("3")
                    .packageDangerType(DangerType.MinorDanger)
                    .undgNumber(undgNumber)
                    .shipmentFlashpoint("20")
                    .shipmentFlashPointType(TemperatureType.CEL)
                    .build();

            ValidationError result = rule.evaluateDGSRule(dgs);
            assertThat(result).as("Expected no error for excluded UNDG number: " + undgNumber).isNull();
        }
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusAt23_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("23")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusAt60_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("60")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidCelsiusBetween23And60_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("40")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCelsiusBelow23_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("22")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withCelsiusAbove60_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("61")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withBlankCelsiusFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withNullCelsiusFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint(null)
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withValidFahrenheitAt73_4_returnsNull() {
        // 73.4°F = 23°C
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("73.4")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidFahrenheitAt140_returnsNull() {
        // 140°F = 60°C
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("140")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withValidFahrenheitBetween23And60Celsius_returnsNull() {
        // 100°F ≈ 37.78°C (within range)
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("100")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withFahrenheitBelow23Celsius_returnsError() {
        // 70°F ≈ 21.11°C (below 23°C)
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withFahrenheitAbove60Celsius_returnsError() {
        // 150°F ≈ 65.56°C (above 60°C)
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("150")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withBlankFahrenheitFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withNullFahrenheitFlashpoint_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint(null)
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withEmptyFlashpointAndNoTemperatureType_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withNullFlashpointAndNoTemperatureType_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withValidFlashpointButNoTemperatureType_returnsNull() {
        // If temperature type is null, the CEL and FAH specific checks won't execute
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("30")
                .shipmentFlashPointType(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_allConditionsCombined_celsius() {
        // Test with all required conditions met but invalid Celsius range
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("9999")
                .shipmentFlashpoint("10")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_allConditionsCombined_fahrenheit() {
        // Test with all required conditions met but invalid Fahrenheit range (32°F = 0°C)
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("9999")
                .shipmentFlashpoint("32")
                .shipmentFlashPointType(TemperatureType.FAH)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withCelsiusAtExactBoundary22_99_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("22.99")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }

    @Test
    void testEvaluateDGSRule_withCelsiusAtExactBoundary60_01_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .packageDangerType(DangerType.MinorDanger)
                .undgNumber("1234")
                .shipmentFlashpoint("60.01")
                .shipmentFlashPointType(TemperatureType.CEL)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997006");
    }
}
