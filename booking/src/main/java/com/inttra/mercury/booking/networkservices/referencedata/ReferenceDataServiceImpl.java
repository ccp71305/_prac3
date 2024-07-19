package com.inttra.mercury.booking.networkservices.referencedata;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ReferenceDataServiceImpl implements ReferenceDataService {

	private static final String PACKAGETYPE_SERVICE_KEY = "reference-data-packagetype";
	private static final String CONTAINERTYPE_SERVICE_KEY = "reference-data-containertype";
	private final NetworkServiceClient client;
	private final ServiceDefinition packageTypeDefinition;
	private final ServiceDefinition containerTypeDefinition;

	@Inject
	public ReferenceDataServiceImpl(@Named(PACKAGETYPE_SERVICE_KEY) final ServiceDefinition packageTypeDefinition,
			@Named(CONTAINERTYPE_SERVICE_KEY) final ServiceDefinition containerTypeDefinition,
			final NetworkServiceClient client) {
		this.client = client;
		this.packageTypeDefinition = packageTypeDefinition;
		this.containerTypeDefinition = containerTypeDefinition;
	}

	@ExternalCall
	@Override
	public Optional<PackageType> getPackageType(PackageTypeCodeType packageTypeCodeType,
			String packageTypeCodeValue) {
		return invokePackageTypeService(packageTypeCodeType, packageTypeCodeValue, packageTypeDefinition.getUri());
	}

	@ExternalCall
	@Override
	public Optional<PackageType> getDangerousPackageType(PackageTypeCodeType packageTypeCodeType,
														 String packageTypeCodeValue) {
		return invokePackageTypeService(packageTypeCodeType, packageTypeCodeValue, packageTypeDefinition.getUri()+
				"/imo");
	}

	private Optional<PackageType> invokePackageTypeService(PackageTypeCodeType packageTypeCodeType,
														   String packageTypeCodeValue, String URL) {
		if (packageTypeCodeType == null || Strings.isNullOrEmpty(packageTypeCodeValue)) {
			return Optional.empty();
		}

		PackageTypeQuery packageTypeQuery = PackageTypeQuery.builder()
				.packageTypeCodetype(packageTypeCodeType)
				.packageTypeCodeValue(packageTypeCodeValue)
				.build();
		final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>(packageTypeQuery.toMap());
		Optional<List<PackageType>> packageTypeList = client.get(URL, params, new GenericType<List<PackageType>>() {
		});

		return packageTypeList.flatMap(ptl -> (ptl.isEmpty() || ptl.get(0) == null) ? Optional.empty() : Optional.of(ptl.get(0)));
	}

	@ExternalCall
	@Override
	public Optional<ContainerType> getContainerGroupType(String typeCode){
		if(Strings.isNullOrEmpty(typeCode)) {
			return Optional.empty();
		}
		final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
		params.add("typeCode",typeCode);
		Optional<List<ContainerType>> containerTypeList = client.get(containerTypeDefinition.getUri(),params,new GenericType<List<ContainerType>>(){});
		return containerTypeList.flatMap(ctl -> (ctl.isEmpty() || ctl.get(0) == null) ? Optional.empty() : Optional.of(ctl.get(0)));
	}

	@ExternalCall
	@Override
	public List<ContainerType> getContainersByTypeCategory(Set<String> typeCategories) {
		if (typeCategories == null || typeCategories.isEmpty()) {
			return Collections.emptyList();
		}
		final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
		Optional<List<ContainerType>> results = client.get(
				containerTypeDefinition.getUri(), 
				params, 
				new GenericType<List<ContainerType>>(){});
		return results.map(x -> x.stream().filter(y -> typeCategories.contains(y.getTypeCategory())).collect(Collectors.toList())).orElse(Collections.emptyList());
	}

}
