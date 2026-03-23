package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.invocation.Invocation;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.model.CommercialEntityAddress;
import com.inttra.mercury.commercialentity.model.CommercialEntityContact;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityDao;

@ExtendWith(MockitoExtension.class)
class CommercialEntityServiceTest {

    @Mock
    private CommercialEntityDao commercialEntityDao;

    @Mock
    private InttraPrincipal inttraPrincipal;

    private CommercialEntityService service;

    @BeforeEach
    void setUp() {
        service = new CommercialEntityService(commercialEntityDao);
        lenient().when(inttraPrincipal.calcFullName()).thenReturn("Test User");
    }

    @Test
    void getCommercialEntity_returnsDaoResult() {
        CommercialEntity expected = new CommercialEntity();
        expected.setId(55);

        when(commercialEntityDao.getCommercialEntity(55)).thenReturn(expected);

        CommercialEntity actual = service.getCommercialEntity(55);

        assertSame(expected, actual);
        verify(commercialEntityDao).getCommercialEntity(55);
    }

    @Test
    void createCommercialEntity_populatesAuditFieldsAndResetsIds_forEntityAddressAndContact() {
        CommercialEntity entity = buildCommercialEntityWithChildren();
        CommercialEntity expected = new CommercialEntity();
        expected.setId(10);

        when(commercialEntityDao.insertCommercialEntity(entity)).thenReturn(expected);

        CommercialEntity actual = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(expected, actual);

        assertNull(entity.getId());
        assertEquals("Test User", entity.getCreatedBy());
        assertEquals("Test User", entity.getUpdatedBy());
        assertNotNull(entity.getCreatedOn());
        assertNotNull(entity.getUpdatedOn());
        assertEquals(entity.getCreatedOn(), entity.getUpdatedOn());

        CommercialEntityAddress address = entity.getAddresses().get(0);
        assertNull(address.getId());
        assertEquals("Test User", address.getCreatedBy());
        assertEquals("Test User", address.getUpdatedBy());
        assertNotNull(address.getCreatedOn());
        assertNotNull(address.getUpdatedOn());
        assertEquals(address.getCreatedOn(), address.getUpdatedOn());

        CommercialEntityContact contact = entity.getContacts().get(0);
        assertNull(contact.getId());
        assertEquals("Test User", contact.getCreatedBy());
        assertEquals("Test User", contact.getUpdatedBy());
        assertNotNull(contact.getCreatedOn());
        assertNotNull(contact.getUpdatedOn());
        assertEquals(contact.getCreatedOn(), contact.getUpdatedOn());

        verify(commercialEntityDao).insertCommercialEntity(entity);
    }

    @Test
    void createCommercialEntity_handlesNullAddressesAndContacts() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(99);
        entity.setAddresses(null);
        entity.setContacts(null);

        when(commercialEntityDao.insertCommercialEntity(entity)).thenReturn(entity);

        CommercialEntity result = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(entity, result);
        assertNull(entity.getId());
        assertEquals("Test User", entity.getCreatedBy());
        assertEquals("Test User", entity.getUpdatedBy());
        assertNotNull(entity.getCreatedOn());
        assertNotNull(entity.getUpdatedOn());

        verify(commercialEntityDao).insertCommercialEntity(entity);
    }

    @Test
    void createCommercialEntity_returnsDaoResult() {
        CommercialEntity entity = new CommercialEntity();
        CommercialEntity expected = new CommercialEntity();
        expected.setId(12345);

        when(commercialEntityDao.insertCommercialEntity(any(CommercialEntity.class))).thenReturn(expected);

        CommercialEntity actual = service.createCommercialEntity(entity, inttraPrincipal);

        assertSame(expected, actual);
        verify(commercialEntityDao).insertCommercialEntity(entity);
    }

    @Test
    void searchCommercialEntity_delegatesAllFiltersToDao() {
        invokeSearchCommercialEntity(1000, "Acme", "US", "Oakland");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(1000, "Acme", "US", "Oakland"), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void searchCommercialEntity_normalizesZeroAndBlankFilters_beforeDelegatingToDao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> invokeSearchCommercialEntity(0, "   ", "  ", "   "));

        assertEquals("At least one search parameter must be provided", exception.getMessage());
        verify(commercialEntityDao, never()).searchCommercialEntity(any(), any(), any(), any());
    }

    @Test
    void searchCommercialEntity_normalizesZeroAndBlankFilters_withAtLeastOneFilter_beforeDelegatingToDao() {
        invokeSearchCommercialEntity(0, "  Acme  ", "  ", "   ");

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "searchCommercialEntity");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.searchCommercialEntity(Integer, String, String, String) to be invoked");
        assertEquals(Arrays.asList(null, "Acme", null, null), Arrays.asList(invocation.getArguments()));
    }

    @Test
    void mapCompanies_delegatesCommercialEntityIdAndPayloadToDao() {
        CommercialEntity commercialEntity = new CommercialEntity();

        invokeMapCompanies(77, commercialEntity);

        Invocation invocation = findInvocationByMethodName(commercialEntityDao, "mapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityDao.mapCompanies(Integer, CommercialEntity) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    private static CommercialEntity buildCommercialEntityWithChildren() {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(100);

        CommercialEntityAddress address = new CommercialEntityAddress();
        address.setId(200);

        CommercialEntityContact contact = new CommercialEntityContact();
        contact.setId(300);

        entity.setAddresses(Arrays.asList(address));
        entity.setContacts(Arrays.asList(contact));
        return entity;
    }

    private void invokeMapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity) {
        try {
            Method method = CommercialEntityService.class.getMethod("mapCompanies", Integer.class,
                    CommercialEntity.class);
            method.invoke(service, commercialEntityId, commercialEntity);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.mapCompanies(Integer, CommercialEntity) to exist", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.mapCompanies", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.mapCompanies threw checked exception", cause);
        }
    }

    @SuppressWarnings("unchecked")
    private List<CommercialEntity> invokeSearchCommercialEntity(Integer inttraCompanyId, String companyLegalName,
            String country, String city) {
        try {
            Method method = CommercialEntityService.class.getMethod("searchCommercialEntity", Integer.class,
                    String.class, String.class, String.class);
            return (List<CommercialEntity>) method.invoke(service, inttraCompanyId, companyLegalName, country, city);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityService.searchCommercialEntity(Integer, String, String, String) to exist",
                    e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access CommercialEntityService.searchCommercialEntity", e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new AssertionError("CommercialEntityService.searchCommercialEntity threw checked exception", cause);
        }
    }

    private static Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}
