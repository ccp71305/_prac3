package com.inttra.mercury.ums.services.options;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OptionsBuilderFactory - Unit Tests")
class OptionsBuilderFactoryUnitTest {

    @Mock
    private PrimaryCompanyOptionsBuilder primaryCompanyOptionsBuilder;

    @Mock
    private SecondaryCompanyOptionsBuilder secondaryCompanyOptionsBuilder;

    @Mock
    private RoleOptionsBuilder roleOptionsBuilder;

    private OptionsBuilderFactory optionsBuilderFactory;

    @BeforeEach
    void setUp() {
        optionsBuilderFactory = new OptionsBuilderFactory(
                primaryCompanyOptionsBuilder,
                secondaryCompanyOptionsBuilder,
                roleOptionsBuilder
        );
    }

    // ==================== getOptionsBuilder Tests ====================

    @Test
    @DisplayName("getOptionsBuilder - with primaryCompany attribute - should return PrimaryCompanyOptionsBuilder")
    void getOptionsBuilder_withPrimaryCompanyAttribute_shouldReturnPrimaryCompanyOptionsBuilder() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("primaryCompany");

        assertNotNull(result);
        assertSame(primaryCompanyOptionsBuilder, result);
    }

    @Test
    @DisplayName("getOptionsBuilder - with secondaryCompany attribute - should return SecondaryCompanyOptionsBuilder")
    void getOptionsBuilder_withSecondaryCompanyAttribute_shouldReturnSecondaryCompanyOptionsBuilder() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("secondaryCompany");

        assertNotNull(result);
        assertSame(secondaryCompanyOptionsBuilder, result);
    }

    @Test
    @DisplayName("getOptionsBuilder - with role attribute - should return RoleOptionsBuilder")
    void getOptionsBuilder_withRoleAttribute_shouldReturnRoleOptionsBuilder() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("role");

        assertNotNull(result);
        assertSame(roleOptionsBuilder, result);
    }

    @Test
    @DisplayName("getOptionsBuilder - with unsupported attribute - should throw RuntimeException")
    void getOptionsBuilder_withUnsupportedAttribute_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("unsupportedAttribute");
        });

        assertNotNull(exception);
        // When attributeId is not found, getAttributeTypeFromString returns null
        // which causes NullPointerException when switch tries to evaluate it
    }

    @Test
    @DisplayName("getOptionsBuilder - with null attribute - should throw RuntimeException")
    void getOptionsBuilder_withNullAttribute_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder(null);
        });

        assertNotNull(exception);
    }

    @Test
    @DisplayName("getOptionsBuilder - with empty string attribute - should throw RuntimeException")
    void getOptionsBuilder_withEmptyStringAttribute_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("");
        });

        assertNotNull(exception);
    }

    @Test
    @DisplayName("getOptionsBuilder - with invalid case attribute - should throw RuntimeException")
    void getOptionsBuilder_withInvalidCaseAttribute_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("PrimaryCompany");
        });

        assertNotNull(exception);
    }

    @Test
    @DisplayName("getOptionsBuilder - with whitespace attribute - should throw RuntimeException")
    void getOptionsBuilder_withWhitespaceAttribute_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("   ");
        });

        assertNotNull(exception);
    }

    @Test
    @DisplayName("getOptionsBuilder - multiple calls with same attribute - should return same instance")
    void getOptionsBuilder_multipleCallsWithSameAttribute_shouldReturnSameInstance() {
        OptionsBuilder result1 = optionsBuilderFactory.getOptionsBuilder("primaryCompany");
        OptionsBuilder result2 = optionsBuilderFactory.getOptionsBuilder("primaryCompany");

        assertNotNull(result1);
        assertNotNull(result2);
        assertSame(result1, result2);
        assertSame(primaryCompanyOptionsBuilder, result1);
    }

    @Test
    @DisplayName("getOptionsBuilder - with primaryCompany - returns correct type")
    void getOptionsBuilder_withPrimaryCompany_returnsCorrectType() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("primaryCompany");

        assertNotNull(result);
        assertEquals(primaryCompanyOptionsBuilder.getClass(), result.getClass());
    }

    @Test
    @DisplayName("getOptionsBuilder - with secondaryCompany - returns correct type")
    void getOptionsBuilder_withSecondaryCompany_returnsCorrectType() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("secondaryCompany");

        assertNotNull(result);
        assertEquals(secondaryCompanyOptionsBuilder.getClass(), result.getClass());
    }

    @Test
    @DisplayName("getOptionsBuilder - with role - returns correct type")
    void getOptionsBuilder_withRole_returnsCorrectType() {
        OptionsBuilder result = optionsBuilderFactory.getOptionsBuilder("role");

        assertNotNull(result);
        assertEquals(roleOptionsBuilder.getClass(), result.getClass());
    }

    @Test
    @DisplayName("getOptionsBuilder - consecutive calls with different attributes - should return different builders")
    void getOptionsBuilder_consecutiveCallsWithDifferentAttributes_shouldReturnDifferentBuilders() {
        OptionsBuilder primaryResult = optionsBuilderFactory.getOptionsBuilder("primaryCompany");
        OptionsBuilder secondaryResult = optionsBuilderFactory.getOptionsBuilder("secondaryCompany");
        OptionsBuilder roleResult = optionsBuilderFactory.getOptionsBuilder("role");

        assertNotNull(primaryResult);
        assertNotNull(secondaryResult);
        assertNotNull(roleResult);
        
        assertSame(primaryCompanyOptionsBuilder, primaryResult);
        assertSame(secondaryCompanyOptionsBuilder, secondaryResult);
        assertSame(roleOptionsBuilder, roleResult);
    }

    @Test
    @DisplayName("getOptionsBuilder - with numeric string - should throw RuntimeException")
    void getOptionsBuilder_withNumericString_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("12345");
        });

        assertNotNull(exception);
    }

    @Test
    @DisplayName("getOptionsBuilder - with special characters - should throw RuntimeException")
    void getOptionsBuilder_withSpecialCharacters_shouldThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            optionsBuilderFactory.getOptionsBuilder("@#$%");
        });

        assertNotNull(exception);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("constructor - with valid dependencies - should create instance successfully")
    void constructor_withValidDependencies_shouldCreateInstanceSuccessfully() {
        OptionsBuilderFactory factory = new OptionsBuilderFactory(
                primaryCompanyOptionsBuilder,
                secondaryCompanyOptionsBuilder,
                roleOptionsBuilder
        );

        assertNotNull(factory);
        
        // Verify by getting builders
        OptionsBuilder primaryBuilder = factory.getOptionsBuilder("primaryCompany");
        OptionsBuilder secondaryBuilder = factory.getOptionsBuilder("secondaryCompany");
        OptionsBuilder roleBuilder = factory.getOptionsBuilder("role");

        assertSame(primaryCompanyOptionsBuilder, primaryBuilder);
        assertSame(secondaryCompanyOptionsBuilder, secondaryBuilder);
        assertSame(roleOptionsBuilder, roleBuilder);
    }
}
