package com.inttra.mercury.commercialentity.persistance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.invocation.Invocation;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContract;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;

@ExtendWith(MockitoExtension.class)
class CommercialEntityDaoTest {

    @Mock
    private CommercialEntityMapper commercialEntityMapper;

    private CommercialEntityDao commercialEntityDao;

    @BeforeEach
    void setUp() {
        commercialEntityDao = new CommercialEntityDao(commercialEntityMapper);
    }

    @Test
    void getCommercialEntity_returnsMapperResult() {
        CommercialEntity expected = new CommercialEntity();
        expected.setId(2);

        when(commercialEntityMapper.getCommercialEntity(2)).thenReturn(expected);

        CommercialEntity actual = commercialEntityDao.getCommercialEntity(2);

        assertSame(expected, actual);
        verify(commercialEntityMapper).getCommercialEntity(2);
    }

    @Test
    void searchCommercialEntity_delegatesAllFiltersToMapper() {
        invokeSearchCommercialEntity(1000, "Acme", "US", "Oakland");

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(1000, "Acme", "US", "Oakland"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_returnsMapperResult() {
        List<CommercialEntity> expected = Arrays.asList(new CommercialEntity(), new CommercialEntity());

        when(commercialEntityMapper.searchCommercialEntity(1000, "Acme", "US", "Oakland")).thenReturn(expected);

        List<CommercialEntity> actual = commercialEntityDao.searchCommercialEntity(1000, "Acme", "US", "Oakland");

        assertSame(expected, actual);
        verify(commercialEntityMapper).searchCommercialEntity(1000, "Acme", "US", "Oakland");
    }

    @Test
    void searchContracts_delegatesAllFiltersToMapper() {
        invokeSearchContracts("Carrier");

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "searchContracts");
        assertNotNull(invocation,
            "Expected CommercialEntityMapper.searchContracts(String) to be invoked");
        assertEquals(Arrays.asList("Carrier"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchContracts_returnsMapperResult() {
        List<CommercialEntityContract> expected = Arrays.asList(new CommercialEntityContract(),
                new CommercialEntityContract());

        when(commercialEntityMapper.searchContracts("Carrier")).thenReturn(expected);

        List<CommercialEntityContract> actual = commercialEntityDao.searchContracts("Carrier");

        assertSame(expected, actual);
        verify(commercialEntityMapper).searchContracts("Carrier");
    }

    @Test
    void getMappedCommercialEntityIdsByNetworkParticipantId_returnsMapperResult() {
        List<Integer> expected = Arrays.asList(77, 88);

        when(commercialEntityMapper.getMappedCommercialEntityIdsByNetworkParticipantId(1001)).thenReturn(expected);

        List<Integer> actual = commercialEntityDao.getMappedCommercialEntityIdsByNetworkParticipantId(1001);

        assertSame(expected, actual);
        verify(commercialEntityMapper).getMappedCommercialEntityIdsByNetworkParticipantId(1001);
    }

    @Test
    void mapCompanies_delegatesCommercialEntityIdAndPayloadToMapper() {
        CommercialEntity commercialEntity = new CommercialEntity();

        invokeMapCompanies(77, commercialEntity, "testUser");

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "mapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.mapCompanies(Integer, CommercialEntity, String, Date) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
        assertEquals("testUser", invocation.getArgument(2));
        assertNotNull(invocation.getArgument(3));
    }

    @Test
    void mapContracts_delegatesCommercialEntityIdAndPayloadToMapper() {
        CommercialEntity commercialEntity = new CommercialEntity();

        invokeMapContracts(77, commercialEntity, "testUser");

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "mapContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.mapContracts(Integer, CommercialEntity, String, Date) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
        assertEquals("testUser", invocation.getArgument(2));
        assertNotNull(invocation.getArgument(3));
    }

    @Test
    void demapCompanies_delegatesCommercialEntityIdAndNetworkParticipantIdToMapper() {
        invokeDemapCompanies(77, 1001);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "demapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.demapCompanies(Integer, Integer) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(1001), invocation.getArgument(1));
    }

    @Test
    void demapContracts_delegatesCommercialEntityIdAndContractIdToMapper() {
        invokeDemapContracts(77, 901);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "demapContracts");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.demapContracts(Integer, Integer) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertEquals(Integer.valueOf(901), invocation.getArgument(1));
    }

    @Test
    void getMappedCommercialEntityIdsByContractId_returnsMapperResult() {
        List<Integer> expected = Arrays.asList(77, 88);

        when(commercialEntityMapper.getMappedCommercialEntityIdsByContractId(901)).thenReturn(expected);

        List<Integer> actual = commercialEntityDao.getMappedCommercialEntityIdsByContractId(901);

        assertSame(expected, actual);
        verify(commercialEntityMapper).getMappedCommercialEntityIdsByContractId(901);
    }

    @Test
    void insertCommercialEntity_insertsEntityAddressesAndContacts() {
        CommercialEntity commercialEntity = buildCommercialEntityWithChildren();

        CommercialEntity actual = commercialEntityDao.insertCommercialEntity(commercialEntity);

        assertSame(commercialEntity, actual);
        verify(commercialEntityMapper).insertCommercialEntity(commercialEntity);
        verify(commercialEntityMapper).insertCommercialEntityAddress(commercialEntity.getAddresses().get(0));
        verify(commercialEntityMapper).insertCommercialEntityAddressMap(
                77,
                201,
                "creator",
                commercialEntity.getAddresses().get(0).getCreatedOn());
        verify(commercialEntityMapper).insertCommercialEntityContact(commercialEntity.getContacts().get(0));
        verify(commercialEntityMapper).insertCommercialEntityContactMap(
                77,
                301,
                "creator",
                commercialEntity.getContacts().get(0).getCreatedOn());
    }

    @Test
    void insertCommercialEntity_skipsAddressAndContactInserts_whenCollectionsAreEmptyOrNull() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setAddresses(Collections.emptyList());
        commercialEntity.setContacts(null);

        CommercialEntity actual = commercialEntityDao.insertCommercialEntity(commercialEntity);

        assertSame(commercialEntity, actual);
        verify(commercialEntityMapper).insertCommercialEntity(commercialEntity);
        verify(commercialEntityMapper, never()).insertCommercialEntityAddress(any());
        verify(commercialEntityMapper, never()).insertCommercialEntityAddressMap(any(), any(), any(), any());
        verify(commercialEntityMapper, never()).insertCommercialEntityContact(any());
        verify(commercialEntityMapper, never()).insertCommercialEntityContactMap(any(), any(), any(), any());
    }

    @Test
    void insertCommercialEntity_skipsAddressAndContactInserts_whenAddressesNullAndContactsEmpty() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);
        commercialEntity.setAddresses(null);
        commercialEntity.setContacts(Collections.emptyList());

        CommercialEntity actual = commercialEntityDao.insertCommercialEntity(commercialEntity);

        assertSame(commercialEntity, actual);
        verify(commercialEntityMapper).insertCommercialEntity(commercialEntity);
        verify(commercialEntityMapper, never()).insertCommercialEntityAddress(any());
        verify(commercialEntityMapper, never()).insertCommercialEntityAddressMap(any(), any(), any(), any());
        verify(commercialEntityMapper, never()).insertCommercialEntityContact(any());
        verify(commercialEntityMapper, never()).insertCommercialEntityContactMap(any(), any(), any(), any());
    }

    @Test
    void updateCommercialEntity_delegatesEntityToMapper() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(77);

        commercialEntityDao.updateCommercialEntity(entity);

        verify(commercialEntityMapper).updateCommercialEntity(entity);
    }

    @Test
    void insertCommercialEntityContract_delegatesContractToMapper() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setContractNumber("CN-1001");

        invokeInsertCommercialEntityContract(contract);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "insertCommercialEntityContract");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.insertCommercialEntityContract(CommercialEntityContract) to be invoked");
        assertSame(contract, invocation.getArgument(0));
    }

    @Test
    void countCommercialEntityContractsByContractNumber_delegatesCallToMapper() {
        when(commercialEntityMapper.countCommercialEntityContractsByContractNumber("CN-UNIQUE")).thenReturn(0L);

        Long result = commercialEntityDao.countCommercialEntityContractsByContractNumber("CN-UNIQUE");

        assertEquals(0L, result);
        verify(commercialEntityMapper).countCommercialEntityContractsByContractNumber("CN-UNIQUE");
    }

    @Test
    void countCommercialEntityContractsByContractNumber_returnsCountWhenContractExists() {
        when(commercialEntityMapper.countCommercialEntityContractsByContractNumber("CN-DUPLICATE")).thenReturn(1L);

        Long result = commercialEntityDao.countCommercialEntityContractsByContractNumber("CN-DUPLICATE");

        assertEquals(1L, result);
        verify(commercialEntityMapper).countCommercialEntityContractsByContractNumber("CN-DUPLICATE");
    }

    @Test
    void updateCommercialEntityContract_delegatesContractToMapper() {
        CommercialEntityContract contract = new CommercialEntityContract();
        contract.setId(123);

        commercialEntityDao.updateCommercialEntityContract(contract);

        verify(commercialEntityMapper).updateCommercialEntityContract(contract);
    }

    @Test
    void countCommercialEntityContractsByContractNumberExcludingId_delegatesCallToMapper() {
        when(commercialEntityMapper.countCommercialEntityContractsByContractNumberExcludingId("CN-1001", 123))
                .thenReturn(0L);

        Long result = commercialEntityDao.countCommercialEntityContractsByContractNumberExcludingId("CN-1001", 123);

        assertEquals(0L, result);
        verify(commercialEntityMapper).countCommercialEntityContractsByContractNumberExcludingId("CN-1001", 123);
    }

    @Test
    void getCommercialEntityContract_delegatesCallToMapperWithCorrectId() {
        CommercialEntityContract expected = new CommercialEntityContract();
        expected.setId(99);

        when(commercialEntityMapper.getCommercialEntityContractById(99)).thenReturn(expected);

        CommercialEntityContract actual = commercialEntityDao.getCommercialEntityContract(99);

        assertSame(expected, actual);
        verify(commercialEntityMapper).getCommercialEntityContractById(99);
    }

    @Test
    void getCommercialEntityContract_returnsNullWhenMapperReturnsNull() {
        when(commercialEntityMapper.getCommercialEntityContractById(99)).thenReturn(null);

        CommercialEntityContract actual = commercialEntityDao.getCommercialEntityContract(99);

        assertEquals(null, actual);
        verify(commercialEntityMapper).getCommercialEntityContractById(99);
    }

    private static CommercialEntity buildCommercialEntityWithChildren() {
        CommercialEntity commercialEntity = new CommercialEntity();
        commercialEntity.setId(77);

        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setId(201);
        address.setCreatedBy("creator");
        address.setCreatedOn(new java.util.Date());

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(301);
        contact.setCreatedBy("creator");
        contact.setCreatedOn(new java.util.Date());

        commercialEntity.setAddresses(Arrays.asList(address));
        commercialEntity.setContacts(Arrays.asList(contact));
        return commercialEntity;
    }

    private void invokeMapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity, String createdBy) {
        try {
            Method method = CommercialEntityDao.class.getMethod("mapCompanies", Integer.class, CommercialEntity.class,
                    String.class);
            method.invoke(commercialEntityDao, commercialEntityId, commercialEntity, createdBy);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.mapCompanies(Integer, CommercialEntity, String) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.mapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.mapCompanies threw checked exception", cause);
        }
    }

    private void invokeMapContracts(Integer commercialEntityId, CommercialEntity commercialEntity, String createdBy) {
        try {
            Method method = CommercialEntityDao.class.getMethod("mapContracts", Integer.class, CommercialEntity.class,
                    String.class);
            method.invoke(commercialEntityDao, commercialEntityId, commercialEntity, createdBy);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.mapContracts(Integer, CommercialEntity, String) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.mapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.mapContracts threw checked exception", cause);
        }
    }

    private void invokeDemapCompanies(Integer commercialEntityId, Integer networkParticipantId) {
        try {
            Method method = CommercialEntityDao.class.getMethod("demapCompanies", Integer.class, Integer.class);
            method.invoke(commercialEntityDao, commercialEntityId, networkParticipantId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.demapCompanies(Integer, Integer) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.demapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.demapCompanies threw checked exception", cause);
        }
    }

    private void invokeDemapContracts(Integer commercialEntityId, Integer contractId) {
        try {
            Method method = CommercialEntityDao.class.getMethod("demapContracts", Integer.class, Integer.class);
            method.invoke(commercialEntityDao, commercialEntityId, contractId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.demapContracts(Integer, Integer) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.demapContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.demapContracts threw checked exception", cause);
        }
    }

    private CommercialEntityContract invokeInsertCommercialEntityContract(CommercialEntityContract contract) {
        try {
            Method method = CommercialEntityDao.class.getMethod("insertCommercialEntityContract",
                    CommercialEntityContract.class);
            return (CommercialEntityContract) method.invoke(commercialEntityDao, contract);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.insertCommercialEntityContract(CommercialEntityContract) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.insertCommercialEntityContract", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.insertCommercialEntityContract threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntity> invokeSearchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {
        try {
            Method method = CommercialEntityDao.class.getMethod("searchCommercialEntity", Integer.class, String.class,
                    String.class, String.class);
            return (List<CommercialEntity>) method.invoke(commercialEntityDao, inttraCompanyId, companyLegalName,
                    country, city);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.searchCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.searchCommercialEntity threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntityContract> invokeSearchContracts(String contractNameOrNumber) {
        try {
            Method method = CommercialEntityDao.class.getMethod("searchContracts", String.class);
            return (List<CommercialEntityContract>) method.invoke(commercialEntityDao, contractNameOrNumber);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.searchContracts(String) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.searchContracts", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.searchContracts threw checked exception", cause);
        }
    }

    // =========================================================================
    // Address Delta Operations — Red-phase tests
    // =========================================================================

    @Test
    void insertCommercialEntityAddress_delegatesToMapper() {
        CommercialEntityAddress address = buildAddress("Billing", true);
        address.setId(null);

        invokeInsertCommercialEntityAddress(address);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "insertCommercialEntityAddress");
        assertNotNull(invocation,
                "Expected mapper.insertCommercialEntityAddress(CommercialEntityAddress) to be invoked");
        assertSame(address, invocation.getArgument(0));
    }

    @Test
    void insertCommercialEntityAddressAndMap_withCommercialEntityId_insertsAddressAndMap() {
        CommercialEntityAddress address = buildAddress("Billing", true);
        address.setId(1001);
        address.setCreatedBy("creator");
        address.setCreatedOn(new java.util.Date());

        invokeInsertCommercialEntityAddressAndMap(77, address);

        InOrder inOrder = inOrder(commercialEntityMapper);
        inOrder.verify(commercialEntityMapper).insertCommercialEntityAddress(address);
        inOrder.verify(commercialEntityMapper).insertCommercialEntityAddressMap(
                77,
                1001,
                "creator",
                address.getCreatedOn());
    }

    @Test
    void updateCommercialEntityAddress_delegatesToMapper() {
        CommercialEntityAddress address = buildAddress("Billing", true);
        address.setId(1001);

        invokeUpdateCommercialEntityAddress(address);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "updateCommercialEntityAddress");
        assertNotNull(invocation,
                "Expected mapper.updateCommercialEntityAddress(CommercialEntityAddress) to be invoked");
        assertSame(address, invocation.getArgument(0));
    }

    @Test
    void deleteCommercialEntityAddressAndMap_delegatesToMapper() {
        invokeDeleteCommercialEntityAddressAndMap(77, 1001);

        InOrder inOrder = inOrder(commercialEntityMapper);
        inOrder.verify(commercialEntityMapper).deleteCommercialEntityAddressMap(77, 1001);
        inOrder.verify(commercialEntityMapper).deleteCommercialEntityAddress(1001);
    }

    // =========================================================================
    // Contact Delta Operations — Red-phase tests
    // =========================================================================

    @Test
    void insertCommercialEntityContact_delegatesToMapper() {
        CommercialEntityContact contact = buildContact("Business", true, "business@acme.com");
        contact.setId(null);

        invokeInsertCommercialEntityContact(contact);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "insertCommercialEntityContact");
        assertNotNull(invocation,
                "Expected mapper.insertCommercialEntityContact(CommercialEntityContact) to be invoked");
        assertSame(contact, invocation.getArgument(0));
    }

    @Test
    void insertCommercialEntityContactAndMap_withCommercialEntityId_insertsContactAndMap() {
        CommercialEntityContact contact = buildContact("Business", true, "business@acme.com");
        contact.setId(2001);
        contact.setCreatedBy("creator");
        contact.setCreatedOn(new java.util.Date());

        invokeInsertCommercialEntityContactAndMap(77, contact);

        InOrder inOrder = inOrder(commercialEntityMapper);
        inOrder.verify(commercialEntityMapper).insertCommercialEntityContact(contact);
        inOrder.verify(commercialEntityMapper).insertCommercialEntityContactMap(
                77,
                2001,
                "creator",
                contact.getCreatedOn());
    }

    @Test
    void updateCommercialEntityContact_delegatesToMapper() {
        CommercialEntityContact contact = buildContact("Business", true, "business@acme.com");
        contact.setId(2001);

        invokeUpdateCommercialEntityContact(contact);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "updateCommercialEntityContact");
        assertNotNull(invocation,
                "Expected mapper.updateCommercialEntityContact(CommercialEntityContact) to be invoked");
        assertSame(contact, invocation.getArgument(0));
    }

    @Test
    void deleteCommercialEntityContactAndMap_delegatesToMapper() {
        invokeDeleteCommercialEntityContactAndMap(77, 2001);

        InOrder inOrder = inOrder(commercialEntityMapper);
        inOrder.verify(commercialEntityMapper).deleteCommercialEntityContactMap(77, 2001);
        inOrder.verify(commercialEntityMapper).deleteCommercialEntityContact(2001);
    }

    // =========================================================================
    // Helper Methods
    // =========================================================================

    private void invokeInsertCommercialEntityAddress(CommercialEntityAddress address) {
        try {
            Method method = CommercialEntityDao.class.getMethod("insertCommercialEntityAddress",
                    CommercialEntityAddress.class);
            method.invoke(commercialEntityDao, address);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.insertCommercialEntityAddress(CommercialEntityAddress) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.insertCommercialEntityAddress", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.insertCommercialEntityAddress threw checked exception", cause);
        }
    }

    private void invokeInsertCommercialEntityAddressAndMap(Integer commercialEntityId, CommercialEntityAddress address) {
        try {
            Method method = CommercialEntityDao.class.getMethod("insertCommercialEntityAddressAndMap",
                    Integer.class, CommercialEntityAddress.class);
            method.invoke(commercialEntityDao, commercialEntityId, address);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.insertCommercialEntityAddressAndMap(Integer, CommercialEntityAddress) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.insertCommercialEntityAddressAndMap", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.insertCommercialEntityAddressAndMap threw checked exception", cause);
        }
    }

    private void invokeUpdateCommercialEntityAddress(CommercialEntityAddress address) {
        try {
            Method method = CommercialEntityDao.class.getMethod("updateCommercialEntityAddress",
                    CommercialEntityAddress.class);
            method.invoke(commercialEntityDao, address);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.updateCommercialEntityAddress(CommercialEntityAddress) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.updateCommercialEntityAddress", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.updateCommercialEntityAddress threw checked exception", cause);
        }
    }

    private void invokeDeleteCommercialEntityAddressAndMap(Integer commercialEntityId, Integer addressId) {
        try {
            Method method = CommercialEntityDao.class.getMethod("deleteCommercialEntityAddressAndMap", Integer.class, Integer.class);
            method.invoke(commercialEntityDao, commercialEntityId, addressId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.deleteCommercialEntityAddressAndMap(Integer, Integer) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.deleteCommercialEntityAddressAndMap", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.deleteCommercialEntityAddressAndMap threw checked exception", cause);
        }
    }

    private void invokeInsertCommercialEntityContact(CommercialEntityContact contact) {
        try {
            Method method = CommercialEntityDao.class.getMethod("insertCommercialEntityContact",
                    CommercialEntityContact.class);
            method.invoke(commercialEntityDao, contact);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.insertCommercialEntityContact(CommercialEntityContact) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.insertCommercialEntityContact", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.insertCommercialEntityContact threw checked exception", cause);
        }
    }

    private void invokeInsertCommercialEntityContactAndMap(Integer commercialEntityId, CommercialEntityContact contact) {
        try {
            Method method = CommercialEntityDao.class.getMethod("insertCommercialEntityContactAndMap",
                    Integer.class, CommercialEntityContact.class);
            method.invoke(commercialEntityDao, commercialEntityId, contact);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.insertCommercialEntityContactAndMap(Integer, CommercialEntityContact) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.insertCommercialEntityContactAndMap", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.insertCommercialEntityContactAndMap threw checked exception", cause);
        }
    }

    private void invokeUpdateCommercialEntityContact(CommercialEntityContact contact) {
        try {
            Method method = CommercialEntityDao.class.getMethod("updateCommercialEntityContact",
                    CommercialEntityContact.class);
            method.invoke(commercialEntityDao, contact);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.updateCommercialEntityContact(CommercialEntityContact) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.updateCommercialEntityContact", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.updateCommercialEntityContact threw checked exception", cause);
        }
    }

    private void invokeDeleteCommercialEntityContactAndMap(Integer commercialEntityId, Integer contactId) {
        try {
            Method method = CommercialEntityDao.class.getMethod("deleteCommercialEntityContactAndMap", Integer.class, Integer.class);
            method.invoke(commercialEntityDao, commercialEntityId, contactId);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.deleteCommercialEntityContactAndMap(Integer, Integer) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityDao.deleteCommercialEntityContactAndMap", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityDao.deleteCommercialEntityContactAndMap threw checked exception", cause);
        }
    }

    private static CommercialEntityAddress buildAddress(String addressType, boolean isPrimary) {
        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setStreet("123 Main St");
        address.setCity("Oakland");
        address.setStateProvinceSubdivision("CA");
        address.setPostalCode("94607");
        address.setCountry("US");
        address.setAddressType(addressType);
        address.setPrimary(isPrimary);
        return address;
    }

    private static CommercialEntityContact buildContact(String contactType, boolean isPrimary, String email) {
        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setContactName("Jane Doe");
        contact.setContactEmail(email);
        contact.setContactType(contactType);
        contact.setPrimary(isPrimary);
        return contact;
    }

    private static Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}
