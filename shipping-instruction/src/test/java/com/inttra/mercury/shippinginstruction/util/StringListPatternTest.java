package com.inttra.mercury.shippinginstruction.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link StringListPattern}. Validates list item max length
 * constraint
 * and ensures null list is treated as valid (per implementation branch).
 */
class StringListPatternTest {

    /** Fixture with annotated list (max item length 3). */
    static class ListFixture {
        @StringListPattern(max = 3, message = "list.item.too.long")
        List<String> items;

        ListFixture(List<String> items) {
            this.items = items;
        }
    }

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("Null list passes validation (no items to inspect)")
    void testNullListValid() {
        ListFixture f = new ListFixture(null);
        Set<ConstraintViolation<ListFixture>> violations = validator.validate(f);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("All items within limit pass validation")
    void testItemsWithinLimit() {
        ListFixture f = new ListFixture(Arrays.asList("A", "BB", "CCC"));
        Set<ConstraintViolation<ListFixture>> violations = validator.validate(f);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Item exceeding limit triggers violation")
    void testItemExceedsLimit() {
        ListFixture f = new ListFixture(Arrays.asList("AAAA", "B"));
        Set<ConstraintViolation<ListFixture>> violations = validator.validate(f);
        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
        // Expect custom message specified on annotation rather than default Size
        // message placeholder
        assertEquals("list.item.too.long", violations.iterator().next().getMessageTemplate());
    }
}
