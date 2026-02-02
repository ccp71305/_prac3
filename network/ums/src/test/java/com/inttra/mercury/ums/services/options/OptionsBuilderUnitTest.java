package com.inttra.mercury.ums.services.options;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.ums.model.Options.Option;
import com.inttra.mercury.ums.model.Options.Options;
import com.inttra.mercury.ums.model.selections.Selection;
import com.inttra.mercury.ums.model.selections.Selections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionsBuilder - Unit Tests")
class OptionsBuilderUnitTest {

    private ConcreteOptionsBuilder optionsBuilder;

    private static final String TEST_TOKEN = "Bearer test-token-123";
    private static final String TEST_FORMAT = "test-format";
    private static final String ADMIN_FORMAT = "admin-format";
    private static final Integer TEST_LIMIT = 10;
    private static final Integer TEST_OFFSET = 0;
    private static final String TEST_SEARCH_TEXT = "search";

    @BeforeEach
    void setUp() {
        optionsBuilder = new ConcreteOptionsBuilder();
    }

    // ==================== getOptions Tests ====================

    @Test
    @DisplayName("getOptions - with all parameters as null - should return options with correct format and size")
    void getOptions_withAllParametersAsNull_shouldReturnOptionsWithCorrectFormatAndSize() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(TEST_FORMAT, result.getFormat());
        assertEquals(3, result.getTotalSize());
        assertNotNull(result.getOptions());
        assertEquals(3, result.getOptions().size());
    }

    @Test
    @DisplayName("getOptions - with admin workflow true - should return options with admin format")
    void getOptions_withAdminWorkflowTrue_shouldReturnOptionsWithAdminFormat() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                true
        );

        assertNotNull(result);
        assertEquals(ADMIN_FORMAT, result.getFormat());
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with admin workflow false - should return options with regular format")
    void getOptions_withAdminWorkflowFalse_shouldReturnOptionsWithRegularFormat() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(TEST_FORMAT, result.getFormat());
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with null encoded selections - should return options")
    void getOptions_withNullEncodedSelections_shouldReturnOptions() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
        assertNotNull(result.getOptions());
    }

    @Test
    @DisplayName("getOptions - with empty search text - should return all options")
    void getOptions_withEmptySearchText_shouldReturnAllOptions() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                "",
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with null search text - should return all options")
    void getOptions_withNullSearchText_shouldReturnAllOptions() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                null,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with null limit and offset - should return all options")
    void getOptions_withNullLimitAndOffset_shouldReturnAllOptions() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                null,
                null,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with zero limit - should return all options")
    void getOptions_withZeroLimit_shouldReturnAllOptions() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                0,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - with empty option set - should return options with zero size")
    void getOptions_withEmptyOptionSet_shouldReturnOptionsWithZeroSize() {
        ConcreteOptionsBuilder emptyBuilder = new ConcreteOptionsBuilder(true);

        Options result = emptyBuilder.getOptions(
                TEST_TOKEN,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(0, result.getTotalSize());
        assertNotNull(result.getOptions());
        assertTrue(result.getOptions().isEmpty());
    }

    @Test
    @DisplayName("getOptions - with different token - should return options")
    void getOptions_withDifferentToken_shouldReturnOptions() {
        String differentToken = "Bearer different-token-456";

        Options result = optionsBuilder.getOptions(
                differentToken,
                null,
                null,
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    @Test
    @DisplayName("getOptions - CONST_ALL_ENTITIES constant - should be accessible")
    void getOptions_constAllEntitiesConstant_shouldBeAccessible() {
        String allEntitiesConstant = OptionsBuilder.CONST_ALL_ENTITIES;
        
        assertNotNull(allEntitiesConstant);
        assertEquals("ALL_ENTITIES", allEntitiesConstant);
    }

    @Test
    @DisplayName("getOptions - with empty string encoded selections - should handle gracefully")
    void getOptions_withEmptyStringEncodedSelections_shouldHandleGracefully() {
        Options result = optionsBuilder.getOptions(
                TEST_TOKEN,
                "",
                "",
                TEST_LIMIT,
                TEST_OFFSET,
                TEST_SEARCH_TEXT,
                false
        );

        assertNotNull(result);
        assertEquals(3, result.getTotalSize());
    }

    // ==================== Concrete Implementation for Testing ====================

    /**
     * Concrete implementation of OptionsBuilder for testing purposes.
     * This allows us to test the abstract class's concrete methods.
     */
    static class ConcreteOptionsBuilder extends OptionsBuilder {
        private final boolean returnEmptySet;

        public ConcreteOptionsBuilder() {
            this.returnEmptySet = false;
        }

        public ConcreteOptionsBuilder(boolean returnEmptySet) {
            this.returnEmptySet = returnEmptySet;
        }

        @Override
        protected String getFormat(boolean isAdminWorkFlow) {
            return isAdminWorkFlow ? ADMIN_FORMAT : TEST_FORMAT;
        }

        @Override
        public Set<Option> buildOptionList(String token, Selection adminSelections, Selections previousSelections, Integer limit, Integer offset, String searchText) {
            if (returnEmptySet) {
                return new HashSet<>();
            }

            Set<Option> options = new LinkedHashSet<>();
            options.add(Option.builder()
                    .id("1")
                    .name("Option 1")
                    .build());
            options.add(Option.builder()
                    .id("2")
                    .name("Option 2")
                    .build());
            options.add(Option.builder()
                    .id("3")
                    .name("Option 3")
                    .build());
            return options;
        }

        @Override
        public Set<Option> getOptionForUser(String token, User user) {
            Set<Option> options = new LinkedHashSet<>();
            options.add(Option.builder()
                    .id("user1")
                    .name("User Option 1")
                    .build());
            return options;
        }

        @Override
        public Set<Option> getAllOptions(String token, List<String> previousSelectionList, Integer limit, Integer offset, String searchText) {
            if (returnEmptySet) {
                return new HashSet<>();
            }

            Set<Option> options = new LinkedHashSet<>();
            options.add(Option.builder()
                    .id("all1")
                    .name("All Option 1")
                    .build());
            options.add(Option.builder()
                    .id("all2")
                    .name("All Option 2")
                    .build());
            return options;
        }
    }
}
