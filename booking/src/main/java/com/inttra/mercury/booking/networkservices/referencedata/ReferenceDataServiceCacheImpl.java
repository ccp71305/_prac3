package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

public class ReferenceDataServiceCacheImpl implements ReferenceDataService {

	// key is ContainerType.typeCode
	private ServiceCache<String, ContainerType> containerTypeCache;
	
	private ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache;
	
	private ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache;
	
	@Inject
	public ReferenceDataServiceCacheImpl(@Named(LocalCacheModule.CONTAINER_TYPE_CACHE) ServiceCache<String, ContainerType> containerTypeCache,
			@Named(LocalCacheModule.CONTAINER_TYPE_BY_CATEGORY_CACHE) ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> containerTypeByCategoryCache,
			@Named(LocalCacheModule.PACKAGE_TYPE_CACHE) ServiceCache<PackageTypeCacheKey, PackageType> packageTypeCache) {
		this.containerTypeCache = containerTypeCache;
		this.containerTypeByCategoryCache = containerTypeByCategoryCache;
		this.packageTypeCache = packageTypeCache;
	}

	@Override
	public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType, String packageTypeCodeValue) {
		return getCachedPackageType(packageTypeCodeType, packageTypeCodeValue);
	}

	@Override
	public Optional<PackageType> getDangerousPackageType(PackageTypeCodeType packageTypeCodeType, String packageTypeCodeValue) {
		return getCachedPackageType(packageTypeCodeType, packageTypeCodeValue);
	}

	private Optional<PackageType> getCachedPackageType(PackageTypeCodeType packageTypeCodeType, String packageTypeCodeValue) {
		if (StringUtils.isBlank(packageTypeCodeValue)) {
			return Optional.empty();
		}
		else {
			return packageTypeCache.getValue(new PackageTypeCacheKey(packageTypeCodeType, packageTypeCodeValue));
		}
	}

	@Override
	public Optional<ContainerType> getContainerGroupType(String typeCode) {
		if (StringUtils.isBlank(typeCode)) {
			return Optional.empty();
		}
		else {
			return containerTypeCache.getValue(typeCode);
		}
	}

	@Override
	public List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories) {
		if (typeCategories == null || typeCategories.isEmpty()) {
			return Collections.emptyList();
		}
		else {
			return containerTypeByCategoryCache.getValue(new ContainerTypeCategoryCacheKey(typeCategories)).orElse(Collections.emptyList());
		}
	}
	
}
