package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PackageDetailsDiff {

    private static final String HSCODE = "goodsClassificationValue";
    private static final String HSCODE_Message = "Line %s: HS Code: %s Description: %s";

    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<PackageDetails> presentCargo, int previousCargoSize) {
        List<String> newChanges = new ArrayList<>();
        List<String> newAdditions = new ArrayList<>();

        diffMap.forEach((key, value) -> Util.returnValueChanges(value).forEach(valueChange -> {
            //HS code Comparision
            if (Util.testEquals.test(valueChange.getPropertyName(), HSCODE)) {
                hsCodeChanges(key, presentCargo.get(key), newChanges, HSCODE_Message);
            }
        }));

        if (presentCargo.size() > previousCargoSize) {
            translateAdditions(presentCargo.subList(previousCargoSize, presentCargo.size()), newAdditions, previousCargoSize);

        }

        return Util.returnTranslatedDiff(newChanges, newAdditions, ArtifactType.CargoChanges);
    }

    private void hsCodeChanges(int lineNum, PackageDetails packageDetails, List<String> changes, String message) {
        changes.add(String.format(message, ++lineNum, packageDetails.getGoodsClassificationValue(), packageDetails.getGoodsDescription()));
    }

    private void translateAdditions(List<PackageDetails> packageDetails, List<String> newAdditions, int previousCargoSize) {
        for (PackageDetails cargo : packageDetails) {
            //HS code addition
            hsCodeChanges(++previousCargoSize, cargo, newAdditions, HSCODE_Message);
        }
    }
}
