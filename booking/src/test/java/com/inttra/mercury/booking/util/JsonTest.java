package com.inttra.mercury.booking.util;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class JsonTest {

    @Test
    public void toJsonString_returnsEmptyObjectForNullInput() {
        String result = Json.toJsonString(null);
        Assertions.assertEquals(result, Json.EMPTY_OBJ);
    }

    @Test
    public void toJsonString_returnsJsonStringForValidObject() {
        MetaData dummy = MetaData.builder().rootWorkflowId("123").build();
        String result = Json.toJsonString(dummy);
        Assertions.assertTrue(result.contains("\"rootWorkflowId\":\"123\""));
    }

    @Test
    public void toJsonStringPretty_returnsPrettyJsonForValidObject() {
        MetaData dummy = MetaData.builder().rootWorkflowId("123").workflowId("456").build();
        String result = Json.toJsonStringPretty(dummy);
        Assertions.assertTrue(result.contains("\n"));
        Assertions.assertTrue(result.contains("\"rootWorkflowId\" : \"123\""));
    }

    @Test
    public void fromJsonString_throwsExceptionForEmptyJson() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Json.fromJsonString("", MetaData.class);
        });
    }

    @Test
    public void fromJsonString_returnsObjectForValidJson() {
        String json = "{\"messageId\":null,\"workflowId\":\"123\",\"rootWorkflowId\":\"456\",\"parentWorkflowId\":null,\"bucket\":null,\"fileName\":null,\"component\":null,\"exitStatus\":null,\"timestamp\":null,\"projections\":{},\"notificationParties\":[]}";
        MetaData result = Json.fromJsonString(json, MetaData.class);
        Assertions.assertEquals(result.getWorkflowId(), "123");
        Assertions.assertEquals(result.getRootWorkflowId(), "456");
    }

    @Test
    public void fromJsonArrayString_throwsExceptionForEmptyJson() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Json.fromJsonArrayString("", new TypeReference<List<MetaData>>() {});
        });
    }

}
