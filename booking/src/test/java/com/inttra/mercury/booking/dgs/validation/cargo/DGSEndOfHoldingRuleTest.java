package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DGSEndOfHoldingRuleTest {

    private DGSEndOfHoldingRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSEndOfHoldingRule();
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_End_Of_Holding_Rule");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("End of Holding Time must be provided for dangerous goods with UN Numbers 1003, 1038, 1073, 1913, 1951, 1961, 1963, 1966, 1970, 1972, 2186, 2201, 2591, 3136, 3138, 3311, and 3312.");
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
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNullUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber(null)
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withNonListedUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withUndg1003AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1003")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1038AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1038")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1073AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1073")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1913AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1913")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1951AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1951")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1961AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1961")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1963AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1963")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1966AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1966")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1970AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1970")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1972AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1972")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg2186AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("2186")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg2201AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("2201")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg2591AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("2591")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg3136AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3136")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg3138AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3138")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg3311AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3311")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg3312AndNullEndOfHoldingTime_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3312")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997004");
    }

    @Test
    void testEvaluateDGSRule_withUndg1003AndValidEndOfHoldingTime_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1003")
                .endOfHoldingTime(new Date())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withUndg3312AndValidEndOfHoldingTime_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3312")
                .endOfHoldingTime(new Date())
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withSimilarButNotListedUndg1002_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1002")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withSimilarButNotListedUndg1004_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1004")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withSimilarButNotListedUndg3313_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("3313")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("   ")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withUndg1003WithLeadingZeros_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("01003")
                .endOfHoldingTime(null)
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);
        assertThat(result).isNull();
    }

    @Test
    void testEvaluateDGSRule_withAllListedUndgNumbersHaveEndOfHoldingTime_returnsNull() {
        Date validDate = new Date();
        
        String[] listedUndgNumbers = {"1003", "1038", "1073", "1913", "1951", "1961", "1963", "1966", "1970", "1972", "2186", "2201", "2591", "3136", "3138", "3311", "3312"};
        
        for (String undgNumber : listedUndgNumbers) {
            DangerousGoods dgs = DangerousGoods.builder()
                    .undgNumber(undgNumber)
                    .endOfHoldingTime(validDate)
                    .build();
            
            ValidationError result = rule.evaluateDGSRule(dgs);
            assertThat(result).isNull();
        }
    }

    @Test
    void testEvaluateDGSRule_withAllListedUndgNumbersMissingEndOfHoldingTime_returnsError() {
        String[] listedUndgNumbers = {"1003", "1038", "1073", "1913", "1951", "1961", "1963", "1966", "1970", "1972", "2186", "2201", "2591", "3136", "3138", "3311", "3312"};
        
        for (String undgNumber : listedUndgNumbers) {
            DangerousGoods dgs = DangerousGoods.builder()
                    .undgNumber(undgNumber)
                    .endOfHoldingTime(null)
                    .build();
            
            ValidationError result = rule.evaluateDGSRule(dgs);
            assertThat(result).isNotNull();
            assertThat(result.getCode()).isEqualTo("997004");
        }
    }
}
