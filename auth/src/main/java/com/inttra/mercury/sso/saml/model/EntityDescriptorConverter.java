package com.inttra.mercury.sso.saml.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.inttra.mercury.sso.saml.services.metadata.MetadataHelper;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.xml.io.MarshallingException;
import org.opensaml.xml.io.UnmarshallingException;

public class EntityDescriptorConverter implements DynamoDBTypeConverter<String, EntityDescriptor> {

    /**
     * Turns an object of type T into an object of type S.
     *
     * @param object
     */
    @Override
    public String convert(EntityDescriptor object) {
        try {
            return MetadataHelper.marshallMetadata(object);
        } catch (MarshallingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Turns an object of type S into an object of type T.
     *
     * @param object
     */
    @Override
    public EntityDescriptor unconvert(String object) {
        try {
            return MetadataHelper.unmarshallMetdata(object);
        } catch (UnmarshallingException e) {
            throw new RuntimeException(e);
        }
    }
}
