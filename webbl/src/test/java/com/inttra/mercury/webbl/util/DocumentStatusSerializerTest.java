package com.inttra.mercury.webbl.util;

import com.inttra.mercury.webbl.model.DocumentStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DocumentStatusSerializerTest {

    @Test
    public void testSerialize() {
        DocumentStatus status = DocumentStatus.NEW;
        String json = Json.toJsonString(status);
        assertEquals("{\"type\":1,\"documentStatusType\":\"NEW\"}", json);
    }

}