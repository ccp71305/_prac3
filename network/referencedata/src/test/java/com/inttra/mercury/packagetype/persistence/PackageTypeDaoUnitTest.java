package com.inttra.mercury.packagetype.persistence;

import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PackageTypeDao - Unit Tests")
class PackageTypeDaoUnitTest {

    @Mock
    private PackageTypeMapper mapper;

    @Mock
    private DGSPackageTypeMapper dgsPackageTypeMapper;

    @InjectMocks
    private PackageTypeDao dao;

    // ========== getPackageTypes Tests ==========

    @Test
    @DisplayName("getPackageTypes - with all null parameters - should pass null fields to mapper")
    void getPackageTypes_withAllNullParameters_shouldPassNullFieldsToMapper() {
        // Given
        List<PackageType> expectedResult = Arrays.asList(
                createPackageType(1, "Box", "BX"),
                createPackageType(2, "Pallet", "PL")
        );
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertNull(capturedArg.getStandardName());
        assertNull(capturedArg.getShortName());
        assertNull(capturedArg.getEdifactCode());
        assertNull(capturedArg.getX12Code());
        assertNull(capturedArg.getXmlCode());
        assertNull(capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getPackageTypes - with standardName - should pass standardName to mapper")
    void getPackageTypes_withStandardName_shouldPassStandardNameToMapper() {
        // Given
        String standardName = "Box";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, standardName, "BX"));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(standardName, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(standardName, capturedArg.getStandardName());
    }

    @Test
    @DisplayName("getPackageTypes - with shortName - should pass shortName to mapper")
    void getPackageTypes_withShortName_shouldPassShortNameToMapper() {
        // Given
        String shortName = "BX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", shortName));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, shortName, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(shortName, capturedArg.getShortName());
    }

    @Test
    @DisplayName("getPackageTypes - with edifactCode - should pass edifactCode to mapper")
    void getPackageTypes_withEdifactCode_shouldPassEdifactCodeToMapper() {
        // Given
        String edifactCode = "BX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, edifactCode, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(edifactCode, capturedArg.getEdifactCode());
    }

    @Test
    @DisplayName("getPackageTypes - with x12Code - should pass x12Code to mapper")
    void getPackageTypes_withX12Code_shouldPassX12CodeToMapper() {
        // Given
        String x12Code = "CTN";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, null, x12Code, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(x12Code, capturedArg.getX12Code());
    }

    @Test
    @DisplayName("getPackageTypes - with xmlCode - should pass xmlCode to mapper")
    void getPackageTypes_withXmlCode_shouldPassXmlCodeToMapper() {
        // Given
        String xmlCode = "BOX";
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, null, null, xmlCode, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(xmlCode, capturedArg.getXmlCode());
    }

    @Test
    @DisplayName("getPackageTypes - with statusCode - should pass statusCode to mapper")
    void getPackageTypes_withStatusCode_shouldPassStatusCodeToMapper() {
        // Given
        Status statusCode = Status.active;
        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, "Box", "BX"));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, null, null, null, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(statusCode, capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getPackageTypes - with all parameters - should pass all fields to mapper")
    void getPackageTypes_withAllParameters_shouldPassAllFieldsToMapper() {
        // Given
        String standardName = "Box";
        String shortName = "BX";
        String edifactCode = "BX";
        String x12Code = "CTN";
        String xmlCode = "BOX";
        Status statusCode = Status.active;

        List<PackageType> expectedResult = Collections.singletonList(createPackageType(1, standardName, shortName));
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(expectedResult);

        // When
        List<PackageType> result = dao.getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<PackageType> captor = ArgumentCaptor.forClass(PackageType.class);
        verify(mapper, times(1)).selectPackageTypes(captor.capture());

        PackageType capturedArg = captor.getValue();
        assertEquals(standardName, capturedArg.getStandardName());
        assertEquals(shortName, capturedArg.getShortName());
        assertEquals(edifactCode, capturedArg.getEdifactCode());
        assertEquals(x12Code, capturedArg.getX12Code());
        assertEquals(xmlCode, capturedArg.getXmlCode());
        assertEquals(statusCode, capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getPackageTypes - with empty result - should return empty list")
    void getPackageTypes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(mapper.selectPackageTypes(any(PackageType.class))).thenReturn(Collections.emptyList());

        // When
        List<PackageType> result = dao.getPackageTypes(null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== geAllOuterPackageTypes Tests ==========

    @Test
    @DisplayName("geAllOuterPackageTypes - should delegate to mapper")
    void geAllOuterPackageTypes_shouldDelegateToMapper() {
        // Given
        List<DGSPackageType> expectedResult = Arrays.asList(
                createDGSPackageType(1, "Box", "BX", "4A", "outer"),
                createDGSPackageType(2, "Drum", "DR", "1A1", "outer")
        );
        when(dgsPackageTypeMapper.selectAllOuterPackageTypes()).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.geAllOuterPackageTypes();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dgsPackageTypeMapper, times(1)).selectAllOuterPackageTypes();
    }

    @Test
    @DisplayName("geAllOuterPackageTypes - with empty result - should return empty list")
    void geAllOuterPackageTypes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(dgsPackageTypeMapper.selectAllOuterPackageTypes()).thenReturn(Collections.emptyList());

        // When
        List<DGSPackageType> result = dao.geAllOuterPackageTypes();

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== getDGSPackageTypes Tests ==========

    @Test
    @DisplayName("getDGSPackageTypes - with all null parameters - should pass null fields to mapper")
    void getDGSPackageTypes_withAllNullParameters_shouldPassNullFieldsToMapper() {
        // Given
        List<DGSPackageType> expectedResult = Arrays.asList(
                createDGSPackageType(1, "Box", "BX", "4A", "outer"),
                createDGSPackageType(2, "Drum", "DR", "1A1", "inner")
        );
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertNull(capturedArg.getStandardName());
        assertNull(capturedArg.getShortName());
        assertNull(capturedArg.getImoCode());
        assertNull(capturedArg.getType());
        assertNull(capturedArg.getEdifactCode());
        assertNull(capturedArg.getX12Code());
        assertNull(capturedArg.getXmlCode());
        assertNull(capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with standardName - should pass standardName to mapper")
    void getDGSPackageTypes_withStandardName_shouldPassStandardNameToMapper() {
        // Given
        String standardName = "Box";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, standardName, "BX", "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(standardName, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(standardName, capturedArg.getStandardName());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with shortName - should pass shortName to mapper")
    void getDGSPackageTypes_withShortName_shouldPassShortNameToMapper() {
        // Given
        String shortName = "BX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", shortName, "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, shortName, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(shortName, capturedArg.getShortName());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with imoCode - should pass imoCode to mapper")
    void getDGSPackageTypes_withImoCode_shouldPassImoCodeToMapper() {
        // Given
        String imoCode = "4A";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", imoCode, "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, imoCode, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(imoCode, capturedArg.getImoCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with type - should pass type to mapper")
    void getDGSPackageTypes_withType_shouldPassTypeToMapper() {
        // Given
        String type = "outer";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", type));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, type, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(type, capturedArg.getType());
    }

    @ParameterizedTest
    @CsvSource({
        "inner",
        "outer",
        "''"
    })
    @DisplayName("getDGSPackageTypes - parameterized type values - should pass to mapper")
    void getDGSPackageTypes_parameterizedTypeValues_shouldPassToMapper(String type) {
        // Given
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", type));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, type, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(type, capturedArg.getType());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with edifactCode - should pass edifactCode to mapper")
    void getDGSPackageTypes_withEdifactCode_shouldPassEdifactCodeToMapper() {
        // Given
        String edifactCode = "BX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, edifactCode, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(edifactCode, capturedArg.getEdifactCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with x12Code - should pass x12Code to mapper")
    void getDGSPackageTypes_withX12Code_shouldPassX12CodeToMapper() {
        // Given
        String x12Code = "CTN";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, null, x12Code, null, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(x12Code, capturedArg.getX12Code());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with xmlCode - should pass xmlCode to mapper")
    void getDGSPackageTypes_withXmlCode_shouldPassXmlCodeToMapper() {
        // Given
        String xmlCode = "BOX";
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, null, null, xmlCode, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(xmlCode, capturedArg.getXmlCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with statusCode - should pass statusCode to mapper")
    void getDGSPackageTypes_withStatusCode_shouldPassStatusCodeToMapper() {
        // Given
        Status statusCode = Status.active;
        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, "Box", "BX", "4A", "outer"));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, null, null, null, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(statusCode, capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with all parameters - should pass all fields to mapper")
    void getDGSPackageTypes_withAllParameters_shouldPassAllFieldsToMapper() {
        // Given
        String standardName = "Box";
        String shortName = "BX";
        String imoCode = "4A";
        String type = "outer";
        String edifactCode = "BX";
        String x12Code = "CTN";
        String xmlCode = "BOX";
        Status statusCode = Status.active;

        List<DGSPackageType> expectedResult = Collections.singletonList(createDGSPackageType(1, standardName, shortName, imoCode, type));
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(standardName, shortName, imoCode, type, edifactCode, x12Code, xmlCode, statusCode);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        ArgumentCaptor<DGSPackageType> captor = ArgumentCaptor.forClass(DGSPackageType.class);
        verify(dgsPackageTypeMapper, times(1)).selectDGSPackageTypes(captor.capture());

        DGSPackageType capturedArg = captor.getValue();
        assertEquals(standardName, capturedArg.getStandardName());
        assertEquals(shortName, capturedArg.getShortName());
        assertEquals(imoCode, capturedArg.getImoCode());
        assertEquals(type, capturedArg.getType());
        assertEquals(edifactCode, capturedArg.getEdifactCode());
        assertEquals(x12Code, capturedArg.getX12Code());
        assertEquals(xmlCode, capturedArg.getXmlCode());
        assertEquals(statusCode, capturedArg.getStatusCode());
    }

    @Test
    @DisplayName("getDGSPackageTypes - with empty result - should return empty list")
    void getDGSPackageTypes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(dgsPackageTypeMapper.selectDGSPackageTypes(any(DGSPackageType.class))).thenReturn(Collections.emptyList());

        // When
        List<DGSPackageType> result = dao.getDGSPackageTypes(null, null, null, null, null, null, null, null);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== geAllInnerPackageTypes Tests ==========

    @Test
    @DisplayName("geAllInnerPackageTypes - should delegate to mapper")
    void geAllInnerPackageTypes_shouldDelegateToMapper() {
        // Given
        List<DGSPackageType> expectedResult = Arrays.asList(
                createDGSPackageType(1, "Box", "BX", "4A", "inner"),
                createDGSPackageType(2, "Drum", "DR", "1A1", "inner")
        );
        when(dgsPackageTypeMapper.selectAllInnerPackageTypes()).thenReturn(expectedResult);

        // When
        List<DGSPackageType> result = dao.geAllInnerPackageTypes();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dgsPackageTypeMapper, times(1)).selectAllInnerPackageTypes();
    }

    @Test
    @DisplayName("geAllInnerPackageTypes - with empty result - should return empty list")
    void geAllInnerPackageTypes_withEmptyResult_shouldReturnEmptyList() {
        // Given
        when(dgsPackageTypeMapper.selectAllInnerPackageTypes()).thenReturn(Collections.emptyList());

        // When
        List<DGSPackageType> result = dao.geAllInnerPackageTypes();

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
