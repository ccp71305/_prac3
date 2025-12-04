package com.inttra.mercury.sso.oauth.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.security.Encryptor;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.oauth.common.OAuthUtils;
import com.inttra.mercury.sso.oauth.model.OAuthClientInfo;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.oauth.model.ReferrerRequest;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.util.JsonSupport;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.ParseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class OAuthMetadataService {

    private OAuthMetadataDao oAuthMetadataDao;
    private HostEvaluationService hostEvaluationService;
    private Encryptor encryptor;

    @Inject
    public OAuthMetadataService(OAuthMetadataDao oAuthMetadataDao, HostEvaluationService hostEvaluationService, Encryptor encryptor) {
        this.oAuthMetadataDao = oAuthMetadataDao;
        this.hostEvaluationService = hostEvaluationService;
        this.encryptor = encryptor;
    }

    public OAuthMetadata createOrUpdateStaticMetadata(InttraPrincipal loggedInUser, String oidcMetadata, String metadataType) {
        log.info("create static metadata");
        JSONObject metadata = validateOIDCMetadata(oidcMetadata);
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        OAuthMetadata oAuthMetadataFromRequest = OAuthMetadata.builder()
                .metadataType(oAuthMetadataType)
                .id(getMetadataId(metadata, oAuthMetadataType))
                .build();

        // Get Metadata from DB.
        OAuthMetadata oAuthMetadataFromDB = oAuthMetadataDao.findById(
                oAuthMetadataFromRequest.getId(), 
                oAuthMetadataFromRequest.getMetadataType()).orElse(null);

        oAuthMetadataFromRequest.setOidcMetadata(metadata);
        // Update existing entry
        if(oAuthMetadataFromDB != null) {
            oAuthMetadataFromRequest.setActiveFlag(oAuthMetadataFromDB.getActiveFlag());
            oAuthMetadataFromRequest.setAudit(oAuthMetadataFromDB.getAudit());
            oAuthMetadataFromRequest.getAudit().updateLastModified(loggedInUser);
            oAuthMetadataFromRequest.setReferrerHostList(oAuthMetadataFromDB.getReferrerHostList());
            oAuthMetadataFromRequest.setIsDynamic(oAuthMetadataFromDB.getIsDynamic());
            oAuthMetadataFromRequest.setClientInfo(oAuthMetadataFromDB.getClientInfo());
        }
        else {
            oAuthMetadataFromRequest.setAudit(new Audit(loggedInUser));
            oAuthMetadataFromRequest.setActiveFlag(true);
            oAuthMetadataFromRequest.setIsDynamic(false);
        }

        if(oAuthMetadataFromRequest.getClientInfo() == null) {
            oAuthMetadataFromRequest.setClientInfo(new OAuthClientInfo());
        }
        return oAuthMetadataDao.save(oAuthMetadataFromRequest);
    }

    public OAuthMetadata createOrUpdateDynamicMetadataForProvider(InttraPrincipal loggedInUser, String issuerPayload) {
        log.info("create dynamic metadata");

        if(Strings.isNullOrEmpty(issuerPayload)) {
            throw new IllegalArgumentException("IssuerPayload cannot be blank");
        }

        OAuthMetadata oAuthMetadataFromRequest = OAuthMetadata.builder()
                .metadataType(OAuthMetadataType.PROVIDER)
                .id(getIssuer(issuerPayload))
                .build();

        // Get Metadata from DB.
        OAuthMetadata oAuthMetadataFromDB = oAuthMetadataDao.findById(
                oAuthMetadataFromRequest.getId(), 
                oAuthMetadataFromRequest.getMetadataType()).orElse(null);

        // New entry
        if(oAuthMetadataFromDB != null) {
            oAuthMetadataFromRequest.setActiveFlag(oAuthMetadataFromDB.getActiveFlag());
            oAuthMetadataFromRequest.setAudit(oAuthMetadataFromDB.getAudit());
            oAuthMetadataFromRequest.getAudit().updateLastModified(loggedInUser);
            oAuthMetadataFromRequest.setReferrerHostList(oAuthMetadataFromDB.getReferrerHostList());
            oAuthMetadataFromRequest.setIsDynamic(oAuthMetadataFromDB.getIsDynamic());
            oAuthMetadataFromRequest.setClientInfo(oAuthMetadataFromDB.getClientInfo());
        }
        else {
            oAuthMetadataFromRequest.setAudit(new Audit(loggedInUser));
            oAuthMetadataFromRequest.setActiveFlag(true);
            oAuthMetadataFromRequest.setIsDynamic(true);
        }
        return oAuthMetadataDao.save(oAuthMetadataFromRequest);
    }

    private String getIssuer(String issuerPayload) {
        try {
            JSONObject jsonObject = OAuthUtils.getJsonParser().parse(issuerPayload, JSONObject.class);
            if(jsonObject != null && jsonObject.containsKey("issuer") && !Strings.isNullOrEmpty(jsonObject.getAsString("issuer"))) {
                return jsonObject.getAsString("issuer");
            }
            throw new IllegalArgumentException("Invalid issuerPayload received: "+ issuerPayload    );
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid issuerPayload received: "+ issuerPayload, e);
        }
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
            log.error("Error while parsing OAUTH metadata", e);
            throw new IllegalArgumentException("Invalid OIDC Metadata", e);
        }
    }

    private String getMetadataId(JSONObject metadata, OAuthMetadataType metadataType) {
        return metadataType == OAuthMetadataType.PROVIDER ? OAuthUtils.parseOIDCProviderMetadata(metadata).getIssuer().getValue() :
                OAuthUtils.parseOIDCClientInformation(metadata).getID().getValue();
    }

    public OAuthMetadata get(String id, String metadataType) {
        if(Strings.isNullOrEmpty(id)) {
            throw new IllegalArgumentException("Id cannot be blank");
        }
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        return get(OAuthMetadata.builder().id(id).metadataType(oAuthMetadataType).build());
    }

    private OAuthMetadata get(OAuthMetadata oAuthMetadata) {
        return oAuthMetadataDao.findById(oAuthMetadata.getId(), oAuthMetadata.getMetadataType())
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

    public OAuthMetadata addOrUpdateAuthenticationProviderName(InttraPrincipal loggedInUser, ProviderUpdateRequest providerUpdateRequest) {

        if(providerUpdateRequest == null || Strings.isNullOrEmpty(providerUpdateRequest.getProviderName())) {
            throw new IllegalArgumentException("Provider Name cannot be empty");
        }

        if(providerUpdateRequest == null || providerUpdateRequest.getMetadataType() == null) {
            throw new IllegalArgumentException("MetaDataType cannot be null");
        }

        // Validate if Authentication provider name already exists.
        Optional<OAuthMetadata> oAuthMetadataByProviderName = oAuthMetadataDao.findByAuthenticationProviderName(providerUpdateRequest.getProviderName());
        if(oAuthMetadataByProviderName.isPresent()) {
            throw new BadRequestException(String.format("Provider Name %s is already user with Id %s.",
                    providerUpdateRequest.getProviderName(),
                    oAuthMetadataByProviderName.get().getId()));
        }

        /*
         Fetch metadata from DB and update values
         */
        OAuthMetadata oAuthMetadata = get(OAuthMetadata.builder().id(providerUpdateRequest.getId())
                .metadataType(providerUpdateRequest.getMetadataType()).build());
        if(!OAuthMetadataType.PROVIDER.name().equalsIgnoreCase(oAuthMetadata.getMetadataType())) {
            throw new ForbiddenException("Provide name update is only allowed for Provider metadata.");
        }

        return update(loggedInUser, OAuthMetadata.builder()
                .id(providerUpdateRequest.getId())
                .metadataType(providerUpdateRequest.getMetadataType())
                .authenticationProviderName(providerUpdateRequest.getProviderName())
                .build());
    }

    public List<String> fetchAllAuthenticationProviderNames() {
        return oAuthMetadataDao.findAll().stream()
                .filter(Objects::nonNull)
                .map(OAuthMetadata::getAuthenticationProviderName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    public OAuthMetadata addClientInfo(InttraPrincipal loggedInUser, OAuthClientInfo clientInfo, String id, String metadataType) {
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        if(!OAuthMetadataType.PROVIDER.equals(oAuthMetadataType)) {
            throw new IllegalArgumentException("ClientInfo can only be added to Provider Metadata type.");
        }
        clientInfo.setClientSecret(encryptor.encrypt(clientInfo.getClientSecret()));
        OAuthMetadata oAuthMetadataToUpdate = OAuthMetadata.builder()
                .id(id)
                .metadataType(oAuthMetadataType)
                .clientInfo(clientInfo)
                .build();
        return update(loggedInUser, oAuthMetadataToUpdate);
    }

    public OAuthClientInfo getClientInfo(String id, String metadataType) {
        return decryptClientInfo(get(id, metadataType));
    }

    private OAuthClientInfo decryptClientInfo(OAuthMetadata oAuthMetadata) {
        if(oAuthMetadata.getClientInfo() != null) {
            OAuthClientInfo copyObject = JsonSupport.deepCopy(oAuthMetadata.getClientInfo());
            copyObject.setClientSecret(encryptor.decrypt(copyObject.getClientSecret()));
            return copyObject;
        }
        return null;
    }

    public OAuthClientInfo decryptClientInfo(OAuthClientInfo oAuthClientInfo) {
        if(oAuthClientInfo != null) {
            OAuthClientInfo copyObject = JsonSupport.deepCopy(oAuthClientInfo);
            copyObject.setClientSecret(encryptor.decrypt(copyObject.getClientSecret()));
            return copyObject;
        }
        return null;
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

    public Optional<OAuthMetadata> getAuthorizationProviderMetadataForHost(String hostName) {
        return getMetadataForHost(hostName, OAuthMetadataType.PROVIDER);
    }

    public Optional<OAuthMetadata> getAuthorizationProviderMetadata(String providerId) {
        return oAuthMetadataDao.findById(providerId, OAuthMetadataType.PROVIDER.name());
    }

    private Optional<OAuthMetadata> getMetadataForHost(String hostName, OAuthMetadataType oAuthMetadataType) {
        String id = hostEvaluationService.getIdForHost(hostName);
        return Strings.isNullOrEmpty(id) ? Optional.empty() :
                oAuthMetadataDao.findById(id, oAuthMetadataType.name());
    }

    /**
     * Deletes OAuth metadata by id and type.
     * @param loggedInUser the user performing the delete operation
     * @param id the metadata id
     * @param metadataType the metadata type
     */
    public void deleteMetadata(InttraPrincipal loggedInUser, String id, String metadataType) {
        if(Strings.isNullOrEmpty(id) || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Id cannot be blank");
        }
        OAuthMetadataType oAuthMetadataType = validateMetadataType(metadataType);
        OAuthMetadata oAuthMetadata = get(OAuthMetadata.builder()
                .id(id)
                .metadataType(oAuthMetadataType)
                .build());
        log.info("Deleting OAuth metadata with id={}, metadataType={} by user={}", 
                id, metadataType, loggedInUser.getName());
        oAuthMetadataDao.delete(oAuthMetadata);
    }
}
