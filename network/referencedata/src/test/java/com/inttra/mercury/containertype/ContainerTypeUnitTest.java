package com.inttra.mercury.containertype;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ContainerType - Unit Tests")
class ContainerTypeUnitTest {

    @Test
    @DisplayName("getTEU - with valid code 22G0 - should return 1.0 TEU")
    void getTEU_withValidCode22G0_shouldReturn1TEU() {
        // When
        double teu = ContainerType.getTEU("22G0");

        // Then
        assertEquals(1.0, teu, 0.01);
    }

    @Test
    @DisplayName("getTEU - with valid code 42G0 - should return 2.0 TEU")
    void getTEU_withValidCode42G0_shouldReturn2TEU() {
        // When
        double teu = ContainerType.getTEU("42G0");

        // Then
        assertEquals(2.0, teu, 0.01);
    }

    @Test
    @DisplayName("getTEU - with valid code L5G0 - should return 2.25 TEU")
    void getTEU_withValidCodeL5G0_shouldReturn2Point25TEU() {
        // When
        double teu = ContainerType.getTEU("L5G0");

        // Then
        assertEquals(2.25, teu, 0.01);
    }

    @Test
    @DisplayName("getTEU - with valid code M2G0 - should return 2.4 TEU")
    void getTEU_withValidCodeM2G0_shouldReturn2Point4TEU() {
        // When
        double teu = ContainerType.getTEU("M2G0");

        // Then
        assertEquals(2.4, teu, 0.01);
    }

    @Test
    @DisplayName("getTEU - with valid code P5G0 - should return 2.65 TEU")
    void getTEU_withValidCodeP5G0_shouldReturn2Point65TEU() {
        // When
        double teu = ContainerType.getTEU("P5G0");

        // Then
        assertEquals(2.65, teu, 0.01);
    }

    @Test
    @DisplayName("getTEU - with invalid code - should throw RuntimeException")
    void getTEU_withInvalidCode_shouldThrowRuntimeException() {
        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            ContainerType.getTEU("INVALID")
        );
        
        assertTrue(exception.getMessage().contains("Container Type with the code not found"));
        assertTrue(exception.getMessage().contains("INVALID"));
    }

    @Test
    @DisplayName("getTEU - with null code - should throw RuntimeException")
    void getTEU_withNullCode_shouldThrowRuntimeException() {
        // When/Then
        assertThrows(RuntimeException.class, () -> 
            ContainerType.getTEU(null)
        );
    }

    @Test
    @DisplayName("getTEU - with empty code - should throw RuntimeException")
    void getTEU_withEmptyCode_shouldThrowRuntimeException() {
        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            ContainerType.getTEU("")
        );
        
        assertTrue(exception.getMessage().contains("Container Type with the code not found"));
    }

    @ParameterizedTest
    @CsvSource({
        "22G0, 1.0",
        "42G0, 2.0",
        "22R1, 1.0",
        "42R1, 2.0",
        "22B0, 1.0",
        "22P1, 1.0",
        "22UP, 1.0",
        "25G0, 1.0",
        "25T0, 1.0",
        "22H0, 1.0",
        "22U0, 1.0",
        "29P0, 1.0",
        "22P3, 1.0",
        "22R9, 1.0",
        "25R1, 1.0",
        "22T6, 1.0",
        "22T0, 1.0",
        "22V0, 1.0",
        "42P1, 2.0",
        "42U6, 2.0",
        "45R9, 2.0",
        "45G0, 2.0",
        "45U6, 2.0",
        "45U1, 2.0",
        "42H0, 2.0",
        "42U0, 2.0",
        "49P0, 2.0",
        "42P3, 2.0",
        "45P3, 2.0",
        "42R9, 2.0",
        "45R1, 2.0",
        "42T0, 2.0",
        "42V0, 2.0",
        "L5G0, 2.25",
        "L5R1, 2.25",
        "M2G0, 2.4",
        "P5G0, 2.65",
        "PPG0, 2.65"
    })
    @DisplayName("getTEU - parameterized valid codes - should return correct TEU")
    void getTEU_parameterizedValidCodes_shouldReturnCorrectTEU(String code, double expectedTeu) {
        // When
        double teu = ContainerType.getTEU(code);

        // Then
        assertEquals(expectedTeu, teu, 0.01);
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "XXX", "999", "ABC123", ""})
    @DisplayName("getTEU - parameterized invalid codes - should throw RuntimeException")
    void getTEU_parameterizedInvalidCodes_shouldThrowRuntimeException(String invalidCode) {
        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            ContainerType.getTEU(invalidCode)
        );
        
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("Container Type with the code not found"));
    }

    @Test
    @DisplayName("ALL - should contain 38 container types")
    void all_shouldContain38ContainerTypes() {
        // Then
        assertNotNull(ContainerType.ALL);
        assertEquals(38, ContainerType.ALL.size());
    }

    @Test
    @DisplayName("ALL - should not be empty")
    void all_shouldNotBeEmpty() {
        // Then
        assertNotNull(ContainerType.ALL);
        assertFalse(ContainerType.ALL.isEmpty());
    }

    @Test
    @DisplayName("ALL - should contain 22G0 container type")
    void all_shouldContain22G0ContainerType() {
        // When
        boolean contains = ContainerType.ALL.stream()
                .anyMatch(ct -> "22G0".equals(ct.getCode()));

        // Then
        assertTrue(contains);
    }

    @Test
    @DisplayName("ALL - should contain 42G0 container type")
    void all_shouldContain42G0ContainerType() {
        // When
        boolean contains = ContainerType.ALL.stream()
                .anyMatch(ct -> "42G0".equals(ct.getCode()));

        // Then
        assertTrue(contains);
    }

    @Test
    @DisplayName("ALL - first container type should have correct properties")
    void all_firstContainerTypeShouldHaveCorrectProperties() {
        // When
        ContainerType first = ContainerType.ALL.get(0);

        // Then
        assertEquals("22G0", first.getCode());
        assertEquals(20, first.getLength());
        assertEquals(8.5, first.getHeight(), 0.01);
        assertEquals("20 Standard Dry", first.getDescription());
        assertEquals(0, first.getReefer());
        assertEquals("22G0", first.getEquivalentToCode());
        assertEquals(1.0, first.getTeu(), 0.01);
    }

    @Test
    @DisplayName("ALL - should contain reefer containers")
    void all_shouldContainReeferContainers() {
        // When
        long reeferCount = ContainerType.ALL.stream()
                .filter(ct -> ct.getReefer() == 1)
                .count();

        // Then
        assertTrue(reeferCount > 0);
    }

    @Test
    @DisplayName("ALL - should contain tank containers")
    void all_shouldContainTankContainers() {
        // When
        long tankCount = ContainerType.ALL.stream()
                .filter(ct -> ct.getReefer() == 2)
                .count();

        // Then
        assertTrue(tankCount > 0);
    }

    @Test
    @DisplayName("ALL - all container types should have valid code")
    void all_allContainerTypesShouldHaveValidCode() {
        // Then
        ContainerType.ALL.forEach(ct -> {
            assertNotNull(ct.getCode());
            assertFalse(ct.getCode().isEmpty());
        });
    }

    @Test
    @DisplayName("ALL - all container types should have valid description")
    void all_allContainerTypesShouldHaveValidDescription() {
        // Then
        ContainerType.ALL.forEach(ct -> {
            assertNotNull(ct.getDescription());
            assertFalse(ct.getDescription().isEmpty());
        });
    }

    @Test
    @DisplayName("ALL - all container types should have positive length")
    void all_allContainerTypesShouldHavePositiveLength() {
        // Then
        ContainerType.ALL.forEach(ct -> {
            assertTrue(ct.getLength() > 0);
        });
    }

    @Test
    @DisplayName("ALL - all container types should have positive height")
    void all_allContainerTypesShouldHavePositiveHeight() {
        // Then
        ContainerType.ALL.forEach(ct -> {
            assertTrue(ct.getHeight() > 0);
        });
    }

    @Test
    @DisplayName("ALL - all container types should have positive TEU")
    void all_allContainerTypesShouldHavePositiveTEU() {
        // Then
        ContainerType.ALL.forEach(ct -> {
            assertTrue(ct.getTeu() > 0);
        });
    }

    @Test
    @DisplayName("TEU constant - should be 20")
    void teuConstant_shouldBe20() {
        // Then
        assertEquals(20, ContainerType.TEU, 0.01);
    }

    @Test
    @DisplayName("getTEU - with case sensitive code - should be case sensitive")
    void getTEU_withCaseSensitiveCode_shouldBeCaseSensitive() {
        // When/Then
        assertDoesNotThrow(() -> ContainerType.getTEU("22G0"));
        assertThrows(RuntimeException.class, () -> ContainerType.getTEU("22g0"));
        assertThrows(RuntimeException.class, () -> ContainerType.getTEU("22GO"));
    }

    @Test
    @DisplayName("ALL - should contain 20 foot containers")
    void all_shouldContain20FootContainers() {
        // When
        long count20Foot = ContainerType.ALL.stream()
                .filter(ct -> ct.getLength() == 20)
                .count();

        // Then
        assertTrue(count20Foot > 0);
    }

    @Test
    @DisplayName("ALL - should contain 40 foot containers")
    void all_shouldContain40FootContainers() {
        // When
        long count40Foot = ContainerType.ALL.stream()
                .filter(ct -> ct.getLength() == 40)
                .count();

        // Then
        assertTrue(count40Foot > 0);
    }

    @Test
    @DisplayName("ALL - should contain 45 foot containers")
    void all_shouldContain45FootContainers() {
        // When
        long count45Foot = ContainerType.ALL.stream()
                .filter(ct -> ct.getLength() == 45)
                .count();

        // Then
        assertTrue(count45Foot > 0);
    }

    @Test
    @DisplayName("ALL - 20 foot containers should have 1.0 TEU")
    void all_20FootContainersShouldHave1TEU() {
        // When
        ContainerType.ALL.stream()
                .filter(ct -> ct.getLength() == 20)
                .forEach(ct -> {
                    // Then
                    assertEquals(1.0, ct.getTeu(), 0.01, 
                        "Container " + ct.getCode() + " should have 1.0 TEU");
                });
    }

    @Test
    @DisplayName("ALL - 40 foot containers should have 2.0 TEU")
    void all_40FootContainersShouldHave2TEU() {
        // When
        ContainerType.ALL.stream()
                .filter(ct -> ct.getLength() == 40)
                .forEach(ct -> {
                    // Then
                    assertEquals(2.0, ct.getTeu(), 0.01, 
                        "Container " + ct.getCode() + " should have 2.0 TEU");
                });
    }

    @Test
    @DisplayName("getTEU - exception message - should contain code")
    void getTEU_exceptionMessage_shouldContainCode() {
        // Given
        String invalidCode = "TEST123";

        // When
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            ContainerType.getTEU(invalidCode)
        );

        // Then
        assertTrue(exception.getMessage().contains(invalidCode));
    }

    @Test
    @DisplayName("ALL - should be accessible and not null")
    void all_shouldBeAccessibleAndNotNull() {
        // Then
        assertNotNull(ContainerType.ALL);
    }
}
