package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnTranslatedDiff;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.testEquals;

public class PackageDetailsDiff {

    private static final String HSCODE = "goodsClassificationValue";
    private static final String HSCODE_Message = "Line %s: HS Code: %s Description: %s";

    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<PackageDetails> presentCargo, int previousCargoSize) {
        Set<String> newChanges = new HashSet<>();
        Set<String> newAdditions = new HashSet<>();

        diffMap.forEach((key, value) -> Util.returnValueChanges(value).forEach(valueChange -> {
            //HS code Comparision
            if (testEquals.test(valueChange.getPropertyName(), HSCODE)
                    || testEquals.test(valueChange.getPropertyName(), "goodsDescription")) {
                hsCodeChanges(key, presentCargo.get(key), newChanges, HSCODE_Message);
            }
        }));

        if (presentCargo.size() > previousCargoSize) {
            translateAdditions(presentCargo.subList(previousCargoSize, presentCargo.size()), newAdditions, previousCargoSize);

        }

        return returnTranslatedDiff(new ArrayList<>(newChanges), new ArrayList<>(newAdditions), ArtifactType.CargoChanges);
    }

    private void hsCodeChanges(int lineNum, PackageDetails packageDetails, Set<String> changes, String message) {
        changes.add(String.format(message, ++lineNum, packageDetails.getGoodsClassificationValue(), packageDetails.getGoodsDescription()));
    }

    private void translateAdditions(List<PackageDetails> packageDetails, Set<String> newAdditions, int previousCargoSize) {
        for (PackageDetails cargo : packageDetails) {
            //HS code addition
            hsCodeChanges(previousCargoSize++, cargo, newAdditions, HSCODE_Message);
        }
    }
}
