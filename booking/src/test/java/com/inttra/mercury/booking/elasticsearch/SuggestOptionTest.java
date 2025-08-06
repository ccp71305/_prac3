package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class SuggestOptionTest {

    @Test
    public void testGettersAndSetters() {
        SuggestOption<Record> suggestOption = new SuggestOption<>();

        // Test text
        suggestOption.setText("sample text");
        assertEquals("sample text", suggestOption.getText());

        // Test _index
        suggestOption.set_index("sample_index");
        assertEquals("sample_index", suggestOption.get_index());

        // Test _type
        suggestOption.set_type("sample_type");
        assertEquals("sample_type", suggestOption.get_type());

        // Test _id
        suggestOption.set_id("sample_id");
        assertEquals("sample_id", suggestOption.get_id());

        // Test _score
        suggestOption.set_score(10.5);
        assertEquals(10.5, suggestOption.get_score());

        // Test contexts
        Object contexts = new Object();
        suggestOption.setContexts(contexts);
        assertEquals(contexts, suggestOption.getContexts());

        // Test _source
        CustomRecord source = new CustomRecord() {};
        suggestOption.set_source(source);
        assertEquals(source, suggestOption.get_source());
    }
}