package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;

import javax.inject.Inject;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

import static org.javers.core.diff.ListCompareAlgorithm.LEVENSHTEIN_DISTANCE;

public class Util {

    private Javers javers;

    @Inject
    public Util() {
        this.javers = JaversBuilder.javers()
                .withListCompareAlgorithm(LEVENSHTEIN_DISTANCE)
                .build();
    }

    private Diff compare(Object oldObj, Object newObj) {
        return this.javers.compare(oldObj, newObj);
    }

    public <T> Map<Integer, Diff> compare(List<T> previousObj, List<T> presentObj) {
        Map<Integer, Diff> diffMap = new HashMap<>();
        int iteration = presentObj.size() > previousObj.size() ? previousObj.size() : presentObj.size();
        for (int i = 0; i < iteration; i++) {
            diffMap.put(i, compare(previousObj.get(i), presentObj.get(i)));
        }
        return diffMap;
    }

    public static List<ObjectRemoved> returnDeletedChanges(Diff diff) {
        return diff.getChangesByType(ObjectRemoved.class);
    }

    static List<NewObject> returnNewObjects(Diff diff) {
        if(diff.getChangesByType(NewObject.class) !=null) {
            return diff.getChangesByType(NewObject.class);
        }
        else{
            return Collections.emptyList();
        }
    }

    public static List<ValueChange> returnValueChanges(Diff diff) {
        if (diff.getChangesByType(ValueChange.class) != null) {
            return diff.getChangesByType(ValueChange.class);
        } else {
            return Collections.emptyList();
        }
    }

    public static void removeEmptyLists(Map<ChangeType, List<String>> changes){
        changes.entrySet().removeIf(r -> r.getValue() == null || r.getValue().size() == 0);
    }

    public static TranslatedDiff returnTranslatedDiff(List<String> newChanges, List<String> newAdditions, ArtifactType artifactType) {
        if (newChanges.size() > 0 || newAdditions.size() > 0) {
            Map<ChangeType, List<String>> changes = new HashMap<>();
            if (newChanges.size() > 0) {
                changes.put(ChangeType.Changes, newChanges);
            }

            if (newAdditions.size() > 0) {
                changes.put(ChangeType.Additions, newAdditions);
            }
            return TranslatedDiff.builder().diffType(artifactType).changes(changes).build();
        }
        return null;
    }

    public static BiPredicate<String, String> testEquals = String::equalsIgnoreCase;

    public static void addListToChanges(ChangeType changeType, List<String> listOfChanges, Map<ChangeType, List<String>> changes) {
        if (listOfChanges != null && listOfChanges.size() > 0) {
            changes.put(changeType, listOfChanges);
        }
    }
}
