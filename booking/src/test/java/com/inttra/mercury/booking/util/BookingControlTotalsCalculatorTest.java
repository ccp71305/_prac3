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
    void totalPackageCountCountsOuterAndSingleLinePackageTypesOnly() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.OUTER).build(),
                PackageDetails.builder().packageType(PackageType.SINGLELINE).build(),
                PackageDetails.builder().packageType(PackageType.INNER).build(),
                PackageDetails.builder().packageType(PackageType.INNERINNER).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(2, result.getTotalPackageCount());
    }

    @Test
    void totalPackageCountDoesNotCountInnerPackages() {
        BookingRequestContract contract = new BookingRequestContract();
        contract.setCargoRoRoIndicator(true);
        contract.setPackageDetails(List.of(
                PackageDetails.builder().packageType(PackageType.INNER).build(),
                PackageDetails.builder().packageType(PackageType.INNERINNER).build()
        ));

        BookingControlTotals result = calculator.calculate(contract);

        assertEquals(0, result.getTotalPackageCount());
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("KGM", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightSumsWeightsWhenAllSameKgmUom() {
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
        assertEquals("KGM", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightSumsWeightsInOriginalUomWhenAllSameNonKgmUom() {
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
        assertEquals("TNE", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightConvertsAllToKgmWhenMixedKgmAndTonneUoms() {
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
        assertEquals("KGM", result.getTotalWeightUnit());
    }

    @Test
    void totalWeightConvertsPoundsToKgmWhenMixedUoms() {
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("FTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("KGM", result.getTotalWeightUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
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
        assertEquals("MTQ", result.getTotalVolumeUnit());
    }
}
