package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UtilTest {

    private Util util;

    @BeforeEach
    void setUp() {
        util = new Util();
    }


    @Test
    void returnDeletedChanges_returnsObjectRemovedList() {
        Diff mockDiff = mock(Diff.class);
        List<ObjectRemoved> mockChanges = Collections.singletonList(mock(ObjectRemoved.class));
        when(mockDiff.getChangesByType(ObjectRemoved.class)).thenReturn(mockChanges);

        List<ObjectRemoved> result = Util.returnDeletedChanges(mockDiff);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void returnNewObjects_returnsNewObjectList() {
        Diff mockDiff = mock(Diff.class);
        List<NewObject> mockChanges = Collections.singletonList(mock(NewObject.class));
        when(mockDiff.getChangesByType(NewObject.class)).thenReturn(mockChanges);

        List<NewObject> result = Util.returnNewObjects(mockDiff);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void returnNewObjects_returnsEmptyListWhenNull() {
        Diff mockDiff = mock(Diff.class);
        when(mockDiff.getChangesByType(NewObject.class)).thenReturn(null);

        List<NewObject> result = Util.returnNewObjects(mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void returnValueChanges_returnsValueChangeList() {
        Diff mockDiff = mock(Diff.class);
        List<ValueChange> mockChanges = Collections.singletonList(mock(ValueChange.class));
        when(mockDiff.getChangesByType(ValueChange.class)).thenReturn(mockChanges);

        List<ValueChange> result = Util.returnValueChanges(mockDiff);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void returnValueChanges_returnsEmptyListWhenNull() {
        Diff mockDiff = mock(Diff.class);
        when(mockDiff.getChangesByType(ValueChange.class)).thenReturn(null);

        List<ValueChange> result = Util.returnValueChanges(mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void removeEmptyLists_removesEmptyEntries() {
        Map<ChangeType, List<String>> changes = new HashMap<>();
        changes.put(ChangeType.Additions, Collections.emptyList());
        changes.put(ChangeType.Deletions, Arrays.asList("Item1"));

        Util.removeEmptyLists(changes);

        assertEquals(1, changes.size());
        assertTrue(changes.containsKey(ChangeType.Deletions));
    }

    @Test
    void addListToChanges_addsNonEmptyList() {
        Map<ChangeType, List<String>> changes = new HashMap<>();
        List<String> listOfChanges = Arrays.asList("Change1");

        Util.addListToChanges(ChangeType.Additions, listOfChanges, changes);

        assertEquals(1, changes.size());
        assertTrue(changes.containsKey(ChangeType.Additions));
    }

    @Test
    void addListToChanges_doesNotAddEmptyList() {
        Map<ChangeType, List<String>> changes = new HashMap<>();
        List<String> listOfChanges = Collections.emptyList();

        Util.addListToChanges(ChangeType.Additions, listOfChanges, changes);

        assertTrue(changes.isEmpty());
    }

    @Test
    void testEquals_ignoresCase() {
        assertTrue(Util.testEquals.test("test", "TEST"));
        assertFalse(Util.testEquals.test("test", "different"));
    }
}