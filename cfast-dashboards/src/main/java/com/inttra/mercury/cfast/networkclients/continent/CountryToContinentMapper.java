package com.inttra.mercury.cfast.networkclients.continent;

import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.networkclients.AuthClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toMap;

@Singleton
@Slf4j
public class CountryToContinentMapper {
    private static final String SERVICE_NAME = "carrier-service";
    private static final String GET_COUNTRY_TO_CONTINENT = "/network/continents/countries";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    private final LoadingCache<Integer, Continent> countryToContinent;

    private final Retryer<List<CountryToContinent>> retryer = createRetryer();

    @Inject
    public CountryToContinentMapper(final Client jerseyClient,
                                    final ServiceLocator serviceLocator,
                                    final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDef = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDef.getUri();
        this.authClient = authClient;

        this.countryToContinent = initCacheLoader();
    }

    private LoadingCache<Integer, Continent> initCacheLoader() {
        return CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.DAYS)
                .build(new CacheLoader<Integer, Continent>() {
                    public Continent load(Integer countryId) {
                        requestLoadingCache(singletonList(countryId));
                        return countryToContinent.asMap().get(countryId);
                    }

                    @Override
                    public Map<Integer, Continent> loadAll(Iterable<? extends Integer> keys) {
                        return serviceGetMapping();
                    }
                });
    }

    public Optional<Continent> getContinentByCountry(Integer countryId) {
        try {
            Continent continent = countryToContinent.get(countryId);
            return Optional.of(continent);
        } catch (ExecutionException | CacheLoader.InvalidCacheLoadException e) {
            log.error("Cannot get continent mapping for country " + countryId + ".", e);
            return Optional.empty();
        }
    }

    private Map<Integer, Continent> serviceGetMapping() {
        try {
            List<CountryToContinent> countryToContinentMapping = retryer.call(this::getCountryToContinentMapping);
            Map<Integer, Continent> continentMap = countryToContinentMapping.stream()
                    .collect(toMap(CountryToContinent::getCountryId, CountryToContinent::getContinentCode));
            log.info("Country to continent was successfully loaded to cache of size {}.", continentMap.size());
            return continentMap;
        } catch (ExecutionException | RetryException e) {
            log.error("Unable to get country to continent mapping.", e);
            throw new RuntimeException("Unable to get country to continent mappings", e);
        }
    }

    private List<CountryToContinent> getCountryToContinentMapping() {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_COUNTRY_TO_CONTINENT)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        return request.get(new GenericType<List<CountryToContinent>>() {
        });
    }

    private Retryer<List<CountryToContinent>> createRetryer() {
        return RetryerBuilder.<List<CountryToContinent>>newBuilder()
                .retryIfExceptionOfType(IOException.class)
                .retryIfRuntimeException()
                .retryIfResult(Objects::isNull)
                .withWaitStrategy(WaitStrategies.exponentialWait(100, 5, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.neverStop())
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        if (attempt.hasException()) {
                            log.error("Error on attempt to retrieve country to continent mapping", attempt.getExceptionCause());
                        }
                    }
                })
                .build();
    }

    private void requestLoadingCache(Iterable<Integer> keys) {
        try {
            this.countryToContinent.getAll(keys);
        } catch (ExecutionException | CacheLoader.InvalidCacheLoadException e) {
            log.error("Was not able to get country to continent mappings", e);
        }
    }
}
