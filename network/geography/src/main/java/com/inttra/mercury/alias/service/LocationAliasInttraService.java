package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.InttraLocationAlias;
import com.inttra.mercury.alias.model.InttraLocationAliasEntity;
import com.inttra.mercury.alias.model.InttraLocationOwnerEntityType;
import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.LocationAliasType;
import com.inttra.mercury.alias.persistence.LocationAliasInttraRepository;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.util.JsonSupport;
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
    public InttraLocationAlias create(LocationAlias alias, BigDecimal userId) {

        Long ownerEntityId = getInttraCompanyId(alias.getOwnerId());
        Integer entityId = getGeographyAreaId(alias.getRefId());

        boolean isExist = aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                                        BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                                        BigDecimal.valueOf(entityId),
                                                        alias.getAlias());
        InttraLocationAlias savedAlias =  null;

        if (!isExist) {
            InttraLocationAlias newAlias = InttraLocationAlias.builder()
                    .alias(alias.getAlias())
                    .deleted(BigDecimal.valueOf(0))
                    .modifiedByUserId(userId)
                    .build();
            InttraLocationAliasEntity newAliasEntity = InttraLocationAliasEntity.builder()
                    .ownerEntityId(BigDecimal.valueOf(ownerEntityId))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()))
                    .entityId(BigDecimal.valueOf(entityId))
                    .createdByUserId(userId)
                    .modifiedByUserId(userId)
                    .build();

            InttraLocationAliasEntity dbSavedAliasEntity = alias.isPrime() ? getOrCreatePreferredAliasEntity(newAliasEntity) : getOrCreateUIAliasEntity(newAliasEntity);
            savedAlias = createAliasForAliasEntity(dbSavedAliasEntity, newAlias);
        } else {
            // This is scenario where Alias update was only performed in Legacy & Not via Myadmin
            log.warn(ALIAS_EXISTS_MSG + "new AliasPayload: " + JsonSupport.toJson(alias));
        }

        return savedAlias;
    }


    public Long getInttraCompanyId(int id) {
        Long ownerId = aliasRepository.getInttraCompanyId(id);
        if (ownerId != null) {
            return ownerId;
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.BAD_REQUEST);
    }


    public Integer getGeographyAreaId(int refId) {
        Optional<Geography> geography = geographyRepository.getById(refId);
        if (geography.isPresent()) {
            Integer entityId = aliasRepository.getEntityId(geography.get().getUnLocode());
            if (entityId != null && entityId != 0) {
                return entityId;
            }
        }
        log.error(ENTITY_ID_NOT_EXIST);
        throw new WebApplicationException(ENTITY_ID_NOT_EXIST, Response.Status.NOT_FOUND);
    }


    private InttraLocationAliasEntity getOrCreatePreferredAliasEntity(InttraLocationAliasEntity newAliasEntity) {

        InttraLocationAliasEntity companyAliasEntity = aliasRepository.getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),
                                                                                      newAliasEntity.getOwnerEntityId(),
                                                                                      newAliasEntity.getOwnerEntityTypeId(),
                                                                                      newAliasEntity.getEntityId());

        if (companyAliasEntity == null) {
            // create CompanyAliasEntity
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.Geography.getEntityTypeCode()));
            return aliasRepository.createAliasEntity(newAliasEntity);

        } else {
            if (companyAliasEntity.getPreferredAliasId() != null) {
                InttraLocationAlias companyPreferredAlias = aliasRepository.getAliasById(
                        companyAliasEntity.getPreferredAliasId());
                InttraLocationAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntity(
                        LocationAliasType.GeographyUIAlias.getEntityTypeCode(), newAliasEntity.getOwnerEntityId(),
                        newAliasEntity.getOwnerEntityTypeId(), newAliasEntity.getEntityId());

                if (companyUIAliasEntity == null) {
                    //Create CompanyUI Alias Entity
                    newAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getEntityTypeCode()));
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


    private InttraLocationAliasEntity getOrCreateUIAliasEntity(InttraLocationAliasEntity newAliasEntity) {
        InttraLocationAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntity(
                LocationAliasType.GeographyUIAlias.getEntityTypeCode(), newAliasEntity.getOwnerEntityId(),
                newAliasEntity.getOwnerEntityTypeId(), newAliasEntity.getEntityId());

        if (companyUIAliasEntity == null) {
            newAliasEntity.setAliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getEntityTypeCode()));
            companyUIAliasEntity = aliasRepository.createAliasEntity(newAliasEntity);
        }

        return companyUIAliasEntity;
    }

    private InttraLocationAlias createAliasForAliasEntity(
            InttraLocationAliasEntity aliasEntity, InttraLocationAlias newAlias) {
        newAlias.setAliasEntityId(aliasEntity.getAliasEntityId());
        InttraLocationAlias savedAlias = aliasRepository.createAlias(newAlias);

        // Update AliasEntity 'PreferredAlias' value only for EntityType 'Company'
        if (LocationAliasType.Geography.equals(LocationAliasType.fromEntityTypeCode(aliasEntity.getAliasTypeId().intValue()))) {
            aliasEntity.setPreferredAliasId(savedAlias.getAliasId());
            aliasRepository.updateAliasEntity(aliasEntity);
        }

        return savedAlias;
    }


    @Transactional
    public InttraLocationAlias update(LocationAlias oldAlias, LocationAlias changedAlias, BigDecimal userId) {

        Long ownerEntityId = getInttraCompanyId(oldAlias.getOwnerId());
        Integer entityId = getGeographyAreaId(oldAlias.getRefId());

        InttraLocationAlias existingAlias = aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId));

        if (existingAlias != null) {
            existingAlias.setAlias(changedAlias.getAlias());
            existingAlias.setModifiedByUserId(userId);

            if(!oldAlias.isPrime() && changedAlias.isPrime()) {
                InttraLocationAliasEntity aliasEntity = createOrUpdatePreferredAliasEntity(existingAlias);
                existingAlias.setAliasEntityId(aliasEntity.getAliasEntityId());
            }
            return aliasRepository.updateAlias(existingAlias);
        } else {
            throw new WebApplicationException(ALIAS_NOT_FOUND, Response.Status.NOT_FOUND);
        }
    }


    private InttraLocationAliasEntity createOrUpdatePreferredAliasEntity(InttraLocationAlias alias) {

        InttraLocationAliasEntity companyUIAliasEntity = aliasRepository.getAliasEntityById(alias.getAliasEntityId());

        InttraLocationAliasEntity companyAliasEntity = aliasRepository.getAliasEntity(LocationAliasType.Geography.getEntityTypeCode(),
                                                                                      companyUIAliasEntity.getOwnerEntityId(),
                                                                                      companyUIAliasEntity.getOwnerEntityTypeId(),
                                                                                      companyUIAliasEntity.getEntityId());
        if (companyAliasEntity == null) {
            // create CompanyAliasEntity
            InttraLocationAliasEntity newAliasEntity = InttraLocationAliasEntity.builder()
                    .ownerEntityId(companyUIAliasEntity.getOwnerEntityId())
                    .aliasTypeId(BigDecimal.valueOf(LocationAliasType.Geography.getEntityTypeCode()))
                    .ownerEntityTypeId(BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()))
                    .entityId(companyUIAliasEntity.getEntityId())
                    .preferredAliasId(alias.getAliasId())
                    .createdByUserId(alias.getModifiedByUserId())
                    .modifiedByUserId(alias.getModifiedByUserId())
                    .build();
            return aliasRepository.createAliasEntity(newAliasEntity);
        } else {
            if (companyAliasEntity.getPreferredAliasId() != null) {
                InttraLocationAlias companyPreferredAlias = aliasRepository.getAliasById(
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
    public void delete(LocationAlias oldAlias, BigDecimal userId) {

        Long ownerEntityId = getInttraCompanyId(oldAlias.getOwnerId());
        Integer entityId = getGeographyAreaId(oldAlias.getRefId());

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
