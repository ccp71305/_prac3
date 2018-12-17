package com.inttra.mercury.cam.core.service.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Singleton
public class CachingCarrierServicePortsService {
    private final LoadingCache<CacheKey, List<CarrierServicePort>> servicePortsCache;

    @Inject
    public CachingCarrierServicePortsService(CarrierServiceServiceClient carrierServiceServiceClient) {
        servicePortsCache = CacheBuilder.newBuilder()
                .maximumSize(1000)
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .build(new CacheLoader<CacheKey, List<CarrierServicePort>>() {
                    public List<CarrierServicePort> load(CacheKey key) {
                        return carrierServiceServiceClient.getPorts(key.getServiceId(), key.getTradeLane());
                    }
                });
    }

    public List<CarrierServicePort> getPorts(Integer serviceId, String tradeLane){
        try {
            return servicePortsCache.get(new CacheKey(serviceId, tradeLane));
        } catch (Exception e) {
            throw new UnableToGetPortsListException(e.getCause());
        }
    }

    @AllArgsConstructor
    @Value
    private static class CacheKey {
        private final Integer serviceId;
        private final String tradeLane;
    }

    public static class UnableToGetPortsListException extends RuntimeException {
        public UnableToGetPortsListException(Throwable cause) {
            super(cause);
        }
    }
}
