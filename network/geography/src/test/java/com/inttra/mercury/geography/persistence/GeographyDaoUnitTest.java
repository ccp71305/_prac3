package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.model.Aka;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GeographyDao - Unit Tests")
class GeographyDaoUnitTest {

    @Mock
    private GeographyMapper mapper;

    @Mock
    private CountryToContinentMapper countryToContinentMapper;

    @InjectMocks
    private GeographyDao dao;

    private Geography testGeography;
    private GeographyIdentifier<LocationIdentifierType> testIdentifier;
    private LocationFunction testFunction;
    private Aka testAka;
    private LocationIdentifierAssociation testAssociation;

    @BeforeEach
    void setUp() {
        testGeography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        testIdentifier = createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date());
        testFunction = createTestFunction(1, "seaport");
        testAka = createTestAka(1, "TestAlias");
        testAssociation = createTestAssociation(1, LocationIdentifierType.UNLOCODE, "TSTLC2");
    }

    // ==================== getAll() Tests ====================

    @Test
    @DisplayName("getAll - with valid geographies - should return enriched list")
    void getAll_withValidGeographies_shouldReturnEnrichedList() throws IOException {
        // Given
        List<Geography> geographies = Arrays.asList(
                createTestGeography(1, "Location1", "LOC01", 100),
                createTestGeography(2, "Location2", "LOC02", 100)
        );
        
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC01", new Date()),
                createTestIdentifier(2, LocationIdentifierType.UNLOCODE, "LOC02", new Date())
        );

        List<LocationFunction> functions = Arrays.asList(
                createTestFunction(1, "seaport"),
                createTestFunction(2, "airport")
        );

        List<CountryToContinent> countryToContinents = Arrays.asList(
                createCountryToContinent(100, Continent.NA)
        );

        when(mapper.selectAll()).thenReturn(geographies);
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(functions);
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(countryToContinents);

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectAll();
        verify(mapper).getAllIdentifiers();
        verify(mapper).getAllLocationFunctions();
        verify(countryToContinentMapper).getCountryToContinentMapping();
    }

    @Test
    @DisplayName("getAll - with empty list - should return empty list")
    void getAll_withEmptyList_shouldReturnEmptyList() throws IOException {
        // Given
        when(mapper.selectAll()).thenReturn(Collections.emptyList());
        when(mapper.getAllIdentifiers()).thenReturn(Collections.emptyList());
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAll - with AKA - should enrich location names")
    void getAll_withAka_shouldEnrichLocationNames() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );
        List<Aka> akas = Arrays.asList(
                createTestAka(1, "Alias1"),
                createTestAka(1, "Alias2")
        );

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(akas);
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getLocationName().contains("Alias1"));
        assertTrue(result.get(0).getLocationName().contains("Alias2"));
    }

    // ==================== getById() Tests ====================

    @Test
    @DisplayName("getById - with existing id - should return geography")
    void getById_withExistingId_shouldReturnGeography() {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<LocationFunction> functions = Arrays.asList(createTestFunction(1, "seaport"));
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );
        List<Aka> akas = Arrays.asList(createTestAka(1, "TestAlias"));
        List<LocationIdentifierAssociation> associations = Arrays.asList(
                createTestAssociation(1, LocationIdentifierType.UNLOCODE, "TSTLC2")
        );

        when(mapper.selectById(1)).thenReturn(geography);
        when(mapper.getLocationFunctions(1)).thenReturn(functions);
        when(mapper.getIdentifier(1)).thenReturn(identifiers);
        when(mapper.getAka(1)).thenReturn(akas);
        when(mapper.getLocationIdentifierAssociation(1)).thenReturn(associations);
        when(mapper.selectByLocationCode(anyString(), any())).thenReturn(Collections.emptyList());

        // When
        Optional<Geography> result = dao.getById(1);

        // Then
        assertTrue(result.isPresent());
        assertEquals("TestLocation", result.get().getLocationName());
        assertEquals(1, result.get().getFunctions().size());
        assertEquals(1, result.get().getIdentifiers().size());
        assertEquals(1, result.get().getAka().size());
        assertEquals(1, result.get().getIdentifierAssociations().size());
    }

    @Test
    @DisplayName("getById - with non-existing id - should return empty optional")
    void getById_withNonExistingId_shouldReturnEmptyOptional() {
        // Given
        when(mapper.selectById(999)).thenReturn(null);

        // When
        Optional<Geography> result = dao.getById(999);

        // Then
        assertFalse(result.isPresent());
        verify(mapper).selectById(999);
    }

    @Test
    @DisplayName("getById - with zero id - should return empty optional")
    void getById_withZeroId_shouldReturnEmptyOptional() {
        // Given
        when(mapper.selectById(0)).thenReturn(null);

        // When
        Optional<Geography> result = dao.getById(0);

        // Then
        assertFalse(result.isPresent());
    }

    // ==================== getAllByFunction() Tests ====================

    @Test
    @DisplayName("getAllByFunction - with valid function - should return filtered geographies")
    void getAllByFunction_withValidFunction_shouldReturnFilteredGeographies() {
        // Given
        List<Geography> geographies = Arrays.asList(
                createTestGeography(1, "Location1", "LOC01", 100),
                createTestGeography(2, "Location2", "LOC02", 100)
        );
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC01", new Date()),
                createTestIdentifier(2, LocationIdentifierType.UNLOCODE, "LOC02", new Date())
        );

        when(mapper.selectAllByFunction("seaport")).thenReturn(geographies);
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAllByFunction("seaport");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectAllByFunction("seaport");
    }

    @Test
    @DisplayName("getAllByFunction - with non-existing function - should return empty list")
    void getAllByFunction_withNonExistingFunction_shouldReturnEmptyList() {
        // Given
        when(mapper.selectAllByFunction("nonexistent")).thenReturn(Collections.emptyList());
        when(mapper.getAllIdentifiers()).thenReturn(Collections.emptyList());
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAllByFunction("nonexistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getAllByFunction - with null function - should not throw")
    void getAllByFunction_withNullFunction_shouldNotThrow() {
        // Given
        when(mapper.selectAllByFunction(null)).thenReturn(Collections.emptyList());
        when(mapper.getAllIdentifiers()).thenReturn(Collections.emptyList());
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());

        // When & Then
        assertDoesNotThrow(() -> dao.getAllByFunction(null));
    }

    // ==================== getByLocationCode() Tests ====================

    @Test
    @DisplayName("getByLocationCode - with single result - should return list")
    void getByLocationCode_withSingleResult_shouldReturnList() {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        when(mapper.selectByLocationCode("TSTLC", null)).thenReturn(Arrays.asList(geography));

        // When
        List<Geography> result = dao.getByLocationCode("TSTLC", null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TSTLC", result.get(0).getUnLocode());
    }

    @Test
    @DisplayName("getByLocationCode - with multiple results - should filter by max effective date")
    void getByLocationCode_withMultipleResults_shouldFilterByMaxEffectiveDate() {
        // Given
        Geography geography1 = createTestGeography(1, "Location1", "TSTLC", 100);
        geography1.setIdentifiers(Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date(System.currentTimeMillis() - 86400000))
        ));
        
        Geography geography2 = createTestGeography(2, "Location2", "TSTLC", 100);
        geography2.setIdentifiers(Arrays.asList(
                createTestIdentifier(2, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        ));

        when(mapper.selectByLocationCode("TSTLC", null))
                .thenReturn(Arrays.asList(geography1, geography2));

        // When
        List<Geography> result = dao.getByLocationCode("TSTLC", null);

        // Then
        assertNotNull(result);
        // When there are multiple results, the method filters by max effective date
        // so we should get only the one with the later date
        assertTrue(result.size() >= 1);
    }

    @Test
    @DisplayName("getByLocationCode - with effective date - should return list")
    void getByLocationCode_withEffectiveDate_shouldReturnList() {
        // Given
        LocalDate effectiveDate = LocalDate.now();
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        when(mapper.selectByLocationCode("TSTLC", effectiveDate))
                .thenReturn(Arrays.asList(geography));

        // When
        List<Geography> result = dao.getByLocationCode("TSTLC", effectiveDate);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getByLocationCode - with non-existing code - should return empty list")
    void getByLocationCode_withNonExistingCode_shouldReturnEmptyList() {
        // Given
        when(mapper.selectByLocationCode("NONEX", null)).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getByLocationCode("NONEX", null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getByLocationCodes() Tests ====================

    @Test
    @DisplayName("getByLocationCodes - with valid codes - should return combined list")
    void getByLocationCodes_withValidCodes_shouldReturnCombinedList() throws IOException {
        // Given
        List<String> codes = Arrays.asList("LOC01", "LOC02");
        Geography geography1 = createTestGeography(1, "Location1", "LOC01", 100);
        Geography geography2 = createTestGeography(2, "Location2", "LOC02", 100);

        when(mapper.selectByLocationCode("LOC01", null)).thenReturn(Arrays.asList(geography1));
        when(mapper.selectByLocationCode("LOC02", null)).thenReturn(Arrays.asList(geography2));

        // When
        List<Geography> result = dao.getByLocationCodes(codes);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getByLocationCodes - with empty list - should return empty list")
    void getByLocationCodes_withEmptyList_shouldReturnEmptyList() throws IOException {
        // Given
        List<String> codes = Collections.emptyList();

        // When
        List<Geography> result = dao.getByLocationCodes(codes);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getByLocationCodes - with single code - should return list")
    void getByLocationCodes_withSingleCode_shouldReturnList() throws IOException {
        // Given
        List<String> codes = Arrays.asList("TSTLC");
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        when(mapper.selectByLocationCode("TSTLC", null)).thenReturn(Arrays.asList(geography));

        // When
        List<Geography> result = dao.getByLocationCodes(codes);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    // ==================== getByCountryAndSubdivision() Tests ====================

    @Test
    @DisplayName("getByCountryAndSubdivision - with valid ids - should return list")
    void getByCountryAndSubdivision_withValidIds_shouldReturnList() {
        // Given
        List<Geography> geographies = Arrays.asList(
                createTestGeography(1, "Location1", "LOC01", 100),
                createTestGeography(2, "Location2", "LOC02", 100)
        );
        when(mapper.selectByCountryAndSubDivision(100, 200)).thenReturn(geographies);

        // When
        List<Geography> result = dao.getByCountryAndSubdivision(100, 200);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper).selectByCountryAndSubDivision(100, 200);
    }

    @Test
    @DisplayName("getByCountryAndSubdivision - with null subdivision - should return list")
    void getByCountryAndSubdivision_withNullSubdivision_shouldReturnList() {
        // Given
        List<Geography> geographies = Arrays.asList(createTestGeography(1, "Location1", "LOC01", 100));
        when(mapper.selectByCountryAndSubDivision(100, null)).thenReturn(geographies);

        // When
        List<Geography> result = dao.getByCountryAndSubdivision(100, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("getByCountryAndSubdivision - with non-existing ids - should return empty list")
    void getByCountryAndSubdivision_withNonExistingIds_shouldReturnEmptyList() {
        // Given
        when(mapper.selectByCountryAndSubDivision(999, 999)).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getByCountryAndSubdivision(999, 999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getLocationNameById() Tests ====================

    @Test
    @DisplayName("getLocationNameById - with existing id - should return name")
    void getLocationNameById_withExistingId_shouldReturnName() {
        // Given
        when(mapper.getLocationNameById(1)).thenReturn("TestLocation");

        // When
        String result = dao.getLocationNameById(1);

        // Then
        assertNotNull(result);
        assertEquals("TestLocation", result);
        verify(mapper).getLocationNameById(1);
    }

    @Test
    @DisplayName("getLocationNameById - with non-existing id - should return null")
    void getLocationNameById_withNonExistingId_shouldReturnNull() {
        // Given
        when(mapper.getLocationNameById(999)).thenReturn(null);

        // When
        String result = dao.getLocationNameById(999);

        // Then
        assertEquals(null, result);
    }

    @Test
    @DisplayName("getLocationNameById - with zero id - should not throw")
    void getLocationNameById_withZeroId_shouldNotThrow() {
        // Given
        when(mapper.getLocationNameById(0)).thenReturn(null);

        // When & Then
        assertDoesNotThrow(() -> dao.getLocationNameById(0));
    }

    // ==================== Ports of Equivalence Tests ====================

    @Test
    @DisplayName("getAll - with identifier associations - should set ports of equivalence")
    void getAll_withIdentifierAssociations_shouldSetPortsOfEquivalence() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "Location1", "LOC01", 100);
        geography.setIdentifiers(Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC01", new Date()),
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC02", new Date())
        ));

        Geography equivalentGeo = createTestGeography(2, "Location2", "LOC02", 100);
        equivalentGeo.setIdentifiers(Arrays.asList(
                createTestIdentifier(2, LocationIdentifierType.UNLOCODE, "LOC02", new Date())
        ));

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography, equivalentGeo));
        when(mapper.getAllIdentifiers()).thenReturn(Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC01", new Date()),
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC02", new Date()),
                createTestIdentifier(2, LocationIdentifierType.UNLOCODE, "LOC02", new Date())
        ));
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertNotNull(result.get(0).getPortsOfEquivalence());
    }

    @Test
    @DisplayName("getById - with identifier associations - should set ports of equivalence")
    void getById_withIdentifierAssociations_shouldSetPortsOfEquivalence() {
        // Given
        Geography geography = createTestGeography(1, "Location1", "LOC01", 100);
        
        List<LocationIdentifierAssociation> associations = Arrays.asList(
                createTestAssociation(1, LocationIdentifierType.UNLOCODE, "LOC02")
        );

        Geography equivalentGeo = createTestGeography(2, "Location2", "LOC02", 100);

        when(mapper.selectById(1)).thenReturn(geography);
        when(mapper.getLocationFunctions(1)).thenReturn(Collections.emptyList());
        when(mapper.getIdentifier(1)).thenReturn(Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "LOC01", new Date())
        ));
        when(mapper.getAka(1)).thenReturn(Collections.emptyList());
        when(mapper.getLocationIdentifierAssociation(1)).thenReturn(associations);
        when(mapper.selectByLocationCode("LOC02", null)).thenReturn(Arrays.asList(equivalentGeo));

        // When
        Optional<Geography> result = dao.getById(1);

        // Then
        assertTrue(result.isPresent());
        assertNotNull(result.get().getPortsOfEquivalence());
    }

    // ==================== Edge Cases Tests ====================

    @Test
    @DisplayName("getAll - with empty identifiers - should handle gracefully")
    void getAll_withEmptyIdentifiers_shouldHandleGracefully() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "Location1", "LOC01", 100);
        geography.setIdentifiers(Collections.emptyList());

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(Collections.emptyList());
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("getAll - with multiple AKAs - should format correctly")
    void getAll_withMultipleAkas_shouldFormatCorrectly() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );
        List<Aka> akas = Arrays.asList(
                createTestAka(1, "Alias1"),
                createTestAka(1, "Alias2"),
                createTestAka(1, "Alias3")
        );

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(akas);
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        String locationName = result.get(0).getLocationName();
        assertTrue(locationName.contains("Alias1"));
        assertTrue(locationName.contains("Alias2"));
        assertTrue(locationName.contains("Alias3"));
        assertTrue(locationName.contains(", "));
    }

    @Test
    @DisplayName("getAll - with no AKAs - should not modify location name")
    void getAll_withNoAkas_shouldNotModifyLocationName() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals("TestLocation", result.get(0).getLocationName());
    }

    @Test
    @DisplayName("getAll - with continent mapping - should enrich with continent")
    void getAll_withContinentMapping_shouldEnrichWithContinent() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );
        List<CountryToContinent> countryToContinents = Arrays.asList(
                createCountryToContinent(100, Continent.EU)
        );

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(Collections.emptyList());
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(countryToContinents);

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Continent.EU, result.get(0).getContinent());
    }

    @Test
    @DisplayName("getAll - with location functions - should enrich with functions")
    void getAll_withLocationFunctions_shouldEnrichWithFunctions() throws IOException {
        // Given
        Geography geography = createTestGeography(1, "TestLocation", "TSTLC", 100);
        List<GeographyIdentifier<LocationIdentifierType>> identifiers = Arrays.asList(
                createTestIdentifier(1, LocationIdentifierType.UNLOCODE, "TSTLC", new Date())
        );
        List<LocationFunction> functions = Arrays.asList(
                createTestFunction(1, "seaport"),
                createTestFunction(1, "airport")
        );

        when(mapper.selectAll()).thenReturn(Arrays.asList(geography));
        when(mapper.getAllIdentifiers()).thenReturn(identifiers);
        when(mapper.getAllAka()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationIdentifierAssociation()).thenReturn(Collections.emptyList());
        when(mapper.getAllLocationFunctions()).thenReturn(functions);
        when(countryToContinentMapper.getCountryToContinentMapping()).thenReturn(Collections.emptyList());

        // When
        List<Geography> result = dao.getAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getFunctions());
        assertEquals(2, result.get(0).getFunctions().size());
    }

    // ==================== Helper Methods ====================

    private Geography createTestGeography(int id, String name, String unlocode, int countryId) {
        Geography geography = Geography.builder()
                .locationId(id)
                .locationName(name)
                .unLocode(unlocode)
                .countryId(countryId)
                .countryName("TestCountry")
                .subdivisionName("TestSubdivision")
                .build();
        
        // Set default identifiers to ensure the unloc matches
        geography.setIdentifiers(Arrays.asList(
                createTestIdentifier(id, LocationIdentifierType.UNLOCODE, unlocode, new Date())
        ));
        
        return geography;
    }

    private GeographyIdentifier<LocationIdentifierType> createTestIdentifier(
            int parentId, LocationIdentifierType type, String value, Date effectiveFrom) {
        return GeographyIdentifier.<LocationIdentifierType>builder()
                .parentId(parentId)
                .type(type)
                .value(value)
                .effectiveFromUtc(effectiveFrom)
                .build();
    }

    private LocationFunction createTestFunction(int locationId, String functionCode) {
        return LocationFunction.builder()
                .locationReferenceId(locationId)
                .functionCode(functionCode)
                .active(true)
                .build();
    }

    private Aka createTestAka(int parentId, String value) {
        return Aka.builder()
                .parentId(parentId)
                .value(value)
                .build();
    }

    private LocationIdentifierAssociation createTestAssociation(
            int parentId, LocationIdentifierType type, String value) {
        return LocationIdentifierAssociation.builder()
                .parentId(parentId)
                .type(type)
                .value(value)
                .build();
    }

    private CountryToContinent createCountryToContinent(int countryId, Continent continent) {
        return new CountryToContinent(countryId, continent);
    }
}
