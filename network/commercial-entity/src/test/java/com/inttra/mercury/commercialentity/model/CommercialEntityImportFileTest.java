package com.inttra.mercury.commercialentity.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CommercialEntityImportFileTest {

    @Test
    void validate_throwsWhenFileSizeExceeds20Mb() {
        CommercialEntityImportFile file = CommercialEntityImportFile.builder().fileName("commercial-entity.xlsx").build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> file.validate(20L * 1024L * 1024L + 1L));

        assertEquals("File size must be less than 20MB", exception.getMessage());
    }

    @Test
    void validate_throwsWhenExtensionIsNotXlsx() {
        CommercialEntityImportFile file = CommercialEntityImportFile.builder().fileName("commercial-entity.csv").build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> file.validate(1024L));

        assertEquals("Invalid file extension. Only .xlsx files are allowed", exception.getMessage());
    }

    @Test
    void validate_passesForXlsxAtBoundarySize() {
        CommercialEntityImportFile file = CommercialEntityImportFile.builder().fileName("commercial-entity.xlsx").build();

        assertDoesNotThrow(() -> file.validate(20L * 1024L * 1024L));
    }
}
