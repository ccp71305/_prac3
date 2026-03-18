package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.BookingControlTotals;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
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

    public BookingControlTotals calculate(Contract contract) {
        if (!contract.isCargoRoRoIndicator() && !contract.isCargoBreakBulkIndicator()) {
            return null;
        }

        int totalContainerCount = contract.calcEquipment().stream()
                .map(Equipment::getCount)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        List<PackageDetails> relevantPackages = contract.calcPackageDetails().stream()
                .filter(p -> p.getPackageType() == PackageType.OUTER || p.getPackageType() == PackageType.SINGLELINE)
                .collect(Collectors.toList());

        int totalPackageCount = relevantPackages.size();

        String totalWeight;
        String totalWeightUnit;

        List<Weight> validWeights = relevantPackages.stream()
                .map(PackageDetails::getGoodsGrossWeight)
                .filter(w -> w != null && w.getWeightValue() != null && !w.getWeightValue().isEmpty())
                .collect(Collectors.toList());

        if (validWeights.isEmpty()) {
            totalWeight = "0.000";
            totalWeightUnit = "KGM";
        } else {
            Set<WeightType> uoms = validWeights.stream()
                    .map(Weight::getWeightType)
                    .collect(Collectors.toSet());

            if (uoms.size() == 1) {
                WeightType uom = uoms.iterator().next();
                BigDecimal sum = validWeights.stream()
                        .map(w -> new BigDecimal(w.getWeightValue()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalWeight = sum.setScale(3, RoundingMode.HALF_UP).toPlainString();
                totalWeightUnit = uom.name();
            } else {
                BigDecimal sum = validWeights.stream()
                        .map(w -> toKgm(new BigDecimal(w.getWeightValue()), w.getWeightType()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalWeight = sum.setScale(3, RoundingMode.HALF_UP).toPlainString();
                totalWeightUnit = "KGM";
            }
        }

        String totalVolume;
        String totalVolumeUnit;

        List<Volume> validVolumes = relevantPackages.stream()
                .map(PackageDetails::getGoodsGrossVolume)
                .filter(v -> v != null && v.getVolumeValue() != null && !v.getVolumeValue().isEmpty())
                .collect(Collectors.toList());

        if (validVolumes.isEmpty()) {
            totalVolume = "0.0000";
            totalVolumeUnit = "MTQ";
        } else {
            Set<VolumeType> uoms = validVolumes.stream()
                    .map(Volume::getVolumeType)
                    .collect(Collectors.toSet());

            if (uoms.size() == 1) {
                VolumeType uom = uoms.iterator().next();
                BigDecimal sum = validVolumes.stream()
                        .map(v -> new BigDecimal(v.getVolumeValue()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalVolume = sum.setScale(4, RoundingMode.HALF_UP).toPlainString();
                totalVolumeUnit = uom.name();
            } else {
                BigDecimal sum = validVolumes.stream()
                        .map(v -> toMtq(new BigDecimal(v.getVolumeValue()), v.getVolumeType()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalVolume = sum.setScale(4, RoundingMode.HALF_UP).toPlainString();
                totalVolumeUnit = "MTQ";
            }
        }

        return BookingControlTotals.builder()
                .totalContainerCount(totalContainerCount)
                .totalPackageCount(totalPackageCount)
                .totalWeight(totalWeight)
                .totalWeightUnit(totalWeightUnit)
                .totalVolume(totalVolume)
                .totalVolumeUnit(totalVolumeUnit)
                .build();
    }

    private BigDecimal toKgm(BigDecimal value, WeightType type) {
        if (type == null) {
            return value;
        }
        switch (type) {
            case LBR: return value.multiply(LBR_TO_KGM);
            case TNE: return value.multiply(TNE_TO_KGM);
            default:  return value;
        }
    }

    private BigDecimal toMtq(BigDecimal value, VolumeType type) {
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
