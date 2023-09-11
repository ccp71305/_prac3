package com.inttra.mercury.oceanschedules.portpair.generator.elastic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.rholder.retry.Attempt;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.RetryListener;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.github.rholder.retry.WaitStrategies;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Cat;
import io.searchbox.core.Delete;
import io.searchbox.core.Ping;
import io.searchbox.core.Update;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class PreFetchElasticIndexer {
    private final JestClient client;
    private final Retryer retryer;
    private static final ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    private final String INDEX_PREFIX= "os-pre-fetch";

    private String INDEX_DATE_SUFFIX ;

    @Inject
    public PreFetchElasticIndexer(JestClient client) {
        this.client = client;
        this.retryer = getRetryer();
        LocalDateTime utcDateTime=LocalDateTime.now(ZoneId.of("UTC"));
        this.INDEX_DATE_SUFFIX =utcDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

    }


    public void updatePreFetchCache(Set<InttraSchedule> inttraSchedules) {
        inttraSchedules.parallelStream().forEach(inttraSchedule -> {
            if (validInttraScedule(inttraSchedule)) {
                try {
                    String inttraScheduleString = OBJECT_MAPPER.writeValueAsString(inttraSchedule);
                    String prefetchElasticPayload = "{ \"doc\" : " + inttraScheduleString +
                            ", \"doc_as_upsert\" : true}";
                    Action action = new Update.Builder(prefetchElasticPayload).index(INDEX_PREFIX + "-" + inttraSchedule.getScac().toLowerCase() + "-" + INDEX_DATE_SUFFIX)
                            .type("os-pre-fetch")
                            .id(buildElasticIdentifier(inttraSchedule))
                            .build();
                    submit(action);
                } catch (Exception e) {
                    log.error("Exception in updating prefetch index for inttraschedule {} ",inttraSchedule ,e);
                }
            }else{
                log.warn("Fields missing. Ignoring prefetch index update for inttraschedule {} ",inttraSchedule);
            }
        });



    }

    private boolean validInttraScedule(InttraSchedule inttraSchedule) {
        if (inttraSchedule != null &&
                StringUtils.isNotBlank(inttraSchedule.getScac()) &&
                StringUtils.isNotBlank(inttraSchedule.getVesselName()) &&
                StringUtils.isNotBlank(inttraSchedule.getVoyageNumber()) &&
                StringUtils.isNotBlank(inttraSchedule.getOriginUnloc()) &&
                StringUtils.isNotBlank(inttraSchedule.getDestinationUnloc())) {
            return true;
        } else {
            return false;
        }
    }


    public List<IndexDetail> getPreFetchIndexes() {
        final Ping pingAction = new Ping.Builder().build();
        JestResult pingResult = submit(pingAction);
        if (pingResult.isSucceeded()) {
            Cat action = new Cat.IndicesBuilder().setParameter("h", "health,status,index,uuid,pri,rep,docs.count,docs.deleted,store.size,pri.store.size,creation.date.string")
                    .setParameter("format", "json")
                    .build();
            JestResult result = submit(action);
            String indexDetailString = result.getJsonString();
            try {
                List<IndexDetail> indexDetails = OBJECT_MAPPER.readValue(indexDetailString, new TypeReference<List<IndexDetail>>() {
                });
                if (indexDetails != null && indexDetails.size() > 0) {
                    indexDetails.stream().filter(x -> x.getIndex().startsWith(INDEX_PREFIX)).collect(Collectors.toList());
                } else {
                    Collections.emptyList();
                }
                return indexDetails;

            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        } else {
            log.error("Elastic Index ping failed {}  ", pingResult.getErrorMessage());
        }
        return Collections.emptyList();


    }

    public void deletePreFetchIndex(IndexDetail indexDetail){

        Action deleteAction=new Delete.Builder(indexDetail.getIndex()).build();
        JestResult result= submit(deleteAction);
        log.info("Index {} delete result {} ",indexDetail.getIndex(),result.getJsonString());

    }

    private String buildElasticIdentifier(InttraSchedule inttraSchedule) {

        String id= inttraSchedule.getScac()
                .concat(inttraSchedule.getVesselName()).
                concat(inttraSchedule.getVoyageNumber()).
                concat(inttraSchedule.getOriginUnloc()).
                concat(inttraSchedule.getDestinationUnloc()).
                replaceAll("\\s+","");
        log.info("Elastic identifier "+ id);
        return id;
    }

    public JestResult submit(final Action clientRequest) {
        JestResult result;
        try {
            result = (JestResult) retryer.call(() -> submitInternal(clientRequest));
        } catch (ExecutionException | RetryException e) {
            log.error("Exception in calling Elastic Search ",e);
            throw new RuntimeException(e);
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
            }else if (result.getResponseCode() == 403){
                log.error("Authorization Error " + result.getJsonString());
                throw new RuntimeException("Authorization Error " + result.getErrorMessage());
            } else {
                log.error("submitInternal Request Failed: " + result.getJsonString());
                handleError(result);
            }
        } catch (Exception e) {
            log.error("Exception occurred while calling ElasticSearch service", e );
            throw new RuntimeException("Exception occurred while calling ElasticSearch service "+e.getMessage());
        }
        return result;
    }

    private void handleError(final JestResult result) {
        log.error("Request Failed :" + result.getJsonString());
    }

    private <T> Retryer<T> getRetryer() {
        RetryerBuilder<T> retryerBuilder = RetryerBuilder.<T>newBuilder()
                .withWaitStrategy(WaitStrategies.exponentialWait(200, Integer.MAX_VALUE, TimeUnit.MILLISECONDS))
                .retryIfException()
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        if (attempt.hasException()) {
                            log.info("Elastic Service call failed. Attempt:{} ; Exception: {} ",
                                    attempt.getAttemptNumber(),
                                    attempt.getExceptionCause().getMessage());
                        }
                    }
                });
        return retryerBuilder.build();
    }
}
