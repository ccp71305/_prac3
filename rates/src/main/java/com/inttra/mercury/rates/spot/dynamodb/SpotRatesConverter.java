package com.inttra.mercury.rates.spot.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.rates.common.GZip;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

import java.nio.charset.Charset;
import java.util.Base64;

public class SpotRatesConverter implements DynamoDBTypeConverter<String, SpotRates> {

    private static final ObjectMapper om = new ObjectMapper();
    // Max Size dynamoDB can accept is 400KB.
    private static final long MAX_CONTRACT_SIZE = 1024 * 300;
    private static final Charset CHARSET_UTF8 = Charset.forName("UTF-8");
    static {
        om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);

        //TODO: Used in booking. Check with original developers to see if this is needed in Rates.
        //SimpleModule module = new SimpleModule();
        //module.addDeserializer(BookingState.class, new BookingStateConverter());
        //om.registerModule(module);
    }

    @Override
    public SpotRates unconvert(String s) {
        try {
            String[] parts = s.split(":", 2);
            Class<?> clazz;
            String dataStr;
            if (parts[0].contains("|")) {
                String[] arr = parts[0].split("\\|");
                clazz = Class.forName(arr[1]);
                byte[] tmpCompressedByteArr = Base64.getDecoder().decode(parts[1]);
                dataStr = new String(GZip.decompress(tmpCompressedByteArr), CHARSET_UTF8);
            } else {
                clazz = Class.forName(parts[0]);
                dataStr = parts[1];
            }
            return (SpotRates)om.readValue(dataStr, clazz);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public String convert(SpotRates spotRates) {
        try {
            String offersStr = om.writeValueAsString(spotRates);
            byte[] offersStrBytes = offersStr.getBytes(CHARSET_UTF8);
            if (offersStrBytes.length > MAX_CONTRACT_SIZE) {
                byte[] compressedArr = GZip.compress(offersStrBytes);
                offersStr = Base64.getEncoder().encodeToString(compressedArr);
                return String.format("%s|%s:%s", offersStrBytes.length, spotRates.getClass().getName(), offersStr);
            }
            return String.format("%s:%s", spotRates.getClass().getName(), offersStr);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}

