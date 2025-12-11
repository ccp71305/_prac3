package com.inttra.mercury.bkfeed.processor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;

public class CBKCustomerCargoBldrAddnlTest {

    private TestCBKCustomerCargoBuilder builder;

    // Test implementation of the abstract class
    private static class TestCBKCustomerCargoBuilder extends CBKCustomerCargoBuilder {
        @Override
        protected PIBRHazardousDetailsType getCargoHazardousDetails(
                PackageDetailsType bkHarmPackageDetailsType) {
            return null;
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        builder = new TestCBKCustomerCargoBuilder();
    }

    // ========================================
    // Tests for getCargoGoodsGrossWeight method (via public API)
    // ========================================

    @Test
    public void testGetCargoGoodsGrossWeight_WithNullGoodsGrossWeight_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setGoodsGrossWeight(null);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when GoodsGrossWeight is null");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithNullUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM(null);
        measurementType.setValue("100.5");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM is null");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithEmptyUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("");
        measurementType.setValue("100.5");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM is empty");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithNullValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue(null);
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value is null");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithEmptyValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value is empty");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithKGM_ReturnsWeightWithKGM() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("150.75");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight");
        assertEquals(WeightUOMTypeValues.KGM, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should be KGM");
        assertEquals(new BigDecimal("150.75"), outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should be 150.75");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithLBS_ReturnsWeightWithLBR() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("LBS");
        measurementType.setValue("250.50");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight");
        assertEquals(WeightUOMTypeValues.LBR, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should be LBR (mapped from LBS)");
        assertEquals(new BigDecimal("250.50"), outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should be 250.50");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithUnknownUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("UNKNOWN");
        measurementType.setValue("100.0");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details for unknown UOM type");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithInvalidNumericValue_DoesNotSetValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("INVALID_NUMBER");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details even with invalid value");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight object");
        assertEquals(WeightUOMTypeValues.KGM, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should still be set");
        assertNull(outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should not be set due to exception");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithZeroValue_ReturnsWeightWithZero() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("0");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight");
        assertEquals(WeightUOMTypeValues.KGM, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should be KGM");
        assertEquals(new BigDecimal("0"), outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should be 0");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithNegativeValue_ReturnsWeightWithNegativeValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("LBS");
        measurementType.setValue("-50.25");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight");
        assertEquals(WeightUOMTypeValues.LBR, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should be LBR");
        assertEquals(new BigDecimal("-50.25"), outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should be -50.25");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithLargeDecimalValue_ReturnsCorrectValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("12345.678901234");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossWeight(), "Should set GoodsGrossWeight");
        assertEquals(WeightUOMTypeValues.KGM, outerPackage.getPackageDetails().getGoodsGrossWeight().getUOM(), "UOM should be KGM");
        assertEquals(new BigDecimal("12345.678901234"), outerPackage.getPackageDetails().getGoodsGrossWeight().getValue(), "Value should preserve precision");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithWhitespaceInUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("   ");
        measurementType.setValue("100.0");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM contains only whitespace");
    }

    @Test
    public void testGetCargoGoodsGrossWeight_WithWhitespaceInValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("KGM");
        measurementType.setValue("   ");
        packageDetails.setGoodsGrossWeight(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value contains only whitespace");
    }

    // ========================================
    // Tests for getCargoGoodsGrossVolume method (via public API)
    // ========================================

    @Test
    public void testGetCargoGoodsGrossVolume_WithNullGoodsGrossVolume_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setGoodsGrossVolume(null);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when GoodsGrossVolume is null");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithNullUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM(null);
        measurementType.setValue("50.5");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM is null");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithEmptyUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("");
        measurementType.setValue("50.5");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM is empty");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithNullValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue(null);
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value is null");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithEmptyValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value is empty");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithCBM_ReturnsVolumeWithMTQ() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("25.75");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume");
        assertEquals(VolumeUOMTypeValues.MTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should be MTQ (mapped from CBM)");
        assertEquals(new BigDecimal("25.75"), outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should be 25.75");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithCFT_ReturnsVolumeWithFTQ() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CFT");
        measurementType.setValue("100.25");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume");
        assertEquals(VolumeUOMTypeValues.FTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should be FTQ (mapped from CFT)");
        assertEquals(new BigDecimal("100.25"), outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should be 100.25");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithUnknownUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("UNKNOWN");
        measurementType.setValue("50.0");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details for unknown UOM type");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithInvalidNumericValue_DoesNotSetValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("INVALID_NUMBER");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details even with invalid value");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume object");
        assertEquals(VolumeUOMTypeValues.MTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should still be set");
        assertNull(outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should not be set due to exception");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithZeroValue_ReturnsVolumeWithZero() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("0");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume");
        assertEquals(VolumeUOMTypeValues.MTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should be MTQ");
        assertEquals(new BigDecimal("0"), outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should be 0");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithNegativeValue_ReturnsVolumeWithNegativeValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CFT");
        measurementType.setValue("-25.5");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume");
        assertEquals(VolumeUOMTypeValues.FTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should be FTQ");
        assertEquals(new BigDecimal("-25.5"), outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should be -25.5");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithLargeDecimalValue_ReturnsCorrectValue() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("9876.543210987");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsGrossVolume(), "Should set GoodsGrossVolume");
        assertEquals(VolumeUOMTypeValues.MTQ, outerPackage.getPackageDetails().getGoodsGrossVolume().getUOM(), "UOM should be MTQ");
        assertEquals(new BigDecimal("9876.543210987"), outerPackage.getPackageDetails().getGoodsGrossVolume().getValue(), "Value should preserve precision");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithWhitespaceInUOM_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("   ");
        measurementType.setValue("50.0");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when UOM contains only whitespace");
    }

    @Test
    public void testGetCargoGoodsGrossVolume_WithWhitespaceInValue_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("CBM");
        measurementType.setValue("   ");
        packageDetails.setGoodsGrossVolume(measurementType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when Value contains only whitespace");
    }

    // ========================================
    // Tests for getCargoReference method (via public API)
    // ========================================

    @Test
    public void testGetCargoReference_WithNullReferences_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.setGoodsReferences(null);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when GoodsReferences is null");
    }

    @Test
    public void testGetCargoReference_WithEmptyReferenceList_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        // Empty reference list
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when reference list is empty");
    }

    @Test
    public void testGetCargoReference_WithNullType_SkipsReference() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType(null);
        reference.setValue("REF123");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when reference type is null");
    }

    @Test
    public void testGetCargoReference_WithEmptyType_SkipsReference() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("");
        reference.setValue("REF123");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when reference type is empty");
    }

    @Test
    public void testGetCargoReference_WithNullValue_SkipsReference() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue(null);
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when reference value is null");
    }

    @Test
    public void testGetCargoReference_WithEmptyValue_SkipsReference() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when reference value is empty");
    }

    @Test
    public void testGetCargoReference_WithExportLicenseNumberOnly_AddsReferenceButNoType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        // No dates set - type will not be set but reference is still added
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        // Without dates, the type won't be set but the reference IS added to the list
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        assertEquals(1, outerPackage.getPackageDetails().getGoodsReferences().getReference().size(), "Should have 1 reference");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertNull(result.getType(), "Type should not be set without dates");
        assertEquals("EXP123456", result.getValue(), "Value should still be set");
    }

    @Test
    public void testGetCargoReference_WithExportLicenseNumberAndExpiryDate_SetsDateFormat() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        reference.setExpiryDate("20251231");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.getType(), "Type should be EXPORT_LICENSE_NUMBER");
        assertEquals("20251231", result.getExpiryDate(), "ExpiryDate should be set");
        assertEquals(PIDateFormatValues.CCYYMMDD, result.getDateFormat(), "DateFormat should be CCYYMMDD");
    }

    @Test
    public void testGetCargoReference_WithExportLicenseNumberAndIssueDate_SetsDateFormat() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        reference.setIssueDate("20250101");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.getType(), "Type should be EXPORT_LICENSE_NUMBER");
        assertEquals("20250101", result.getIssueDate(), "IssueDate should be set");
        assertEquals(PIDateFormatValues.CCYYMMDD, result.getDateFormat(), "DateFormat should be CCYYMMDD");
    }

    @Test
    public void testGetCargoReference_WithExportLicenseNumberAndBothDates_SetsBothDatesAndFormat() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        reference.setIssueDate("20250101");
        reference.setExpiryDate("20251231");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.getType(), "Type should be EXPORT_LICENSE_NUMBER");
        assertEquals("20250101", result.getIssueDate(), "IssueDate should be set");
        assertEquals("20251231", result.getExpiryDate(), "ExpiryDate should be set");
        assertEquals(PIDateFormatValues.CCYYMMDD, result.getDateFormat(), "DateFormat should be CCYYMMDD");
    }

    @Test
    public void testGetCargoReference_WithExportLicenseNumberAndEmptyDates_SetsDatesAndFormat() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("ExportLicenseNumber");
        reference.setValue("EXP123456");
        reference.setIssueDate("");
        reference.setExpiryDate("");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER, result.getType(), "Type should be EXPORT_LICENSE_NUMBER");
        // Empty dates are not set (isEmpty check filters them out)
        assertNull(result.getIssueDate(), "IssueDate should not be set for empty string");
        assertNull(result.getExpiryDate(), "ExpiryDate should not be set for empty string");
        // But DateFormat is set because dates are not null (even though empty)
        assertEquals(PIDateFormatValues.CCYYMMDD, result.getDateFormat(), "DateFormat should be set when dates are not null");
    }

    @Test
    public void testGetCargoReference_WithPurchaseOrderNumber_SetsCorrectType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("PurchaseOrderNumber");
        reference.setValue("PO789");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER, result.getType(), "Type should be PURCHASE_ORDER_NUMBER");
        assertEquals("PO789", result.getValue(), "Value should be PO789");
    }

    @Test
    public void testGetCargoReference_WithStockKeepingUnit_SetsCorrectType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("StockKeepingUnit");
        reference.setValue("SKU456");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT, result.getType(), "Type should be STOCK_KEEPING_UNIT");
        assertEquals("SKU456", result.getValue(), "Value should be SKU456");
    }

    @Test
    public void testGetCargoReference_WithUniqueConsignmentNumber_SetsCorrectType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UniqueConsignmentNumber");
        reference.setValue("UCN999");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, result.getType(), "Type should be UNIQUE_CONSIGNMENT_NUMBER");
        assertEquals("UCN999", result.getValue(), "Value should be UCN999");
    }

    @Test
    public void testGetCargoReference_WithVehicleIdentificationNumber_SetsCorrectType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("VehicleIdentificationNumber");
        reference.setValue("VIN12345678901234");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, result.getType(), "Type should be VEHICLE_IDENTIFICATION_NUMBER");
        assertEquals("VIN12345678901234", result.getValue(), "Value should be VIN12345678901234");
    }

    @Test
    public void testGetCargoReference_WithCanadianCargoControlNumber_SetsCorrectType() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("CargoControlNumber");
        reference.setValue("CCN654321");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        PIBKGoodsReferenceType result = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER, result.getType(), "Type should be CANADIAN_CARGO_CONTROL_NUMBER");
        assertEquals("CCN654321", result.getValue(), "Value should be CCN654321");
    }

    @Test
    public void testGetCargoReference_WithUnknownType_SkipsReference() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        ReferenceType reference = new ReferenceType();
        reference.setType("UnknownReferenceType");
        reference.setValue("UNKNOWN123");
        referencesType.getReference().add(reference);
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details for unknown reference type");
    }

    @Test
    public void testGetCargoReference_WithMultipleValidReferences_AddsAllReferences() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("PurchaseOrderNumber");
        ref1.setValue("PO123");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("StockKeepingUnit");
        ref2.setValue("SKU456");
        referencesType.getReference().add(ref2);
        
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("UniqueConsignmentNumber");
        ref3.setValue("UCN789");
        referencesType.getReference().add(ref3);
        
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        assertEquals(3, outerPackage.getPackageDetails().getGoodsReferences().getReference().size(), "Should have 3 references");
        
        PIBKGoodsReferenceType result1 = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER, result1.getType());
        assertEquals("PO123", result1.getValue());
        
        PIBKGoodsReferenceType result2 = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(1);
        assertEquals(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT, result2.getType());
        assertEquals("SKU456", result2.getValue());
        
        PIBKGoodsReferenceType result3 = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(2);
        assertEquals(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER, result3.getType());
        assertEquals("UCN789", result3.getValue());
    }

    @Test
    public void testGetCargoReference_WithMixedValidAndInvalidReferences_AddsOnlyValidReferences() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("PurchaseOrderNumber");
        ref1.setValue("PO123");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("UnknownType");
        ref2.setValue("UNKNOWN");
        referencesType.getReference().add(ref2);
        
        ReferenceType ref3 = new ReferenceType();
        ref3.setType("StockKeepingUnit");
        ref3.setValue("");  // Empty value
        referencesType.getReference().add(ref3);
        
        ReferenceType ref4 = new ReferenceType();
        ref4.setType("VehicleIdentificationNumber");
        ref4.setValue("VIN456");
        referencesType.getReference().add(ref4);
        
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNotNull(outerPackage.getPackageDetails(), "Should create package details");
        assertNotNull(outerPackage.getPackageDetails().getGoodsReferences(), "Should set GoodsReferences");
        assertEquals(2, outerPackage.getPackageDetails().getGoodsReferences().getReference().size(), "Should have only 2 valid references");
        
        PIBKGoodsReferenceType result1 = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(0);
        assertEquals(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER, result1.getType());
        assertEquals("PO123", result1.getValue());
        
        PIBKGoodsReferenceType result2 = outerPackage.getPackageDetails().getGoodsReferences().getReference().get(1);
        assertEquals(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER, result2.getType());
        assertEquals("VIN456", result2.getValue());
    }

    @Test
    public void testGetCargoReference_WithOnlyInvalidReferences_ReturnsNull() throws Exception {
        // Arrange
        PIBROuterPackageType outerPackage = new PIBROuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("UnknownType1");
        ref1.setValue("VALUE1");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("UnknownType2");
        ref2.setValue("VALUE2");
        referencesType.getReference().add(ref2);
        
        packageDetails.setGoodsReferences(referencesType);

        // Act
        builder.populateCargoOuterPackageDetailsType(outerPackage, packageDetails);

        // Assert
        assertNull(outerPackage.getPackageDetails(), "Should not create package details when all references are invalid");
    }
}
