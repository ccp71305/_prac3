package com.inttra.mercury.booking.outbound.diffGenerator;

import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;

import javax.inject.Inject;
import java.util.List;

import static org.javers.core.diff.ListCompareAlgorithm.LEVENSHTEIN_DISTANCE;

public class Util {

    private Javers javers;

    @Inject
    public Util(){
        this.javers = JaversBuilder.javers()
                .withListCompareAlgorithm(LEVENSHTEIN_DISTANCE)
                .build();
    }

    public Diff compare(Object oldObj,Object newObj){
        return this.javers.compare(oldObj, newObj);
    }

    public static List<ObjectRemoved> returnDeletedChanges(Diff diff) {
        return diff.getChangesByType(ObjectRemoved.class);
    }

    public static List<NewObject> returnNewObjects(Diff diff) {
        return diff.getChangesByType(NewObject.class);
    }

    public static List<ValueChange> returnValueChanges(Diff diff) {
        return diff.getChangesByType(ValueChange.class);
    }
}
