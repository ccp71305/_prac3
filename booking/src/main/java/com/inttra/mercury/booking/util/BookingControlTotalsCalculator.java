package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class BookingControlTotalsCalculator {

    private static final BigDecimal LBR_TO_KGM = new BigDecimal("0.453592");
    private static final BigDecimal TNE_TO_KGM = new BigDecimal("1000");
    private static final BigDecimal FTQ_TO_MTQ = new BigDecimal("0.0283168");
    private static final BigDecimal GAL_TO_MTQ = new BigDecimal("0.00378541");
    private static final BigDecimal LTR_TO_MTQ = new BigDecimal("0.001");

    private static final String BASE_WEIGHT_UNIT = "Kilograms";
    private static final String BASE_VOLUME_UNIT = "Cubic Meter";
    private static final String DEFAULT_WEIGHT_VALUE = "0.000";
    private static final String DEFAULT_VOLUME_VALUE = "0.0000";
    private static final int WEIGHT_SCALE = 3;
    private static final int VOLUME_SCALE = 4;

    /** Lightweight holder for a computed measurement total and its unit. */
    private static final class TotalMeasurement {
        final String value;
        final String unit;

        TotalMeasurement(String value, String unit) {
            this.value = value;
            this.unit = unit;
        }
    }

    public static BookingControlTotals calculate(Contract contract) {
        if (!contract.isCargoRoRoIndicator() && !contract.isCargoBreakBulkIndicator()) {
            return null;
        }

        List<PackageDetails> relevantPackages = getRelevantPackages(contract);
        TotalMeasurement weightTotal = calculateWeightTotal(relevantPackages);
        TotalMeasurement volumeTotal = calculateVolumeTotal(relevantPackages);

        return BookingControlTotals.builder()
                .totalContainerCount(calculateContainerCount(contract))
                .totalPackageCount(calculatePackageCount(relevantPackages))
                .totalWeight(weightTotal.value)
                .totalWeightUnit(weightTotal.unit)
                .totalVolume(volumeTotal.value)
                .totalVolumeUnit(volumeTotal.unit)
                .build();
    }

    private static List<PackageDetails> getRelevantPackages(Contract contract) {
        return contract.calcPackageDetails().stream()
                .filter(p -> p.getPackageType() == PackageType.OUTER || p.getPackageType() == PackageType.SINGLELINE)
                .collect(Collectors.toList());
    }


    private static int calculatePackageCount(List<PackageDetails> relevantPackages) {
        return relevantPackages.stream()
                .map(PackageDetails::getCount)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }


    private static int calculateContainerCount(Contract contract) {
        return contract.calcEquipment().stream()
                .map(Equipment::getCount)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    private static TotalMeasurement calculateWeightTotal(List<PackageDetails> packages) {
        List<Weight> validWeights = packages.stream()
                .map(PackageDetails::getGoodsGrossWeight)
                .filter(w -> w != null && w.getWeightValue() != null && !w.getWeightValue().isEmpty())
                .collect(Collectors.toList());

        if (validWeights.isEmpty()) {
            return new TotalMeasurement(DEFAULT_WEIGHT_VALUE, WeightType.KGM.getDescription());
        }

        Set<WeightType> uoms = validWeights.stream()
                .map(Weight::getWeightType)
                .collect(Collectors.toSet());

        if (uoms.size() == 1) {
            BigDecimal sum = validWeights.stream()
                    .map(w -> new BigDecimal(w.getWeightValue()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new TotalMeasurement(
                    sum.setScale(WEIGHT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                    uoms.iterator().next().getDescription());
        }

        BigDecimal sum = validWeights.stream()
                .map(w -> toKgm(new BigDecimal(w.getWeightValue()), w.getWeightType()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TotalMeasurement(
                sum.setScale(WEIGHT_SCALE, RoundingMode.HALF_UP).toPlainString(),
                WeightType.KGM.getDescription());
    }

    private static TotalMeasurement calculateVolumeTotal(List<PackageDetails> packages) {
        List<Volume> validVolumes = packages.stream()
                .map(PackageDetails::getGoodsGrossVolume)
                .filter(v -> v != null && v.getVolumeValue() != null && !v.getVolumeValue().isEmpty())
                .collect(Collectors.toList());

        if (validVolumes.isEmpty()) {
            return new TotalMeasurement(DEFAULT_VOLUME_VALUE, VolumeType.MTQ.getDescription());
        }

        Set<VolumeType> uoms = validVolumes.stream()
                .map(Volume::getVolumeType)
                .collect(Collectors.toSet());

        if (uoms.size() == 1) {
            BigDecimal sum = validVolumes.stream()
                    .map(v -> new BigDecimal(v.getVolumeValue()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new TotalMeasurement(
                    sum.setScale(VOLUME_SCALE, RoundingMode.HALF_UP).toPlainString(),
                    uoms.iterator().next().getDescription());
        }

        BigDecimal sum = validVolumes.stream()
                .map(v -> toMtq(new BigDecimal(v.getVolumeValue()), v.getVolumeType()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TotalMeasurement(
                sum.setScale(VOLUME_SCALE, RoundingMode.HALF_UP).toPlainString(),
                VolumeType.MTQ.getDescription());
    }

    private static BigDecimal toKgm(BigDecimal value, WeightType type) {
        if (type == null) {
            return value;
        }
        switch (type) {
            case LBR: return value.multiply(LBR_TO_KGM);
            case TNE: return value.multiply(TNE_TO_KGM);
            default:  return value;
        }
    }

    private static BigDecimal toMtq(BigDecimal value, VolumeType type) {
        if (type == null) {
            return value;
        }
        switch (type) {
            case FTQ: return value.multiply(FTQ_TO_MTQ);
            case GAL: return value.multiply(GAL_TO_MTQ);
            case LTR: return value.multiply(LTR_TO_MTQ);
            default:  return value;
        }
    }
}
