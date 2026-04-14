package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.dynamodb.BookingStateConverter;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.util.GZip;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AWS SDK 2.x AttributeConverter for {@link SpotRates} objects.
 * Handles JSON serialization with optional compression for large payloads.
 * <p>
 * Format: "className:jsonData" or "size|className:compressedData" for compressed data.
 * </p>
 */
public final class SpotRatesAttributeConverter implements AttributeConverter<SpotRates> {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();
    private static final long MAX_SIZE = 1024 * 300; // 300KB, Max DynamoDB item size is 400KB
    private static final Charset CHARSET_UTF8 = StandardCharsets.UTF_8;

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        mapper.registerModule(module);
        return mapper;
    }

    @Override
    public AttributeValue transformFrom(SpotRates spotRates) {
        if (spotRates == null) {
            return AttributeValue.builder().nul(true).build();
        }
        try {
            String jsonStr = OBJECT_MAPPER.writeValueAsString(spotRates);
            byte[] jsonBytes = jsonStr.getBytes(CHARSET_UTF8);

            String result;
            if (jsonBytes.length > MAX_SIZE) {
                // Compress large payloads
                byte[] compressedArr = GZip.compress(jsonBytes);
                String compressedStr = Base64.getEncoder().encodeToString(compressedArr);
                result = String.format("%s|%s:%s", jsonBytes.length, spotRates.getClass().getName(), compressedStr);
            } else {
                result = String.format("%s:%s", spotRates.getClass().getName(), jsonStr);
            }
            return AttributeValue.builder().s(result).build();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to serialize SpotRates", e);
        }
    }

    @Override
    public SpotRates transformTo(AttributeValue attributeValue) {
        if (attributeValue == null || attributeValue.nul() != null && attributeValue.nul()) {
            return null;
        }
        String s = attributeValue.s();
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            String[] parts = s.split(":", 2);
            String dataStr;
            if (parts[0].contains("|")) {
                // Compressed format: "size|className:base64CompressedData"
                byte[] compressedByteArr = Base64.getDecoder().decode(parts[1]);
                dataStr = new String(GZip.decompress(compressedByteArr), CHARSET_UTF8);
            } else {
                // Uncompressed format: "className:jsonData"
                dataStr = parts[1];
            }
            return OBJECT_MAPPER.readValue(dataStr, SpotRates.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to deserialize SpotRates: " + s, e);
        }
    }

    @Override
    public EnhancedType<SpotRates> type() {
        return EnhancedType.of(SpotRates.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
