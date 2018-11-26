package com.inttra.mercury.rates.commons.infrastructure.external.country;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerCountryClient implements CountryClient {
    private static final String RETRYER_MESSAGE = "Cannot get country";

    private final CountryClient countryClient;
    private final Retryer<Country> retryer;

    @Inject
    public RetryerCountryClient(CountryClient countryClient, RetryerFactory retryerFactory) {
        this.countryClient = countryClient;
        retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof CountryNotFoundException);
    }

    @Override
    public Country getByCountryId(Integer countryId) throws CountryNotFoundException {
        try {
            return retryer.call(() -> countryClient.getByCountryId(countryId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get country after several attempts", e);
            throw new CountryNotFoundException(e.getMessage());
        }
    }
}
