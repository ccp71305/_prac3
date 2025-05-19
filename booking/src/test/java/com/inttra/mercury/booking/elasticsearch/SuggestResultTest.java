package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SuggestResultTest {

    @Test
    public void testDefaultConstructor() {
        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        assertNull(suggestResult.getText());
        assertEquals(0, suggestResult.getOffset());
        assertEquals(0, suggestResult.getLength());
        assertNull(suggestResult.getOptions());
    }

    @Test
    public void testSetAndGetText() {
        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        suggestResult.setText("Sample Text");
        assertEquals("Sample Text", suggestResult.getText());
    }

    @Test
    public void testSetAndGetOffset() {
        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        suggestResult.setOffset(5);
        assertEquals(5, suggestResult.getOffset());
    }

    @Test
    public void testSetAndGetLength() {
        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        suggestResult.setLength(10);
        assertEquals(10, suggestResult.getLength());
    }

    @Test
    public void testSetAndGetOptions() {
        SuggestOption<CustomRecord> option1 = new SuggestOption<>();
        SuggestOption<CustomRecord> option2 = new SuggestOption<>();
        List<SuggestOption<CustomRecord>> options = List.of(option1, option2);

        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        suggestResult.setOptions(options);

        assertNotNull(suggestResult.getOptions());
        assertEquals(2, suggestResult.getOptions().size());
        assertEquals(option1, suggestResult.getOptions().get(0));
        assertEquals(option2, suggestResult.getOptions().get(1));
    }

    @Test
    public void testSetOptionsToNull() {
        SuggestResult<CustomRecord> suggestResult = new SuggestResult<>();
        suggestResult.setOptions(null);
        assertNull(suggestResult.getOptions());
    }
}