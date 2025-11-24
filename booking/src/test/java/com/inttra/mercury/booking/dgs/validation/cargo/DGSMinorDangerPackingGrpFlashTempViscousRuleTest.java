package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.DangerType;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSMinorDangerPackingGrpFlashTempViscousRuleTest {

    private DGSMinorDangerPackingGrpFlashTempViscousRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSMinorDangerPackingGrpFlashTempViscousRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_MINOR_DANGER_PK_GRP_FLASH_TEMP_VISCOUS_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Viscous information must be provided for dangerous goods with Packing Group III, when Flashpoint temperature is less than 23 degree Celsius.");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonMinorDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MediumDanger)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt22WithAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("22")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("Viscous substance")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt22WithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("22")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt0WithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("0")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt22Point9WithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("22.9")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt23WithoutAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("23")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusAt25WithoutAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("25")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndBlankCelsiusFlashpointWithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndNullCelsiusFlashpointWithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint(null)
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndNullAdditionalInfoCelsius_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndWhitespaceAdditionalInfoCelsius_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("   ")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitAt70WithAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("Viscous substance")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitAt70WithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitAt73WithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("73")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitAt73Point4WithoutAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("73.4")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitAt80WithoutAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("80")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndBlankFahrenheitFlashpointWithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndNullFahrenheitFlashpointWithoutAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint(null)
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndNullAdditionalInfoFahrenheit_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndWhitespaceAdditionalInfoFahrenheit_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("70")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("   ")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withNullTemperatureType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(null)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullPackageDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(null)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNegativeCelsiusTemperature_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("-10")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withNegativeFahrenheitTemperature_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("-10")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997007");
    }

    @Test
    void testEvaluateDGSRule_withGreatDangerType_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.GreatDanger)
                .shipmentFlashpoint("20")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndCelsiusExactlyAt23WithAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("23.0")
                .shipmentFlashPointType(TemperatureType.CEL)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withMinorDangerAndFahrenheitExactlyAt73Point4_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .packageDangerType(DangerType.MinorDanger)
                .shipmentFlashpoint("73.4")
                .shipmentFlashPointType(TemperatureType.FAH)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }
}
