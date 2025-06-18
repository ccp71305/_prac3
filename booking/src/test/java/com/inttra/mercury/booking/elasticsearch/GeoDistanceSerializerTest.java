package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class GeoDistanceSerializerTest {
    @Test
    public void serialize_writesCorrectJsonForValidGeoDistance() throws IOException {
        GeoDistance geoDistance = mock(GeoDistance.class);
        when(geoDistance.getDistance()).thenReturn("10km");
        when(geoDistance.getField()).thenReturn("location");
        when(geoDistance.getCoordinates()).thenReturn(mock(Coordinates.class));

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new GeoDistanceSerializer().serialize(geoDistance, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeStringField("distance", "10km");
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    public void serialize_throwsExceptionForNullGeoDistance() {
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        Assertions.assertThatThrownBy(() -> new GeoDistanceSerializer().serialize(null, jsonGenerator, serializerProvider))
                .isInstanceOf(NullPointerException.class);
    }
}
