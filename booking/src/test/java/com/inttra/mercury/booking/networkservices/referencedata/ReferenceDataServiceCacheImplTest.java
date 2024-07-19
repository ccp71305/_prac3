package com.inttra.mercury.booking.networkservices.referencedata;

import com.codahale.metrics.MetricRegistry;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.dgs.service.DGSServiceCacheImpl;
import com.inttra.mercury.booking.dgs.service.DGSServiceImpl;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.util.CollectionSupport;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import io.dropwizard.core.setup.Environment;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class ReferenceDataServiceCacheImplTest {

	@Test
	public void testGetPackageType() {
		
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));

		PackageType packageType = PackageType.builder().edifactCode(TestSupport.genRandomString("")).build();
		
		ReferenceDataServiceImpl service = Mockito.mock(ReferenceDataServiceImpl.class);
		when(service.getPackageType(eq(PackageTypeCodeType.EDI), eq(packageType.getEdifactCode()))).thenReturn(Optional.of(packageType));
		
		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);
		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);

		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = new LocalCacheModule(environment).providePackageTypeCache(service);
		
		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
		
		for (int i = 0, len = 2; i < len; i++) {
			Optional<PackageType> packageType1 = cachingService.getPackageType(PackageTypeCodeType.EDI, packageType.getEdifactCode());
			Assert.assertNotNull(packageType1);
			Assert.assertTrue(packageType1.isPresent());
			Assert.assertEquals(packageType1.get(), packageType);
		}
		
		// 2 calls made, one served from cache, only one from network
		Mockito.verify(service).getPackageType(eq(PackageTypeCodeType.EDI), eq(packageType.getEdifactCode()));
		Mockito.verifyNoMoreInteractions(service, containerTypeByCategoryCache, containerTypeCache);

	}
	
	@Test
	public void testGetContainerGroupType() {
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));

		ContainerType containerType = ContainerType.builder().typeCode(TestSupport.genRandomString("")).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build();

		ReferenceDataServiceImpl service = Mockito.mock(ReferenceDataServiceImpl.class);
		when(service.getContainerGroupType(eq(containerType.getTypeCode()))).thenReturn(Optional.of(containerType));

		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);

		ServiceCache<String, ContainerType> containerTypeCache = new LocalCacheModule(environment).provideContainerTypeCache(service);
		
		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
		
		for (int i = 0, len = 2; i < len; i++) {
			Optional<ContainerType> containerType1 = cachingService.getContainerGroupType(containerType.getTypeCode());
			Assert.assertNotNull(containerType1);
			Assert.assertTrue(containerType1.isPresent());
			Assert.assertEquals(containerType1.get(), containerType);
		}
		
		// 2 calls made, one served from cache, only one from network
		Mockito.verify(service).getContainerGroupType(eq(containerType.getTypeCode()));
		Mockito.verifyNoMoreInteractions(service, containerTypeByCategoryCache, packageTypeCache);
		
	}
	
	@Test
    public void testGetContainersByTypeCategory() {

	        Environment environment = Mockito.mock(Environment.class);
		    when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));

    		ContainerType reefer = ContainerType.builder().typeCode(TestSupport.genRandomString("")).typeCategory(ContainerType.TYPE_CATEGORY_REEFER).build();
    		ContainerType hybrid = ContainerType.builder().typeCode(TestSupport.genRandomString("")).typeCategory(ContainerType.TYPE_CATEGORY_HYBRID).build();
    	
    		ReferenceDataServiceImpl service = Mockito.mock(ReferenceDataServiceImpl.class);
    		when(service.getContainersByTypeCategory(eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER)))).thenReturn(CollectionSupport.list(reefer));
    		when(service.getContainersByTypeCategory(eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_HYBRID)))).thenReturn(CollectionSupport.list(hybrid));

    		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);
    		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = Mockito.mock(ServiceCache.class);
    		
    		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = new LocalCacheModule(environment).provideContainerTypeByCategoryCache(service);

    		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
    		
    		for (int i = 0, len = 2; i < len; i++) {
        		List<ContainerType> reefer1 = cachingService.getContainersByTypeCategory(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER));
        		Assert.assertNotNull(reefer1);
        		Assert.assertFalse(reefer1.isEmpty());
        		Assert.assertTrue(reefer1.contains(reefer));
        		
    			List<ContainerType> hybrid1 = cachingService.getContainersByTypeCategory(CollectionSupport.set(ContainerType.TYPE_CATEGORY_HYBRID));
    			Assert.assertNotNull(hybrid1);
    			Assert.assertFalse(hybrid1.isEmpty());
    			Assert.assertTrue(hybrid1.contains(hybrid));
    		}
    		
    		// 2 calls made, one served from cache, only one from network
    		Mockito.verify(service).getContainersByTypeCategory(eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_REEFER)));
    		Mockito.verify(service).getContainersByTypeCategory(eq(CollectionSupport.set(ContainerType.TYPE_CATEGORY_HYBRID)));
    		Mockito.verifyNoMoreInteractions(service, containerTypeCache, packageTypeCache);
    }
    
    @Test
    public void testGetPackageTypeNullPackageTypeCode() {

		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);

    		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);

    		Optional<PackageType> packageType0 = cachingService.getPackageType(PackageTypeCodeType.EDI, null);

    		Assert.assertNotNull(packageType0);
    		Assert.assertFalse(packageType0.isPresent());
    		
    		Mockito.verifyNoMoreInteractions(containerTypeCache, packageTypeCache, containerTypeByCategoryCache);
    		
    }

    @Test
    public void testGetContainerGroupTypeNullTypeCode() {

		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);

    		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);

    		Optional<ContainerType> containerType0 = cachingService.getContainerGroupType(null);

    		Assert.assertNotNull(containerType0);
    		Assert.assertFalse(containerType0.isPresent());
    		
    		Mockito.verifyNoMoreInteractions(containerTypeCache, packageTypeCache, containerTypeByCategoryCache);

    }
    
    @Test
    public void testGetContainersByTypeCategoryNullTypeCategory() {

		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = Mockito.mock(ServiceCache.class);
		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);

    		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
    		
    		List<ContainerType> containerTypes = cachingService.getContainersByTypeCategory(null);
    		
    		Assert.assertNotNull(containerTypes);
    		Assert.assertTrue(containerTypes.isEmpty());
    		
    		Mockito.verifyNoMoreInteractions(containerTypeCache, packageTypeCache, containerTypeByCategoryCache);

    		Mockito.verifyNoMoreInteractions(containerTypeCache, packageTypeCache, containerTypeByCategoryCache);

    }

	@Test
	public void testGetDangerousPackageType() {
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
		PackageType packageType = PackageType.builder().standardName("STEEL DRUMS, NON-REMOVABLE HEAD").build();

		ReferenceDataServiceImpl service = Mockito.mock(ReferenceDataServiceImpl.class);
		when(service.getDangerousPackageType(eq(PackageTypeCodeType.IMO), eq("1A1"))).thenReturn(Optional.of(packageType));

		ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache = Mockito.mock(ServiceCache.class);
		ServiceCache<String, ContainerType> containerTypeCache = Mockito.mock(ServiceCache.class);

		ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache = new LocalCacheModule(environment).providePackageTypeCache(service);

		ReferenceDataServiceCacheImpl cachingService = new ReferenceDataServiceCacheImpl(containerTypeCache, containerTypeByCategoryCache, packageTypeCache);
		for (int i = 0, len = 2; i < len; i++) {
			Optional<PackageType> packageType1 = cachingService.getDangerousPackageType(PackageTypeCodeType.IMO, "1A1");
			assertThat(packageType1).isNotEmpty().get().hasFieldOrPropertyWithValue("standardName","STEEL DRUMS, " +
					"NON-REMOVABLE HEAD");
		}

		// 2 calls made, one served from cache, only one from network
		Mockito.verify(service).getDangerousPackageType(eq(PackageTypeCodeType.IMO), eq("1A1"));
		Mockito.verifyNoMoreInteractions(service, containerTypeByCategoryCache, containerTypeCache);
	}

	@Test
	public void testDGSSearch() {
		Environment environment = Mockito.mock(Environment.class);
		when(environment.metrics()).thenReturn(Mockito.mock(MetricRegistry.class));
		DGSDetails stub1 = DGSDetails.builder().undgNumber("1999").technicalNameRequired(true).build();
		DGSDetails stub2 = DGSDetails.builder().undgNumber("0352").technicalNameRequired(false).build();

		DGSServiceImpl service = Mockito.mock(DGSServiceImpl.class);
		when(service.searchDGS(eq("1999"))).thenReturn((Arrays.asList(stub1)));
		when(service.getDGSDetailsByUndgNumberAndVariant(eq("0352"), Mockito.any())).thenReturn(stub2);

		ServiceCache<String, List<DGSDetails>> dgsSearchCache = new LocalCacheModule(environment).provideDGSSearchCache(service);
		ServiceCache<String, DGSDetails> dgsDetailsCache = new LocalCacheModule(environment).provideDGSCache(service);

		DGSServiceCacheImpl cachingService = new DGSServiceCacheImpl(dgsDetailsCache, dgsSearchCache);
		
		for (int i = 0, len = 2; i < len; i++) {
			List<DGSDetails> resultList = cachingService.searchDGS("1999");
			DGSDetails result = cachingService.getDGSDetailsByUndgNumberAndVariant("0352", null);
			assertThat(resultList).isNotEmpty().hasSize(1).extracting(DGSDetails::getTechnicalNameRequired).contains(true);
			assertThat(result).isNotNull().extracting(DGSDetails::getTechnicalNameRequired).isEqualTo(false);
		}
		
		Mockito.verify(service).searchDGS(eq("1999"));
		Mockito.verify(service).getDGSDetailsByUndgNumberAndVariant(eq("0352"), eq( null));
		Mockito.verifyNoMoreInteractions(service);
	}
}
