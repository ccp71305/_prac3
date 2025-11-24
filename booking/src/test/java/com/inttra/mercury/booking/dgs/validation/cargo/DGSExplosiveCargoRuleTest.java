package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSExplosiveCargoRuleTest {

    private DGSExplosiveCargoRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSExplosiveCargoRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_CARGO_EXPLOSIVE_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Net Explosive Content weight must be provided for explosives (IMO Classification Code starting with 1).");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withBlankCode_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullCode_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code(null)
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCodeNotStartingWith1_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("2")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCodeStartingWith2_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("2.1")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCodeStartingWith3_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("3")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode1AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point1AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.1")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point2AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.2")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point3AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.3")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point4AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.4")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point5AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.5")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1Point6AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.6")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1AndBlankWeightValue_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue("")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1AndNullWeightValue_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue(null)
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1AndWhitespaceWeightValue_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue("   ")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1AndValidWeightValue_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue("100")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode1Point1AndValidWeightValue_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.1")
                .netNetWeight(Weight.builder()
                        .weightValue("50.5")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode1Point4SAndValidWeightValue_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1.4S")
                .netNetWeight(Weight.builder()
                        .weightValue("25.75")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode10AndValidWeightValue_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("10")
                .netNetWeight(Weight.builder()
                        .weightValue("200")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode11AndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("11")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withCode1AAndNullNetNetWeight_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1A")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997001");
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceCode_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("   ")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode0_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("0")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode9_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("9")
                .netNetWeight(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode1AndWeightValueZero_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue("0")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withCode1AndWeightValueDecimal_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .code("1")
                .netNetWeight(Weight.builder()
                        .weightValue("0.001")
                        .build())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }
}
