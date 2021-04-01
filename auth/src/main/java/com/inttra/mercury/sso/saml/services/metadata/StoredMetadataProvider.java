package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.provider.AbstractMetadataProvider;
import org.opensaml.saml2.metadata.provider.MetadataProviderException;
import org.opensaml.xml.XMLObject;
import org.opensaml.xml.parse.ParserPool;

@Slf4j
public class StoredMetadataProvider extends AbstractMetadataProvider {

    private SAMLMetadata metadata;

    public StoredMetadataProvider(SAMLMetadata metadata, ParserPool parserPool) {
        this.metadata = metadata;
        this.setParserPool(parserPool);
    }


    /**
     * Gets the metadata currently held by the provider. This method should not check if the provider is initialized, if
     * the metadata is valid, etc. All of this is done by the invoker of this method.
     *
     * @return the metadata currently held by this provider or null if no metadata is available
     * @throws MetadataProviderException thrown if there is a problem retrieving the metadata
     */
    @Override
    protected XMLObject doGetMetadata() throws MetadataProviderException {
        return metadata.getEntityDescriptorObject();
    }
}
