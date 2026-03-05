package com.inttra.mercury.subscriptions.audit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Field - Unit Tests")
class FieldUnitTest {

    @Test
    @DisplayName("builder - with all fields - should create field object")
    void builder_withAllFields_shouldCreateFieldObject() {
        // Arrange & Act
        Field field = Field.builder()
                .name("testName")
                .displayName("Test Display Name")
                .previousValue("oldValue")
                .newValue("newValue")
                .build();

        // Assert
        assertThat(field).isNotNull();
        assertThat(field.getName()).isEqualTo("testName");
        assertThat(field.getDisplayName()).isEqualTo("Test Display Name");
        assertThat(field.getPreviousValue()).isEqualTo("oldValue");
        assertThat(field.getNewValue()).isEqualTo("newValue");
    }

    @Test
    @DisplayName("builder - with minimal fields - should create field object")
    void builder_withMinimalFields_shouldCreateFieldObject() {
        // Arrange & Act
        Field field = Field.builder()
                .name("testName")
                .displayName("Test Display")
                .build();

        // Assert
        assertThat(field).isNotNull();
        assertThat(field.getName()).isEqualTo("testName");
        assertThat(field.getDisplayName()).isEqualTo("Test Display");
        assertThat(field.getPreviousValue()).isNull();
        assertThat(field.getNewValue()).isNull();
    }

    @Test
    @DisplayName("noArgsConstructor - should create empty field object")
    void noArgsConstructor_shouldCreateEmptyFieldObject() {
        // Arrange & Act
        Field field = new Field();

        // Assert
        assertThat(field).isNotNull();
        assertThat(field.getName()).isNull();
        assertThat(field.getDisplayName()).isNull();
        assertThat(field.getPreviousValue()).isNull();
        assertThat(field.getNewValue()).isNull();
    }

    @Test
    @DisplayName("allArgsConstructor - should create field with all arguments")
    void allArgsConstructor_shouldCreateFieldWithAllArguments() {
        // Arrange & Act
        Field field = new Field("name", "display", "prev", "new");

        // Assert
        assertThat(field).isNotNull();
        assertThat(field.getName()).isEqualTo("name");
        assertThat(field.getDisplayName()).isEqualTo("display");
        assertThat(field.getPreviousValue()).isEqualTo("prev");
        assertThat(field.getNewValue()).isEqualTo("new");
    }

    @Test
    @DisplayName("setters - should update field values")
    void setters_shouldUpdateFieldValues() {
        // Arrange
        Field field = new Field();

        // Act
        field.setName("updatedName");
        field.setDisplayName("Updated Display");
        field.setPreviousValue("updatedPrev");
        field.setNewValue("updatedNew");

        // Assert
        assertThat(field.getName()).isEqualTo("updatedName");
        assertThat(field.getDisplayName()).isEqualTo("Updated Display");
        assertThat(field.getPreviousValue()).isEqualTo("updatedPrev");
        assertThat(field.getNewValue()).isEqualTo("updatedNew");
    }

    @Test
    @DisplayName("equals - same values - should return true")
    void equals_sameValues_shouldReturnTrue() {
        // Arrange
        Field field1 = Field.builder()
                .name("name")
                .displayName("display")
                .previousValue("prev")
                .newValue("new")
                .build();

        Field field2 = Field.builder()
                .name("name")
                .displayName("display")
                .previousValue("prev")
                .newValue("new")
                .build();

        // Act & Assert
        assertThat(field1).isEqualTo(field2);
    }

    @Test
    @DisplayName("equals - different values - should return false")
    void equals_differentValues_shouldReturnFalse() {
        // Arrange
        Field field1 = Field.builder()
                .name("name1")
                .displayName("display1")
                .build();

        Field field2 = Field.builder()
                .name("name2")
                .displayName("display2")
                .build();

        // Act & Assert
        assertThat(field1).isNotEqualTo(field2);
    }

    @Test
    @DisplayName("hashCode - same values - should return same hashcode")
    void hashCode_sameValues_shouldReturnSameHashcode() {
        // Arrange
        Field field1 = Field.builder()
                .name("name")
                .displayName("display")
                .previousValue("prev")
                .newValue("new")
                .build();

        Field field2 = Field.builder()
                .name("name")
                .displayName("display")
                .previousValue("prev")
                .newValue("new")
                .build();

        // Act & Assert
        assertThat(field1.hashCode()).isEqualTo(field2.hashCode());
    }

    @Test
    @DisplayName("toString - should return string representation")
    void toString_shouldReturnStringRepresentation() {
        // Arrange
        Field field = Field.builder()
                .name("testName")
                .displayName("Test Display")
                .previousValue("oldValue")
                .newValue("newValue")
                .build();

        // Act
        String result = field.toString();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).contains("testName");
        assertThat(result).contains("Test Display");
        assertThat(result).contains("oldValue");
        assertThat(result).contains("newValue");
    }
}
