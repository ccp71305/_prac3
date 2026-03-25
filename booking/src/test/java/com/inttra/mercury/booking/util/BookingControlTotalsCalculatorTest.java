package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class BookingControlTotalsCalculatorTest {

    private BookingControlTotalsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new BookingControlTotalsCalculator();
    }

    // -------------------------------------------------------------------------
    // RoRo / BreakBulk gate
    // -------------------------------------------------------------------------

    @Test
    void returnsNullWhenNeitherRoRoNorBreakBulkIsSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(false);
        contract.setCargoBreakBulkIndicator(false);

        assertNull(calculator.calculate(contract));
    }

    @Test
    void doesNotReturnNullWhenOnlyRoRoIsSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setCargoBreakBulkIndicator(false);

        assertNotNull(calculator.calculate(contract));
    }

    @Test
    void doesNotReturnNullWhenOnlyBreakBulkIsSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(false);
        contract.setCargoBreakBulkIndicator(true);

        assertNotNull(calculator.calculate(contract));
    }

    @Test
    void doesNotReturnNullWhenBothRoRoAndBreakBulkAreSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setCargoBreakBulkIndicator(true);

        assertNotNull(calculator.calculate(contract));
    }

    // -------------------------------------------------------------------------
    // Total containers
    // -------------------------------------------------------------------------

    @Test
    void totalContainerCountIsZeroWhenNoEquipmentsAndRoRoSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalContainerCount());
    }

    @Test
    void totalContainerCountIsSumOfEquipmentCountsWhenRoRoSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setEquipments(List.of(
                Equipment.builder().count(2).build(),
                Equipment.builder().count(3).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(5, result.getTotalContainerCount());
    }

    @Test
    void totalContainerCountIsSumOfEquipmentCountsWhenBreakBulkSet() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoBreakBulkIndicator(true);
        contract.setEquipments(List.of(
                Equipment.builder().count(4).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(4, result.getTotalContainerCount());
    }

    @Test
    void totalContainerCountIgnoresNullEquipmentCount() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setEquipments(List.of(
                Equipment.builder().count(null).build(),
                Equipment.builder().count(3).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(3, result.getTotalContainerCount());
    }

    @Test
    void totalContainerCountIsZeroWhenAllEquipmentCountsAreNull() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setEquipments(List.of(
                Equipment.builder().count(null).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalContainerCount());
    }

    // -------------------------------------------------------------------------
    // Total packages
    // -------------------------------------------------------------------------

    @Test
    void totalPackageCountIsZeroWhenNoPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalPackageCount());
    }

    @Test
    void totalPackageCountIsZeroWhenPackageDetailsIsNull() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(null);

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalPackageCount());
    }

    @Test
    void totalPackageCountCountsMixed() {
        // OUTER count=3, SINGLELINE count=5 → sum = 8
        // INNER and INNERINNER are excluded regardless of their count
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.OUTER).count(3).build(),
                PackageDetails.builder().packageType(PackageType.SINGLELINE).count(5).build(),
                PackageDetails.builder().packageType(PackageType.INNER).count(999).build(),
                PackageDetails.builder().packageType(PackageType.INNERINNER).count(999).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(8, result.getTotalPackageCount());
    }

    @Test
    void totalPackageCountDoesNotCountInnerPackages() {
        // Inner packages with non-zero counts must be excluded from the total
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.INNER).count(10).build(),
                PackageDetails.builder().packageType(PackageType.INNERINNER).count(20).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalPackageCount());
    }

    @Test
    void totalPackageCountIgnoresNullCount() {
        // Packages with a null count contribute 0 to the total
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.OUTER).count(null).build(),
                PackageDetails.builder().packageType(PackageType.SINGLELINE).count(4).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(4, result.getTotalPackageCount());
    }

    // -------------------------------------------------------------------------
    // Total gross weight
    // -------------------------------------------------------------------------

    @Test
    void totalWeightIsZeroWithKgmUnitWhenNoPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightIsZeroWithKgmUnitWhenAllGrossWeightsAreNull() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.OUTER).goodsGrossWeight(null).build(),
                PackageDetails.builder().packageType(PackageType.SINGLELINE).goodsGrossWeight(null).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightIsZeroWithKgmUnitWhenWeightValueIsNullOnAllPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue(null).build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightSingleUOM() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("200.500").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("300.500", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightSingleNonKgmUom() {
        // All TNE — no conversion needed; result must stay in TNE
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.TNE).weightValue("1.000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.TNE).weightValue("2.500").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("3.500", result.getTotalWeight());
        assertEquals("Tonne", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightConvertsAllToKgmWhenMixedUomTonne() {
        // 100.000 KGM + 1.000 TNE = 100 + 1000 = 1100.000 KGM
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.TNE).weightValue("1.000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("1100.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightConvertsAllToKgmWhenMixedUomPounds() {
        // 100.000 KGM + 100.000 LBR (100 * 0.453592 = 45.359 KGM) = 145.359 KGM
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.LBR).weightValue("100.000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("145.359", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightConvertsAllToKgmWhenMixedUom() {
        // 100.01 KGM + 100.0 LBR (100 * 0.453592 = 45.359 KGM) + 50.000 TNE (50.0 * 1000) = 145.359 KGM
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.01").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.LBR).weightValue("100.0").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.TNE).weightValue("50.0").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("50145.369", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightOnlyIncludesOuterAndSingleLinePackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.000").build())
                        .build(),
                // INNER weight must NOT be included in the total
                PackageDetails.builder()
                        .packageType(PackageType.INNER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("999.000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("100.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    // -------------------------------------------------------------------------
    // Total gross volume
    // -------------------------------------------------------------------------

    @Test
    void totalVolumeIsZeroWithMtqUnitWhenNoPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeIsZeroWithMtqUnitWhenAllGrossVolumesAreNull() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.OUTER).goodsGrossVolume(null).build(),
                PackageDetails.builder().packageType(PackageType.SINGLELINE).goodsGrossVolume(null).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeIsZeroWithMtqUnitWhenVolumeValueIsNullOnAllPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue(null).build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeSumsVolumesWhenAllSameMtqUom() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("10.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("5.5000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("15.5000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeSumsVolumesInOriginalUomWhenAllSameNonMtqUom() {
        // All FTQ — no conversion needed; result must stay in FTQ
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.FTQ).volumeValue("10.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.FTQ).volumeValue("5.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("15.0000", result.getTotalVolume());
        assertEquals("Cubic Feet", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeConvertsAllToMtqWhenMixedMtqAndCubicFeetUoms() {
        // 1.0000 MTQ + 1.0000 FTQ (1 * 0.0283168 = 0.0283 MTQ) = 1.0283 MTQ
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("1.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.SINGLELINE)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.FTQ).volumeValue("1.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("1.0283", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeOnlyIncludesOuterAndSingleLinePackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("10.0000").build())
                        .build(),
                // INNER volume must NOT be included in the total
                PackageDetails.builder()
                        .packageType(PackageType.INNER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("999.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("10.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    // -------------------------------------------------------------------------
    // Output decimal precision
    // -------------------------------------------------------------------------

    @Test
    void totalWeightIsFormattedToThreeDecimalPlacesWhenInputHasNoDecimal() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("100.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightIsFormattedToThreeDecimalPlacesWhenInputHasFewerDecimals() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.5").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("100.500", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalVolumeIsFormattedToFourDecimalPlacesWhenInputHasNoDecimal() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("10").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("10.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeIsFormattedToFourDecimalPlacesWhenInputHasFewerDecimals() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("10.5").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("10.5000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    // -------------------------------------------------------------------------
    // Empty-string weight / volume values are excluded from the total
    // -------------------------------------------------------------------------

    @Test
    void totalWeightIsZeroWithKgmUnitWhenWeightValueIsEmptyString() {
        // Exercises the !w.getWeightValue().isEmpty() == false branch of the weight filter
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalVolumeIsZeroWithMtqUnitWhenVolumeValueIsEmptyString() {
        // Exercises the !v.getVolumeValue().isEmpty() == false branch of the volume filter
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("0.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    // -------------------------------------------------------------------------
    // toKgm / toMtq – null unit type is treated as a pass-through
    // -------------------------------------------------------------------------

    @Test
    void totalWeightTreatsNullWeightTypeAsPassThroughInMixedUomScenario() {
        // package 1: 100.000 KGM  →  toKgm default branch → 100.000
        // package 2:  50.000 null →  toKgm null-guard branch → 50.000 (returned unchanged)
        // expected sum: 150.000 KGM
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(WeightType.KGM).weightValue("100.000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossWeight(Weight.builder().weightType(null).weightValue("50.000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("150.000", result.getTotalWeight());
        assertEquals("Kilograms", result.getTotalWeightUnit());
    }

    @Test
    void totalVolumeTreatsNullVolumeTypeAsPassThroughInMixedUomScenario() {
        // package 1: 10.0000 MTQ  →  toMtq default branch → 10.0000
        // package 2:  5.0000 null →  toMtq null-guard branch → 5.0000 (returned unchanged)
        // expected sum: 15.0000 MTQ
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("10.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(null).volumeValue("5.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("15.0000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    // -------------------------------------------------------------------------
    // toMtq – GAL and LTR conversion branches
    // -------------------------------------------------------------------------

    @Test
    void totalVolumeConvertsGallonsToMtqWhenMixedWithMtqUom() {
        // 1.0000 MTQ + 100.0000 GAL  →  100 × 0.00378541 = 0.378541 MTQ
        // sum = 1.378541  →  setScale(4, HALF_UP) = 1.3785
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("1.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.GAL).volumeValue("100.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("1.3785", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }

    @Test
    void totalVolumeConvertsLitresToMtqWhenMixedWithMtqUom() {
        // 1.0000 MTQ + 100.0000 LTR  →  100 × 0.001 = 0.1000 MTQ
        // sum = 1.1000  →  setScale(4, HALF_UP) = 1.1000
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.MTQ).volumeValue("1.0000").build())
                        .build(),
                PackageDetails.builder()
                        .packageType(PackageType.OUTER)
                        .goodsGrossVolume(Volume.builder().volumeType(VolumeType.LTR).volumeValue("100.0000").build())
                        .build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals("1.1000", result.getTotalVolume());
        assertEquals("Cubic Meters", result.getTotalVolumeUnit());
    }
}
