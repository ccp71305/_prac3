package com.inttra.mercury.sso.saml.services.metadata;

import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.ParserPool;

import java.io.IOException;
import java.io.InputStream;

public class ResourceMetadataProvider extends AbstractMetadataProvider {

    private String resourcePath;

    public ResourceMetadataProvider(String resourcePath, ParserPool parserPool) {
        this.resourcePath = resourcePath;
        this.setParserPool(parserPool);

    }

    public String getEntityId() throws MetadataProviderException {
        XMLObject metaData = doGetMetadata();
        if(metaData instanceof EntityDescriptor) {
            EntityDescriptor entityDescriptor = (EntityDescriptor) metaData;
            return entityDescriptor.getEntityID();
        }
        throw new MetadataProviderException("Invalid metadata xml.");
    }

    @Override
    protected XMLObject doGetMetadata() throws MetadataProviderException {
        try {
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
                return super.unmarshallMetadata(inputStream);
            }
        } catch (UnmarshallingException | IOException e) {
            throw new MetadataProviderException(e);
        }
    }
}
