package com.inttra.mercury.alias.service;

import com.google.inject.Singleton;
import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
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

        boolean isExist = aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(
                InttraOwnerEntityType.Organization.getCode()), BigDecimal.valueOf(entityId), alias.getAlias());

        InttraParticipantAlias savedAlias;

        if (!isExist) {
            InttraParticipantAlias inttraParticipantAlias = InttraParticipantAlias.builder()
                    .alias(alias.getAlias())
                    .deleted(BigDecimal.valueOf(0))
                    .modifiedByUserId(userId)
                    .build();

            InttraParticipantAliasEntity inttraAliasEntity = InttraParticipantAliasEntity.builder()
                    .ownerEntityId(BigDecimal.valueOf(ownerEntityId))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                    .entityId(BigDecimal.valueOf(entityId))
                    .createdByUserId(userId)
                    .modifiedByUserId(userId)
                    .build();

            if (alias.isPrime()) {
                // if userOutbound = true add alias entity considering preferred alias
                savedAlias = addPreferredAlias(inttraAliasEntity, inttraParticipantAlias);
            } else {
                // if userOutbound = false
                savedAlias = addUIAlias(inttraAliasEntity, inttraParticipantAlias);
            }
        }
        else {
            log.error(ALIAS_EXISTS_MSG);
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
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


    private InttraParticipantAlias addPreferredAlias(InttraParticipantAliasEntity newAliasEntity,
                                                              InttraParticipantAlias newAlias) {

        InttraParticipantAlias savedAlias;
        InttraParticipantAliasEntity companyAliasEntity = aliasRepository.getAliasEntity(AliasType.Company.getEntityTypeCode(),
                                                                                           newAliasEntity.getOwnerEntityId(),
                                                                                           newAliasEntity.getOwnerEntityTypeId(),
                                                                                           newAliasEntity.getEntityId());

        if (companyAliasEntity == null) {

            // create CompanyAliasEntity
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.Company.getEntityTypeCode()));
            companyAliasEntity = aliasRepository.createAliasEntity(newAliasEntity);

            savedAlias = createAliasForAliasEntity(companyAliasEntity, newAlias);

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
                swapCompanyPreferredAliasToCompanyUIAliasEntity(companyPreferredAlias, companyUIAliasEntity);

                // create new Alias with companyAliasEntity
                savedAlias = createAliasForAliasEntity(companyAliasEntity, newAlias);


            } else {
                // when PAE != null && PAE.PAId == null
                savedAlias = createAliasForAliasEntity(companyAliasEntity, newAlias);
            }
        }

        return savedAlias;
    }


    private void swapCompanyPreferredAliasToCompanyUIAliasEntity(InttraParticipantAlias companyPreferredAlias, InttraParticipantAliasEntity companyUIAliasEntity) {

        /*
         Update companyPreferredAlias with CompanyUI Alias Entity
         */
        companyPreferredAlias.setAliasEntityId(companyUIAliasEntity.getAliasEntityId());
        aliasRepository.updateAlias(companyPreferredAlias);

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

    private InttraParticipantAlias addUIAlias(InttraParticipantAliasEntity newAliasEntity,
                                                     InttraParticipantAlias newAlias) {

        InttraParticipantAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntity(
                AliasType.CompanyUIAlias.getEntityTypeCode(), newAliasEntity.getOwnerEntityId(),
                newAliasEntity.getOwnerEntityTypeId(), newAliasEntity.getEntityId());

        if (companyUIAliasEntity == null) {
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));
            companyUIAliasEntity = aliasRepository.createAliasEntity(newAliasEntity);
        }

        return createAliasForAliasEntity(companyUIAliasEntity, newAlias);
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

            return aliasRepository.updateAlias(existingAlias);

        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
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
