package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Singleton
public class ParticipantAliasInttraService {

    public static final String ALIAS_EXISTS_MSG = "Participant Alias already exists for the given company id, owner id and the alias name";
    public static final String ALIAS_NOT_FOUND = "Participant Alias not found for the given id";
    public static final String ENTITY_ID_NOT_EXIST = "Entity id not available for given alias";

    private final NetworkParticipantDao networkparticipantDao;
    private final ParticipantAliasInttraRepository aliasRepository;

    @Inject
    public ParticipantAliasInttraService(NetworkParticipantDao networkparticipantDao,
                                         ParticipantAliasInttraRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
        this.networkparticipantDao = networkparticipantDao;
    }

    @Transactional
    public InttraParticipantAlias create(Alias alias, BigDecimal userId) {
        Integer ownerEntityId = getInttraCompanyId(alias.getOwnerId());
        Integer entityId = getInttraCompanyId(alias.getRefId());

        return this.createAlias(ownerEntityId, entityId, alias, userId);
    }

    public InttraParticipantAlias createAlias(Integer ownerEntityId, Integer entityId, Alias alias, BigDecimal userId) {
        boolean isExist = aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(
                InttraOwnerEntityType.Organization.getCode()), BigDecimal.valueOf(entityId), alias.getAlias());

        InttraParticipantAlias savedAlias = null;

        if (!isExist) {
            InttraParticipantAlias newAlias = InttraParticipantAlias.builder()
                    .alias(alias.getAlias())
                    .deleted(BigDecimal.valueOf(0))
                    .modifiedByUserId(userId)
                    .build();

            InttraParticipantAliasEntity newAliasEntity = InttraParticipantAliasEntity.builder()
                    .ownerEntityId(BigDecimal.valueOf(ownerEntityId))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                    .entityId(BigDecimal.valueOf(entityId))
                    .createdByUserId(userId)
                    .modifiedByUserId(userId)
                    .build();

            InttraParticipantAliasEntity dbSavedAliasEntity = alias.isPrime() ? getOrCreatePreferredAliasEntity(newAliasEntity) : getOrCreateUIAliasEntity(newAliasEntity);
            savedAlias = createAliasForAliasEntity(dbSavedAliasEntity, newAlias);
        }
        else {
            // This is scenario where Alias update was only performed in Legacy & Not via Myadmin
            log.warn(ALIAS_EXISTS_MSG + "new AliasPayload: " + JsonSupport.toJson(alias));
        }

        return savedAlias;
    }


    private Integer getInttraCompanyId(int ownerId) {
        NetworkParticipant networkParticipant = networkparticipantDao.getNetworkParticipantById(ownerId);
        if (networkParticipant != null && networkParticipant.getInttraCompanyId() != null) {
            return networkParticipant.getInttraCompanyId();
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.BAD_REQUEST);
    }

    private InttraParticipantAliasEntity getOrCreatePreferredAliasEntity(InttraParticipantAliasEntity newAliasEntity) {

        InttraParticipantAliasEntity companyAliasEntity = aliasRepository.getAliasEntity(AliasType.Company.getEntityTypeCode(),
                                                                                           newAliasEntity.getOwnerEntityId(),
                                                                                           newAliasEntity.getOwnerEntityTypeId(),
                                                                                           newAliasEntity.getEntityId());

        if (companyAliasEntity == null) {

            // create CompanyAliasEntity
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.Company.getEntityTypeCode()));
            return aliasRepository.createAliasEntity(newAliasEntity);

        } else {
            if (companyAliasEntity.getPreferredAliasId() != null) {

                InttraParticipantAlias companyPreferredAlias = aliasRepository.getAliasById(
                        companyAliasEntity.getPreferredAliasId());
                InttraParticipantAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntity(
                        AliasType.CompanyUIAlias.getEntityTypeCode(), newAliasEntity.getOwnerEntityId(),
                        newAliasEntity.getOwnerEntityTypeId(), newAliasEntity.getEntityId());

                if (companyUIAliasEntity == null) {
                    //Create CompanyUI Alias Entity
                    newAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));
                    companyUIAliasEntity = aliasRepository.createAliasEntity(newAliasEntity);

                }

                // swap
                //Update companyPreferredAlias with CompanyUI Alias Entity
                companyPreferredAlias.setAliasEntityId(companyUIAliasEntity.getAliasEntityId());
                aliasRepository.updateAlias(companyPreferredAlias);
            }
            return companyAliasEntity;
        }
    }

    private InttraParticipantAliasEntity getOrCreateUIAliasEntity(InttraParticipantAliasEntity newAliasEntity) {

        InttraParticipantAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntity(
                AliasType.CompanyUIAlias.getEntityTypeCode(), newAliasEntity.getOwnerEntityId(),
                newAliasEntity.getOwnerEntityTypeId(), newAliasEntity.getEntityId());

        if (companyUIAliasEntity == null) {
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));
            companyUIAliasEntity = aliasRepository.createAliasEntity(newAliasEntity);
        }

        return companyUIAliasEntity;
    }

    private InttraParticipantAlias createAliasForAliasEntity(
            InttraParticipantAliasEntity aliasEntity, InttraParticipantAlias newAlias) {
        /*
         * 1. create NewAlias -> PAE
         * 2. update PAE -> NewAlias id
         * */
        newAlias.setAliasEntityId(aliasEntity.getAliasEntityId());
        InttraParticipantAlias savedAlias = aliasRepository.createAlias(newAlias);

        // Update AliasEntity 'PreferredAlias' value only for EntityType 'Company'
        if (AliasType.Company.equals(AliasType.fromEntityTypeCode(aliasEntity.getAliasTypeId().intValue()))) {
            aliasEntity.setPreferredAliasId(savedAlias.getAliasId());
            aliasRepository.updateAliasEntity(aliasEntity);
        }
        return savedAlias;
    }


    @Transactional
    public Optional<InttraParticipantAlias> update(Alias oldAlias, Alias changedAlias, BigDecimal userId) {

        Integer ownerEntityId = getInttraCompanyId(oldAlias.getOwnerId());
        Integer entityId = getInttraCompanyId(oldAlias.getRefId());

        InttraParticipantAlias existingAlias = aliasRepository.getAlias(oldAlias.getAlias(),
                                                                        BigDecimal.valueOf(ownerEntityId),
                                                                        BigDecimal.valueOf(entityId));

        if (existingAlias != null) {
            existingAlias.setAlias(changedAlias.getAlias());
            existingAlias.setModifiedByUserId(userId);

            if(!oldAlias.isPrime() && changedAlias.isPrime()) {
                InttraParticipantAliasEntity aliasEntity = createOrUpdatePreferredAliasEntity(existingAlias);
                existingAlias.setAliasEntityId(aliasEntity.getAliasEntityId());
            }

            return aliasRepository.updateAlias(existingAlias);

        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }


    private InttraParticipantAliasEntity createOrUpdatePreferredAliasEntity(InttraParticipantAlias alias) {

        InttraParticipantAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntityById(alias.getAliasEntityId());

        InttraParticipantAliasEntity companyAliasEntity = aliasRepository.getAliasEntity(AliasType.Company.getEntityTypeCode(),
                                                                                      companyUIAliasEntity.getOwnerEntityId(),
                                                                                      companyUIAliasEntity.getOwnerEntityTypeId(),
                                                                                      companyUIAliasEntity.getEntityId());
        if (companyAliasEntity == null) {
            // create CompanyAliasEntity
            InttraParticipantAliasEntity newAliasEntity = InttraParticipantAliasEntity.builder()
                    .ownerEntityId(companyUIAliasEntity.getOwnerEntityId())
                    .aliasTypeId(BigDecimal.valueOf(AliasType.Company.getEntityTypeCode()))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                    .entityId(companyUIAliasEntity.getEntityId())
                    .preferredAliasId(alias.getAliasId())
                    .createdByUserId(alias.getModifiedByUserId())
                    .modifiedByUserId(alias.getModifiedByUserId())
                    .build();
            return aliasRepository.createAliasEntity(newAliasEntity);
        } else {
            if (companyAliasEntity.getPreferredAliasId() != null) {
                InttraParticipantAlias companyPreferredAlias = aliasRepository.getAliasById(
                        companyAliasEntity.getPreferredAliasId());

                // swap
                //Update companyPreferredAlias with CompanyUI Alias Entity
                companyPreferredAlias.setAliasEntityId(companyUIAliasEntity.getAliasEntityId());
                aliasRepository.updateAlias(companyPreferredAlias);
            }
            companyAliasEntity.setPreferredAliasId(alias.getAliasId());
            companyAliasEntity = aliasRepository.updateAliasEntity(companyAliasEntity);
            return companyAliasEntity;
        }

    }


    @Transactional
    public void delete(Alias oldAlias, BigDecimal userId) {

        Integer ownerEntityId = getInttraCompanyId(oldAlias.getOwnerId());
        Integer entityId = getInttraCompanyId(oldAlias.getRefId());

        InttraParticipantAlias existingAlias = aliasRepository.getAlias(oldAlias.getAlias(),
                                                                        BigDecimal.valueOf(ownerEntityId),
                                                                        BigDecimal.valueOf(entityId));

        if (existingAlias != null) {
            InttraParticipantAliasEntity aliasEntity = aliasRepository.getAliasEntityById(
                    existingAlias.getAliasEntityId());
            aliasEntity.setPreferredAliasId(null);
            aliasRepository.updateAliasEntity(aliasEntity);

            existingAlias.setDeleted(BigDecimal.valueOf(1));
            existingAlias.setModifiedByUserId(userId);

            aliasRepository.updateAlias(existingAlias);

        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }
}
