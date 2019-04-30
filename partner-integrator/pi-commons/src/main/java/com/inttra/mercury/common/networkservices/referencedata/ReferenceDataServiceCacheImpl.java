package com.inttra.mercury.common.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
