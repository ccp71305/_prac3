package com.inttra.mercury.subscriptions.audit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CompareField - Unit Tests")
class CompareFieldUnitTest {

    @Test
    @DisplayName("annotation - with default displayName - should have empty string")
    void annotation_withDefaultDisplayName_shouldHaveEmptyString() throws Exception {
        // Arrange
        TestClass testObj = new TestClass();
        java.lang.reflect.Field field = TestClass.class.getDeclaredField("fieldWithDefault");

        // Act
        CompareField annotation = field.getAnnotation(CompareField.class);

        // Assert
        assertThat(annotation).isNotNull();
        assertThat(annotation.displayName()).isEmpty();
    }

    @Test
    @DisplayName("annotation - with custom displayName - should have custom value")
    void annotation_withCustomDisplayName_shouldHaveCustomValue() throws Exception {
        // Arrange
        TestClass testObj = new TestClass();
        java.lang.reflect.Field field = TestClass.class.getDeclaredField("fieldWithCustomName");

        // Act
        CompareField annotation = field.getAnnotation(CompareField.class);

        // Assert
        assertThat(annotation).isNotNull();
        assertThat(annotation.displayName()).isEqualTo("Custom Display Name");
    }

    @Test
    @DisplayName("annotation - on field - should be present")
    void annotation_onField_shouldBePresent() throws Exception {
        // Arrange
        java.lang.reflect.Field field = TestClass.class.getDeclaredField("fieldWithDefault");

        // Act
        boolean isAnnotationPresent = field.isAnnotationPresent(CompareField.class);

        // Assert
        assertThat(isAnnotationPresent).isTrue();
    }

    @Test
    @DisplayName("annotation - on non-annotated field - should not be present")
    void annotation_onNonAnnotatedField_shouldNotBePresent() throws Exception {
        // Arrange
        java.lang.reflect.Field field = TestClass.class.getDeclaredField("fieldWithoutAnnotation");

        // Act
        boolean isAnnotationPresent = field.isAnnotationPresent(CompareField.class);

        // Assert
        assertThat(isAnnotationPresent).isFalse();
    }

    @Test
    @DisplayName("annotation - displayName method - should be accessible")
    void annotation_displayNameMethod_shouldBeAccessible() throws Exception {
        // Arrange
        java.lang.reflect.Field field = TestClass.class.getDeclaredField("fieldWithCustomName");
        CompareField annotation = field.getAnnotation(CompareField.class);

        // Act
        Method displayNameMethod = CompareField.class.getMethod("displayName");
        String displayName = (String) displayNameMethod.invoke(annotation);

        // Assert
        assertThat(displayNameMethod).isNotNull();
        assertThat(displayName).isEqualTo("Custom Display Name");
    }

    // Test class for annotation testing
    private static class TestClass {
        @CompareField
        private String fieldWithDefault;

        @CompareField(displayName = "Custom Display Name")
        private String fieldWithCustomName;

        private String fieldWithoutAnnotation;
    }
}
