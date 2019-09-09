package com.inttra.mercury.sso.saml.services.idp;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.impl.EntityDescriptorImpl;

import java.util.Map;

@Slf4j
public class MetaDataProviderService {

    private Map<String, EntityDescriptorImpl> metadataProviderList;

    @Inject
    public MetaDataProviderService(Map<String, EntityDescriptorImpl> metadataProviderList) {
        this.metadataProviderList = metadataProviderList;
    }

    public EntityDescriptorImpl getMetadataProvider(String entityId) {
        return this.metadataProviderList.getOrDefault(entityId, null);
    }
}
