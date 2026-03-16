package com.inttra.mercury.booking.networkservices.subscription.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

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
}
