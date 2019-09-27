package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.carrierspotrates.model.maersk.Offers;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.util.GZip;

import java.nio.charset.Charset;
import java.util.Base64;

public class SpotRatesConverter implements DynamoDBTypeConverter<String, Offers> {

	private static final ObjectMapper om = new ObjectMapper();
	private static final long MAX_CONTRACT_SIZE = 1024 * 300; // Max Size dynamoDB can accept is 400KB.
    private static final Charset CHARSET_UTF8 = Charset.forName("UTF-8");
	static {
		om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		om.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);
		SimpleModule module = new SimpleModule();
		module.addDeserializer(BookingState.class, new BookingStateConverter());
		om.registerModule(module);
	}

    @Override
    public Offers unconvert(String s) {
    	try {
    		String[] parts = s.split(":", 2);
            Class<?> clazz;
            String dataStr;
    		if(parts[0].contains("|")) {
                String[] arr = parts[0].split("\\|");
                clazz = Class.forName(arr[1]);
                byte[] tmpCompressedByteArr = Base64.getDecoder().decode(parts[1]);
                dataStr = new String(GZip.decompress(tmpCompressedByteArr), CHARSET_UTF8);
            }
            else{
                clazz = Class.forName(parts[0]);
                dataStr = parts[1];
            }

				
    		return (Offers)om.readValue(dataStr, clazz);
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }

    @Override
    public String convert(Offers offers) {
    	try {
    	    String offersStr = om.writeValueAsString(offers);
    	    byte[] offersStrBytes = offersStr.getBytes(CHARSET_UTF8);
    	    if(offersStrBytes.length > MAX_CONTRACT_SIZE) {
                byte[] compressedArr = GZip.compress(offersStrBytes);
                offersStr = Base64.getEncoder().encodeToString(compressedArr);
                return String.format("%s|%s:%s", offersStrBytes.length, offers.getClass().getName(), offersStr);
            }
    		return String.format("%s:%s", offers.getClass().getName(), offersStr);
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }
}
