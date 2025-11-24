package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSFireworksClassificationTest {

    private DGSFireworksClassification rule;

    @BeforeEach
    void setUp() {
        rule = new DGSFireworksClassification();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_FIREWORKS_CLASSIFICATION");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Fireworks Classification reference must be provided in General Comments for dangerous goods with UN Numbers 0333, 0334, 0335, 0336, and 0337.");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withBlankUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber(null)
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("   ")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonFireworksUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0333AndBlankAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0333")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0334AndBlankAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0334")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0335AndBlankAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0335")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0336AndBlankAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0336")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0337AndBlankAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0337")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0333AndNullAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0333")
                .additionalInformation(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0333AndWhitespaceAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0333")
                .additionalInformation("   ")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0333AndValidAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0333")
                .additionalInformation("Fireworks Classification: 1.1G")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0334AndValidAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0334")
                .additionalInformation("Fireworks Classification: 1.2G")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0335AndValidAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0335")
                .additionalInformation("Fireworks Classification: 1.3G")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0336AndValidAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0336")
                .additionalInformation("Fireworks Classification: 1.4G")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0337AndValidAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0337")
                .additionalInformation("Fireworks Classification: 1.4S")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0332AndBlankAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0332")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0338AndBlankAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0338")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with1333AndBlankAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1333")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withSimilarNumberAndBlankAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0033")
                .additionalInformation("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0333AndMinimalAdditionalInfo_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0333")
                .additionalInformation("a")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_with0334AndNullAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0334")
                .additionalInformation(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0335AndWhitespaceAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0335")
                .additionalInformation("  \t  ")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0336AndNullAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0336")
                .additionalInformation(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }

    @Test
    void testEvaluateDGSRule_with0337AndWhitespaceAdditionalInfo_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("0337")
                .additionalInformation("\n")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997002");
    }
}
