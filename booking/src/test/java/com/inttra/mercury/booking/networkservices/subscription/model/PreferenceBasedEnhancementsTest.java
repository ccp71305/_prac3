package com.inttra.mercury.booking.networkservices.subscription.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.EnumSet;

class PreferenceBasedEnhancementsTest {

    @Test
    @DisplayName("Should count preference-based enhancements")
    void shouldCountEnhancements() {
        PreferenceBasedEnhancements[] enhancements = PreferenceBasedEnhancements.values();

        Assertions.assertEquals(6, enhancements.length,
                "Unexpected number of preference-based enhancements");
    }

    @Test
    @DisplayName("Should include SUPPLEMENT_CONTAINER_LOAD_REFERENCE enhancement")
    void shouldContainSupplementContainerLoadReference() {
        PreferenceBasedEnhancements[] enhancements = PreferenceBasedEnhancements.values();

        boolean hasSupplementContainerLoadReference = Arrays.stream(enhancements)
                .anyMatch(e -> e == PreferenceBasedEnhancements.SUPPLEMENT_CONTAINER_LOAD_REFERENCE);

        Assertions.assertTrue(hasSupplementContainerLoadReference,
                "SUPPLEMENT_CONTAINER_LOAD_REFERENCE enhancement should be present");
    }

    @Test
    @DisplayName("Should match code for SUPPLEMENT_CONTAINER_LOAD_REFERENCE")
    void shouldMatchCodeForSupplementContainerLoadReference() {
        Assertions.assertEquals("Supplement Container Load Reference",
                PreferenceBasedEnhancements.SUPPLEMENT_CONTAINER_LOAD_REFERENCE.getCode(),
                "SUPPLEMENT_CONTAINER_LOAD_REFERENCE should have 'Supplement Container Load Reference'");
    }
    
    @ParameterizedTest
    @EnumSource(PreferenceBasedEnhancements.class)
    @DisplayName("Should have non-null and non-blank code for every enhancement")
    void shouldHaveNonBlankCodeForAllEnhancements(PreferenceBasedEnhancements enhancement) {
        String code = enhancement.getCode();
        Assertions.assertNotNull(code, enhancement.name() + " should have a non-null code");
        Assertions.assertFalse(code.isBlank(), enhancement.name() + " should have a non-blank code");
    }

    @Test
    @DisplayName("Should resolve each enhancement by name using valueOf")
    void shouldResolveEnhancementsByName() {
        EnumSet<PreferenceBasedEnhancements> expected = EnumSet.allOf(PreferenceBasedEnhancements.class);

        for (PreferenceBasedEnhancements enhancement : expected) {
            PreferenceBasedEnhancements resolved = PreferenceBasedEnhancements.valueOf(enhancement.name());
            Assertions.assertEquals(enhancement, resolved,
                    "valueOf should resolve " + enhancement.name() + " correctly");
        }
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for unknown enhancement name")
    void shouldThrowForUnknownEnhancementName() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> PreferenceBasedEnhancements.valueOf("UNKNOWN_ENHANCEMENT"),
                "valueOf should throw IllegalArgumentException for an unknown name");
    }

    @Test
    @DisplayName("Should contain all six expected enhancements")
    void shouldContainAllExpectedEnhancements() {
        EnumSet<PreferenceBasedEnhancements> all = EnumSet.allOf(PreferenceBasedEnhancements.class);

        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.CUSTOMS_BROKER));
        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.SHIPMENT_IDENTIFYING_NUMBER));
        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.DGS_VARIANT));
        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.HAULAGE_PARTY_ADDRESS_CITY));
        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.FORMAT_PSN));
        Assertions.assertTrue(all.contains(PreferenceBasedEnhancements.SUPPLEMENT_CONTAINER_LOAD_REFERENCE));
    }
}
