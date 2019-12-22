package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.Charset;
import java.util.Base64;

public class CompressionConverter implements DynamoDBTypeConverter<String, String> {
    private static final ObjectMapper om = new ObjectMapper();
    private static final long MAX_CONTRACT_SIZE = 1024 * 300;
    private static final Charset CHARSET_ISO_8859 = Charset.forName("ISO-8859-1");
    private static final String COMPRESSED_KEYWORD = "COMPRESSED|";

    @Override
    public String unconvert(String s) {
        try {
            if (s.startsWith(COMPRESSED_KEYWORD)) {
                byte[] tmpCompressedByteArr = Base64.getDecoder().decode(s.substring(COMPRESSED_KEYWORD.length()));
                return new String(GZip.decompress(tmpCompressedByteArr), CHARSET_ISO_8859);
            } else {
                return s;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public String convert(String message) {
        try {
            byte[] messageByteArr = message.getBytes(CHARSET_ISO_8859);
            if (messageByteArr.length > MAX_CONTRACT_SIZE) {
                byte[] compressedArr = GZip.compress(messageByteArr);
                message = Base64.getEncoder().encodeToString(compressedArr);
                return String.format("%s%s", COMPRESSED_KEYWORD, message);
            }
            return message;
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}
