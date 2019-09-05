package com.inttra.mercury.sso.saml.services.idp;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.provider.MetadataProvider;

import java.util.Map;

@Slf4j
public class MetaDataProviderService {

    private Map<String, MetadataProvider> metadataProviderList;

    @Inject
    public MetaDataProviderService(Map<String, MetadataProvider> metadataProviderList) {
        this.metadataProviderList = metadataProviderList;
    }

    public MetadataProvider getMetadataProvider(String entityId) {
        return this.metadataProviderList.getOrDefault(entityId, null);
    }
}
