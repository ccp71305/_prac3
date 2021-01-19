package com.inttra.mercury.shippinginstruction.lambda;

import com.amazonaws.auth.AWSCredentialsProviderChain;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.module.JestModule;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.elasticsearch.ElasticsearchSupport;
import com.inttra.mercury.shippinginstruction.elasticsearch.IndexedSI;
import com.inttra.mercury.shippinginstruction.elasticsearch.Indexer;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.JestResult;
import io.searchbox.client.config.HttpClientConfig;
import io.searchbox.core.Delete;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.function.Function;

@Slf4j
public class IndexerHandler {

    static {
        HandlerSupport.configureLogging();
    }

    public static final String CONN_TIMEOUT_MILLIS_PROPERTY = "connTimeoutMillis";

    public static final String READ_TIMEOUT_MILLIS_PROPERTY = "readTimeoutMillis";

    public static final String AWS_DEFAULT_REGION_PROPERTY = "AWS_DEFAULT_REGION";

    public static final String ELASTICSEARCH_ENDPOINT_URL_PROPERTY = "elasticsearchEndpointUrl";

    public static final String DYNAMODB_ENVIRONMENT_PROPERTY = "dynamoDbEnvironment";

    private ObjectMapper objectMapper = HandlerSupport.newObjectMapper();

    private Indexer indexer;

    private SIDao siDao;

    private int maxRetries = 5;

    public IndexerHandler() {
        this(HandlerSupport.newSIDao(), new Indexer(newJestClient()));
    }

    public IndexerHandler(SIDao siDao, Indexer indexer) {
        this.siDao = siDao;
        this.indexer = indexer;
        this.maxRetries = HandlerSupport.getenv(HandlerSupport.MAX_RETRIES_PROPERTY, Integer::parseInt, 5);
    }

    static final JestClient newJestClient() {
        String endpointUrl = HandlerSupport.getenv(ELASTICSEARCH_ENDPOINT_URL_PROPERTY, x -> x);
        String region = HandlerSupport.getenv(AWS_DEFAULT_REGION_PROPERTY, x -> x);
        int connTimeoutMillis = HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000);
        int readTimeoutMillis = HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000);
        return JestModule.newAwsSigningClient(endpointUrl, region, "es", connTimeoutMillis, readTimeoutMillis, null);
    }

    public boolean handle(SQSEvent sqsEvent) {
        for (SQSMessage sqsMessage : sqsEvent.getRecords()) {
            SNS sns = HandlerSupport.extractSns(objectMapper, sqsMessage);
            DynamodbStreamRecord dynamodbStreamRecord = HandlerSupport.extractDynamoDbStreamRecord(objectMapper, sns);

            Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
            if (!keys.keySet().contains("id")) {
                throw new RuntimeException("id key not found.");
            }
            try {
                log.info("Id -> " + keys.get("id").getS());
                log.info("SequenceNumber -> " + keys.get("sequenceNumber").getS());
                switch (OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    case INSERT:
                    case MODIFY:
                        SIVersion siVersion = siDao.load(keys.get("id").getS(), keys.get("sequenceNumber").getS());
                        final SIContract siContract = objectMapper.readValue(siVersion.getContract(), SIContract.class);
                        new Retry<SIContract, IndexedSI>(maxRetries, new Function<SIContract, IndexedSI>() {
                            public IndexedSI apply(SIContract si) {
                                return indexer.index(siContract, siVersion.getId());
                            }
                        }).apply(siContract);
                        break;
                    case REMOVE:
                        log.info("New Code");
                        String inttraReference = indexer.findInttraRefBySiId(keys.get("id").getS());
                        JestClient jestClient =jestClient();
                        JestResult result = jestClient.execute(new Delete.Builder(inttraReference)
                                .index(ElasticsearchSupport.INDEX_NAME)
                                .type(ElasticsearchSupport.TYPE_NAME)
                                .build());
                        if(!result.isSucceeded())
                            log.error("Error in SI ES Delete :" + result.getJsonString());
                        else
                            log.info("Success in SI ES Delete :" + result.getJsonString());

                        break;
                }
            } catch (Exception ex) {
                log.error("Error in IndexerHandler, Keys - " + keys.get("id").getS()
                        + ", SequenceNumber - " + keys.get("sequenceNumber").getS(), ex);
            }
        }
        return true;
    }

    public static JestClient jestClient() {

        AWSCredentialsProviderChain awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, "us-east-1", "es", () -> LocalDateTime.now(ZoneOffset.UTC));

        final AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);

        final HttpRequestInterceptor removeDeleteMethodContentLengthHeaderRequestInterceptor = (request, context) ->  {
            if(request.getRequestLine().getMethod().equals("DELETE")) {
                log.warn("intercepted aws es DELETE request, will remove 'Content-Length' header as it's presence invalidates the signature check on AWS' end");
                request.removeHeaders("Content-Length");
            }
        };

        final JestClientFactory factory = new JestClientFactory() {

            @Override
            protected HttpClientBuilder configureHttpClient(HttpClientBuilder builder) {
                builder.addInterceptorLast(removeDeleteMethodContentLengthHeaderRequestInterceptor);
                builder.addInterceptorLast(requestInterceptor);
                return builder;
            }

            @Override
            protected HttpAsyncClientBuilder configureHttpClient(HttpAsyncClientBuilder builder) {
                builder.addInterceptorLast(requestInterceptor);
                return builder;
            }
        };

        factory.setHttpClientConfig(
                new HttpClientConfig.Builder("https://search-inttra2-qa-es-bk-search-pp2qouzowny5ofoszywwqmmkkm.us-east-1.es.amazonaws.com")
                        .multiThreaded(true)

                        .defaultMaxTotalConnectionPerRoute(2)
                        .maxTotalConnection(10)
                        .build());
        return factory.getObject();
    }

}