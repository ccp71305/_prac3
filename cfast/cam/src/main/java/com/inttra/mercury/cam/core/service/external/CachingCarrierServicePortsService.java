package com.inttra.mercury.cam.core.service.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.CarrierServicePort;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Singleton
public class CachingCarrierServicePortsService {
    private final LoadingCache<Integer, List<CarrierServicePort>> servicePortsCache;

    @Inject
    public CachingCarrierServicePortsService(CarrierServiceServiceClient carrierServiceServiceClient) {
        servicePortsCache = CacheBuilder.newBuilder()
                .maximumSize(1000)
                .expireAfterAccess(1, TimeUnit.MINUTES)
                .build(new CacheLoader<Integer, List<CarrierServicePort>>() {
                    public List<CarrierServicePort> load(Integer key) {
                        return carrierServiceServiceClient.getPorts(key);
                    }
                });
    }

    public List<CarrierServicePort> getPorts(Integer serviceId) {
        if (serviceId == null) {
            return Collections.emptyList();
        }
        try {
            return servicePortsCache.get(serviceId);
        } catch (Exception e) {
            throw new UnableToGetPortsListException(e.getCause());
        }
    }

    public static class UnableToGetPortsListException extends RuntimeException {
        public UnableToGetPortsListException(Throwable cause) {
            super(cause);
        }
    }
}
