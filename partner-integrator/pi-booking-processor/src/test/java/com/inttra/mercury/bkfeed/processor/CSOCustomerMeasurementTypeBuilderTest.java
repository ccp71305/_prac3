package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;

/**
 * Unit tests for CSOCustomerMeasurementTypeBuilder class
 * Tests the protected getWeight and getVolume methods
 */
class CSOCustomerMeasurementTypeBuilderTest {

    private CSOCustomerMeasurementTypeBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new CSOCustomerMeasurementTypeBuilder();
    }

    // Tests for getWeight method

    @Test
    void testGetWeight_WithKGM_ReturnsWeightInKGM() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("1000.5");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.KGM, weight.getUOM());
        assertEquals(new BigDecimal("1000.5"), weight.getValue());
    }

    @Test
    void testGetWeight_WithLBR_ReturnsWeightInLBR() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("LBR");
        measurement.setValue("2204.62");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.LBR, weight.getUOM());
        assertEquals(new BigDecimal("2204.62"), weight.getValue());
    }

    @Test
    void testGetWeight_WithUnknownUOM_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("UNKNOWN");
        measurement.setValue("100");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNull(weight);
    }

    @Test
    void testGetWeight_WithKGMAndEmptyValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNull(weight);
    }

    @Test
    void testGetWeight_WithKGMAndNullValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue(null);

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNull(weight);
    }

    @Test
    void testGetWeight_WithLBRAndEmptyValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("LBR");
        measurement.setValue("");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNull(weight);
    }

    @Test
    void testGetWeight_WithInvalidNumberValue_ReturnsWeightWithoutValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("invalid123");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert - Weight object is created with UOM but value is null due to exception
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.KGM, weight.getUOM());
        assertNull(weight.getValue());
    }

    @Test
    void testGetWeight_WithLBRAndInvalidNumberValue_ReturnsWeightWithoutValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("LBR");
        measurement.setValue("notANumber");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert - Weight object is created with UOM but value is null due to exception
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.LBR, weight.getUOM());
        assertNull(weight.getValue());
    }

    @Test
    void testGetWeight_WithZeroValue_ReturnsWeightWithZero() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("0");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.KGM, weight.getUOM());
        assertEquals(BigDecimal.ZERO, weight.getValue());
    }

    @Test
    void testGetWeight_WithNegativeValue_ReturnsWeightWithNegativeValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("LBR");
        measurement.setValue("-500.25");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.LBR, weight.getUOM());
        assertEquals(new BigDecimal("-500.25"), weight.getValue());
    }

    // Tests for getVolume method

    @Test
    void testGetVolume_WithFTQ_ReturnsVolumeInFTQ() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue("100.75");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.FTQ, volume.getUOM());
        assertEquals(new BigDecimal("100.75"), volume.getValue());
    }

    @Test
    void testGetVolume_WithMTQ_ReturnsVolumeInMTQ() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("28.5");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.MTQ, volume.getUOM());
        assertEquals(new BigDecimal("28.5"), volume.getValue());
    }

    @Test
    void testGetVolume_WithUnknownUOM_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("UNKNOWN");
        measurement.setValue("50");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNull(volume);
    }

    @Test
    void testGetVolume_WithFTQAndEmptyValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue("");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNull(volume);
    }

    @Test
    void testGetVolume_WithFTQAndNullValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue(null);

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNull(volume);
    }

    @Test
    void testGetVolume_WithMTQAndEmptyValue_ReturnsNull() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNull(volume);
    }

    @Test
    void testGetVolume_WithInvalidNumberValue_ReturnsVolumeWithoutValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("notValid");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert - Volume object is created with UOM but value is null due to exception
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.MTQ, volume.getUOM());
        assertNull(volume.getValue());
    }

    @Test
    void testGetVolume_WithFTQAndInvalidNumberValue_ReturnsVolumeWithoutValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue("abc123");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert - Volume object is created with UOM but value is null due to exception
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.FTQ, volume.getUOM());
        assertNull(volume.getValue());
    }

    @Test
    void testGetVolume_WithZeroValue_ReturnsVolumeWithZero() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("0");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.MTQ, volume.getUOM());
        assertEquals(BigDecimal.ZERO, volume.getValue());
    }

    @Test
    void testGetVolume_WithNegativeValue_ReturnsVolumeWithNegativeValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue("-25.5");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.FTQ, volume.getUOM());
        assertEquals(new BigDecimal("-25.5"), volume.getValue());
    }

    @Test
    void testGetWeight_WithLargeDecimalValue_ReturnsWeightWithLargeValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("9999999999.999999");

        // Act
        PIWeightType weight = builder.getWeight(measurement);

        // Assert
        assertNotNull(weight);
        assertEquals(WeightUOMTypeValues.KGM, weight.getUOM());
        assertEquals(new BigDecimal("9999999999.999999"), weight.getValue());
    }

    @Test
    void testGetVolume_WithLargeDecimalValue_ReturnsVolumeWithLargeValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("8888888888.888888");

        // Act
        PIVolumeType volume = builder.getVolume(measurement);

        // Assert
        assertNotNull(volume);
        assertEquals(VolumeUOMTypeValues.MTQ, volume.getUOM());
        assertEquals(new BigDecimal("8888888888.888888"), volume.getValue());
    }
}
