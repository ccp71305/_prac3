package com.inttra.mercury.sso.saml.services.metadata;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.persistence.SamlMetadataDao;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.saml.model.EntityDescriptorType;
import com.inttra.mercury.sso.saml.model.ProviderUpdateRequest;
import com.inttra.mercury.sso.saml.model.ReferrerRequest;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.saml2.metadata.RoleDescriptor;
import org.opensaml.xml.io.UnmarshallingException;

;
import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class MetadataService {

    private SamlMetadataDao metadataDao;
    private HostEvaluationService hostEvaluationService;

    @Inject
    public MetadataService(SamlMetadataDao metadataDao, HostEvaluationService hostEvaluationService) {
        this.metadataDao = metadataDao;
        this.hostEvaluationService = hostEvaluationService;
    }

    /**
     * Add metadataxml to DynamoDB
     * @param loggedInUser
     * @param metaDataXml
     * @param entityDescriptorType
     * @return
     */
    public SAMLMetadata createOrUpdate(InttraPrincipal loggedInUser, String metaDataXml, EntityDescriptorType entityDescriptorType) {

        EntityDescriptor entityDescriptor = validateMetadata(metaDataXml, entityDescriptorType);

        SAMLMetadata metadataFromRequest = SAMLMetadata.builder()
                .entityId(entityDescriptor.getEntityID())
                .entityDescriptor(metaDataXml)
                .entityDescriptorType(entityDescriptorType)
                .build();

        Optional<SAMLMetadata> metadataFromDB =  metadataDao.findOne(entityDescriptor.getEntityID());

        if(metadataFromDB.isPresent()) {
            SAMLMetadata dataFromDB = metadataFromDB.get();
            metadataFromRequest.setAudit(dataFromDB.getAudit());
            metadataFromRequest.getAudit().updateLastModified(loggedInUser);
            metadataFromRequest.setReferrerHostList(dataFromDB.getReferrerHostList());
            metadataFromRequest.setActiveFlag(dataFromDB.isActive());
        }
        else {
            metadataFromRequest.setAudit(new Audit(loggedInUser));
            metadataFromRequest.setActiveFlag(true);
        }

        return metadataDao.save(metadataFromRequest);
    }


    private EntityDescriptor validateMetadata(String metaDataXml, EntityDescriptorType entityDescriptorType) {
        try {
            EntityDescriptor entityDescriptor = MetadataHelper.unmarshallMetdata(metaDataXml);
            validateRoleDescriptor(entityDescriptor, entityDescriptorType.getRoleDescriptorQName());
            return entityDescriptor;
        } catch (UnmarshallingException e) {
            log.error("Error while parsing metadata: " , e);
            throw new BadRequestException("Invalid metadata", e);
        }
    }

    private void validateRoleDescriptor(EntityDescriptor entityDescriptor, QName roleDescriptorQName) {
        List<RoleDescriptor> roleDescriptorList = entityDescriptor.getRoleDescriptors(roleDescriptorQName);
        if(roleDescriptorList == null || roleDescriptorList.isEmpty()) {
            throw new IllegalArgumentException("No roledescription found of type : " + roleDescriptorQName.getLocalPart());
        }
    }


    public SAMLMetadata get(String entityId) {
        if(Strings.isNullOrEmpty(entityId)) {
            throw new IllegalArgumentException("EntityId cannot be empty");
        }
        return metadataDao.findOne(entityId)
                .orElseThrow(() -> new NotFoundException("No metadata found for entityId: " + entityId));
    }

    public List<SAMLMetadata> fetchAll() {
      return metadataDao.findAll();
    }

    public SAMLMetadata updateStatus(InttraPrincipal loggedInUser, String entityId, boolean activate) {
        SAMLMetadata metadataFromDB = get(entityId); // validate if exists

        Audit audit = metadataFromDB.getAudit();
        if(audit != null) {
            audit.updateLastModified(loggedInUser);
        }

        SAMLMetadata metadataToUpdate = SAMLMetadata.builder()
                .entityId(entityId)
                .audit(audit)
                .activeFlag(activate).build();
        metadataDao.update(metadataToUpdate);

        return get(entityId);

    }

    public SAMLMetadata addReferrer(InttraPrincipal loggedInUser, ReferrerRequest referrerRequest, boolean override) {

        if(referrerRequest.getReferrerHostList() == null || referrerRequest.getReferrerHostList().isEmpty()) {
            throw new IllegalArgumentException("At least one referrer host should be provided");
        }

        if(referrerRequest.getReferrerHostList().stream().anyMatch(referrerHost -> isEmptyString(referrerHost))) {
            throw new IllegalArgumentException("Invalid referrer host entry found. (Empty)");
        }

        SAMLMetadata samlMetadata = get(referrerRequest.getEntityId());

        List<String> referrerHostList = new ArrayList<>();

        if(samlMetadata.getReferrerHostList() == null) {
            samlMetadata.setReferrerHostList(new ArrayList<>());
        }

        if(!override) {
            referrerHostList.addAll(samlMetadata.getReferrerHostList());
        }

        referrerHostList.addAll(referrerRequest.getReferrerHostList());

        Audit audit = samlMetadata.getAudit();
        if(audit != null) {
            audit.updateLastModified(loggedInUser);
        }

        SAMLMetadata metadataToUpdate = SAMLMetadata.builder()
                .entityId(samlMetadata.getEntityId())
                .referrerHostList(referrerHostList.stream()
                        .filter(Objects::nonNull)
                        .map(String::toLowerCase)
                        .distinct().collect(Collectors.toList()))
                .audit(audit)
                .build();

        metadataDao.update(metadataToUpdate);
        return get(referrerRequest.getEntityId());
    }

    public SAMLMetadata addOrUpdateProviderName(InttraPrincipal loggedInUser, ProviderUpdateRequest providerUpdateRequest) {
        if(providerUpdateRequest == null || Strings.isNullOrEmpty(providerUpdateRequest.getProviderName())) {
            throw new IllegalArgumentException("Provider Name cannot be empty");
        }

        // Validate if IDP provider name already exists.
        Optional<SAMLMetadata> samlMetadataByIdpProviderName = metadataDao.findByIDPProviderName(providerUpdateRequest.getProviderName());
        if(samlMetadataByIdpProviderName.isPresent()) {
            throw new BadRequestException(String.format("Provider Name %s is already user with entityId %s.",
                    providerUpdateRequest.getProviderName(),
                    samlMetadataByIdpProviderName.get().getEntityId()));
        }

        /*
         Fetch metadata from DB and update values
         */
        SAMLMetadata samlMetadata = get(providerUpdateRequest.getEntityId());
        if(!EntityDescriptorType.IDP.equals(samlMetadata.getEntityDescriptorType())) {
            throw new ForbiddenException("Provide name update is only allowed for IDP metadata.");
        }

        Audit audit = samlMetadata.getAudit();
        if(audit != null) {
            audit.updateLastModified(loggedInUser);
        }

        metadataDao.update(SAMLMetadata.builder()
                        .entityId(samlMetadata.getEntityId())
                        .idpProviderName(providerUpdateRequest.getProviderName())
                        .audit(audit)
                        .build());

        return get(providerUpdateRequest.getEntityId());
    }

    public List<String> fetchAllExternalIDPProviderNames() {
        return metadataDao.findAll().stream()
                .filter(metadata -> EntityDescriptorType.IDP.equals(metadata.getEntityDescriptorType()))
                .filter(Objects::nonNull)
                .map(SAMLMetadata::getIdpProviderName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    public boolean isSamlHost(String hostUrl) {
        return hostEvaluationService.isSAMLHost(hostUrl);
    }

    private boolean isEmptyString(String str) {
        return Strings.isNullOrEmpty(str) || Strings.isNullOrEmpty(str.trim());
    }
}
