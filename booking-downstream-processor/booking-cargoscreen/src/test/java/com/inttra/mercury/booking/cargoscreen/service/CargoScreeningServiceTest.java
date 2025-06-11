package com.inttra.mercury.booking.cargoscreen.service;

import com.inttra.mercury.booking.cargoscreen.elasticsearch.Indexer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class CargoScreeningServiceTest {

    private CargoScreeningService cargoScreeningService;
    private Indexer mockIndexer;

    @BeforeEach
    void setUp() {
        mockIndexer = mock(Indexer.class);
        cargoScreeningService = new CargoScreeningService(mockIndexer);
    }

    @Test
    void testProcess_WithComplianceRisk() {
        // Arrange
        String inttraReferenceNumber = "REF123";
        String cargoScreenStatus = "HOLD";

        // Act
        cargoScreeningService.process(inttraReferenceNumber, cargoScreenStatus);

        // Assert
        verify(mockIndexer, times(1)).updateCargoScreenStatus(inttraReferenceNumber, true);
    }

    @Test
    void testProcess_WithoutComplianceRisk() {
        // Arrange
        String inttraReferenceNumber = "REF123";
        String cargoScreenStatus = "CLEAR";

        // Act
        cargoScreeningService.process(inttraReferenceNumber, cargoScreenStatus);

        // Assert
        verify(mockIndexer, times(1)).updateCargoScreenStatus(inttraReferenceNumber, false);
    }

   
}