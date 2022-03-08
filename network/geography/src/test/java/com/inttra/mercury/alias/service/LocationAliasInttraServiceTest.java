package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.*;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

public class LocationAliasInttraServiceTest {

    private GeographyDao geographyRepository;
    private LocationAliasInttraRepository aliasRepository;
    private LocationAliasInttraService locationAliasInttraService;
    private InttraLocationAliasEntity inttraAliasEntity;
    private InttraLocationAlias inttraAlias;

    private InttraLocationAliasEntity preferredAliasEntity;
    private InttraLocationAliasEntity preferredUIAliasEntity;
    private InttraLocationAlias preferredAlias;

    @Before
    public void setUp() throws Exception {
        this.geographyRepository = mock(GeographyDao.class);
        this.aliasRepository = mock(LocationAliasInttraRepository.class);
        this.locationAliasInttraService = new LocationAliasInttraService(geographyRepository, aliasRepository);

        this.inttraAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(149861))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        this.inttraAlias = InttraLocationAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        this.preferredAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.Geography.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        this.preferredUIAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999997))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        this.preferredAlias = InttraLocationAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        when(aliasRepository.getAliasById(BigDecimal.valueOf(999999))).thenReturn(inttraAlias);
        when(aliasRepository.getAliasById(BigDecimal.valueOf(1000000))).thenReturn(preferredAlias);
        when(aliasRepository.getAliasEntityById(BigDecimal.valueOf(9999999))).thenReturn(inttraAliasEntity);

        when(aliasRepository.createAlias(inttraAlias)).thenReturn(Optional.ofNullable(inttraAlias));
        when(aliasRepository.createAliasEntity(inttraAliasEntity)).thenReturn(Optional.ofNullable(inttraAliasEntity));

    }

    @Test
    public void isAliasExist() {
        LocationAlias alias = new LocationAlias(OwnerEntityType.PARTICIPANT, 119, 265035, "AliasTest500", false, true,
                                                true,
                                                "AliasTest51 description");
        int ownerEntityId = 1000;
        BigDecimal entityId = BigDecimal.valueOf(149861);
        BigDecimal userId = BigDecimal.valueOf(1000);
        when(aliasRepository.getInttraCompanyId(119)).thenReturn(Long.valueOf(1000));
        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("INAMD").build()));
        when(aliasRepository.getEntityId("INAMD")).thenReturn(149861);
        when(aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                           BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                           entityId,
                                           alias.getAlias())).thenReturn(true);

        try {
            locationAliasInttraService.create(alias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(LocationAliasInttraService.ALIAS_EXISTS_MSG, e.getMessage());
        }

        when(aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                           BigDecimal.valueOf(InttraLocationOwnerEntityType.Organization.getCode()),
                                           entityId,
                                           alias.getAlias())).thenReturn(false);

        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("INAMD").build()));
        when(aliasRepository.getEntityId("INAMD")).thenReturn(149861);

        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(inttraAliasEntity);

        locationAliasInttraService.create(alias, userId);


        verify(aliasRepository, times(1)).getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAlias(inttraAlias);

    }

    @Test
    public void getEntityId() {

        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("INAMD").build()));
        when(aliasRepository.getEntityId("INAMD")).thenReturn(149861);

        Integer entityId = locationAliasInttraService.getEntityId(265035);
        Assert.assertNotNull(entityId);
        Assert.assertEquals(Integer.valueOf(149861), entityId);

        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("").build()));

        try {
            locationAliasInttraService.getEntityId(265035);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(LocationAliasInttraService.LEGACY_ENTITY_ID_NOT_EXIST, e.getMessage());
        }
    }

    @Test
    public void addPreferredAliasTest1() {

        /*
         * createPreferredAlias() calling
         * when PAE == null
         * 1. create PAE
         * 2. create PA -> PAE
         * 3. update PAE -> PA id
         * */
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(null);

        locationAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAliasEntity(inttraAliasEntity);
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
        verify(aliasRepository, times(1)).updateAliasEntity(inttraAliasEntity);

    }

    @Test
    public void addPreferredAlias2() {
        preferredAliasEntity.setPreferredAliasId(BigDecimal.valueOf(1000000));
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(null);

        /*
         * createPreferredUIAlias
         * when PAE != null && PAE.PAId != null && PUIAE == null
         * 1. create PUIAE
         * 2. update PA -> PUIAE
         * 3. create NewAlias -> PAE
         * 4. update PAE -> NewAlias id
         * */
        locationAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAliasEntity(inttraAliasEntity);
        verify(aliasRepository, times(1)).updateAlias(preferredAlias);
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
        verify(aliasRepository, times(1)).updateAliasEntity(preferredAliasEntity);
    }

    @Test
    public void addPreferredAlias3() {
        preferredAliasEntity.setPreferredAliasId(BigDecimal.valueOf(1000000));
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(preferredUIAliasEntity);

        /*
         * updatePreferredUIAlias
         * when PAE != null && PAE.PAId != null && PUIAE != null
         * 1. update PA -> PUIAE
         * 2. create NewAlias -> PAE
         * 3. update PAE -> NewAlias id
         * */
        locationAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).updateAlias(preferredAlias);
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
        verify(aliasRepository, times(1)).updateAliasEntity(preferredAliasEntity);
    }

    @Test
    public void addPreferredAlias4() {
        when(aliasRepository.getAliasEntity(LocationAliasType.Geography.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(preferredUIAliasEntity);

        /*
         * createAliasWithPreferredAliasEntity()
         * when PAE != null && PAE.PAId == null
         * 1. create NewAlias -> PAE
         * 2. update PAE -> NewAlias id
         * */
        locationAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(LocationAliasType.Geography.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
        verify(aliasRepository, times(1)).updateAliasEntity(preferredAliasEntity);
    }

    @Test
    public void addAliasTest1() {
        /*
         * if userOutbound = false
         * get PUIAE
         * if PUIAE == null
         *   1. create PUIAE
         *   2. create NewAlias -> PUIAE
         * else
         *   1. create NewAlias -> PUIAE
         * */

        //if PUIAE == null
        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(null);

        locationAliasInttraService.addAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAliasEntity(inttraAliasEntity);
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
    }

    @Test
    public void addAliasTest2() {
        /*
         * if userOutbound = false
         * get PUIAE
         * if PUIAE == null
         *   1. create PUIAE
         *   2. create NewAlias -> PUIAE
         * else
         *   1. create NewAlias -> PUIAE
         * */

        // if PUIAE != null
        when(aliasRepository.getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                              inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(inttraAliasEntity);

        locationAliasInttraService.addAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getUIAliasEntity(LocationAliasType.GeographyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
    }

    @Test
    public void update() {
        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, 119, 265035, "AliasTest500", true, true,
                                                   true, "AliasTest500 description");
        LocationAlias changedAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, 119, 265035, "AliasTest51", true, true,
                                                       true, "AliasTest51 description");
        InttraLocationAlias existingAlias = InttraLocationAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        InttraLocationAlias changedInttraAlias = InttraLocationAlias.builder()
                .alias("AliasTest51")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        BigDecimal userId = BigDecimal.valueOf(1000);

        int ownerEntityId = 1000;
        when(aliasRepository.getInttraCompanyId(119)).thenReturn(Long.valueOf(1000));

        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("INAMD").build()));
        when(aliasRepository.getEntityId("INAMD")).thenReturn(149861);
        Integer entityId = locationAliasInttraService.getEntityId(265035);

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            locationAliasInttraService.update(oldAlias, changedAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(LocationAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        Optional<InttraLocationAlias> updatedAlias = locationAliasInttraService.update(oldAlias, changedAlias,
                                                                                       userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        Assert.assertTrue(updatedAlias.isPresent());
        Assert.assertEquals(changedInttraAlias.getAlias(), updatedAlias.get().getAlias());
    }

    @Test
    public void delete() {
        LocationAlias oldAlias = new LocationAlias(OwnerEntityType.PARTICIPANT, 119, 265035, "AliasTest51", true, true,
                                                   true, "AliasTest51 description");
        InttraLocationAlias existingAlias = InttraLocationAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        InttraLocationAlias changedInttraAlias = InttraLocationAlias.builder()
                .alias("AliasTest51")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        InttraLocationAliasEntity existingAliasEntity = InttraLocationAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(LocationAliasType.GeographyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraLocationOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        BigDecimal userId = BigDecimal.valueOf(1000);

        int ownerEntityId = 1000;
        when(aliasRepository.getInttraCompanyId(119)).thenReturn(Long.valueOf(1000));

        when(geographyRepository.getById(265035)).thenReturn(Optional.of(Geography.builder().unLocode("INAMD").build()));
        when(aliasRepository.getEntityId("INAMD")).thenReturn(149861);
        Integer entityId = locationAliasInttraService.getEntityId(265035);

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            locationAliasInttraService.delete(oldAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(LocationAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(existingAliasEntity);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        locationAliasInttraService.delete(oldAlias, userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
    }

}
