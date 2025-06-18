package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.inttra.mercury.booking.model.BookingState;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingStateConverterTest {

    private final BookingStateConverter converter = new BookingStateConverter();

    @Test
    public void testConvertValid() {
        String json = converter.convert(BookingState.REQUEST);
        Assert.assertTrue(json.contains("REQUEST") || json.contains("Request"));
    }

    @Test
    public void testConvertNull() {
        String json = converter.convert(null);
        Assert.assertEquals(json, "null");
    }
    
    @Test
    public void testUnconvertValidEnum() {
        Assert.assertEquals(converter.unconvert("REQUEST"), BookingState.REQUEST);
    }

    @Test
    public void testUnconvertNull() {
        Assert.assertNull(converter.unconvert(null));
    }

    @Test
    public void testUnconvertLegacyRequest() {
        Assert.assertEquals(converter.unconvert("BookingRequest"), BookingState.REQUEST);
    }

    @Test
    public void testUnconvertLegacyAmend() {
        Assert.assertEquals(converter.unconvert("BookingAmendment"), BookingState.AMEND);
    }

    @Test
    public void testUnconvertLegacyCancel() {
        Assert.assertEquals(converter.unconvert("BookingCancelled"), BookingState.CANCEL);
    }

    @Test
    public void testUnconvertUnknown() {
        Assert.assertNull(converter.unconvert("UnknownState"));
    }

    @Test
    public void testDeserialize() throws Exception {
        JsonParser parser = Mockito.mock(JsonParser.class);
        DeserializationContext ctxt = Mockito.mock(DeserializationContext.class);
        Mockito.when(parser.getText()).thenReturn("REQUEST");
        BookingState state = converter.deserialize(parser, ctxt);
        Assert.assertEquals(state, BookingState.REQUEST);
    }
}