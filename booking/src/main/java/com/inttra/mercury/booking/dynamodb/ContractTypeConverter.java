package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.github.luben.zstd.Zstd;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import java.nio.charset.Charset;
import java.util.Base64;

public class ContractTypeConverter implements DynamoDBTypeConverter<String, Contract> {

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
    public Contract unconvert(String s) {
    	try {
    		String[] parts = s.split(":", 2);
            Class<?> clazz;
            Integer dataSize;
            String dataStr;
    		if(parts[0].contains("|")) {
    		    // data is compressed.
                String[] arr = parts[0].split("\\|");
                clazz = Class.forName(arr[1]);
                dataSize = Integer.parseInt(arr[0]);
                byte[] tmpCompressedByteArr = Base64.getDecoder().decode(parts[1]);
                dataStr = new String(Zstd.decompress(tmpCompressedByteArr, dataSize), CHARSET_UTF8);
            }
            else{
                clazz = Class.forName(parts[0]);
                dataStr = parts[1];
            }


			if (DeclineMessage.class == clazz) {
				clazz = DeclineReplaceMessage.class;
			}
				
    		return (Contract)om.readValue(dataStr, clazz);
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }

    @Override
    public String convert(Contract contract) {
    	try {
    	    String contractStr = om.writeValueAsString(contract);
    	    byte[] contractByteArr = contractStr.getBytes(CHARSET_UTF8);
    	    if(contractByteArr.length > MAX_CONTRACT_SIZE) {
                byte[] compressedArr = Zstd.compress(contractByteArr);
                contractStr = Base64.getEncoder().encodeToString(compressedArr);
                return String.format("%s|%s:%s", contractByteArr.length, contract.getClass().getName(), contractStr);
            }
    		return String.format("%s:%s", contract.getClass().getName(), contractStr);
    	}
    	catch (Exception e) {
    		throw new IllegalArgumentException(e);
    	}
    }
}
