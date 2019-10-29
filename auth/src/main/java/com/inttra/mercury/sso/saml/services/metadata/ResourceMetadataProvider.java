package com.inttra.mercury.sso.saml.services.metadata;

import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.io.UnmarshallingException;
import org.opensaml.xml.parse.ParserPool;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class ResourceMetadataProvider extends AbstractMetadataProvider {

    private String resourcePath;
    private EntityDescriptor entityDescriptor;
    private XMLObject metadataXml;

    public ResourceMetadataProvider(String resourcePath, ParserPool parserPool) {
        this.resourcePath = resourcePath;
        this.setParserPool(parserPool);
        loadMetadata();
    }

    public EntityDescriptor getEntityDescriptor() {
        if (this.entityDescriptor == null) {
            try {
                this.entityDescriptor = (EntityDescriptor)doGetMetadata();
            } catch (Exception e) {
                log.error("Error while loading metadata from resource: " , e);
                throw new RuntimeException("Error during loading metadata from resourcefile: " + resourcePath, e);
            }
        }
        return entityDescriptor;
    }

    public String getEntityId() {
        return this.getEntityDescriptor().getEntityID();
    }

    @Override
    protected XMLObject doGetMetadata() {
        if(metadataXml == null) {
            loadMetadata();
        }
        return metadataXml;
    }

    private void loadMetadata() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            metadataXml = super.unmarshallMetadata(inputStream);
            log.info("Resource Metadata loaded: " + resourcePath);
        } catch (UnmarshallingException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}
