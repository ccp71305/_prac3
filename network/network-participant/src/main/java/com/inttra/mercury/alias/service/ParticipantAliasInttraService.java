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
    public Optional<InttraParticipantAlias> create(Alias alias, BigDecimal userId) {

        Integer ownerEntityId = getOwnerId(alias.getOwnerId());
        Integer entityId = getEntityId(alias.getRefId());

        boolean isExist = aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(
                InttraOwnerEntityType.Organization.getCode()), BigDecimal.valueOf(entityId), alias.getAlias());
        Optional<InttraParticipantAlias> savedAlias;

        if (isExist) {
            log.error(ALIAS_EXISTS_MSG);
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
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
                savedAlias = addAlias(inttraAliasEntity, inttraParticipantAlias);
            }
        }

        return savedAlias;
    }


    public Integer getOwnerId(int ownerId) {
        NetworkParticipant networkParticipant = networkparticipantDao.getNetworkParticipantById(ownerId);
        if (networkParticipant != null && networkParticipant.getInttraCompanyId() != null) {
            return networkParticipant.getInttraCompanyId();
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException("asdgfds", Response.Status.BAD_REQUEST);
    }


    public Integer getEntityId(int refId) {
        NetworkParticipant networkParticipant = networkparticipantDao.getNetworkParticipantById(refId);
        if (networkParticipant != null && networkParticipant.getInttraCompanyId() != null) {
            return networkParticipant.getInttraCompanyId();
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.BAD_REQUEST);
    }


    @Transactional
    public Optional<InttraParticipantAlias> addPreferredAlias(InttraParticipantAliasEntity inttraAliasEntity,
                                                              InttraParticipantAlias inttraAlias) {

        Optional<InttraParticipantAlias> savedAlias;
        InttraParticipantAliasEntity preferredAliasEntity = aliasRepository.getAliasEntity(AliasType.Company.getCode(),
                                                                                           inttraAliasEntity.getOwnerEntityId(),
                                                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                                                           inttraAliasEntity.getEntityId());

        if (preferredAliasEntity == null) {
            // when PAE == null
            savedAlias = createPreferredAlias(inttraAliasEntity, inttraAlias);
        } else {

            if (preferredAliasEntity.getPreferredAliasId() != null) {

                InttraParticipantAlias preferredAlias = aliasRepository.getAliasById(
                        preferredAliasEntity.getPreferredAliasId());
                InttraParticipantAliasEntity preferredUIAliasEntity = aliasRepository.getUIAliasEntity(
                        AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                        inttraAliasEntity.getOwnerEntityTypeId(), inttraAliasEntity.getEntityId());

                if (preferredUIAliasEntity == null) {
                    // when PAE != null && PAE.PAId != null && PUIAE == null
                    savedAlias = createPreferredUIAlias(preferredAliasEntity, preferredAlias, inttraAliasEntity,
                                                        inttraAlias);
                } else {
                    // when PAE != null && PAE.PAId != null && PUIAE != null
                    savedAlias = updatePreferredUIAlias(preferredUIAliasEntity, preferredAlias, preferredAliasEntity,
                                                        inttraAlias);
                }

            } else {
                // when PAE != null && PAE.PAId == null
                savedAlias = createAliasWithPreferredAliasEntity(preferredAliasEntity, inttraAlias);
            }
        }

        return savedAlias;
    }


    @Transactional
    public Optional<InttraParticipantAlias> createPreferredAlias(InttraParticipantAliasEntity inttraAliasEntity,
                                                                 InttraParticipantAlias inttraAlias) {
        /*
         * 1. create PAE
         * 2. create PA -> PAE
         * 3. update PAE -> PA id
         * */
        inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.Company.getCode()));
        Optional<InttraParticipantAliasEntity> preferredAliasEntity = aliasRepository.createAliasEntity(
                inttraAliasEntity);

        if (preferredAliasEntity.isPresent()) {
            inttraAlias.setAliasEntityId(preferredAliasEntity.get().getAliasEntityId());
            Optional<InttraParticipantAlias> savedAlias = aliasRepository.createAlias(inttraAlias);

            if (savedAlias.isPresent()) {
                preferredAliasEntity.get().setPreferredAliasId(savedAlias.get().getAliasId());
                aliasRepository.updateAliasEntity(preferredAliasEntity.get());

                return savedAlias;
            }
        }
        return null;
    }

    @Transactional
    public Optional<InttraParticipantAlias> createPreferredUIAlias(InttraParticipantAliasEntity preferredAliasEntity,
                                                                   InttraParticipantAlias preferredAlias,
                                                                   InttraParticipantAliasEntity inttraAliasEntity,
                                                                   InttraParticipantAlias inttraAlias) {
        /*
         * 1. create PUIAE
         * 2. update PA -> PUIAE
         * 3. create NewAlias -> PAE
         * 4. update PAE -> NewAlias id
         * */

        inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getCode()));
        Optional<InttraParticipantAliasEntity> preferredUIAliasEntity = aliasRepository.createAliasEntity(
                inttraAliasEntity);

        return preferredUIAliasEntity.map(
                inttraParticipantAliasEntity -> updatePreferredUIAlias(inttraParticipantAliasEntity, preferredAlias,
                                                                       preferredAliasEntity, inttraAlias)).orElse(null);

    }

    @Transactional
    public Optional<InttraParticipantAlias> updatePreferredUIAlias(InttraParticipantAliasEntity preferredUIAliasEntity,
                                                                   InttraParticipantAlias preferredAlias,
                                                                   InttraParticipantAliasEntity preferredAliasEntity,
                                                                   InttraParticipantAlias inttraAlias) {

        /*
         * 1. update PA -> PUIAE
         * 2. create NewAlias -> PAE
         * 3. update PAE -> NewAlias id
         * */

        preferredAlias.setAliasEntityId(preferredUIAliasEntity.getAliasEntityId());
        aliasRepository.updateAlias(preferredAlias);

        return createAliasWithPreferredAliasEntity(preferredAliasEntity, inttraAlias);
    }

    @Transactional
    public Optional<InttraParticipantAlias> createAliasWithPreferredAliasEntity(
            InttraParticipantAliasEntity preferredAliasEntity, InttraParticipantAlias inttraAlias) {
        /*
         * 1. create NewAlias -> PAE
         * 2. update PAE -> NewAlias id
         * */
        inttraAlias.setAliasEntityId(preferredAliasEntity.getAliasEntityId());
        Optional<InttraParticipantAlias> savedAlias = aliasRepository.createAlias(inttraAlias);

        if (savedAlias.isPresent()) {
            preferredAliasEntity.setPreferredAliasId(savedAlias.get().getAliasId());
            aliasRepository.updateAliasEntity(preferredAliasEntity);
            return savedAlias;
        }

        return null;
    }

    @Transactional
    public Optional<InttraParticipantAlias> addAlias(InttraParticipantAliasEntity inttraAliasEntity,
                                                     InttraParticipantAlias inttraAlias) {
        /*
         * if userOutbound = false
         * get PUIAE
         * if PUIAE == null
         *   1. create PUIAE
         *   2. create NewAlias -> PUIAE
         * else
         *   1. create NewAlias -> PUIAE
         * */
        InttraParticipantAliasEntity preferredUIAliasEntity = aliasRepository.getUIAliasEntity(
                AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                inttraAliasEntity.getOwnerEntityTypeId(), inttraAliasEntity.getEntityId());

        if (preferredUIAliasEntity == null) {
            inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getCode()));
            preferredUIAliasEntity = aliasRepository.createAliasEntity(inttraAliasEntity).get();
        }

        inttraAlias.setAliasEntityId(preferredUIAliasEntity.getAliasEntityId());
        return aliasRepository.createAlias(inttraAlias);
    }


    @Transactional
    public Optional<InttraParticipantAlias> update(Alias oldAlias, Alias changedAlias, BigDecimal userId) {

        Integer ownerEntityId = getOwnerId(oldAlias.getOwnerId());
        Integer entityId = getEntityId(oldAlias.getRefId());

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

        Integer ownerEntityId = getOwnerId(oldAlias.getOwnerId());
        Integer entityId = getEntityId(oldAlias.getRefId());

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
