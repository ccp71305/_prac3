package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.Change;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.SubChanges;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ValueChange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnNewObjects;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnValueChanges;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.testEquals;
import static java.lang.String.format;

class PackageDetailsDiff {

    private static final String HSCODE = "goodsClassificationValue";
    private static final String GOODSDESCRIPTION = "goodsDescription";
    private static final String HSCODE_Message = "Line %s: HS Code: %s Description: %s";
    private static final String PACKAGECOUNT = "Package Count: %s";
    private static final String UN = "UN Number: %s";
    private static final String IMOCLASS = "IMO Class: %s";
    private static final String PSHIPPING = "Proper Shipping Name: %s";
    private static final String PACKAGE = "Package Type: %s";


    private List<Change> newChanges;
    private List<String> newHazmat;

    TranslatedDiff translate(Map<Integer, Diff> diffMap, List<PackageDetails> presentCargo, int previousCargoSize) {
        newChanges = new ArrayList<>();

        List<String> newAdditions = new ArrayList<>();
        if (previousCargoSize == 0 && presentCargo.size() > 0) {
            for (int i = 0; i < presentCargo.size(); i++) {
                newAdditions.add(hsCodeChanges(previousCargoSize + i + 1
                        , presentCargo.get(i).getGoodsClassificationValue()
                        , presentCargo.get(i).getGoodsDescription())
                );
            }
            return TranslatedDiff.builder().diffType(ArtifactType.CargoChanges).changes(newChanges).additions(newAdditions).build();

        }

        diffMap.forEach((key, value) -> populateChanges(value, key, presentCargo));

        if (presentCargo.size() > previousCargoSize) {
            List<PackageDetails> newCargo = presentCargo.subList(previousCargoSize, presentCargo.size());
            for (int i = 0; i < newCargo.size(); i++) {
                newAdditions.add(hsCodeChanges(previousCargoSize + i + 1
                        , newCargo.get(i).getGoodsClassificationValue()
                        , newCargo.get(i).getGoodsDescription())
                );
            }
        }
        newChanges.removeAll(Collections.singletonList(null));
        newAdditions.removeAll(Collections.singletonList(null));
        if (newChanges.size() > 0 || newAdditions.size() > 0) {
            return TranslatedDiff.builder().diffType(ArtifactType.CargoChanges).changes(newChanges).additions(newAdditions).build();
        }
        return null;
    }

    private void populateChanges(Diff diff, int key, List<PackageDetails> presentCargo) {
        newHazmat = new ArrayList<>();
        String cargoChange = "";
        PackageDetails cargo = presentCargo.get(key);
        List<ValueChange> valueChanges = returnValueChanges(diff);
        List<NewObject> newObjects = returnNewObjects(diff);

        if (valueChanges.stream().anyMatch(valueChange -> testEquals.test(valueChange.getPropertyName(), HSCODE)
                || testEquals.test(valueChange.getPropertyName(), GOODSDESCRIPTION))) {
            cargoChange = hsCodeChanges(++key, cargo.getGoodsClassificationValue(), cargo.getGoodsDescription());
        }
        hazmatChanges(valueChanges);
        hazmatAdditions(newObjects);
        packageChanges(valueChanges);

        if (StringUtils.isBlank(cargoChange) && newHazmat.size() > 0) {
            cargoChange = hsCodeChanges(++key, cargo.getGoodsClassificationValue(), cargo.getGoodsDescription());
        }

        if (StringUtils.isNotBlank(cargoChange)) {
            Change change = new Change();
            change.setChange(cargoChange);
            if (newHazmat.size() > 0) {
                change.setSubChanges(Collections.singletonList(SubChanges
                        .builder()
                        .changeType(ChangeType.Hazmat)
                        .changes(newHazmat)
                        .build()));
            }
            newChanges.add(change);
        }
    }

    private String hsCodeChanges(int lineNum, String hsCode, String hsCodeDescription) {
        return format(HSCODE_Message, lineNum, hsCode, hsCodeDescription);
    }

    private void packageChanges(List<ValueChange> valueChanges) {
        valueChanges.stream().filter(f -> testEquals.test(f.getPropertyName(), "count")).findFirst().ifPresent(p -> {
            if (p.getRight() != null) {
                newHazmat.add(format(PACKAGECOUNT, p.getRight()));
            }
        });
        valueChanges.stream().filter(f -> testEquals.test(f.getPropertyName(), "typeValue")).findFirst().ifPresent(p -> {
            if (p.getRight() != null
                    && p.getAffectedObject().isPresent()
                    && p.getAffectedObject().get() instanceof PackageDetails) {
                newHazmat.add(format(PACKAGE, ((PackageDetails) p.getAffectedObject().get()).getTypeDescription()));
            }
        });
    }

    private void hazmatChanges(List<ValueChange> valueChanges) {
        valueChanges.stream()
                .filter(f -> f.getPropertyNameWithPath().contains("dangerousGoods"))
                .filter(f -> testEquals.test(f.getPropertyName(), "undgNumber"))
                .findFirst()
                .ifPresent(p -> newHazmat.add(format(UN, p.getRight())));

        valueChanges.stream()
                .filter(f -> f.getPropertyNameWithPath().contains("dangerousGoods"))
                .filter(f -> testEquals.test(f.getPropertyName(), "code"))
                .findFirst()
                .ifPresent(p -> newHazmat.add(format(IMOCLASS, p.getRight())));

        valueChanges.stream()
                .filter(f -> f.getPropertyNameWithPath().contains("dangerousGoods"))
                .filter(f -> testEquals.test(f.getPropertyName(), "shippingName"))
                .findFirst()
                .ifPresent(p -> newHazmat.add(format(PSHIPPING, p.getRight())));
    }

    private void hazmatAdditions(List<NewObject> newObjects) {
        newObjects.stream()
                .filter(f -> f.getAffectedObject().isPresent() && f.getAffectedObject().get() instanceof DangerousGoods)
                .forEach(g -> {
                    DangerousGoods dangerousGoods = (DangerousGoods) g.getAffectedObject().get();
                    if (StringUtils.isNotBlank(dangerousGoods.getUndgNumber())) {
                        newHazmat.add(format(UN, dangerousGoods.getUndgNumber()));
                    }
                    if (StringUtils.isNotBlank(dangerousGoods.getCode())) {
                        newHazmat.add(format(IMOCLASS, dangerousGoods.getCode()));
                    }
                    if (StringUtils.isNotBlank(dangerousGoods.getShippingName())) {
                        newHazmat.add(format(PSHIPPING, dangerousGoods.getShippingName()));
                    }
                });
    }

}
