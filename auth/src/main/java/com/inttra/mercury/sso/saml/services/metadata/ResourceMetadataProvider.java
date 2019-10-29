package com.inttra.mercury.sso.saml.services.metadata;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.parse.ParserPool;

import java.io.InputStream;
import java.nio.charset.Charset;

@Slf4j
public class ResourceMetadataProvider extends AbstractMetadataProvider {

    private String resourcePath;
    private EntityDescriptor entityDescriptor;
    private final Charset CHARSET_UTF8 = Charset.forName("UTF-8");

    public ResourceMetadataProvider(String resourcePath, ParserPool parserPool) {
        this.resourcePath = resourcePath;
        this.setParserPool(parserPool);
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
        try (InputStream inputStream = ResourceMetadataProvider.class.getClassLoader().getResourceAsStream(resourcePath)) {
            String content = IOUtils.toString(inputStream, CHARSET_UTF8);
            this.entityDescriptor = (EntityDescriptor) super.unmarshallMetadata(IOUtils.toInputStream(content, CHARSET_UTF8));
            return this.entityDescriptor;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
