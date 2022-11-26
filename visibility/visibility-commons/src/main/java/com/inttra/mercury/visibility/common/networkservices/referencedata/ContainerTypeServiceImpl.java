package com.inttra.mercury.visibility.common.networkservices.referencedata;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ContainerTypeServiceImpl implements ContainerTypeService {

	private static final String CONTAINERTYPE_SERVICE_KEY = "reference-data-containertype";
	private final NetworkServiceClient client;
	private final ServiceDefinition containerTypeDefinition;

	@Inject
	public ContainerTypeServiceImpl(
			@Named(CONTAINERTYPE_SERVICE_KEY) final ServiceDefinition containerTypeDefinition,
			final NetworkServiceClient client) {
		this.client = client;
		this.containerTypeDefinition = containerTypeDefinition;
	}

	@Override
	@WithLocalCache(cacheName = "CONTAINER_TYPE_BY_TYPE_CODE_CACHE", maximumSize = 10000, expireAfterWriteInMinutes = 360, enableMetrics = true)
	public Optional<ContainerType> getContainerGroupType(String typeCode){
		log.info("CACHE: {} - typeCode: {}, none: none", "CONTAINER_TYPE_BY_TYPE_CODE_CACHE", typeCode);
		if (StringUtils.isBlank(typeCode)) {
			return Optional.empty();
		}
		final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
		params.add("typeCode",typeCode);
		Optional<List<ContainerType>> containerTypeList = client.get(containerTypeDefinition.getUri(),params,new GenericType<List<ContainerType>>(){});
		return containerTypeList.flatMap(ctl -> (ctl.isEmpty() || ctl.get(0) == null) ? Optional.empty() : Optional.of(ctl.get(0)));
	}

}
