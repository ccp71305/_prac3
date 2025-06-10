package com.inttra.mercury.webbl.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.inttra.mercury.webbl.model.DocumentStatus;

import java.io.IOException;

public class DocumentStatusSerializer extends JsonSerializer<DocumentStatus> {
    @Override
    public void serialize(DocumentStatus value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeStartObject();
        gen.writeNumberField("type", value.getType());
        gen.writeStringField("documentStatusType", value.name());
        gen.writeEndObject();
    }
}