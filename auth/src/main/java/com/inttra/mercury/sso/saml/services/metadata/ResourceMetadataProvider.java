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
    private EntityDescriptor entityDescriptor;

    public ResourceMetadataProvider(String resourcePath, ParserPool parserPool) {
        this.resourcePath = resourcePath;
        this.setParserPool(parserPool);
        try {
            setEntityDescriptor();
        } catch (MetadataProviderException e) {
            throw new RuntimeException(e);
        }

    }

    public EntityDescriptor getEntityDescriptor() throws MetadataProviderException {
        return entityDescriptor;
    }

    public String getEntityId() throws MetadataProviderException {
        return this.entityDescriptor.getEntityID();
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

    private void setEntityDescriptor() throws MetadataProviderException {
        if(entityDescriptor == null) {
            XMLObject metaData = doGetMetadata();
            if(metaData instanceof EntityDescriptor) {
                entityDescriptor = (EntityDescriptor) metaData;
            }
            else {
                throw new MetadataProviderException("Invalid metadata xml.");
            }
        }
    }
}
