package com.inttra.mercury.common.networkservices;

import com.inttra.mercury.common.networkservices.alias.ParticipantAliasCacheKey;
import com.inttra.mercury.common.networkservices.alias.ParticipantsAliasServiceImp;
import com.inttra.mercury.common.networkservices.alias.model.Alias;
import com.inttra.mercury.common.networkservices.geography.CountryCacheKey;
import com.inttra.mercury.common.networkservices.geography.GeographyCacheKey;
import com.inttra.mercury.common.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.common.networkservices.geography.model.Country;
import com.inttra.mercury.common.networkservices.geography.model.CountryCodeType;
import com.inttra.mercury.common.networkservices.geography.model.Geography;
import com.inttra.mercury.common.networkservices.geography.model.LocationIdentifierType;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.common.networkservices.referencedata.ContainerTypeCategoryCacheKey;
import com.inttra.mercury.common.networkservices.referencedata.PackageTypeCacheKey;
import com.inttra.mercury.common.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
import io.dropwizard.core.setup.Environment;
import com.codahale.metrics.MetricRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalCacheModuleTest {

    @Mock
    private Environment environment;

    @Mock
    private MetricRegistry metricRegistry;

    @Mock
    private GeographyServiceImpl geographyService;

    @Mock
    private ReferenceDataServiceImpl referenceDataService;

    @Mock
    private NetworkParticipantServiceImpl networkParticipantService;

    @Mock
    private ParticipantsAliasServiceImp participantsAliasService;

    private LocalCacheModule module;

    @BeforeEach
    void setUp() {
        lenient().when(environment.metrics()).thenReturn(metricRegistry);
        module = new LocalCacheModule(environment);
    }


    @Test
    void testProvideGeographyCache_LoadByUnloc() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue("USNYC")
                .build();

        Geography geography = Geography.builder()
                .locationId(1)
                .locationName("New York")
                .build();

        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(geography));

        ServiceCache<GeographyCacheKey, Geography> cache = module.provideGeographyCache(geographyService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.GEOGRAPHY_CACHE, cache.getCacheName());

        Optional<Geography> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(1), result.get().getLocationId());

        verify(geographyService).getByLocationCode("USNYC");
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideGeographyCache_LoadById() {
        GeographyCacheKey key = GeographyCacheKey.builder()
                .identifierType(LocationIdentifierType.PartnerAlias)
                .geographyId(123)
                .build();

        Geography geography = Geography.builder()
                .locationId(123)
                .build();

        when(geographyService.getGeographyById(123)).thenReturn(Optional.of(geography));

        ServiceCache<GeographyCacheKey, Geography> cache = module.provideGeographyCache(geographyService);

        Optional<Geography> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(123), result.get().getLocationId());

        verify(geographyService).getGeographyById(123);
    }


    @Test
    void testProvideCountryCache_LoadByCode() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryCodeValue("US")
                .build();

        Country country = Country.builder()
                .id(1)
                .standardName("United States")
                .build();

        when(geographyService.getCountryByISOCode("US")).thenReturn(Optional.of(country));

        ServiceCache<CountryCacheKey, Country> cache = module.provideCountryCache(geographyService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.COUNTRY_CACHE, cache.getCacheName());

        Optional<Country> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(1), result.get().getId());

        verify(geographyService).getCountryByISOCode("US");
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideCountryCache_LoadById() {
        CountryCacheKey key = CountryCacheKey.builder()
                .countryId(456)
                .build();

        Country country = Country.builder()
                .id(456)
                .build();

        when(geographyService.getCountryById(456)).thenReturn(Optional.of(country));

        ServiceCache<CountryCacheKey, Country> cache = module.provideCountryCache(geographyService);

        Optional<Country> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(Integer.valueOf(456), result.get().getId());

        verify(geographyService).getCountryById(456);
    }

    @Test
    void testProvidePackageTypeCache_Success() {
        PackageTypeCacheKey key = new PackageTypeCacheKey(PackageTypeCodeType.EDI, "PK");

        PackageType packageType = PackageType.builder()
                .id(1)
                .standardName("Package")
                .build();

        when(referenceDataService.getPackageType(PackageTypeCodeType.EDI, "PK")).thenReturn(Optional.of(packageType));

        ServiceCache<PackageTypeCacheKey, PackageType> cache = module.providePackageTypeCache(referenceDataService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.PACKAGE_TYPE_CACHE, cache.getCacheName());

        Optional<PackageType> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());

        verify(referenceDataService).getPackageType(PackageTypeCodeType.EDI, "PK");
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideContainerTypeCache_Success() {
        String key = "20GP";

        ContainerType containerType = ContainerType.builder()
                .id(1)
                .typeCode("20GP")
                .build();

        when(referenceDataService.getContainerGroupType("20GP")).thenReturn(Optional.of(containerType));

        ServiceCache<String, ContainerType> cache = module.provideContainerTypeCache(referenceDataService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.CONTAINER_TYPE_CACHE, cache.getCacheName());

        Optional<ContainerType> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());

        verify(referenceDataService).getContainerGroupType("20GP");
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideContainerTypeByCategoryCache_Success() {
        Set<String> categories = new HashSet<>(Arrays.asList("DRY", "REEFER"));
        ContainerTypeCategoryCacheKey key = new ContainerTypeCategoryCacheKey(categories);

        ContainerType ct1 = ContainerType.builder().id(1).build();
        ContainerType ct2 = ContainerType.builder().id(2).build();
        List<ContainerType> containerTypes = Arrays.asList(ct1, ct2);

        when(referenceDataService.getContainersByTypeCategory(anySet())).thenReturn(containerTypes);

        ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> cache = 
            module.provideContainerTypeByCategoryCache(referenceDataService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.CONTAINER_TYPE_BY_CATEGORY_CACHE, cache.getCacheName());

        Optional<List<ContainerType>> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());

        verify(referenceDataService).getContainersByTypeCategory(anySet());
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideContainerTypeByCategoryCache_EmptyList() {
        Set<String> categories = new HashSet<>(Collections.singletonList("UNKNOWN"));
        ContainerTypeCategoryCacheKey key = new ContainerTypeCategoryCacheKey(categories);

        when(referenceDataService.getContainersByTypeCategory(anySet())).thenReturn(Collections.emptyList());

        ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> cache = 
            module.provideContainerTypeByCategoryCache(referenceDataService);

        Optional<List<ContainerType>> result = cache.getValue(key);
        assertFalse(result.isPresent());
    }


    @Test
    void testProvideParticipantCache_Success() {
        String inttraCompanyId = "COMP123";

        NetworkParticipant participant = NetworkParticipant.builder()
                .id(1)
                .build();

        when(networkParticipantService.getByInttraCompanyId(inttraCompanyId)).thenReturn(Optional.of(participant));

        ServiceCache<String, NetworkParticipant> cache = module.provideCompanyIdToParticipantCache(networkParticipantService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.PARTICIPANT_CACHE, cache.getCacheName());

        Optional<NetworkParticipant> result = cache.getValue(inttraCompanyId);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());

        verify(networkParticipantService).getByInttraCompanyId(inttraCompanyId);
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideAliasCache_LoadByParticipantId() {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder()
                .participantId(100)
                .ownerId(200)
                .build();

        Alias alias = Alias.builder()
                .id(1)
                .build();

        when(participantsAliasService.getByParticipantId(100, 200)).thenReturn(Optional.of(alias));

        ServiceCache<ParticipantAliasCacheKey, Alias> cache = module.provideParticipantAliasCache(participantsAliasService);

        assertNotNull(cache);
        assertEquals(LocalCacheModule.ALIAS_CACHE, cache.getCacheName());

        Optional<Alias> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());

        verify(participantsAliasService).getByParticipantId(100, 200);
        verify(metricRegistry).registerAll(any());
    }

    @Test
    void testProvideAliasCache_LoadByAliasName() {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder()
                .aliasName("TestAlias")
                .ownerId(200)
                .build();

        Alias alias = Alias.builder()
                .id(2)
                .build();

        when(participantsAliasService.getByAliasName("TestAlias", 200)).thenReturn(Optional.of(alias));

        ServiceCache<ParticipantAliasCacheKey, Alias> cache = module.provideParticipantAliasCache(participantsAliasService);

        Optional<Alias> result = cache.getValue(key);
        assertTrue(result.isPresent());
        assertEquals(2, result.get().getId());

        verify(participantsAliasService).getByAliasName("TestAlias", 200);
    }

    @Test
    void testProvideAliasCache_NoValidKey() {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder().build();
        // No participantId, no aliasName set

        ServiceCache<ParticipantAliasCacheKey, Alias> cache = module.provideParticipantAliasCache(participantsAliasService);

        Optional<Alias> result = cache.getValue(key);
        assertFalse(result.isPresent());

        verify(participantsAliasService, never()).getByParticipantId(anyInt(), anyInt());
        verify(participantsAliasService, never()).getByAliasName(anyString(), anyInt());
    }

    @Test
    void testConfigure() {
        // The configure method is empty but must be tested for coverage
        assertDoesNotThrow(() -> module.configure());
    }

    @Test
    void testConstantValues() {
        assertEquals("COUNTRY_CACHE", LocalCacheModule.COUNTRY_CACHE);
        assertEquals("GEOGRAPHY_CACHE", LocalCacheModule.GEOGRAPHY_CACHE);
        assertEquals("PARTICIPANT_CACHE", LocalCacheModule.PARTICIPANT_CACHE);
        assertEquals("CONTAINER_TYPE_CACHE", LocalCacheModule.CONTAINER_TYPE_CACHE);
        assertEquals("CONTAINER_TYPE_BY_CATEGORY_CACHE", LocalCacheModule.CONTAINER_TYPE_BY_CATEGORY_CACHE);
        assertEquals("PACKAGE_TYPE_CACHE", LocalCacheModule.PACKAGE_TYPE_CACHE);
        assertEquals("ALIAS_CACHE", LocalCacheModule.ALIAS_CACHE);
    }
}

