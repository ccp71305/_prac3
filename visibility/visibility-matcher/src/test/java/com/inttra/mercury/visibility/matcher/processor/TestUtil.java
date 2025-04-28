package com.inttra.mercury.visibility.matcher.processor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import org.apache.commons.io.IOUtils;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class TestUtil {
    public static String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = TestUtil.class.getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }

    public static ContainerEvent newContainerEvent() {
        ContainerEventEnrichedProperties enrichedProperties = new ContainerEventEnrichedProperties();
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId("1");
        enrichedProperties.setCarrierNetworkParticipant(networkParticipant);

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        Reference reference = Reference.builder()
                .referenceType(ReferenceType.CarrierBookingReference)
                .referenceValue("ref")
                .build();
        containerEventSubmission.setReferences(Set.of(reference));

        ContainerEvent containerEvent = new ContainerEvent();
        containerEvent.setEnrichedProperties(enrichedProperties);
        containerEvent.setContainerEventSubmission(containerEventSubmission);

        return containerEvent;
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
