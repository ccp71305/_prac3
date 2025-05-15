package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MatchAllSerializerTest {

    @Test
    public void serialize_writesMatchAllWithBoostWhenBoostIsPresent() throws IOException, IOException {
        MatchAll matchAll = mock(MatchAll.class);
        when(matchAll.getBoost()).thenReturn(1.5);

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new MatchAllSerializer().serialize(matchAll, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeObjectFieldStart("match_all");
        verify(jsonGenerator).writeObjectField("boost", 1.5);
        verify(jsonGenerator, times(2)).writeEndObject();
    }

    @Test
    public void serialize_writesMatchAllWithoutBoostWhenBoostIsNull() throws IOException {
        MatchAll matchAll = mock(MatchAll.class);
        when(matchAll.getBoost()).thenReturn(null);

        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        new MatchAllSerializer().serialize(matchAll, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeObjectFieldStart("match_all");
        verify(jsonGenerator, never()).writeObjectField(eq("boost"), any());
        verify(jsonGenerator, times(2)).writeEndObject();
    }

    @Test
    public void serialize_throwsExceptionWhenMatchAllIsNull() {
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        Assertions.assertThatThrownBy(() -> new MatchAllSerializer().serialize(null, jsonGenerator, serializerProvider))
                .isInstanceOf(NullPointerException.class);
    }
}
