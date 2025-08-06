package com.inttra.mercury.booking.outbound.diffGenerator;

import org.javers.core.diff.Diff;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class CommonDiffTest {

    @Test
    void translateDiff_returnsEmptyList() throws Exception {
        HeaderPartiesDiff diff = new HeaderPartiesDiff();
        Diff mockDiff = mock(Diff.class);

        Method method = HeaderPartiesDiff.class.getDeclaredMethod("translateDiff", Diff.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(diff, mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void translate_returnsEmptyList() throws Exception {
        HeaderReferencesDiff diff = new HeaderReferencesDiff();
        Diff mockDiff = mock(Diff.class);

        Method method = HeaderReferencesDiff.class.getDeclaredMethod("translate", Diff.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(diff, mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void translate_returnsEmptyListWhenDiffIsProvided() {
        OtherAttributesDiff otherAttributesDiff = new OtherAttributesDiff();
        Diff mockDiff = mock(Diff.class);

        List<String> result = otherAttributesDiff.translate(mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void translateDiff_returnsEmptyListWhenDiffIsNull() throws Exception {
        TransactionLocationsDiff transactionLocationsDiff = new TransactionLocationsDiff();

        Method method = TransactionLocationsDiff.class.getDeclaredMethod("translateDiff", Diff.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(transactionLocationsDiff, (Diff) null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void translateDiff_returnsEmptyListWhenDiffIsProvided() throws Exception {
        TransactionLocationsDiff transactionLocationsDiff = new TransactionLocationsDiff();
        Diff mockDiff = mock(Diff.class);

        Method method = TransactionLocationsDiff.class.getDeclaredMethod("translateDiff", Diff.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(transactionLocationsDiff, mockDiff);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
