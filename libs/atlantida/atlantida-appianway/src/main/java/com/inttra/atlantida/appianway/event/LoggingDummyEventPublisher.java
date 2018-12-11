package com.inttra.atlantida.appianway.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Singleton;
import com.inttra.atlantida.appianway.event.Event;
import com.inttra.atlantida.appianway.event.EventPublisher;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class LoggingDummyEventPublisher implements EventPublisher {

    private final static ObjectMapper JSON_MAPPER = new ObjectMapper();

    static {
        JSON_MAPPER.registerModule(new JavaTimeModule());
        JSON_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        JSON_MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        JSON_MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    private final String snsLogToFile;

    public LoggingDummyEventPublisher(String snsLogToFile) {
        this.snsLogToFile = snsLogToFile;
    }

    @Override
    public void publishEvent(List<Event> events) {
        try {
            String jsonString = JSON_MAPPER.writeValueAsString(events);
            if (jsonString == null || jsonString.isEmpty()) {
                return;
            }

            Object obj;
            if (jsonString.startsWith("[")) {
                obj = JSON_MAPPER.readValue(jsonString, List.class);
            } else {
                obj = JSON_MAPPER.readValue(jsonString, Map.class);
            }
            String logEvents = JSON_MAPPER.writeValueAsString(obj);
            log.info("SNSPublisher: {}", logEvents);

            appendToFile(logEvents);
        } catch (IOException e) {
            log.error("Unable serialize an object.", e);
        }
    }

    private void appendToFile(String logEvents) throws IOException {
        File file = new File(snsLogToFile);
        boolean isEmpty = !file.exists() || file.length() == 0;
        try (FileWriter fr = new FileWriter(file, true)) {
            fr.write(isEmpty ? "" : ",\n");
            fr.write(logEvents);
        } catch (Exception ex) {
            log.error("Error appending file", ex);
        }
    }
}
