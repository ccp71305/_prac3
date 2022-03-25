package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.*;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

public class ParticipantAliasInttraServiceTest {

    private NetworkParticipantDao networkparticipantDao;
    private ParticipantAliasInttraRepository aliasRepository;
    private ParticipantAliasInttraService participantAliasInttraService;
    private InttraParticipantAliasEntity inttraAliasEntity;
    private InttraParticipantAlias inttraAlias;

    private InttraParticipantAliasEntity preferredAliasEntity;
    private InttraParticipantAliasEntity preferredUIAliasEntity;
    private InttraParticipantAlias preferredAlias;

    @Before
    public void setUp() throws Exception {
        this.networkparticipantDao = mock(NetworkParticipantDao.class);
        this.aliasRepository = mock(ParticipantAliasInttraRepository.class);
        this.participantAliasInttraService = new ParticipantAliasInttraService(networkparticipantDao, aliasRepository);

        this.inttraAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        this.inttraAlias = InttraParticipantAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        this.preferredAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .aliasTypeId(BigDecimal.valueOf(AliasType.Company.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        this.preferredUIAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999997))
                .aliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        this.preferredAlias = InttraParticipantAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();


        when(aliasRepository.getAliasById(any(BigDecimal.class))).thenReturn(inttraAlias);
        when(aliasRepository.getAliasById(BigDecimal.valueOf(1000000))).thenReturn(preferredAlias);
        when(aliasRepository.getAliasEntityById(BigDecimal.valueOf(9999999))).thenReturn(inttraAliasEntity);

        when(aliasRepository.createAlias(inttraAlias)).thenReturn(Optional.ofNullable(inttraAlias));
        when(aliasRepository.createAliasEntity(inttraAliasEntity)).thenReturn(Optional.ofNullable(inttraAliasEntity));

    }

    @Test
    public void isAliasExist() {
        Alias alias = new Alias(OwnerEntityType.PARTICIPANT, 119, 119, "AliasTest500", false, true, true);
        int ownerEntityId = 1000;
        BigDecimal entityId = BigDecimal.valueOf(1000);
        BigDecimal userId = BigDecimal.valueOf(1000);

        NetworkParticipant np = new NetworkParticipant();
        np.setInttraCompanyId(1000);
        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);

        when(aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                           BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()),
                                           entityId,
                                           alias.getAlias())).thenReturn(true);

        try {
            participantAliasInttraService.create(alias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ALIAS_EXISTS_MSG, e.getMessage());
        }

        when(aliasRepository.isAliasExists(BigDecimal.valueOf(ownerEntityId),
                                           BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()),
                                           entityId,
                                           alias.getAlias())).thenReturn(false);

        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(inttraAliasEntity);

        participantAliasInttraService.create(alias, userId);


        verify(aliasRepository, times(1)).getUIAliasEntity(AliasType.CompanyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAlias(inttraAlias);

    }


    @Test
    public void getInttraCompanyId() {
        NetworkParticipant np = new NetworkParticipant();
        np.setInttraCompanyId(1000);
        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);

        Integer entityId = participantAliasInttraService.getInttraCompanyId(119);
        Assert.assertNotNull(entityId);
        Assert.assertEquals(np.getInttraCompanyId(), entityId);

        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(null);

        try {
            participantAliasInttraService.getInttraCompanyId(119);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ENTITY_ID_NOT_EXIST, e.getMessage());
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
        when(aliasRepository.getAliasEntity(AliasType.Company.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(null);

        participantAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(AliasType.Company.getCode(),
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
        when(aliasRepository.getAliasEntity(AliasType.Company.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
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
        //participantAliasInttraService.createPreferredUIAlias(preferredAliasEntity, preferredAlias, inttraAliasEntity, inttraAlias);
        participantAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(AliasType.Company.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).getUIAliasEntity(AliasType.CompanyUIAlias.getCode(),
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
        when(aliasRepository.getAliasEntity(AliasType.Company.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(preferredUIAliasEntity);

        /*
         * updatePreferredUIAlias
         * when PAE != null && PAE.PAId != null && PUIAE != null
         * 1. update PA -> PUIAE
         * 2. create NewAlias -> PAE
         * 3. update PAE -> NewAlias id
         * */
        participantAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(AliasType.Company.getCode(),
                                                         inttraAliasEntity.getOwnerEntityId(),
                                                         inttraAliasEntity.getOwnerEntityTypeId(),
                                                         inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).getUIAliasEntity(AliasType.CompanyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).updateAlias(preferredAlias);
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
        verify(aliasRepository, times(1)).updateAliasEntity(preferredAliasEntity);
    }

    @Test
    public void addPreferredAlias4() {
        when(aliasRepository.getAliasEntity(AliasType.Company.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                            inttraAliasEntity.getOwnerEntityTypeId(),
                                            inttraAliasEntity.getEntityId())).thenReturn(preferredAliasEntity);


        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(preferredUIAliasEntity);

        /*
         * createAliasWithPreferredAliasEntity()
         * when PAE != null && PAE.PAId == null
         * 1. create NewAlias -> PAE
         * 2. update PAE -> NewAlias id
         * */
        participantAliasInttraService.addPreferredAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getAliasEntity(AliasType.Company.getCode(),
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
        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(null);

        participantAliasInttraService.addAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getUIAliasEntity(AliasType.CompanyUIAlias.getCode(),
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
        when(aliasRepository.getUIAliasEntity(AliasType.CompanyUIAlias.getCode(), inttraAliasEntity.getOwnerEntityId(),
                                              inttraAliasEntity.getOwnerEntityTypeId(),
                                              inttraAliasEntity.getEntityId())).thenReturn(inttraAliasEntity);

        participantAliasInttraService.addAlias(inttraAliasEntity, inttraAlias);

        verify(aliasRepository, times(1)).getUIAliasEntity(AliasType.CompanyUIAlias.getCode(),
                                                           inttraAliasEntity.getOwnerEntityId(),
                                                           inttraAliasEntity.getOwnerEntityTypeId(),
                                                           inttraAliasEntity.getEntityId());
        verify(aliasRepository, times(1)).createAlias(inttraAlias);
    }

    @Test
    public void update() {
        Alias oldAlias = new Alias(OwnerEntityType.PARTICIPANT, 119, 119, "AliasTest500", true, true, true);
        Alias changedAlias = new Alias(OwnerEntityType.PARTICIPANT, 119, 119, "AliasTest51", true, true, true);
        InttraParticipantAlias existingAlias = InttraParticipantAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        InttraParticipantAlias changedInttraAlias = InttraParticipantAlias.builder()
                .alias("AliasTest51")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        BigDecimal userId = BigDecimal.valueOf(1000);

        NetworkParticipant np = new NetworkParticipant();
        np.setInttraCompanyId(1000);
        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);
        Integer entityId = participantAliasInttraService.getInttraCompanyId(119);

        int ownerEntityId = 1000;

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            participantAliasInttraService.update(oldAlias, changedAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        Optional<InttraParticipantAlias> updatedAlias = participantAliasInttraService.update(oldAlias, changedAlias,
                                                                                             userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        Assert.assertTrue(updatedAlias.isPresent());
        Assert.assertEquals(changedInttraAlias.getAlias(), updatedAlias.get().getAlias());
    }

    @Test
    public void delete() {
        Alias oldAlias = new Alias(OwnerEntityType.PARTICIPANT, 119, 119, "AliasTest51", true, true, true);
        InttraParticipantAlias existingAlias = InttraParticipantAlias.builder()
                .alias("AliasTest500")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        InttraParticipantAlias changedInttraAlias = InttraParticipantAlias.builder()
                .alias("AliasTest51")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();

        InttraParticipantAliasEntity existingAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getCode()))
                .ownerEntityId(BigDecimal.valueOf(1000))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(1000))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(BigDecimal.valueOf(1000))
                .modifiedByUserId(BigDecimal.valueOf(1000))
                .build();
        BigDecimal userId = BigDecimal.valueOf(1000);

        NetworkParticipant np = new NetworkParticipant();
        np.setInttraCompanyId(1000);
        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);
        Integer entityId = participantAliasInttraService.getInttraCompanyId(119);

        int ownerEntityId = 1000;
        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            participantAliasInttraService.delete(oldAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(),BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(existingAliasEntity);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        participantAliasInttraService.delete(oldAlias, userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
    }


}
