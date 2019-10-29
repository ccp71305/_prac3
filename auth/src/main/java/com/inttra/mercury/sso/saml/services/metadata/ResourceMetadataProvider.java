package com.inttra.mercury.sso.saml.services.metadata;

import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.ParserPool;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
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
                log.info("Resource Metadata loaded: " + resourcePath);
            } catch (Exception e) {
                log.error("Error while loading metadata from resource: " , e);
                throw new RuntimeException("Error during loading metadata from resourcefile: " + resourcePath, e);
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
            throw new MetadataProviderException(e);
        }
    }
}
