package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryBasics;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.CountryRegionMapping;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CountryDao - Unit Tests")
class CountryDaoUnitTest {

    @Mock
    private CountryMapper mapper;

    @Mock
    private CountryMapperReadOnly mapperReadOnly;

    @InjectMocks
    private CountryDao dao;

    private Country testCountry;
    private static final int TEST_COUNTRY_ID = 1;
    private static final String TEST_COUNTRY_CODE = "US";

    @BeforeEach
    void setUp() {
        testCountry = createTestCountry(TEST_COUNTRY_ID, "United States", "US");
        
        // Mock mapper.insert to set the ID on the country object
        when(mapper.insert(any(Country.class))).thenAnswer(invocation -> {
            Country c = invocation.getArgument(0);
            c.setId(TEST_COUNTRY_ID);
            return 1;
        });
    }

    // ==================== addNewCountry Tests ====================

    @Test
    @DisplayName("addNewCountry - with country without identifiers or aka - should insert and return country")
    void addNewCountry_withCountryWithoutIdentifiersOrAka_shouldInsertAndReturnCountry() throws IOException {
        Country country = Country.builder()
                .standardName("Test Country")
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        assertEquals(TEST_COUNTRY_ID, result.getId());
        verify(mapper, times(1)).insert(country);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
        verify(mapper, never()).insertIdentifiers(any());
        verify(mapper, never()).insertAka(any());
    }

    @Test
    @DisplayName("addNewCountry - with country with identifiers - should insert country and identifiers")
    void addNewCountry_withCountryWithIdentifiers_shouldInsertCountryAndIdentifiers() throws IOException {
        GeographyIdentifier<CountryIdentifierType> identifier = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        Country country = Country.builder()
                .standardName("Test Country")
                .identifiers(Arrays.asList(identifier))
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(identifier))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        assertEquals(TEST_COUNTRY_ID, result.getId());
        verify(mapper, times(1)).insert(country);
        verify(mapper, times(1)).insertIdentifiers(identifier);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("addNewCountry - with country with aka - should insert country and aka")
    void addNewCountry_withCountryWithAka_shouldInsertCountryAndAka() throws IOException {
        Aka aka = createTestAka("USA");
        Country country = Country.builder()
                .standardName("Test Country")
                .aka(Arrays.asList(aka))
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(Arrays.asList(aka))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).insert(country);
        verify(mapper, times(1)).insertAka(aka);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("addNewCountry - with country with multiple identifiers and aka - should insert all")
    void addNewCountry_withCountryWithMultipleIdentifiersAndAka_shouldInsertAll() throws IOException {
        GeographyIdentifier<CountryIdentifierType> identifier1 = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        GeographyIdentifier<CountryIdentifierType> identifier2 = createTestIdentifier("USA", CountryIdentifierType.ISOAlpha3);
        Aka aka1 = createTestAka("USA");
        Aka aka2 = createTestAka("United States");

        Country country = Country.builder()
                .standardName("Test Country")
                .identifiers(Arrays.asList(identifier1, identifier2))
                .aka(Arrays.asList(aka1, aka2))
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(identifier1, identifier2))
                .aka(Arrays.asList(aka1, aka2))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).insert(country);
        verify(mapper, times(2)).insertIdentifiers(any());
        verify(mapper, times(2)).insertAka(any());
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("addNewCountry - with null identifiers - should not insert identifiers")
    void addNewCountry_withNullIdentifiers_shouldNotInsertIdentifiers() throws IOException {
        Country country = Country.builder()
                .standardName("Test Country")
                .identifiers(null)
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).insert(country);
        verify(mapper, never()).insertIdentifiers(any());
    }

    @Test
    @DisplayName("addNewCountry - with null aka - should not insert aka")
    void addNewCountry_withNullAka_shouldNotInsertAka() throws IOException {
        Country country = Country.builder()
                .standardName("Test Country")
                .aka(null)
                .build();
        Country savedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(savedCountry);

        Country result = dao.addNewCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).insert(country);
        verify(mapper, never()).insertAka(any());
    }

    // ==================== updateCountry Tests ====================

    @Test
    @DisplayName("updateCountry - with country without identifiers or aka - should update and return country")
    void updateCountry_withCountryWithoutIdentifiersOrAka_shouldUpdateAndReturnCountry() throws IOException {
        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .build();
        Country updatedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(updatedCountry);

        Country result = dao.updateCountry(country);

        assertNotNull(result);
        assertNotNull(country.getLastModifiedDateUtc());
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("updateCountry - with identifiers - should delete old and insert new identifiers")
    void updateCountry_withIdentifiers_shouldDeleteOldAndInsertNewIdentifiers() throws IOException {
        GeographyIdentifier<CountryIdentifierType> identifier = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .identifiers(Arrays.asList(identifier))
                .build();
        Country updatedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .identifiers(Arrays.asList(identifier))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(updatedCountry);

        Country result = dao.updateCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).deleteIdentifiers(TEST_COUNTRY_ID);
        verify(mapper, times(1)).insertIdentifiers(identifier);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("updateCountry - with aka - should delete old and insert new aka")
    void updateCountry_withAka_shouldDeleteOldAndInsertNewAka() throws IOException {
        Aka aka = createTestAka("USA");
        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .aka(Arrays.asList(aka))
                .build();
        Country updatedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .aka(Arrays.asList(aka))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(updatedCountry);

        Country result = dao.updateCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).deleteAka(TEST_COUNTRY_ID);
        verify(mapper, times(1)).insertAka(aka);
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("updateCountry - with multiple identifiers and aka - should handle all")
    void updateCountry_withMultipleIdentifiersAndAka_shouldHandleAll() throws IOException {
        GeographyIdentifier<CountryIdentifierType> identifier1 = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        GeographyIdentifier<CountryIdentifierType> identifier2 = createTestIdentifier("USA", CountryIdentifierType.ISOAlpha3);
        Aka aka1 = createTestAka("USA");
        Aka aka2 = createTestAka("United States");

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .identifiers(Arrays.asList(identifier1, identifier2))
                .aka(Arrays.asList(aka1, aka2))
                .build();
        Country updatedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Updated Country")
                .identifiers(Arrays.asList(identifier1, identifier2))
                .aka(Arrays.asList(aka1, aka2))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(updatedCountry);

        Country result = dao.updateCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).deleteIdentifiers(TEST_COUNTRY_ID);
        verify(mapper, times(2)).insertIdentifiers(any());
        verify(mapper, times(1)).deleteAka(TEST_COUNTRY_ID);
        verify(mapper, times(2)).insertAka(any());
    }

    // ==================== upsertCountry Tests ====================

    @Test
    @DisplayName("upsertCountry - with new identifiers (id=0) - should insert identifiers")
    void upsertCountry_withNewIdentifiers_shouldInsertIdentifiers() throws IOException {
        GeographyIdentifier<CountryIdentifierType> newIdentifier = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        newIdentifier.setId(0);

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(newIdentifier))
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(newIdentifier))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).insertIdentifiers(newIdentifier);
        verify(mapper, never()).updateIdentifiers(any());
    }

    @Test
    @DisplayName("upsertCountry - with existing identifiers (id>0) - should update identifiers")
    void upsertCountry_withExistingIdentifiers_shouldUpdateIdentifiers() throws IOException {
        GeographyIdentifier<CountryIdentifierType> existingIdentifier = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        existingIdentifier.setId(10);

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(existingIdentifier))
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(existingIdentifier))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        assertNotNull(existingIdentifier.getLastModifiedDateUtc());
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).updateIdentifiers(existingIdentifier);
        verify(mapper, never()).insertIdentifiers(any());
    }

    @Test
    @DisplayName("upsertCountry - with new aka (id=0) - should insert aka")
    void upsertCountry_withNewAka_shouldInsertAka() throws IOException {
        Aka newAka = createTestAka("USA");
        newAka.setId(0);

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(Arrays.asList(newAka))
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(Arrays.asList(newAka))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).insertAka(newAka);
        verify(mapper, never()).updateAka(any());
    }

    @Test
    @DisplayName("upsertCountry - with existing aka (id>0) - should update aka")
    void upsertCountry_withExistingAka_shouldUpdateAka() throws IOException {
        Aka existingAka = createTestAka("USA");
        existingAka.setId(20);

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(Arrays.asList(existingAka))
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(Arrays.asList(existingAka))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        assertNotNull(existingAka.getLastModifiedDateUtc());
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).updateAka(existingAka);
        verify(mapper, never()).insertAka(any());
    }

    @Test
    @DisplayName("upsertCountry - with mixed new and existing identifiers and aka - should handle correctly")
    void upsertCountry_withMixedNewAndExistingIdentifiersAndAka_shouldHandleCorrectly() throws IOException {
        GeographyIdentifier<CountryIdentifierType> newIdentifier = createTestIdentifier("US", CountryIdentifierType.ISOAlpha2);
        newIdentifier.setId(0);
        GeographyIdentifier<CountryIdentifierType> existingIdentifier = createTestIdentifier("USA", CountryIdentifierType.ISOAlpha3);
        existingIdentifier.setId(10);

        Aka newAka = createTestAka("USA");
        newAka.setId(0);
        Aka existingAka = createTestAka("United States");
        existingAka.setId(20);

        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(newIdentifier, existingIdentifier))
                .aka(Arrays.asList(newAka, existingAka))
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(Arrays.asList(newIdentifier, existingIdentifier))
                .aka(Arrays.asList(newAka, existingAka))
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, times(1)).insertIdentifiers(newIdentifier);
        verify(mapper, times(1)).updateIdentifiers(existingIdentifier);
        verify(mapper, times(1)).insertAka(newAka);
        verify(mapper, times(1)).updateAka(existingAka);
    }

    @Test
    @DisplayName("upsertCountry - with null identifiers - should not process identifiers")
    void upsertCountry_withNullIdentifiers_shouldNotProcessIdentifiers() throws IOException {
        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .identifiers(null)
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, never()).insertIdentifiers(any());
        verify(mapper, never()).updateIdentifiers(any());
    }

    @Test
    @DisplayName("upsertCountry - with null aka - should not process aka")
    void upsertCountry_withNullAka_shouldNotProcessAka() throws IOException {
        Country country = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .aka(null)
                .build();
        Country upsertedCountry = Country.builder()
                .id(TEST_COUNTRY_ID)
                .standardName("Test Country")
                .build();

        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(upsertedCountry);

        Country result = dao.upsertCountry(country);

        assertNotNull(result);
        verify(mapper, times(1)).update(country);
        verify(mapper, never()).insertAka(any());
        verify(mapper, never()).updateAka(any());
    }

    // ==================== getCountryById Tests ====================

    @Test
    @DisplayName("getCountryById - with valid id - should return country")
    void getCountryById_withValidId_shouldReturnCountry() throws IOException {
        when(mapper.selectById(TEST_COUNTRY_ID)).thenReturn(testCountry);

        Country result = dao.getCountryById(TEST_COUNTRY_ID);

        assertNotNull(result);
        assertEquals(TEST_COUNTRY_ID, result.getId());
        verify(mapper, times(1)).selectById(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("getCountryById - with non-existing id - should return null")
    void getCountryById_withNonExistingId_shouldReturnNull() throws IOException {
        when(mapper.selectById(999)).thenReturn(null);

        Country result = dao.getCountryById(999);

        assertEquals(null, result);
        verify(mapper, times(1)).selectById(999);
    }

    // ==================== getAllCountry Tests ====================

    @Test
    @DisplayName("getAllCountry - should return all countries")
    void getAllCountry_shouldReturnAllCountries() throws IOException {
        List<Country> countries = Arrays.asList(
                createTestCountry(1, "Country 1", "C1"),
                createTestCountry(2, "Country 2", "C2"),
                createTestCountry(3, "Country 3", "C3")
        );
        when(mapper.selectAll()).thenReturn(countries);

        List<Country> result = dao.getAllCountry();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mapper, times(1)).selectAll();
    }

    @Test
    @DisplayName("getAllCountry - with empty list - should return empty list")
    void getAllCountry_withEmptyList_shouldReturnEmptyList() throws IOException {
        when(mapper.selectAll()).thenReturn(Collections.emptyList());

        List<Country> result = dao.getAllCountry();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mapper, times(1)).selectAll();
    }

    // ==================== getAllCountryBasics Tests ====================

    @Test
    @DisplayName("getAllCountryBasics - should return all country basics")
    void getAllCountryBasics_shouldReturnAllCountryBasics() {
        List<CountryBasics> countryBasics = Arrays.asList(
                createTestCountryBasics(1, "Country 1", "C1"),
                createTestCountryBasics(2, "Country 2", "C2")
        );
        when(mapperReadOnly.selectAllCountryBasics()).thenReturn(countryBasics);

        List<CountryBasics> result = dao.getAllCountryBasics();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).selectAllCountryBasics();
    }

    @Test
    @DisplayName("getAllCountryBasics - with empty list - should return empty list")
    void getAllCountryBasics_withEmptyList_shouldReturnEmptyList() {
        when(mapperReadOnly.selectAllCountryBasics()).thenReturn(Collections.emptyList());

        List<CountryBasics> result = dao.getAllCountryBasics();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mapperReadOnly, times(1)).selectAllCountryBasics();
    }

    // ==================== deleteCountry Tests ====================

    @Test
    @DisplayName("deleteCountry - should delete identifiers, aka and country")
    void deleteCountry_shouldDeleteIdentifiersAkaAndCountry() {
        when(mapper.delete(TEST_COUNTRY_ID)).thenReturn(1);

        int result = dao.deleteCountry(TEST_COUNTRY_ID);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteIdentifiers(TEST_COUNTRY_ID);
        verify(mapper, times(1)).deleteAka(TEST_COUNTRY_ID);
        verify(mapper, times(1)).delete(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("deleteCountry - with non-existing country - should return 0")
    void deleteCountry_withNonExistingCountry_shouldReturn0() {
        when(mapper.delete(999)).thenReturn(0);

        int result = dao.deleteCountry(999);

        assertEquals(0, result);
        verify(mapper, times(1)).deleteIdentifiers(999);
        verify(mapper, times(1)).deleteAka(999);
        verify(mapper, times(1)).delete(999);
    }

    // ==================== getCountry Tests ====================

    @Test
    @DisplayName("getCountry - with country criteria - should return matching countries")
    void getCountry_withCountryCriteria_shouldReturnMatchingCountries() throws IOException {
        Country searchCriteria = Country.builder()
                .standardName("United")
                .build();
        List<Country> countries = Arrays.asList(
                createTestCountry(1, "United States", "US"),
                createTestCountry(2, "United Kingdom", "UK")
        );
        when(mapper.select(searchCriteria)).thenReturn(countries);

        List<Country> result = dao.getCountry(searchCriteria);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapper, times(1)).select(searchCriteria);
    }

    @Test
    @DisplayName("getCountry - with no matches - should return empty list")
    void getCountry_withNoMatches_shouldReturnEmptyList() throws IOException {
        Country searchCriteria = Country.builder()
                .standardName("NonExistent")
                .build();
        when(mapper.select(searchCriteria)).thenReturn(Collections.emptyList());

        List<Country> result = dao.getCountry(searchCriteria);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mapper, times(1)).select(searchCriteria);
    }

    // ==================== deleteAllCountry Tests ====================

    @Test
    @DisplayName("deleteAllCountry - should delete all identifiers, aka and countries")
    void deleteAllCountry_shouldDeleteAllIdentifiersAkaAndCountries() {
        when(mapper.deleteAll()).thenReturn(5);

        int result = dao.deleteAllCountry();

        assertEquals(5, result);
        verify(mapper, times(1)).deleteAllIdentifiers();
        verify(mapper, times(1)).deleteAllAka();
        verify(mapper, times(1)).deleteAll();
    }

    @Test
    @DisplayName("deleteAllCountry - with no countries - should return 0")
    void deleteAllCountry_withNoCountries_shouldReturn0() {
        when(mapper.deleteAll()).thenReturn(0);

        int result = dao.deleteAllCountry();

        assertEquals(0, result);
        verify(mapper, times(1)).deleteAllIdentifiers();
        verify(mapper, times(1)).deleteAllAka();
        verify(mapper, times(1)).deleteAll();
    }

    // ==================== deleteCurrencyCode Tests ====================

    @Test
    @DisplayName("deleteCurrencyCode - with valid country id - should delete currency code")
    void deleteCurrencyCode_withValidCountryId_shouldDeleteCurrencyCode() {
        when(mapper.deleteCurrencyCode(TEST_COUNTRY_ID)).thenReturn(1);

        int result = dao.deleteCurrencyCode(TEST_COUNTRY_ID);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteCurrencyCode(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("deleteCurrencyCode - with non-existing country - should return 0")
    void deleteCurrencyCode_withNonExistingCountry_shouldReturn0() {
        when(mapper.deleteCurrencyCode(999)).thenReturn(0);

        int result = dao.deleteCurrencyCode(999);

        assertEquals(0, result);
        verify(mapper, times(1)).deleteCurrencyCode(999);
    }

    // ==================== deleteEmbargoedCountry Tests ====================

    @Test
    @DisplayName("deleteEmbargoedCountry - with valid country id - should delete embargoed country")
    void deleteEmbargoedCountry_withValidCountryId_shouldDeleteEmbargoedCountry() {
        when(mapper.deleteEmbargoedCountry(TEST_COUNTRY_ID)).thenReturn(1);

        int result = dao.deleteEmbargoedCountry(TEST_COUNTRY_ID);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteEmbargoedCountry(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("deleteEmbargoedCountry - with non-existing country - should return 0")
    void deleteEmbargoedCountry_withNonExistingCountry_shouldReturn0() {
        when(mapper.deleteEmbargoedCountry(999)).thenReturn(0);

        int result = dao.deleteEmbargoedCountry(999);

        assertEquals(0, result);
        verify(mapper, times(1)).deleteEmbargoedCountry(999);
    }

    // ==================== deleteCountryRegionMapping Tests ====================

    @Test
    @DisplayName("deleteCountryRegionMapping - with valid country id - should delete mapping")
    void deleteCountryRegionMapping_withValidCountryId_shouldDeleteMapping() {
        when(mapper.deleteCountryRegionMapping(TEST_COUNTRY_ID)).thenReturn(1);

        int result = dao.deleteCountryRegionMapping(TEST_COUNTRY_ID);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteCountryRegionMapping(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("deleteCountryRegionMapping - with non-existing country - should return 0")
    void deleteCountryRegionMapping_withNonExistingCountry_shouldReturn0() {
        when(mapper.deleteCountryRegionMapping(999)).thenReturn(0);

        int result = dao.deleteCountryRegionMapping(999);

        assertEquals(0, result);
        verify(mapper, times(1)).deleteCountryRegionMapping(999);
    }

    // ==================== deleteConnectionRuleCountry Tests ====================

    @Test
    @DisplayName("deleteConnectionRuleCountry - with valid country id - should delete connection rule")
    void deleteConnectionRuleCountry_withValidCountryId_shouldDeleteConnectionRule() {
        when(mapper.deleteConnectionRuleCountry(TEST_COUNTRY_ID)).thenReturn(1);

        int result = dao.deleteConnectionRuleCountry(TEST_COUNTRY_ID);

        assertEquals(1, result);
        verify(mapper, times(1)).deleteConnectionRuleCountry(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("deleteConnectionRuleCountry - with null country id - should handle gracefully")
    void deleteConnectionRuleCountry_withNullCountryId_shouldHandleGracefully() {
        when(mapper.deleteConnectionRuleCountry(null)).thenReturn(0);

        int result = dao.deleteConnectionRuleCountry(null);

        assertEquals(0, result);
        verify(mapper, times(1)).deleteConnectionRuleCountry(null);
    }

    // ==================== getCurrencyCodesForCountry Tests ====================

    @Test
    @DisplayName("getCurrencyCodesForCountry - with valid country id - should return currency codes")
    void getCurrencyCodesForCountry_withValidCountryId_shouldReturnCurrencyCodes() {
        List<CurrencyCode> currencyCodes = Arrays.asList(
                createTestCurrencyCode("USD"),
                createTestCurrencyCode("EUR")
        );
        when(mapperReadOnly.getCurrencyCodesForCountry(TEST_COUNTRY_ID)).thenReturn(currencyCodes);

        List<CurrencyCode> result = dao.getCurrencyCodesForCountry(TEST_COUNTRY_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getCurrencyCodesForCountry(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("getCurrencyCodesForCountry - with no currency codes - should return empty list")
    void getCurrencyCodesForCountry_withNoCurrencyCodes_shouldReturnEmptyList() {
        when(mapperReadOnly.getCurrencyCodesForCountry(TEST_COUNTRY_ID)).thenReturn(Collections.emptyList());

        List<CurrencyCode> result = dao.getCurrencyCodesForCountry(TEST_COUNTRY_ID);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mapperReadOnly, times(1)).getCurrencyCodesForCountry(TEST_COUNTRY_ID);
    }

    // ==================== getCountryRegionMapping Tests ====================

    @Test
    @DisplayName("getCountryRegionMapping - with valid country id - should return mappings")
    void getCountryRegionMapping_withValidCountryId_shouldReturnMappings() {
        List<CountryRegionMapping> mappings = Arrays.asList(
                createTestCountryRegionMapping(TEST_COUNTRY_ID, 1),
                createTestCountryRegionMapping(TEST_COUNTRY_ID, 2)
        );
        when(mapperReadOnly.getCountryRegionMapping(TEST_COUNTRY_ID)).thenReturn(mappings);

        List<CountryRegionMapping> result = dao.getCountryRegionMapping(TEST_COUNTRY_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getCountryRegionMapping(TEST_COUNTRY_ID);
    }

    @Test
    @DisplayName("getCountryRegionMapping - with no mappings - should return empty list")
    void getCountryRegionMapping_withNoMappings_shouldReturnEmptyList() {
        when(mapperReadOnly.getCountryRegionMapping(TEST_COUNTRY_ID)).thenReturn(Collections.emptyList());

        List<CountryRegionMapping> result = dao.getCountryRegionMapping(TEST_COUNTRY_ID);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mapperReadOnly, times(1)).getCountryRegionMapping(TEST_COUNTRY_ID);
    }

    // ==================== getRegion Tests ====================

    @Test
    @DisplayName("getRegion - with valid country id and provider - should return region")
    void getRegion_withValidCountryIdAndProvider_shouldReturnRegion() {
        Region region = createTestRegion("TestRegion");
        when(mapperReadOnly.getRegion(TEST_COUNTRY_ID, "TestProvider")).thenReturn(region);

        Region result = dao.getRegion(TEST_COUNTRY_ID, "TestProvider");

        assertNotNull(result);
        assertEquals("TestRegion", result.getName());
        verify(mapperReadOnly, times(1)).getRegion(TEST_COUNTRY_ID, "TestProvider");
    }

    @Test
    @DisplayName("getRegion - with non-existing mapping - should return null")
    void getRegion_withNonExistingMapping_shouldReturnNull() {
        when(mapperReadOnly.getRegion(999, "NonExistentProvider")).thenReturn(null);

        Region result = dao.getRegion(999, "NonExistentProvider");

        assertEquals(null, result);
        verify(mapperReadOnly, times(1)).getRegion(999, "NonExistentProvider");
    }

    // ==================== getCountryByCode Tests ====================

    @Test
    @DisplayName("getCountryByCode - with valid country code - should return optional with country basics")
    void getCountryByCode_withValidCountryCode_shouldReturnOptionalWithCountryBasics() {
        CountryBasics countryBasics = createTestCountryBasics(TEST_COUNTRY_ID, "United States", TEST_COUNTRY_CODE);
        when(mapperReadOnly.getCountryBasicsFromCode(TEST_COUNTRY_CODE)).thenReturn(countryBasics);

        Optional<CountryBasics> result = dao.getCountryByCode(TEST_COUNTRY_CODE);

        assertTrue(result.isPresent());
        assertEquals(TEST_COUNTRY_CODE, result.get().getIsoAlpha2Code());
        verify(mapperReadOnly, times(1)).getCountryBasicsFromCode(TEST_COUNTRY_CODE);
    }

    @Test
    @DisplayName("getCountryByCode - with non-existing country code - should return empty optional")
    void getCountryByCode_withNonExistingCountryCode_shouldReturnEmptyOptional() {
        when(mapperReadOnly.getCountryBasicsFromCode("XX")).thenReturn(null);

        Optional<CountryBasics> result = dao.getCountryByCode("XX");

        assertFalse(result.isPresent());
        verify(mapperReadOnly, times(1)).getCountryBasicsFromCode("XX");
    }

    // ==================== Helper Methods ====================

    private Country createTestCountry(int id, String name, String code) {
        return Country.builder()
                .id(id)
                .standardName(name)
                .build();
    }

    private CountryBasics createTestCountryBasics(int id, String name, String iso2) {
        return CountryBasics.builder()
                .id(id)
                .name(name)
                .isoAlpha2Code(iso2)
                .build();
    }

    private GeographyIdentifier<CountryIdentifierType> createTestIdentifier(String value, CountryIdentifierType type) {
        GeographyIdentifier<CountryIdentifierType> identifier = new GeographyIdentifier<>();
        identifier.setValue(value);
        identifier.setType(type);
        return identifier;
    }

    private Aka createTestAka(String value) {
        Aka aka = new Aka();
        aka.setValue(value);
        aka.setActive(true);
        return aka;
    }

    private CurrencyCode createTestCurrencyCode(String code) {
        return CurrencyCode.builder()
                .alphaCode(code)
                .build();
    }

    private CountryRegionMapping createTestCountryRegionMapping(int countryId, int regionId) {
        return CountryRegionMapping.builder()
                .countryId(countryId)
                .regionId(regionId)
                .build();
    }

    private Region createTestRegion(String name) {
        return Region.builder()
                .name(name)
                .build();
    }
}
