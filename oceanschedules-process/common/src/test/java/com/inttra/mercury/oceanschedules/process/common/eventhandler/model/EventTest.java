package com.inttra.mercury.oceanschedules.process.common.eventhandler.model;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import mockit.Deencapsulation;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;


public class EventTest {

    /**
     * Test new instance of Event.Builder
     */
    @Test
    public void testBuilderNewInstance() {
        String fieldName = "eventId";
        String fieldValue = "eventId";
        String fieldValue2 = "eventId2";

        Event.Builder eventBuilder = new Event.Builder();
        assertNull(Deencapsulation.getField(eventBuilder, fieldName));

        eventBuilder = new Event.Builder().setEventId(fieldValue);
        assertEquals(fieldValue, Deencapsulation.getField(eventBuilder, fieldName));

        Event event = new Event.Builder().setEventId(fieldValue2).build();
        eventBuilder = new Event.Builder(event);
        assertEquals(fieldValue2, Deencapsulation.getField(eventBuilder, fieldName));
    }

    /**
     * Test Builder setters
     */
    @Test
    public void testBuilderSetValues() {
        String stringValue = "test-value";
        LocalDateTime localDateTimeValue = LocalDateTime.now();
        Map<String, Object> mapStringObjectValue = new HashMap<>();
        mapStringObjectValue.put(stringValue, localDateTimeValue);
        Map<String, String> mapStringStringValue = new HashMap<>();
        mapStringStringValue.put(stringValue, stringValue);


        Event.Builder eventBuilder = new Event.Builder();
        eventBuilder.setEventId(stringValue);
        eventBuilder.setTimestamp(localDateTimeValue);
        eventBuilder.setRunId(stringValue);
        eventBuilder.setRunTag(stringValue);
        eventBuilder.setCategory(stringValue);
        eventBuilder.setComponent(stringValue);
        eventBuilder.setWorkflowId(stringValue);
        eventBuilder.setParentWorkflowId(stringValue);
        eventBuilder.setRootWorkflowId(stringValue);
        eventBuilder.setType(stringValue);
        eventBuilder.setStatus(stringValue);
        eventBuilder.setStartTimestamp(localDateTimeValue);
        eventBuilder.setEndTimestamp(localDateTimeValue);
        eventBuilder.setEventContentFromJsonString(ObjectMapperUtil.toJsonString(mapStringStringValue));
        eventBuilder.setEventContent(mapStringObjectValue);
        eventBuilder.setTokens(mapStringStringValue);

        assertEquals(stringValue, Deencapsulation.getField(eventBuilder, "type"));
        assertEquals(localDateTimeValue, Deencapsulation.getField(eventBuilder, "startTimestamp"));

    }

    /**
     * Test Builder build event
     */
    @Test
    public void testBuilderBuildEvent() {
        String stringValue = "test-value";
        LocalDateTime localDateTimeValue = LocalDateTime.now();
        Event event = createEvent(stringValue, localDateTimeValue);

        assertEquals(stringValue, Deencapsulation.getField(event, "type"));
        assertEquals(localDateTimeValue, Deencapsulation.getField(event, "startTimestamp"));
    }

    /**
     * Test conversion of Event object to JSON string
     */
    @Test
    public void toJsonString() {
        String stringValue = "test-value";
        LocalDateTime localDateTimeValue = LocalDateTime.parse("2018-05-30 08:36:19.91", ObjectMapperUtil.DATE_TIME_WITH_MILLISEC_FORMATTER);
        Event event = createEvent(stringValue, localDateTimeValue);
        String expectedValue = "{\"eventId\":\"test-value\",\"runId\":\"test-value\",\"runTag\":\"test-value\",\"category\":\"test-value\",\"component\":\"test-value\",\"timestamp\":\"2018-05-30 08:36:19.91\",\"workflowId\":\"test-value\",\"parentWorkflowId\":\"test-value\",\"rootWorkflowId\":\"test-value\",\"startTimestamp\":\"2018-05-30 08:36:19.91\",\"endTimestamp\":\"2018-05-30 08:36:19.91\",\"type\":\"test-value\",\"status\":\"test-value\",\"eventContent\":{\"test-value\":\"2018-05-30T08:36:19.91\"},\"tokens\":{\"test-value\":\"test-value\"}}";
        String result = event.toJsonString();
        assertEquals(expectedValue, result);
    }

    /**
     * Test converting from JSON to object
     */
    @Test
    public void parseJson() {
        LocalDateTime localDateTimeValue = LocalDateTime.parse("2018-05-30 08:36:19.91", ObjectMapperUtil.DATE_TIME_WITH_MILLISEC_FORMATTER);
        String expectedValue = "{\"eventId\":\"test-value\",\"runId\":\"test-value\",\"runTag\":\"test-value\",\"category\":\"test-value\",\"component\":\"test-value\",\"timestamp\":\"2018-05-30 08:36:19.91\",\"workflowId\":\"test-value\",\"parentWorkflowId\":\"test-value\",\"rootWorkflowId\":\"test-value\",\"startTimestamp\":\"2018-05-30 08:36:19.91\",\"endTimestamp\":\"2018-05-30 08:36:19.91\",\"type\":\"test-value\",\"status\":\"test-value\",\"eventContent\":{\"test-value\":\"2018-05-30T08:36:19.91\"},\"tokens\":{\"test-value\":\"test-value\"}}";
        Event event = Event.parseJson(expectedValue);
        assertEquals(localDateTimeValue, Deencapsulation.getField(event, "startTimestamp"));
    }

    /**
     * Test timestamp as string conversion
     */
    @Test
    public void getTimestampAsString() {
        String expectedLocalTimeValue = "2018-05-30 08:36:19.91";
        LocalDateTime localDateTimeValue = LocalDateTime.parse(expectedLocalTimeValue, ObjectMapperUtil.DATE_TIME_WITH_MILLISEC_FORMATTER);
        String stringValue = "some value";
        Event event = createEvent(stringValue, localDateTimeValue);
        assertEquals(expectedLocalTimeValue, event.getTimestampAsString());
    }

    /**
     * Test start timestamp as string
     */
    @Test
    public void getStartTimestampAsString() {
        String expectedLocalTimeValue = "2018-06-30 08:36:19.91";
        LocalDateTime localDateTimeValue = LocalDateTime.parse(expectedLocalTimeValue, ObjectMapperUtil.DATE_TIME_WITH_MILLISEC_FORMATTER);
        String stringValue = "some value";
        Event event = createEvent(stringValue, localDateTimeValue);
        assertEquals(expectedLocalTimeValue, event.getStartTimestampAsString());
    }

    /**
     * Test end timestamp as string
     */
    @Test
    public void getEndTimestampAsString() {
        String expectedLocalTimeValue = "2018-04-30 08:36:19.91";
        LocalDateTime localDateTimeValue = LocalDateTime.parse(expectedLocalTimeValue, ObjectMapperUtil.DATE_TIME_WITH_MILLISEC_FORMATTER);
        String stringValue = "some value";
        Event event = createEvent(stringValue, localDateTimeValue);
        assertEquals(expectedLocalTimeValue, event.getEndTimestampAsString());
    }

    private Event createEvent(String stringValue,
                              LocalDateTime localDateTimeValue) {
        Map<String, Object> mapStringObjectValue = new HashMap<>();
        mapStringObjectValue.put(stringValue, localDateTimeValue);
        Map<String, String> mapStringStringValue = new HashMap<>();
        mapStringStringValue.put(stringValue, stringValue);

        Event.Builder eventBuilder = new Event.Builder()
                .setEventId(stringValue)
                .setTimestamp(localDateTimeValue)
                .setRunId(stringValue)
                .setRunTag(stringValue)
                .setCategory(stringValue)
                .setComponent(stringValue)
                .setWorkflowId(stringValue)
                .setParentWorkflowId(stringValue)
                .setRootWorkflowId(stringValue)
                .setType(stringValue)
                .setStatus(stringValue)
                .setStartTimestamp(localDateTimeValue)
                .setEndTimestamp(localDateTimeValue)
                .setEventContentFromJsonString(ObjectMapperUtil.toJsonString(mapStringStringValue))
                .setEventContent(mapStringObjectValue)
                .setTokens(mapStringStringValue);
        return eventBuilder.build();

    }
}