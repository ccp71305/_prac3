package com.inttra.mercury.sso.oauth.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;

import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class OAuthMetadataService {

    private OAuthMetadataDao oAuthMetadataDao;
    private HostEvaluationService hostEvaluationService;

    @Inject
    public OAuthMetadataService(OAuthMetadataDao oAuthMetadataDao, HostEvaluationService hostEvaluationService) {
        this.oAuthMetadataDao = oAuthMetadataDao;
        this.hostEvaluationService = hostEvaluationService;
    }

    public OAuthMetadata createOrUpdate(InttraPrincipal loggedInUser, String oidcMetadata, String metadataType) {
        JSONObject metadata = validateOIDCMetadata(oidcMetadata);
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        OAuthMetadata oAuthMetadataFromRequest = OAuthMetadata.builder()
                .metadataType(oAuthMetadataType)
                .id(getMetadataId(metadata, oAuthMetadataType))
                .build();

        OAuthMetadata oAuthMetadataFromDB = oAuthMetadataDao.findOne(oAuthMetadataFromRequest).get();

        oAuthMetadataFromRequest.setOidcMetadata(metadata);
        // New entry
        if(oAuthMetadataFromDB == null) {
            oAuthMetadataFromRequest.setActiveFlag(oAuthMetadataFromDB.getActiveFlag());
            oAuthMetadataFromRequest.setAudit(oAuthMetadataFromDB.getAudit());
            oAuthMetadataFromRequest.getAudit().updateLastModified(loggedInUser);
            oAuthMetadataFromRequest.setReferrerHostList(oAuthMetadataFromDB.getReferrerHostList());
        }
        else {
            oAuthMetadataFromRequest.setAudit(new Audit(loggedInUser));
            oAuthMetadataFromRequest.setActiveFlag(true);
        }
        return oAuthMetadataDao.save(oAuthMetadataFromRequest);
    }

    private JSONObject validateOIDCMetadata(String oidcMetadata) {
        try {
            JSONObject metadata = OAuthUtils.getJsonParser().parse(oidcMetadata, JSONObject.class);
            if(OAuthUtils.isClientInformation(metadata) || OAuthUtils.isProviderMetadata(metadata)) {
                return metadata;
            }
            else {
                throw new IllegalArgumentException("Invalid OIDC Metadata");
            }
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid OIDC Metadata", e);
        }
    }

    private String getMetadataId(JSONObject metadata, OAuthMetadataType metadataType) {
        return metadataType == OAuthMetadataType.PROVIDER ? OAuthUtils.parseOIDCProviderMetadata(metadata).getIssuer().getValue() :
                OAuthUtils.parseOIDCClientInformation(metadata).getID().getValue();
    }

    public OAuthMetadata get(String id, String metadataType) {
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        return get(OAuthMetadata.builder().id(id).metadataType(oAuthMetadataType).build());
    }

    private OAuthMetadata get(OAuthMetadata oAuthMetadata) {
        return oAuthMetadataDao.findOne(oAuthMetadata)
                .orElseThrow(() -> new NotFoundException(String.format("No metadata found for id: %s and metadatatype: %s", oAuthMetadata.getId(), oAuthMetadata.getMetadataType())));
    }

    public OAuthMetadata addReferrer(InttraPrincipal loggedInUser, ReferrerRequest referrerRequest, boolean override) {
        if(referrerRequest.getReferrerHostList() == null || referrerRequest.getReferrerHostList().isEmpty()) {
            throw new IllegalArgumentException("At least one referrer host should be provided");
        }

        if(referrerRequest.getReferrerHostList().stream().anyMatch(referrerHost -> OAuthUtils.isEmptyString(referrerHost))) {
            throw new IllegalArgumentException("Invalid referrer host entry found. (Empty)");
        }

        OAuthMetadata oAuthMetadataFromDB = get(OAuthMetadata.builder().id(referrerRequest.getId())
                .metadataType(referrerRequest.getMetadataType()).build());
        List<String> referrerHostList = new ArrayList<>();
        if(!override && oAuthMetadataFromDB.getReferrerHostList() != null
                && !oAuthMetadataFromDB.getReferrerHostList().isEmpty()) {
            referrerHostList.addAll(oAuthMetadataFromDB.getReferrerHostList());
        }
        referrerHostList.addAll(referrerRequest.getReferrerHostList());

        OAuthMetadata oAuthMetadataToUpdate = OAuthMetadata.builder()
                .id(referrerRequest.getId())
                .metadataType(referrerRequest.getMetadataType())
                .referrerHostList(referrerHostList.stream()
                        .filter(Objects::nonNull)
                        .map(String::toLowerCase)
                        .distinct().collect(Collectors.toList()))
                .build();
        return update(loggedInUser, oAuthMetadataToUpdate);

    }

    public OAuthMetadata updateStatus(InttraPrincipal loggedInUser, String id , String metadataType, boolean activate) {
        OAuthMetadata oAuthMetadataToUpdate = OAuthMetadata.builder()
                .id(id)
                .metadataType(validateMetadataType(metadataType))
                .activeFlag(activate)
                .build();
        return update(loggedInUser, oAuthMetadataToUpdate);
    }

    private OAuthMetadata update(InttraPrincipal loggedInUser, OAuthMetadata oAuthMetadataToUpdate) {
        OAuthMetadata metadataFromDB = get(oAuthMetadataToUpdate);
        Audit audit = metadataFromDB.getAudit();
        if(audit != null) {
            audit.updateLastModified(loggedInUser);
        }
        else {
            audit = new Audit(loggedInUser);
        }
        oAuthMetadataToUpdate.setAudit(audit);
        oAuthMetadataDao.update(oAuthMetadataToUpdate);
        return get(OAuthMetadata.builder()
                .id(oAuthMetadataToUpdate.getId())
                .metadataType(oAuthMetadataToUpdate.getMetadataType())
                .build());
    }

    private OAuthMetadataType validateMetadataType(String metadataType) {
        OAuthMetadataType oAuthMetadataType = null;
        if(!Strings.isNullOrEmpty(metadataType)) {
           oAuthMetadataType = OAuthMetadataType.valueOf(metadataType.trim().toUpperCase());
        }
        if(oAuthMetadataType != null) {
            return oAuthMetadataType;
        }
        throw new IllegalArgumentException("Invalid value for MetadataType");
    }

    public List<OAuthMetadata> fetchAll() {
        return oAuthMetadataDao.findAll();
    }

    public boolean isOAuthHost(String hostName) {
        return hostEvaluationService.isOAuthHost(hostName);
    }
}
