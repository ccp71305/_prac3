package com.inttra.mercury.rates.api.infrastructure.fxrates.currencylayer;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.retry.CompositeRetryListener;
import com.inttra.atlantida.network.retry.LoggingRetryListener;
import com.inttra.atlantida.network.retry.RetryerFactory;
import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.CurrencyLayerConfig;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class CurrencyLayerClient implements FxRatesProvider {
    private static final String RETRYING_ERROR_MESSAGE = "Could not retrieve the fx rates after several attempts.";

    private final Client client;
    private final CurrencyLayerConfig currencyLayerConfig;

    private final CurrencyLayerLiveResponseMapper currencyLayerLiveResponseMapper = new CurrencyLayerLiveResponseMapper();
    private final Retryer<CurrencyLayerLiveResponse> retryer = RetryerBuilder.<CurrencyLayerLiveResponse>newBuilder()
            .retryIfExceptionOfType(IOException.class)
            .retryIfRuntimeException()
            .withWaitStrategy(WaitStrategies.exponentialWait(200, 2, TimeUnit.SECONDS))
            .withStopStrategy(StopStrategies.stopAfterAttempt(3))
            .withRetryListener(new LoggingRetryListener(RETRYING_ERROR_MESSAGE))
            .build();

    @Inject
    CurrencyLayerClient(Client client, CurrencyLayerConfig currencyLayerConfig) {
        this.client = client;
        this.currencyLayerConfig = currencyLayerConfig;
    }

    @Override
    public Optional<FxRatesConfig> getFxRatesConfig() {
        try {
            Invocation.Builder request = client.target(currencyLayerConfig.getUri() + "/api/live")
                    .queryParam("access_key", currencyLayerConfig.getAccessKey())
                    .request(MediaType.APPLICATION_JSON_TYPE);

            CurrencyLayerLiveResponse response = retryer.call(() -> request.get(CurrencyLayerLiveResponse.class));

            if (!response.getSuccess()) {
                log.warn("Could not retrieve the fx rates properly from CurrencyLayer."
                        + "CurrencyLayer responded with " + response.getError().toString());
                return Optional.empty();
            }

            return Optional.of(currencyLayerLiveResponseMapper.mapToFxRatesConfig(response));
        } catch (ExecutionException | RetryException ex) {
            log.warn("Exception during retrieval of fx rates from Currency Layer.", ex);
            return Optional.empty();
        }
    }
}
