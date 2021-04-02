package com.inttra.mercury.sso.saml.services.metadata;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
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

    public Set<String> getAllReferrerHosts() {
        List<SAMLMetadata> samlMetadataList = metadataDao.findAll();
        if(samlMetadataList == null || samlMetadataList.isEmpty()) {
            return Collections.emptySet();
        }

    return samlMetadataList.stream()
        .filter(Objects::nonNull)
        .filter(SAMLMetadata::isActive)
        .filter(SAMLMetadata::hasReferrerHostList)
        .map(SAMLMetadata::getReferrerHostList)
        .filter(Objects::nonNull)
        .flatMap(List::stream)
        .filter(str -> !Strings.isNullOrEmpty(str))
        .collect(Collectors.toSet());
    }
}
