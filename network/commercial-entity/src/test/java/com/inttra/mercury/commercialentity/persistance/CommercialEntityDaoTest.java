package com.inttra.mercury.commercialentity.persistance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mockingDetails;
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

import com.inttra.mercury.commercialentity.model.CommercialEntity;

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
    void mapCompanies_delegatesCommercialEntityIdAndPayloadToMapper() {
        CommercialEntity commercialEntity = new CommercialEntity();

        invokeMapCompanies(77, commercialEntity);

        Invocation invocation = findInvocationByMethodName(commercialEntityMapper, "mapCompanies");
        assertNotNull(invocation,
                "Expected CommercialEntityMapper.mapCompanies(Integer, CommercialEntity) to be invoked");
        assertEquals(Integer.valueOf(77), invocation.getArgument(0));
        assertSame(commercialEntity, invocation.getArgument(1));
    }

    private void invokeMapCompanies(Integer commercialEntityId, CommercialEntity commercialEntity) {
        try {
            Method method = CommercialEntityDao.class.getMethod("mapCompanies", Integer.class, CommercialEntity.class);
            method.invoke(commercialEntityDao, commercialEntityId, commercialEntity);
        } catch (NoSuchMethodException e) {
            throw new AssertionError(
                    "Expected CommercialEntityDao.mapCompanies(Integer, CommercialEntity) to exist", e);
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

    private static Invocation findInvocationByMethodName(Object mock, String methodName) {
        return mockingDetails(mock).getInvocations().stream()
                .filter(invocation -> invocation.getMethod().getName().equals(methodName))
                .findFirst()
                .orElse(null);
    }
}
