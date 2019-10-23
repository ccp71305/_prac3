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
    }

    public EntityDescriptor getEntityDescriptor() throws MetadataProviderException {
        if (this.entityDescriptor == null) {
            try {
                this.entityDescriptor = (EntityDescriptor)doGetMetadata();
            } catch (Exception e) {
                throw new RuntimeException("Exception during IDP Metadata generation", e);
            }
        }
        return entityDescriptor;
    }

    public String getEntityId() throws MetadataProviderException {
        return this.getEntityDescriptor().getEntityID();
    }

    @Override
    protected XMLObject doGetMetadata() throws MetadataProviderException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            return super.unmarshallMetadata(inputStream);
        } catch (UnmarshallingException | IOException e) {
            throw new MetadataProviderException("Exception during IDP Metadata generation", e);
        }
    }
}
