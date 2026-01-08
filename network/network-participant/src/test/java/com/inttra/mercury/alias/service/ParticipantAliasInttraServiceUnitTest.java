package com.inttra.mercury.alias.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.AliasType;
import com.inttra.mercury.alias.model.ESAlias;
import com.inttra.mercury.alias.model.InttraOwnerEntityType;
import com.inttra.mercury.alias.model.InttraParticipantAlias;
import com.inttra.mercury.alias.model.InttraParticipantAliasEntity;
import com.inttra.mercury.alias.persistence.ParticipantAliasInttraRepository;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import jakarta.ws.rs.WebApplicationException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.quality.Strictness.LENIENT;

import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = LENIENT)
public class ParticipantAliasInttraServiceUnitTest {

    @Mock
    private NetworkParticipantDao networkparticipantDao;

    @Mock
    private ParticipantAliasInttraRepository aliasRepository;

    private ParticipantAliasInttraService uut;

    @BeforeEach
    void setUp() {
        uut = new ParticipantAliasInttraService(networkparticipantDao, aliasRepository);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void create_withValidAlias_returnsInttraParticipantAlias() {
        Alias alias = new Alias();
        alias.setOwnerId(1);
        alias.setRefId(2);
        alias.setAlias("testAlias");
        alias.setPrime(false);

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        InttraParticipantAliasEntity aliasEntity = new InttraParticipantAliasEntity();
        aliasEntity.setAliasEntityId(BigDecimal.valueOf(1));
        aliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));

        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(1));

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.isAliasExists(any(), any(), any(), anyString())).thenReturn(false);
        when(aliasRepository.getAliasEntity(anyInt(), any(), any(), any())).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(aliasEntity);
        when(aliasRepository.createAlias(any())).thenReturn(savedAlias);

        assertDoesNotThrow(() -> {
            InttraParticipantAlias result = uut.create(alias, BigDecimal.valueOf(1));
            assertNotNull(result);
        });
    }

    @Test
    void create_withPrimeAlias_returnsInttraParticipantAlias() {
        Alias alias = new Alias();
        alias.setOwnerId(1);
        alias.setRefId(2);
        alias.setAlias("testAlias");
        alias.setPrime(true);

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        InttraParticipantAliasEntity aliasEntity = new InttraParticipantAliasEntity();
        aliasEntity.setAliasEntityId(BigDecimal.valueOf(1));
        aliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.Company.getEntityTypeCode()));

        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(1));

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.isAliasExists(any(), any(), any(), anyString())).thenReturn(false);
        when(aliasRepository.getAliasEntity(anyInt(), any(), any(), any())).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(aliasEntity);
        when(aliasRepository.createAlias(any())).thenReturn(savedAlias);
        when(aliasRepository.updateAliasEntity(any())).thenReturn(aliasEntity);

        assertDoesNotThrow(() -> {
            InttraParticipantAlias result = uut.create(alias, BigDecimal.valueOf(1));
            assertNotNull(result);
        });
    }

    @Test
    void create_withExistingAlias_returnsNull() {
        Alias alias = new Alias();
        alias.setOwnerId(1);
        alias.setRefId(2);
        alias.setAlias("existingAlias");

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.isAliasExists(any(), any(), any(), anyString())).thenReturn(true);

        assertDoesNotThrow(() -> {
            InttraParticipantAlias result = uut.create(alias, BigDecimal.valueOf(1));
            assertNull(result);
        });
    }

    @Test
    void create_withNullInttraCompanyId_throwsException() {
        Alias alias = new Alias();
        alias.setOwnerId(1);
        alias.setRefId(2);

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(null);

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);

        assertThrows(WebApplicationException.class, () -> {
            uut.create(alias, BigDecimal.valueOf(1));
        });
    }

    @Test
    void createAlias_withNonExistingAlias_createsSuccessfully() {
        Alias alias = new Alias();
        alias.setAlias("newAlias");
        alias.setPrime(false);

        InttraParticipantAliasEntity aliasEntity = new InttraParticipantAliasEntity();
        aliasEntity.setAliasEntityId(BigDecimal.valueOf(1));
        aliasEntity.setAliasTypeId(BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));

        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(1));

        when(aliasRepository.isAliasExists(any(), any(), any(), anyString())).thenReturn(false);
        when(aliasRepository.getAliasEntity(anyInt(), any(), any(), any())).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(aliasEntity);
        when(aliasRepository.createAlias(any())).thenReturn(savedAlias);

        assertDoesNotThrow(() -> {
            InttraParticipantAlias result = uut.createAlias(100, 200, alias, BigDecimal.valueOf(1));
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void createAlias_primeBranch(boolean isPrime) {
        Alias alias = new Alias();
        alias.setAlias("newAlias");
        alias.setPrime(isPrime);

        InttraParticipantAliasEntity aliasEntity = new InttraParticipantAliasEntity();
        aliasEntity.setAliasEntityId(BigDecimal.valueOf(1));
        aliasEntity.setAliasTypeId(isPrime 
            ? BigDecimal.valueOf(AliasType.Company.getEntityTypeCode())
            : BigDecimal.valueOf(AliasType.CompanyUIAlias.getEntityTypeCode()));

        InttraParticipantAlias savedAlias = new InttraParticipantAlias();
        savedAlias.setAliasId(BigDecimal.valueOf(1));

        when(aliasRepository.isAliasExists(any(), any(), any(), anyString())).thenReturn(false);
        when(aliasRepository.getAliasEntity(anyInt(), any(), any(), any())).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(aliasEntity);
        when(aliasRepository.createAlias(any())).thenReturn(savedAlias);
        when(aliasRepository.updateAliasEntity(any())).thenReturn(aliasEntity);

        assertDoesNotThrow(() -> {
            InttraParticipantAlias result = uut.createAlias(100, 200, alias, BigDecimal.valueOf(1));
            assertNotNull(result);
        });
    }

    @Test
    void update_withValidAlias_returnsUpdatedAlias() {
        Alias oldAlias = new Alias();
        oldAlias.setOwnerId(1);
        oldAlias.setRefId(2);
        oldAlias.setAlias("oldAlias");
        oldAlias.setPrime(false);

        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");
        changedAlias.setPrime(false);

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        InttraParticipantAlias existingAlias = new InttraParticipantAlias();
        existingAlias.setAliasId(BigDecimal.valueOf(1));
        existingAlias.setAliasEntityId(BigDecimal.valueOf(1));

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.getAlias(anyString(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.updateAlias(any())).thenReturn(Optional.of(existingAlias));

        assertDoesNotThrow(() -> {
            Optional<InttraParticipantAlias> result = uut.update(oldAlias, changedAlias, BigDecimal.valueOf(1));
            assertTrue(result.isPresent());
        });
    }

    @Test
    void update_withPrimeChange_createsPreferredAliasEntity() {
        Alias oldAlias = new Alias();
        oldAlias.setOwnerId(1);
        oldAlias.setRefId(2);
        oldAlias.setAlias("oldAlias");
        oldAlias.setPrime(false);

        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");
        changedAlias.setPrime(true);

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        InttraParticipantAlias existingAlias = new InttraParticipantAlias();
        existingAlias.setAliasId(BigDecimal.valueOf(1));
        existingAlias.setAliasEntityId(BigDecimal.valueOf(1));

        InttraParticipantAliasEntity uiAliasEntity = new InttraParticipantAliasEntity();
        uiAliasEntity.setAliasEntityId(BigDecimal.valueOf(1));
        uiAliasEntity.setOwnerEntityId(BigDecimal.valueOf(100));
        uiAliasEntity.setOwnerEntityTypeId(BigDecimal.valueOf(1));
        uiAliasEntity.setEntityId(BigDecimal.valueOf(200));

        InttraParticipantAliasEntity companyAliasEntity = new InttraParticipantAliasEntity();
        companyAliasEntity.setAliasEntityId(BigDecimal.valueOf(2));

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.getAlias(anyString(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.getAliasEntityById(any())).thenReturn(uiAliasEntity);
        when(aliasRepository.getAliasEntity(anyInt(), any(), any(), any())).thenReturn(null);
        when(aliasRepository.createAliasEntity(any())).thenReturn(companyAliasEntity);
        when(aliasRepository.updateAlias(any())).thenReturn(Optional.of(existingAlias));

        assertDoesNotThrow(() -> {
            Optional<InttraParticipantAlias> result = uut.update(oldAlias, changedAlias, BigDecimal.valueOf(1));
            assertTrue(result.isPresent());
        });
    }

    @Test
    void update_withNonExistingAlias_throwsException() {
        Alias oldAlias = new Alias();
        oldAlias.setOwnerId(1);
        oldAlias.setRefId(2);
        oldAlias.setAlias("oldAlias");

        Alias changedAlias = new Alias();
        changedAlias.setAlias("newAlias");

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.getAlias(anyString(), any(), any())).thenReturn(null);

        assertThrows(WebApplicationException.class, () -> {
            uut.update(oldAlias, changedAlias, BigDecimal.valueOf(1));
        });
    }

    @Test
    void delete_withValidAlias_deletesSuccessfully() {
        Alias oldAlias = new Alias();
        oldAlias.setOwnerId(1);
        oldAlias.setRefId(2);
        oldAlias.setAlias("testAlias");

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        InttraParticipantAlias existingAlias = new InttraParticipantAlias();
        existingAlias.setAliasId(BigDecimal.valueOf(1));
        existingAlias.setAliasEntityId(BigDecimal.valueOf(1));

        InttraParticipantAliasEntity aliasEntity = new InttraParticipantAliasEntity();
        aliasEntity.setAliasEntityId(BigDecimal.valueOf(1));

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.getAlias(anyString(), any(), any())).thenReturn(existingAlias);
        when(aliasRepository.getAliasEntityById(any())).thenReturn(aliasEntity);
        when(aliasRepository.updateAliasEntity(any())).thenReturn(aliasEntity);
        when(aliasRepository.updateAlias(any())).thenReturn(Optional.of(existingAlias));

        assertDoesNotThrow(() -> {
            uut.delete(oldAlias, BigDecimal.valueOf(1));
        });
    }

    @Test
    void delete_withNonExistingAlias_logsInfo() {
        Alias oldAlias = new Alias();
        oldAlias.setOwnerId(1);
        oldAlias.setRefId(2);
        oldAlias.setAlias("testAlias");

        NetworkParticipant ownerParticipant = new NetworkParticipant();
        ownerParticipant.setInttraCompanyId(100);

        NetworkParticipant refParticipant = new NetworkParticipant();
        refParticipant.setInttraCompanyId(200);

        when(networkparticipantDao.getNetworkParticipantById(1)).thenReturn(ownerParticipant);
        when(networkparticipantDao.getNetworkParticipantById(2)).thenReturn(refParticipant);
        when(aliasRepository.getAlias(anyString(), any(), any())).thenReturn(null);

        assertDoesNotThrow(() -> {
            uut.delete(oldAlias, BigDecimal.valueOf(1));
        });
    }

    @Test
    void addESAlias_withValidESAlias_addsSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");

        doNothing().when(aliasRepository).addESAlias(any());

        assertDoesNotThrow(() -> {
            uut.addESAlias(esAlias);
        });
    }

    @Test
    void addESAlias_withAliasAlreadyPrefixed_addsSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("Z16087 testAlias");

        doNothing().when(aliasRepository).addESAlias(any());

        assertDoesNotThrow(() -> {
            uut.addESAlias(esAlias);
        });
    }

    @Test
    void addESAlias_withNullAlias_throwsException() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias(null);

        assertThrows(IllegalArgumentException.class, () -> {
            uut.addESAlias(esAlias);
        });
    }

    @Test
    void addESAlias_withEmptyAlias_throwsException() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("");

        assertThrows(IllegalArgumentException.class, () -> {
            uut.addESAlias(esAlias);
        });
    }

    @Test
    void addESAlias_withNullESAlias_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.addESAlias(null);
        });
    }

    @Test
    void getESAliases_returnsAliasList() {
        List<ESAlias> aliasList = new ArrayList<>();
        when(aliasRepository.getESAliases(anyString(), anyString())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<ESAlias> result = uut.getESAliases("owner1", "alias1");
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", "owner123"})
    void getESAliases_stringBranch(String ownerId) {
        List<ESAlias> aliasList = new ArrayList<>();
        when(aliasRepository.getESAliases(anyString(), anyString())).thenReturn(aliasList);

        assertDoesNotThrow(() -> {
            List<ESAlias> result = uut.getESAliases(ownerId, "alias1");
            assertNotNull(result);
        });
    }

    @Test
    void updateEDIFlagForAllESAlias_updatesSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");
        esAlias.setCompanyId("company1");
        esAlias.setAliasFor("aliasFor1");

        doNothing().when(aliasRepository).updateEDIFlagsForAllESAlias(any());

        assertDoesNotThrow(() -> {
            uut.updateEDIFlagForAllESAlias(esAlias);
        });
    }

    @Test
    void deactivateESAlias_withValidESAlias_deactivatesSuccessfully() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");

        doNothing().when(aliasRepository).deactivateESAlias(any());

        assertDoesNotThrow(() -> {
            uut.deactivateESAlias(esAlias);
        });
    }

    @Test
    void deactivateESAlias_withNullAlias_throwsException() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias(null);

        assertThrows(IllegalArgumentException.class, () -> {
            uut.deactivateESAlias(esAlias);
        });
    }

    @Test
    void esAliasPresentInDB_withExistingAlias_returnsTrue() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");

        when(aliasRepository.esAliasPresentInDB(any())).thenReturn(true);

        assertDoesNotThrow(() -> {
            boolean result = uut.esAliasPresentInDB(esAlias);
            assertTrue(result);
        });
    }

    @Test
    void esAliasPresentInDB_withNonExistingAlias_returnsFalse() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");

        when(aliasRepository.esAliasPresentInDB(any())).thenReturn(false);

        assertDoesNotThrow(() -> {
            boolean result = uut.esAliasPresentInDB(esAlias);
            assertFalse(result);
        });
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void esAliasPresentInDB_booleanBranch(boolean exists) {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias("testAlias");

        when(aliasRepository.esAliasPresentInDB(any())).thenReturn(exists);

        assertDoesNotThrow(() -> {
            boolean result = uut.esAliasPresentInDB(esAlias);
            assertEquals(exists, result);
        });
    }

    @Test
    void esAliasPresentInDB_withNullAlias_throwsException() {
        ESAlias esAlias = new ESAlias();
        esAlias.setAlias(null);

        assertThrows(IllegalArgumentException.class, () -> {
            uut.esAliasPresentInDB(esAlias);
        });
    }

    @Test
    void getESAliasPrefix_returnsPrefix() {
        assertDoesNotThrow(() -> {
            String prefix = uut.getESAliasPrefix();
            assertEquals("Z16087 ", prefix);
        });
    }
}
