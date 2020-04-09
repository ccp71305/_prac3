package com.inttra.mercury.csbooking.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.inttra.mercury.booking.util.Json;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Update;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Collections;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Indexer {
    private final JestClient client;
    private final Retryer retryer;


    @Inject
    public Indexer(JestClient client) {
        this.client = client;
        this.retryer = getRetryer();
    }

    @Timed
    public JestResult updateCargoScreenStatus(String inttraReference, boolean status) {
        String str = "{ \"doc\" : " + Json.toJsonString(Collections.singletonMap("cargoScreenStatus", status)) + //TODO:refactor
                ", \"doc_as_upsert\" : true}";
        Action action = new Update.Builder(str).index("booking")
                .type("Booking")
                .id(inttraReference)
                //.setParameter("retry_on_conflict", 3)
                .build();
        return submit(action);
    }

    public JestResult submit(final Action clientRequest) {
        JestResult result;
        try {
            result = (JestResult) retryer.call(() -> submitInternal(clientRequest));
            log.info(result.getJsonString());
        } catch (ExecutionException | RetryException e) {
            //throw new RecoverableException(e);
            throw new RuntimeException();
        }
        return result;
    }

    private JestResult submitInternal(final Action clientRequest) {
        JestResult result;
        try {
            result = client.execute(clientRequest);
            if (result.isSucceeded()) {
                log.debug("Request Success: " + result.getJsonString());
            } else if (result.getResponseCode() == 409) {
                log.info("Request Version Conflicts: " + result.getJsonString());
            } else {
                log.error("Request Failed: " + result.getJsonString());
                handleError(result);
            }
        } catch (Exception e) {
            throw new RuntimeException("Exception occurred while calling ElasticSearch service", e);
        }
        return result;
    }

    private void handleError(final JestResult result) {
        log.error("Request Failed :" + result.getJsonString());
    }

    private <T> Retryer<T> getRetryer() {
        RetryerBuilder<T> retryerBuilder = RetryerBuilder.<T>newBuilder()
                .withWaitStrategy(WaitStrategies.exponentialWait(100, Integer.MAX_VALUE, TimeUnit.MILLISECONDS))
                .retryIfException()
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        if (attempt.hasException()) {
                            log.info("Elastic Service call failed. Attempt:{} ; Exception: {}",
                                    attempt.getAttemptNumber(),
                                    attempt.getExceptionCause().getMessage());
                        }
                    }
                });

        return retryerBuilder.build();
    }
}
