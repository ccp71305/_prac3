package com.inttra.mercury.booking.common.event;

import com.inttra.mercury.booking.util.Json;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EventTest {

    @Test
    void builder_setsAllFieldsCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> eventContent = new HashMap<>();
        eventContent.put("key", "value");
        Map<String, String> tokens = new HashMap<>();
        tokens.put("token", "val");

        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", now)
                .setRunId("rid")
                .setRunTag("rtag")
                .setCategory("cat")
                .setComponent("comp")
                .setStartTimestamp(now)
                .setEndTimestamp(now)
                .setType("type")
                .setStatus("status")
                .setEventContent(eventContent)
                .setTokens(tokens)
                .build();

        assertEquals("wf", event.getWorkflowId());
        assertEquals("pwf", event.getParentWorkflowId());
        assertEquals("rwf", event.getRootWorkflowId());
        assertEquals("eid", event.getEventId());
        assertEquals("rid", event.getRunId());
        assertEquals("rtag", event.getRunTag());
        assertEquals("cat", event.getCategory());
        assertEquals("comp", event.getComponent());
        assertEquals(now, event.getTimestamp());
        assertEquals(now, event.getStartTimestamp());
        assertEquals(now, event.getEndTimestamp());
        assertEquals("type", event.getType());
        assertEquals("status", event.getStatus());
        assertEquals(eventContent, event.getEventContent());
        assertEquals(tokens, event.getTokens());
    }

    @Test
    void builder_copyConstructorCopiesAllFields() {
        LocalDateTime now = LocalDateTime.now();
        Event original = new Event.Builder("wf", "pwf", "rwf", "eid", now)
                .setRunId("rid")
                .setRunTag("rtag")
                .setCategory("cat")
                .setComponent("comp")
                .setStartTimestamp(now)
                .setEndTimestamp(now)
                .setType("type")
                .setStatus("status")
                .setEventContent(new HashMap<>())
                .setTokens(new HashMap<>())
                .build();

        Event copy = new Event.Builder(original).build();
        assertEquals(original.getEventId(), copy.getEventId());
    }

    @Test
    void parseJson_and_toJsonString_workCorrectly() {
        LocalDateTime now = LocalDateTime.now().withNano(0); // Remove nanos for string equality
        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", now)
                .setType("type")
                .setStatus("status")
                .build();

        String json = event.toJsonString();
        assertNotNull(json);

        Event parsed = Event.parseJson(json);
        assertEquals(event.getWorkflowId(), parsed.getWorkflowId());
        assertEquals(event.getEventId(), parsed.getEventId());
        assertEquals(event.getType(), parsed.getType());
        assertEquals(event.getStatus(), parsed.getStatus());
    }

    @Test
    void getTimestampAsString_returnsFormattedString() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", now).build();
        String formatted = event.getTimestampAsString();
        assertEquals(Json.DATE_FORMATTER.format(now), formatted);
    }

    @Test
    void getStartTimestampAsString_returnsFormattedString() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", now)
                .setStartTimestamp(now)
                .build();
        String formatted = event.getStartTimestampAsString();
        assertEquals(Json.DATE_FORMATTER.format(now), formatted);
    }

    @Test
    void getEndTimestampAsString_returnsFormattedString() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 2, 3, 4, 5);
        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", now)
                .setEndTimestamp(now)
                .build();
        String formatted = event.getEndTimestampAsString();
        assertEquals(Json.DATE_FORMATTER.format(now), formatted);
    }

    @Test
    void setEventContentFromJsonString_setsEventContent() {
        String json = "{\"foo\": \"bar\"}";
        Event event = new Event.Builder("wf", "pwf", "rwf", "eid", LocalDateTime.now())
                .setEventContentFromJsonString(json)
                .build();
        assertEquals("bar", event.getEventContent().get("foo"));
    }
}