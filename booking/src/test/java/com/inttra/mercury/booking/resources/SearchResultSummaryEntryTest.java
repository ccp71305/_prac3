package com.inttra.mercury.booking.resources;

import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SearchResultSummaryEntryTest {

    @Test
    void testConstructorWithEntry() {
        Entry entry = mock(Entry.class);
        when(entry.getName()).thenReturn("TestName");
        when(entry.getKey()).thenReturn("TestKey");
        when(entry.getKeyAsString()).thenReturn("TestKeyAsString");
        when(entry.getCount()).thenReturn(100L);

        SearchResultSummaryEntry summaryEntry = new SearchResultSummaryEntry(entry);

        assertEquals("TestName", summaryEntry.getName());
        assertEquals("TestKey", summaryEntry.getKey());
        assertEquals("TestKeyAsString", summaryEntry.getKeyAsString());
        assertEquals(100L, summaryEntry.getCount());
    }

    @Test
    void testConstructorWithEntryAndCustomKey() {
        Entry entry = mock(Entry.class);
        when(entry.getName()).thenReturn("TestName");
        when(entry.getCount()).thenReturn(200L);

        SearchResultSummaryEntry summaryEntry = new SearchResultSummaryEntry(entry, "CustomKey", "CustomKeyAsString");

        assertEquals("TestName", summaryEntry.getName());
        assertEquals("CustomKey", summaryEntry.getKey());
        assertEquals("CustomKeyAsString", summaryEntry.getKeyAsString());
        assertEquals(200L, summaryEntry.getCount());
    }

    @Test
    void testConstructorWithAllFields() {
        SearchResultSummaryEntry summaryEntry = new SearchResultSummaryEntry("Name", "Key", "KeyAsString", 300L);

        assertEquals("Name", summaryEntry.getName());
        assertEquals("Key", summaryEntry.getKey());
        assertEquals("KeyAsString", summaryEntry.getKeyAsString());
        assertEquals(300L, summaryEntry.getCount());
    }

    @Test
    void testSettersAndGetters() {
        SearchResultSummaryEntry summaryEntry = new SearchResultSummaryEntry();
        summaryEntry.setName("SetName");
        summaryEntry.setKey("SetKey");
        summaryEntry.setKeyAsString("SetKeyAsString");
        summaryEntry.setCount(400L);

        assertEquals("SetName", summaryEntry.getName());
        assertEquals("SetKey", summaryEntry.getKey());
        assertEquals("SetKeyAsString", summaryEntry.getKeyAsString());
        assertEquals(400L, summaryEntry.getCount());
    }
}