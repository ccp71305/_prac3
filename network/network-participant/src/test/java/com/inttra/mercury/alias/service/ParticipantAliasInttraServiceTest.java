package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.AliasType;
import com.inttra.mercury.alias.model.InttraOwnerEntityType;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.WebApplicationException;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.Random;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ParticipantAliasInttraServiceTest {

    private static final BigDecimal USER_ID = BigDecimal.valueOf(1000);
    private static final BigDecimal ENTITY_ID = BigDecimal.valueOf(9861);
    private static final Integer INTTRA_ENTITY_ID = 9861;

    private NetworkParticipantDao networkparticipantDao;
    private ParticipantAliasInttraRepository aliasRepository;
    private ParticipantAliasInttraService aliasInttraService;
    private Random randomNumb = new Random();

    private final int ownerNpId = 100;
    private final int ownerNpInttraCompanyId = 99999;
    private final int refNpId = 200;
    private final int refNpInttraCompanyId = 88888;
    private final String requestAliasStr = "TESTALIAS";


    @Before
    public void setUp() throws Exception {
        this.networkparticipantDao = mock(NetworkParticipantDao.class);
        this.aliasRepository = mock(ParticipantAliasInttraRepository.class);
        this.aliasInttraService = new ParticipantAliasInttraService(networkparticipantDao, aliasRepository);

        NetworkParticipant ownerNp = NetworkParticipant.builder().id(ownerNpId).inttraCompanyId(ownerNpInttraCompanyId).build();
        when(networkparticipantDao.getNetworkParticipantById(eq(ownerNpId))).thenReturn(ownerNp);

        NetworkParticipant refNp = NetworkParticipant.builder().id(refNpId).inttraCompanyId(refNpInttraCompanyId).build();
        when(networkparticipantDao.getNetworkParticipantById(eq(refNpId))).thenReturn(refNp);

        doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocationOnMock) throws Throwable {
                InttraParticipantAliasEntity aliasEntity = (InttraParticipantAliasEntity)  invocationOnMock.getArgument(0);
                aliasEntity.setAliasEntityId(new BigDecimal(randomNumb.nextInt()));
                return aliasEntity;
            }
        }).when(aliasRepository).createAliasEntity(any(InttraParticipantAliasEntity.class));

       doAnswer(new Answer() {
           @Override
           public Object answer(InvocationOnMock invocationOnMock) throws Throwable {
               InttraParticipantAlias alias = (InttraParticipantAlias) invocationOnMock.getArgument(0);
               alias.setAliasId(new BigDecimal(randomNumb.nextInt()));
               return alias;
           }
       }).when(aliasRepository).createAlias(any(InttraParticipantAlias.class));

        when(aliasRepository.isAliasExists(any(), any(), any(), eq(requestAliasStr) )).thenReturn(false);

    }

    @Test
    public void createAliasEntityIdDoesNotExists() {
        when(aliasRepository.getAliasEntity(eq(AliasType.Company.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(null);
        Alias requestAlias = Alias.builder().alias(requestAliasStr).ownerId(ownerNpId).refId(refNpId)
                .ownerType(OwnerEntityType.PARTICIPANT).prime(true).build();
        InttraParticipantAlias responseAlias = aliasInttraService.create(requestAlias, new BigDecimal(19891));

        Assert.assertNotNull(responseAlias);
        Assert.assertEquals(requestAliasStr, responseAlias.getAlias());

        verify(networkparticipantDao, times(2)).getNetworkParticipantById(anyInt());
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(anyInt(), any(), any(), any());
        verify(aliasRepository, times(1)).createAliasEntity(any(InttraParticipantAliasEntity.class));
        verify(aliasRepository, times(1)).createAlias(any(InttraParticipantAlias.class));
        verify(aliasRepository, times(1)).updateAliasEntity(any(InttraParticipantAliasEntity.class));
        verifyNoMoreInteractions(networkparticipantDao, aliasRepository);
    }

    @Test
    public void createAliasWithCompanyAliasEntity_NoPreferredAliasId() {
        InttraParticipantAliasEntity companyAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(new BigDecimal(randomNumb.nextInt()))
                .aliasTypeId(new BigDecimal(AliasType.Company.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(ownerNpInttraCompanyId))
                .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(refNpInttraCompanyId))
                .build();
        when(aliasRepository.getAliasEntity(eq(AliasType.Company.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(companyAliasEntity);

        Alias requestAlias = Alias.builder().alias(requestAliasStr).ownerId(ownerNpId).refId(refNpId)
                .ownerType(OwnerEntityType.PARTICIPANT).prime(true).build();
        InttraParticipantAlias responseAlias = aliasInttraService.create(requestAlias, new BigDecimal(19891));
        Assert.assertNotNull(responseAlias);
        Assert.assertEquals(requestAliasStr, responseAlias.getAlias());

        verify(networkparticipantDao, times(2)).getNetworkParticipantById(anyInt());
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(anyInt(), any(), any(), any());
        verify(aliasRepository, times(1)).createAlias(any(InttraParticipantAlias.class));
        verify(aliasRepository, times(1)).updateAliasEntity(any(InttraParticipantAliasEntity.class));
        verifyNoMoreInteractions(networkparticipantDao, aliasRepository);
    }

    @Test
    public void createAliasWithCompanyAliasEntity_WithPreferredAliasId() {
        BigDecimal preferredAliasId = new BigDecimal(randomNumb.nextInt());
        InttraParticipantAliasEntity companyAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(new BigDecimal(randomNumb.nextInt()))
                .aliasTypeId(new BigDecimal(AliasType.Company.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(ownerNpInttraCompanyId))
                .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(refNpInttraCompanyId))
                .preferredAliasId(preferredAliasId)
                .build();
        when(aliasRepository.getAliasEntity(eq(AliasType.Company.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(companyAliasEntity);

        InttraParticipantAliasEntity companyUIAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(new BigDecimal(randomNumb.nextInt()))
                .aliasTypeId(new BigDecimal(AliasType.CompanyUIAlias.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(ownerNpInttraCompanyId))
                .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(refNpInttraCompanyId))
                .build();
        when(aliasRepository.getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(companyUIAliasEntity);

        InttraParticipantAlias existingPreferredAlias = InttraParticipantAlias.builder()
                .alias("PreferredAlias")
                .deleted(BigDecimal.valueOf(0))
                .aliasId(preferredAliasId)
                .aliasEntityId(companyAliasEntity.getAliasEntityId())
                .build();

        when(aliasRepository.getAliasById(existingPreferredAlias.getAliasId())).thenReturn(existingPreferredAlias);

        Alias requestAlias = Alias.builder().alias(requestAliasStr).ownerId(ownerNpId).refId(refNpId)
                .ownerType(OwnerEntityType.PARTICIPANT).prime(true).build();
        InttraParticipantAlias responseAlias = aliasInttraService.create(requestAlias, new BigDecimal(19891));
        Assert.assertNotNull(responseAlias);
        Assert.assertEquals(requestAliasStr, responseAlias.getAlias());

        verify(networkparticipantDao, times(2)).getNetworkParticipantById(anyInt());
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(eq(AliasType.Company.getEntityTypeCode()), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasById(eq(preferredAliasId));
        verify(aliasRepository, times(1)).updateAlias(any(InttraParticipantAlias.class));
        verify(aliasRepository, times(1)).createAlias(any(InttraParticipantAlias.class));
        verify(aliasRepository, times(1)).updateAliasEntity(any(InttraParticipantAliasEntity.class));
        verifyNoMoreInteractions(networkparticipantDao, aliasRepository);
    }

    @Test
    public void createNonPreferredAlias_NoExistingAliasEntity() {
        when(aliasRepository.getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(null);
        Alias requestAlias = Alias.builder().alias(requestAliasStr).ownerId(ownerNpId).refId(refNpId)
                .ownerType(OwnerEntityType.PARTICIPANT).prime(false).build();
        InttraParticipantAlias responseAlias = aliasInttraService.create(requestAlias, new BigDecimal(19891));
        Assert.assertNotNull(responseAlias);
        Assert.assertEquals(requestAliasStr, responseAlias.getAlias());

        verify(networkparticipantDao, times(2)).getNetworkParticipantById(anyInt());
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()), any(), any(), any());
        verify(aliasRepository, times(1)).createAliasEntity(any(InttraParticipantAliasEntity.class));
        verify(aliasRepository, times(1)).createAlias(any(InttraParticipantAlias.class));
        verifyNoMoreInteractions(networkparticipantDao, aliasRepository);
    }

    @Test
    public void createNonPreferredAlias_ExistingAliasEntity() {
        InttraParticipantAliasEntity companyUIAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(new BigDecimal(randomNumb.nextInt()))
                .aliasTypeId(new BigDecimal(AliasType.CompanyUIAlias.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(ownerNpInttraCompanyId))
                .ownerEntityTypeId(BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(refNpInttraCompanyId))
                .build();
        when(aliasRepository.getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()),
                eq(new BigDecimal(ownerNpInttraCompanyId)),
                eq(new BigDecimal(InttraOwnerEntityType.Organization.getCode())),
                eq(new BigDecimal(refNpInttraCompanyId))))
                .thenReturn(companyUIAliasEntity);
        Alias requestAlias = Alias.builder().alias(requestAliasStr).ownerId(ownerNpId).refId(refNpId)
                .ownerType(OwnerEntityType.PARTICIPANT).prime(false).build();
        InttraParticipantAlias responseAlias = aliasInttraService.create(requestAlias, new BigDecimal(19891));
        Assert.assertNotNull(responseAlias);
        Assert.assertEquals(requestAliasStr, responseAlias.getAlias());

        verify(networkparticipantDao, times(2)).getNetworkParticipantById(anyInt());
        verify(aliasRepository, times(1)).isAliasExists(any(), any(), any(), any());
        verify(aliasRepository, times(1)).getAliasEntity(eq(AliasType.CompanyUIAlias.getEntityTypeCode()), any(), any(), any());
        verify(aliasRepository, times(1)).createAlias(any(InttraParticipantAlias.class));
        verifyNoMoreInteractions(networkparticipantDao, aliasRepository);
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
        Integer entityId = 1000;

        int ownerEntityId = 1000;

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            aliasInttraService.update(oldAlias, changedAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        Optional<InttraParticipantAlias> updatedAlias = aliasInttraService.update(oldAlias, changedAlias,
                                                                                             userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        Assert.assertTrue(updatedAlias.isPresent());
        Assert.assertEquals(changedInttraAlias.getAlias(), updatedAlias.get().getAlias());
    }

    @Test
    public void shouldUpdatePrimeAliasSuccessfully() {

        Alias oldAlias = new Alias(OwnerEntityType.PARTICIPANT, 119,
                                                   119, "ExistingAlias", false, true,
                                                   true);
        Alias changedAlias = new Alias(OwnerEntityType.PARTICIPANT, 119,
                                                       119, "ChangedAlias", true, true,
                                                       true);
        InttraParticipantAlias existingAlias = InttraParticipantAlias.builder()
                .alias("ExistingAlias")
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();
        InttraParticipantAlias changedInttraAlias = InttraParticipantAlias.builder()
                .alias("ChangedAlias")
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .deleted(new BigDecimal(0))
                .modifiedByUserId(USER_ID)
                .build();

        InttraParticipantAliasEntity newNonPrimeAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999999))
                .aliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(119))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(INTTRA_ENTITY_ID))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(USER_ID)
                .modifiedByUserId(USER_ID)
                .build();

        InttraParticipantAliasEntity newPrimeAliasEntity = InttraParticipantAliasEntity.builder()
                .aliasEntityId(BigDecimal.valueOf(9999998))
                .aliasTypeId(BigDecimal.valueOf(AliasType.Company.getEntityTypeCode()))
                .ownerEntityId(BigDecimal.valueOf(119))
                .ownerEntityTypeId(new BigDecimal(InttraOwnerEntityType.Organization.getCode()))
                .entityId(BigDecimal.valueOf(INTTRA_ENTITY_ID))
                .deleted(BigDecimal.valueOf(0))
                .createdByUserId(USER_ID)
                .modifiedByUserId(USER_ID)
                .build();

        NetworkParticipant np = new NetworkParticipant();
        np.setInttraCompanyId(1000);
        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);

        when(networkparticipantDao.getNetworkParticipantById(119)).thenReturn(np);

        when(aliasRepository.getAlias(any(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(newNonPrimeAliasEntity);
        when(aliasRepository.getAliasEntity(AliasType.Company.getEntityTypeCode(),BigDecimal.valueOf(119),
                                            BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()),
                                            ENTITY_ID)).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(newPrimeAliasEntity);

        Optional<InttraParticipantAlias> updatedAlias = aliasInttraService.update(oldAlias, changedAlias, USER_ID);

        verify(aliasRepository, times(1)).getAlias(any(), any(), any());
        verify(aliasRepository, times(1)).updateAlias(existingAlias);
        verify(aliasRepository, times(1)).getAliasEntityById(existingAlias.getAliasEntityId());
        verify(aliasRepository, times(1)).getAliasEntity(AliasType.Company.getEntityTypeCode(),BigDecimal.valueOf(119),
                                                         BigDecimal.valueOf(InttraOwnerEntityType.Organization.getCode()),
                                                         ENTITY_ID);
        verify(aliasRepository, times(1)).createAliasEntity(any());
        verifyNoMoreInteractions(aliasRepository);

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
                .aliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()))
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
        Integer entityId = 1000;

        int ownerEntityId = 1000;
        when(aliasRepository.getAlias(oldAlias.getAlias(), BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(null);

        try {
            aliasInttraService.delete(oldAlias, userId);
        } catch (Exception e) {
            Assert.assertTrue(e instanceof WebApplicationException);
            Assert.assertEquals(ParticipantAliasInttraService.ALIAS_NOT_FOUND, e.getMessage());
        }

        when(aliasRepository.getAlias(oldAlias.getAlias(),BigDecimal.valueOf(ownerEntityId), BigDecimal.valueOf(entityId))).thenReturn(existingAlias);
        when(aliasRepository.getAliasEntityById(existingAlias.getAliasEntityId())).thenReturn(existingAliasEntity);
        when(aliasRepository.updateAlias(existingAlias)).thenReturn(Optional.ofNullable(changedInttraAlias));

        aliasInttraService.delete(oldAlias, userId);

        verify(aliasRepository, times(1)).updateAlias(existingAlias);
    }


}
