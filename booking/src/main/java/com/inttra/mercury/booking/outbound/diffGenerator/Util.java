package com.inttra.mercury.booking.outbound.diffGenerator;

import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;

import java.util.List;

public class Util {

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
