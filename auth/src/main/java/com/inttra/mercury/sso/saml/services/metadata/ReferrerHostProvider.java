package com.inttra.mercury.sso.saml.services.metadata;

import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.sso.saml.model.EntityReferrer;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class ReferrerHostProvider {

    private SamlMetadataDao metadataDao;

    @Inject
    public ReferrerHostProvider(SamlMetadataDao metadataDao){
        this.metadataDao = metadataDao;
    }

    public Set<EntityReferrer> getAllEntityReferrers() {
        List<SAMLMetadata> samlMetadataList = metadataDao.findAll();
        if(samlMetadataList == null || samlMetadataList.isEmpty()) {
            return Collections.emptySet();
        }

    return samlMetadataList.stream()
        .filter(Objects::nonNull)
        .filter(SAMLMetadata::isActive)
        .filter(SAMLMetadata::hasReferrerHostList)
        .map(SAMLMetadata::getEntityReferrer)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
    }
}
