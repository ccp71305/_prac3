package com.inttra.mercury.booking.dgs.validation.cargo;

import com.inttra.mercury.booking.dgs.service.DGSService;
import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DGSTechnicalNameReqdRuleTest {

    @Mock
    private DGSService dgsService;

    private DGSTechnicalNameReqdRule rule;

    @BeforeEach
    void setUp() {
        rule = new DGSTechnicalNameReqdRule(dgsService);
    }

    @Test
    void testRuleName() {
        assertThat(rule.getRuleName()).isEqualTo("DGS_TECHNICAL_NAME_REQD_RULE");
    }

    @Test
    void testRuleDescription() {
        assertThat(rule.getRuleDescription()).isEqualTo("Technical Name must be provided for UN Number {UN Number}");
    }

    @Test
    void testEvaluateDGSRule_withNullDangerousGoods_returnsNull() {
        ValidationError result = rule.evaluateDGSRule(null);

        assertThat(result).isNull();
        verifyNoInteractions(dgsService);
    }

    @Test
    void testEvaluateDGSRule_withBlankUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("")
                .technicalName("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verifyNoInteractions(dgsService);
    }

    @Test
    void testEvaluateDGSRule_withNullUndgNumber_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber(null)
                .technicalName("")
                .build();

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verifyNoInteractions(dgsService);
    }

    @Test
    void testEvaluateDGSRule_withTechnicalNameNotRequired_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(false)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withTechnicalNameRequiredAndProvided_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("Some Technical Name")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withTechnicalNameRequiredButBlank_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997008");
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withTechnicalNameRequiredButNull_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName(null)
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997008");
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withMultipleDGSDetailsAndAnyRequiresTechnicalName_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details1 = DGSDetails.builder()
                .technicalNameRequired(false)
                .build();

        DGSDetails details2 = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        DGSDetails details3 = DGSDetails.builder()
                .technicalNameRequired(false)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Arrays.asList(details1, details2, details3));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997008");
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withMultipleDGSDetailsAndNoneRequireTechnicalName_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details1 = DGSDetails.builder()
                .technicalNameRequired(false)
                .build();

        DGSDetails details2 = DGSDetails.builder()
                .technicalNameRequired(false)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Arrays.asList(details1, details2));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withEmptyDGSDetailsList_returnsNull() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.emptyList());

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withWhitespaceTechnicalName_returnsError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("   ")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997008");
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_withNullTechnicalNameRequired_throwsNullPointer() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(null)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Collections.singletonList(details));

        // The implementation doesn't handle null Boolean, so it throws NullPointerException
        // This test documents the current behavior
        org.junit.jupiter.api.Assertions.assertThrows(NullPointerException.class, () -> {
            rule.evaluateDGSRule(dgs);
        });
        
        verify(dgsService).searchDGS("1234");
    }

    @Test
    void testEvaluateDGSRule_verifiesDGSServiceCalledWithCorrectUndgNumber() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("5678")
                .technicalName("Tech Name")
                .build();

        DGSDetails details = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("5678")).thenReturn(Collections.singletonList(details));

        rule.evaluateDGSRule(dgs);

        verify(dgsService).searchDGS("5678");
    }

    @Test
    void testIsTechnicalNameRequired_withAllDetailsRequiringTechnicalName_returnsTrue() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("1234")
                .technicalName("")
                .build();

        DGSDetails details1 = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        DGSDetails details2 = DGSDetails.builder()
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("1234")).thenReturn(Arrays.asList(details1, details2));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("997008");
    }

    @Test
    void testEvaluateDGSRule_withValidTechnicalNameAndRequirement_noError() {
        DangerousGoods dgs = DangerousGoods.builder()
                .undgNumber("9999")
                .technicalName("Valid Technical Name")
                .build();

        DGSDetails details = DGSDetails.builder()
                .undgNumber("9999")
                .technicalNameRequired(true)
                .build();

        when(dgsService.searchDGS("9999")).thenReturn(Collections.singletonList(details));

        ValidationError result = rule.evaluateDGSRule(dgs);

        assertThat(result).isNull();
    }
}
