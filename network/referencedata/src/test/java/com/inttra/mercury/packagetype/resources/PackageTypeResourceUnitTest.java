package com.inttra.mercury.packagetype.resources;

import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.PackageTypeDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PackageTypeResource - Unit Tests")
class PackageTypeResourceUnitTest {

    @Mock
    private PackageTypeDao packageTypeDao;

    @InjectMocks
    private PackageTypeResource resource;

    // ========== getPackageTypes (PackageType) Tests ==========

    @Test
    @DisplayName("getPackageTypes - with all null parameters - should delegate to DAO")
    void getPackageTypes_withAllNullParameters_shouldDelegateToDao() {
        // Given
        List<PackageType> expectedResult = Arrays.asList(
                createPackageType(1, "Box", "BX"),
                createPackageType(2, "Pallet", "PL")
        );
        when(packageTypeDao.getPackageTypes(null, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(null, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes - with standardName - should delegate to DAO with standardName")
    void getPackageTypes_withStandardName_shouldDelegateToDaoWithStandardName() {
        // Given
        String standardName = "Box";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, standardName, "BX"));
        when(packageTypeDao.getPackageTypes(standardName, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(standardName, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(standardName, result.get(0).getStandardName());
        verify(packageTypeDao, times(1)).getPackageTypes(standardName, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes - with shortName - should delegate to DAO with shortName")
    void getPackageTypes_withShortName_shouldDelegateToDaoWithShortName() {
        // Given
        String shortName = "BX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", shortName));
        when(packageTypeDao.getPackageTypes(null, shortName, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, shortName, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(shortName, result.get(0).getShortName());
        verify(packageTypeDao, times(1)).getPackageTypes(null, shortName, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes - with edifactCode - should delegate to DAO with edifactCode")
    void getPackageTypes_withEdifactCode_shouldDelegateToDaoWithEdifactCode() {
        // Given
        String edifactCode = "BX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(packageTypeDao.getPackageTypes(null, null, edifactCode, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, edifactCode, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(null, null, edifactCode, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes - with x12Code - should delegate to DAO with x12Code")
    void getPackageTypes_withX12Code_shouldDelegateToDaoWithX12Code() {
        // Given
        String x12Code = "CTN";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(packageTypeDao.getPackageTypes(null, null, null, x12Code, null, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, null, x12Code, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(null, null, null, x12Code, null, null);
    }

    @Test
    @DisplayName("getPackageTypes - with xmlCode - should delegate to DAO with xmlCode")
    void getPackageTypes_withXmlCode_shouldDelegateToDaoWithXmlCode() {
        // Given
        String xmlCode = "BOX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(packageTypeDao.getPackageTypes(null, null, null, null, xmlCode, null))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, null, null, xmlCode, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(null, null, null, null, xmlCode, null);
    }

    @Test
    @DisplayName("getPackageTypes - with statusCode - should delegate to DAO with statusCode")
    void getPackageTypes_withStatusCode_shouldDelegateToDaoWithStatusCode() {
        // Given
        Status statusCode = Status.active;
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(packageTypeDao.getPackageTypes(null, null, null, null, null, statusCode))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, null, null, null, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(null, null, null, null, null, statusCode);
    }

    @Test
    @DisplayName("getPackageTypes - with all parameters - should delegate to DAO with all parameters")
    void getPackageTypes_withAllParameters_shouldDelegateToDaoWithAllParameters() {
        // Given
        String standardName = "Box";
        String shortName = "BX";
        String edifactCode = "BX";
        String x12Code = "CTN";
        String xmlCode = "BOX";
        Status statusCode = Status.active;

        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, standardName, shortName));
        when(packageTypeDao.getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode))
                .thenReturn(expectedResult);

        // When
        List<PackageType> result = resource.getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode);
    }

    @Test
    @DisplayName("getPackageTypes - with empty result - should return empty list")
    void getPackageTypes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(packageTypeDao.getPackageTypes(null, null, null, null, null, null))
                .thenReturn(Collections.emptyList());

        // When
        List<PackageType> result = resource.getPackageTypes(null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== getPackageTypes (DGSPackageType - /imo endpoint) Tests ==========

    @Test
    @DisplayName("getPackageTypes/imo - with all null parameters - should delegate to DAO")
    void getPackageTypesImo_withAllNullParameters_shouldDelegateToDao() {
        // Given
        List<DGSPackageType> expectedResult = Arrays.asList(
                createDGSPackageType(1, "Box", "BX", "4A", "outer"),
                createDGSPackageType(2, "Drum", "DR", "1A1", "outer")
        );
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with standardName - should delegate to DAO with standardName")
    void getPackageTypesImo_withStandardName_shouldDelegateToDaoWithStandardName() {
        // Given
        String standardName = "Box";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, standardName, "BX", "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(standardName, null, null, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(standardName, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(standardName, null, null, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with shortName - should delegate to DAO with shortName")
    void getPackageTypesImo_withShortName_shouldDelegateToDaoWithShortName() {
        // Given
        String shortName = "BX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", shortName, "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, shortName, null, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, shortName, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, shortName, null, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with edifactCode - should delegate to DAO with edifactCode")
    void getPackageTypesImo_withEdifactCode_shouldDelegateToDaoWithEdifactCode() {
        // Given
        String edifactCode = "BX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, edifactCode, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, edifactCode, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, null, edifactCode, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with x12Code - should delegate to DAO with x12Code")
    void getPackageTypesImo_withX12Code_shouldDelegateToDaoWithX12Code() {
        // Given
        String x12Code = "CTN";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, null, x12Code, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, x12Code, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, null, null, x12Code, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with xmlCode - should delegate to DAO with xmlCode")
    void getPackageTypesImo_withXmlCode_shouldDelegateToDaoWithXmlCode() {
        // Given
        String xmlCode = "BOX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, null, null, xmlCode, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, xmlCode, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, null, null, null, xmlCode, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with statusCode - should delegate to DAO with statusCode")
    void getPackageTypesImo_withStatusCode_shouldDelegateToDaoWithStatusCode() {
        // Given
        Status statusCode = Status.active;
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, null, null, null, statusCode))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, statusCode, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, null, null, null, null, statusCode);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with imoCode - should delegate to DAO with imoCode")
    void getPackageTypesImo_withImoCode_shouldDelegateToDaoWithImoCode() {
        // Given
        String imoCode = "4A";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", imoCode, "outer"));
        when(packageTypeDao.getDGSPackageTypes(null, null, imoCode, null, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, null, imoCode, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, imoCode, null, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with type - should delegate to DAO with type")
    void getPackageTypesImo_withType_shouldDelegateToDaoWithType() {
        // Given
        String type = "outer";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", type));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, type, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, null, null, type);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, type, null, null, null, null);
    }

    @ParameterizedTest
    @CsvSource({
        "inner",
        "outer",
        "''"
    })
    @DisplayName("getPackageTypes/imo - parameterized type values - should delegate to DAO")
    void getPackageTypesImo_parameterizedTypeValues_shouldDelegateToDao(String type) {
        // Given
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", type));
        when(packageTypeDao.getDGSPackageTypes(null, null, null, type, null, null, null, null))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, null, null, type);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(null, null, null, type, null, null, null, null);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with all parameters - should delegate to DAO with all parameters")
    void getPackageTypesImo_withAllParameters_shouldDelegateToDaoWithAllParameters() {
        // Given
        String standardName = "Box";
        String shortName = "BX";
        String edifactCode = "BX";
        String x12Code = "CTN";
        String xmlCode = "BOX";
        Status statusCode = Status.active;
        String imoCode = "4A";
        String type = "outer";

        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, standardName, shortName, imoCode, type));
        when(packageTypeDao.getDGSPackageTypes(standardName, shortName, imoCode, type, edifactCode, x12Code, xmlCode, statusCode))
                .thenReturn(expectedResult);

        // When
        List<? extends PackageType> result = resource.getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode, imoCode, type);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(packageTypeDao, times(1)).getDGSPackageTypes(standardName, shortName, imoCode, type, edifactCode, x12Code, xmlCode, statusCode);
    }

    @Test
    @DisplayName("getPackageTypes/imo - with empty result - should return empty list")
    void getPackageTypesImo_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(packageTypeDao.getDGSPackageTypes(null, null, null, null, null, null, null, null))
                .thenReturn(Collections.emptyList());

        // When
        List<? extends PackageType> result = resource.getPackageTypes(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== Helper Methods ==========

    private PackageType createPackageType(int id, String standardName, String shortName) {
        return PackageType.builder()
                .id(id)
                .standardName(standardName)
                .shortName(shortName)
                .edifactCode("TEST")
                .x12Code("TST")
                .xmlCode("TEST")
                .statusCode(Status.active)
                .build();
    }

    private DGSPackageType createDGSPackageType(int id, String standardName, String shortName, String imoCode, String type) {
        return DGSPackageType.DGSPackageTypeBuilder()
                .id(id)
                .standardName(standardName)
                .shortName(shortName)
                .imoCode(imoCode)
                .type(type)
                .edifactCode("TEST")
                .x12Code("TST")
                .xmlCode("TEST")
                .statusCode(Status.active)
                .build();
    }
}
