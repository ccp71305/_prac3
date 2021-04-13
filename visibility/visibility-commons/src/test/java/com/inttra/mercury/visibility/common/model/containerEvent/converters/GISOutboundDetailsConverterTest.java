package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class GISOutboundDetailsConverterTest {

    @Test
    public void convertNullToString() {
        GISOutboundDetailsConverter converter = new GISOutboundDetailsConverter();
        String result = converter.convert(null);
        assertEquals("null", result);
    }

    @Test
    public void convertStringToNull() {
        GISOutboundDetailsConverter converter = new GISOutboundDetailsConverter();
        GISOutboundDetails result = converter.unconvert("null");
        assertNull(result);
    }
}