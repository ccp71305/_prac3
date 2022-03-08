package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.LocationAliasInttraRepository;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.inject.Inject;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
public class LocationAliasInttraService {

    public static final String ALIAS_EXISTS_MSG = "Location Alias already exists for the given company id, owner id and the alias name";
    public static final String ALIAS_NOT_FOUND = "Location Alias not found for the given id";
    public static final String ENTITY_ID_NOT_EXIST = "Entity id not available for given alias";
    public static final String LEGACY_ENTITY_ID_NOT_EXIST = "Entity id not available for given alias in legacy system, " +
                                                            "Please create location in legacy system and try again.";

    private final GeographyDao geographyRepository;
    private final LocationAliasInttraRepository aliasRepository;

    @Inject
    public LocationAliasInttraService(GeographyDao geographyRepository, LocationAliasInttraRepository aliasRepository) {
        this.aliasRepository = aliasRepository;
        this.geographyRepository = geographyRepository;
    }

    @Transactional
    public Optional<InttraLocationAlias> create(LocationAlias alias, BigDecimal userId) {

        Long ownerEntityId = getOwnerId(alias.getOwnerId());
        Integer entityId = getEntityId(alias.getRefId());

        boolean isExist = aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                                        BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                                        BigDecimal.valueOf(entityId),
                                                        alias.getAlias());
        Optional<InttraLocationAlias> savedAlias;

        if (isExist) {
            log.error(ALIAS_EXISTS_MSG);
            throw new WebApplicationException(ALIAS_EXISTS_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraLocationAlias inttraAlias = InttraLocationAlias.builder()
                    .alias(alias.getAlias())
                    .deleted(BigDecimal.valueOf(0))
                    .modifiedByUserId(userId)
                    .build();
            InttraLocationAliasEntity inttraAliasEntity = InttraLocationAliasEntity.builder()
                    .ownerEntityId(BigDecimal.valueOf(ownerEntityId))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()))
                    .entityId(BigDecimal.valueOf(entityId))
                    .createdByUserId(userId)
                    .modifiedByUserId(userId)
                    .build();

            if (alias.isPrime()) {
                // if userOutbound = true add alias entity considering preferred alias
                savedAlias = addPreferredAlias(inttraAliasEntity, inttraAlias);
            } else {
                // if userOutbound = false
                savedAlias = addAlias(inttraAliasEntity, inttraAlias);
            }
        }

        return savedAlias;
    }


    public Long getOwnerId(int id) {
        Long ownerId = aliasRepository.getInttraCompanyId(id);
        if (ownerId != null) {
            return ownerId;
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.BAD_REQUEST);
    }


    public Integer getEntityId(int refId) {
        Optional<Geography> geography = geographyRepository.getById(refId);
        if (geography.isPresent()) {
            Integer entityId = aliasRepository.getEntityId(geography.get().getUnLocode());
            if (entityId != null && entityId != 0) {
                return entityId;
            }
            log.error(LEGACY_ENTITY_ID_NOT_EXIST);
            throw new WebApplicationException(LEGACY_ENTITY_ID_NOT_EXIST, Response.Status.NOT_FOUND);
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.NOT_FOUND);
    }


    @Transactional
    public Optional<InttraLocationAlias> addPreferredAlias(InttraLocationAliasEntity inttraAliasEntity,
                                                           InttraLocationAlias inttraAlias) {

        Optional<InttraLocationAlias> savedAlias;
        InttraLocationAliasEntity preferredAliasEntity = aliasRepository.getAliasEntity(
                LocationAliasType.Geography.getCode(),
                inttraAliasEntity.getOwnerEntityId(),
                inttraAliasEntity.getOwnerEntityTypeId(),
                inttraAliasEntity.getEntityId());

        if (preferredAliasEntity == null) {
            // when PAE == null
            savedAlias = createPreferredAlias(inttraAliasEntity, inttraAlias);
        } else {

            if (preferredAliasEntity.getPreferredAliasId() != null) {

                InttraLocationAlias preferredAlias = aliasRepository.getAliasById(
                        preferredAliasEntity.getPreferredAliasId());
                InttraLocationAliasEntity preferredUIAliasEntity = aliasRepository.getUIAliasEntity(
                        LocationAliasType.GeographyUIAlias.getCode(),
                        inttraAliasEntity.getOwnerEntityId(), inttraAliasEntity.getOwnerEntityTypeId(),
                        inttraAliasEntity.getEntityId());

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
    public Optional<InttraLocationAlias> createPreferredAlias(InttraLocationAliasEntity inttraAliasEntity,
                                                              InttraLocationAlias inttraAlias) {
        /*
         * 1. create PAE
         * 2. create PA -> PAE
         * 3. update PAE -> PA id
         * */
        inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.Geography.getCode()));
        Optional<InttraLocationAliasEntity> preferredAliasEntity = aliasRepository.createAliasEntity(inttraAliasEntity);

        if (preferredAliasEntity.isPresent()) {
            inttraAlias.setAliasEntityId(preferredAliasEntity.get().getAliasEntityId());
            Optional<InttraLocationAlias> savedAlias = aliasRepository.createAlias(inttraAlias);

            if (savedAlias.isPresent()) {
                preferredAliasEntity.get().setPreferredAliasId(savedAlias.get().getAliasId());
                aliasRepository.updateAliasEntity(preferredAliasEntity.get());

                return savedAlias;
            }
        }
        return null;
    }

    @Transactional
    public Optional<InttraLocationAlias> createPreferredUIAlias(InttraLocationAliasEntity preferredAliasEntity,
                                                                InttraLocationAlias preferredAlias,
                                                                InttraLocationAliasEntity inttraAliasEntity,
                                                                InttraLocationAlias inttraAlias) {
        /*
         * 1. create PUIAE
         * 2. update PA -> PUIAE
         * 3. create NewAlias -> PAE
         * 4. update PAE -> NewAlias id
         * */

        inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getCode()));
        Optional<InttraLocationAliasEntity> preferredUIAliasEntity = aliasRepository.createAliasEntity(
                inttraAliasEntity);

        return preferredUIAliasEntity.map(
                inttraParticipantAliasEntity -> updatePreferredUIAlias(inttraParticipantAliasEntity, preferredAlias,
                                                                       preferredAliasEntity, inttraAlias)).orElse(null);
    }

    @Transactional
    public Optional<InttraLocationAlias> updatePreferredUIAlias(InttraLocationAliasEntity preferredUIAliasEntity,
                                                                InttraLocationAlias preferredAlias,
                                                                InttraLocationAliasEntity preferredAliasEntity,
                                                                InttraLocationAlias inttraAlias) {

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
    public Optional<InttraLocationAlias> createAliasWithPreferredAliasEntity(
            InttraLocationAliasEntity preferredAliasEntity, InttraLocationAlias inttraAlias) {
        /*
         * 1. create NewAlias -> PAE
         * 2. update PAE -> NewAlias id
         * */
        inttraAlias.setAliasEntityId(preferredAliasEntity.getAliasEntityId());
        Optional<InttraLocationAlias> savedAlias = aliasRepository.createAlias(inttraAlias);

        if (savedAlias.isPresent()) {
            preferredAliasEntity.setPreferredAliasId(savedAlias.get().getAliasId());
            aliasRepository.updateAliasEntity(preferredAliasEntity);
            return savedAlias;
        }

        return null;
    }

    @Transactional
    public Optional<InttraLocationAlias> addAlias(InttraLocationAliasEntity inttraAliasEntity,
                                                  InttraLocationAlias inttraAlias) {
        /*
         * if userOutbound = false
         * get PUIAE
         * if PUIAE == null
         *   1. create PUIAE
         *   2. create NewAlias -> PUIAE
         * else
         *   1. create NewAlias -> PUIAE
         * */
        Optional<InttraLocationAlias> savedAlias;
        InttraLocationAliasEntity preferredUIAliasEntity = aliasRepository.getUIAliasEntity(
                LocationAliasType.GeographyUIAlias.getCode(),
                inttraAliasEntity.getOwnerEntityId(), inttraAliasEntity.getOwnerEntityTypeId(),
                inttraAliasEntity.getEntityId());

        if (preferredUIAliasEntity == null) {
            inttraAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getCode()));
            preferredUIAliasEntity = aliasRepository.createAliasEntity(inttraAliasEntity).get();
        }

        inttraAlias.setAliasEntityId(preferredUIAliasEntity.getAliasEntityId());
        savedAlias = aliasRepository.createAlias(inttraAlias);

        return savedAlias;
    }


    @Transactional
    public Optional<InttraLocationAlias> update(LocationAlias oldAlias, LocationAlias changedAlias, BigDecimal userId) {

        Long ownerEntityId = getOwnerId(oldAlias.getOwnerId());
        Integer entityId = getEntityId(oldAlias.getRefId());

        InttraLocationAlias existingAlias = aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId));

        if (existingAlias != null) {
            existingAlias.setAlias(changedAlias.getAlias());
            existingAlias.setModifiedByUserId(userId);

            return aliasRepository.updateAlias(existingAlias);
        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }

    @Transactional
    public void delete(LocationAlias oldAlias, BigDecimal userId) {

        Long ownerEntityId = getOwnerId(oldAlias.getOwnerId());
        Integer entityId = getEntityId(oldAlias.getRefId());

        InttraLocationAlias existingAlias = aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId));

        if (existingAlias != null) {
            InttraLocationAliasEntity aliasEntity = aliasRepository.getAliasEntityById(
                    existingAlias.getAliasEntityId());
            aliasEntity.setPreferredAliasId(null);

            aliasRepository.updateAliasEntity(aliasEntity);

            existingAlias.setDeleted(new BigDecimal(1));
            existingAlias.setModifiedByUserId(userId);
            aliasRepository.updateAlias(existingAlias);

        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }
}
