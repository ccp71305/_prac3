package com.inttra.mercury.visibility.common;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.sefeed.outprocessor.processor.OutboundProcessorTest;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TestUtil {
    public static class CustomDateDeserializer extends JsonDeserializer<OffsetDateTime> {
        @Override
        public OffsetDateTime deserialize(JsonParser jsonparser, DeserializationContext context)
                throws IOException, JsonProcessingException {
            String date = jsonparser.getText();
            try {
                return OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } catch (DateTimeParseException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static ObjectMapper OBJECT_MAPPER = new ObjectMapper().registerModule(new SimpleModule() {{
        addDeserializer(OffsetDateTime.class, new CustomDateDeserializer());
    }});

    public static String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = TestUtil.class.getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }

    public static ContainerEvent loadContainerEventFromFile(String filename) throws Exception {
        String ceJson = loadResource(filename);
        if (ceJson != null) {
            return OBJECT_MAPPER.readValue(ceJson, ContainerEvent.class);
        } else {
            throw new Exception("No input found");
        }
    }

    public static List<BookingDetail> loadBookingDetails(String filename, Contract contractClassName) throws Exception {
        String inputJSON = loadResource(filename);
        if (inputJSON != null) {
            JavaTimeModule javaTimeModule = new JavaTimeModule();
            ObjectMapper objectMapper = new ObjectMapper();
            javaTimeModule.addDeserializer(
                    LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS")));
            objectMapper.registerModule(javaTimeModule);
            objectMapper.registerModule(new SimpleModule() {{
                addAbstractTypeMapping(Contract.class, contractClassName.getClass());
            }});
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            objectMapper.enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL);
            return objectMapper.readValue(inputJSON,  new TypeReference<List<BookingDetail>>(){});
        } else {
            throw new Exception("No input found");
        }
    }
}
