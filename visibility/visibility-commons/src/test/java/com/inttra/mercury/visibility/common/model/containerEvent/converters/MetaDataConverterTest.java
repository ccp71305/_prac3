package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.util.JsonSupport;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class MetaDataConverterTest {

    @Test
    public void testConvert() {
        String id = UUID.randomUUID().toString();
        LocalDateTime dateTime = LocalDateTime.of(2021, 1, 1, 1, 1, 1, 0);
        MetaData metaData = createMetaData(id, dateTime);
        MetaDataConverter metaDataConverter = new MetaDataConverter();
        String json = metaDataConverter.convert(metaData);
        assertEquals(json, JsonSupport.toJsonString(metaData));
    }

    @Test
    public void testUnconvert() {
        String id = UUID.randomUUID().toString();
        LocalDateTime dateTime = LocalDateTime.of(2021, 1, 1, 1, 1, 1, 0);
        MetaData metaData = createMetaData(id, dateTime);
        MetaDataConverter metaDataConverter = new MetaDataConverter();
        String json = metaDataConverter.convert(metaData);
        MetaData result = metaDataConverter.unconvert(json);
        assertEquals(result.toString(), metaData.toString());
    }

    private MetaData createMetaData(String id, LocalDateTime localDateTime) {
        Map<String, String> projections = new HashMap<>();
        projections.put("id", id);
        return new MetaData.Builder(
                id,
                id,
                id,
                id,
                id,
                id,
                localDateTime)
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }
}