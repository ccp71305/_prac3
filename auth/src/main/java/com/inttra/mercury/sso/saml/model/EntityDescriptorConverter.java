package com.inttra.mercury.sso.saml.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import org.opensaml.xml.util.Base64;
import java.nio.charset.Charset;

/** Encode/Decode the Metadata content to string */
public class EntityDescriptorConverter implements DynamoDBTypeConverter<String, String> {

    private static final Charset UTF_CHARSET = Charset.forName("UTF-8");

    @Override
    public String convert(String object) {
        return Base64.encodeBytes(object.getBytes(UTF_CHARSET));
    }

    @Override
    public String unconvert(String encodedString) {
        return new String(Base64.decode(encodedString), UTF_CHARSET);
    }
}
