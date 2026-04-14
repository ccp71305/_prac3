package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.GZip;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AWS SDK 2.x AttributeConverter for Contract objects.
 * Converts Contract to/from String representation in DynamoDB.
 * <p>
 * This is the SDK 2.x equivalent of the SDK 1.x ContractTypeConverter.
 * Supports compression for large contracts (> 300KB).
 * </p>
 */
public final class ContractAttributeConverter implements AttributeConverter<Contract> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final long MAX_CONTRACT_SIZE = 1024 * 300; // Max Size dynamoDB can accept is 400KB
    private static final Charset CHARSET_UTF8 = StandardCharsets.UTF_8;

    static {
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_MAPPER.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(BookingState.class, new BookingStateConverter());
        OBJECT_MAPPER.registerModule(module);
    }

    @Override
    public AttributeValue transformFrom(final Contract contract) {
        if (contract == null) {
            return AttributeValue.builder().nul(true).build();
        }
        try {
            String contractStr = OBJECT_MAPPER.writeValueAsString(contract);
            byte[] contractByteArr = contractStr.getBytes(CHARSET_UTF8);
            String result;
            if (contractByteArr.length > MAX_CONTRACT_SIZE) {
                byte[] compressedArr = GZip.compress(contractByteArr);
                contractStr = Base64.getEncoder().encodeToString(compressedArr);
                result = String.format("%s|%s:%s", contractByteArr.length, contract.getClass().getName(), contractStr);
            } else {
                result = String.format("%s:%s", contract.getClass().getName(), contractStr);
            }
            return AttributeValue.builder().s(result).build();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to convert Contract to DynamoDB attribute", e);
        }
    }

    @Override
    public Contract transformTo(final AttributeValue attributeValue) {
        if (attributeValue == null || Boolean.TRUE.equals(attributeValue.nul())) {
            return null;
        }
        String s = attributeValue.s();
        if (s == null || s.isEmpty()) {
            return null;
        }
        try {
            String[] parts = s.split(":", 2);
            Class<?> clazz;
            String dataStr;
            if (parts[0].contains("|")) {
                // data is compressed
                String[] arr = parts[0].split("\\|");
                clazz = Class.forName(arr[1]);
                byte[] tmpCompressedByteArr = Base64.getDecoder().decode(parts[1]);
                dataStr = new String(GZip.decompress(tmpCompressedByteArr), CHARSET_UTF8);
            } else {
                clazz = Class.forName(parts[0]);
                dataStr = parts[1];
            }

            if (DeclineMessage.class == clazz) {
                clazz = DeclineReplaceMessage.class;
            }

            return (Contract) OBJECT_MAPPER.readValue(dataStr, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to convert DynamoDB attribute to Contract", e);
        }
    }

    @Override
    public EnhancedType<Contract> type() {
        return EnhancedType.of(Contract.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}
