package com.inttra.mercury.visibility.lambda;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonWebServiceRequest;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import org.mariadb.jdbc.MariaDbPoolDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Function;


public class HandlerSupport {
    private static final Logger log = LoggerFactory.getLogger(HandlerSupport.class);
    public static final int AWS_CLIENT_MAX_RETRY = 3;
    public static final String OUTBOUND_IPF_SQS_URL = "outboundIpfSqs";
    public static final String DB_USER = "dbUser";
    public static final String DB_PWD = "dbPassword";
    public static final String DB_URL = "dbUrl";
    public static final String INTTRA_LOG_LEVEL = "inttraLogLevel";
    public static final AWSSimpleSystemsManagement SSMClient = AWSSimpleSystemsManagementClientBuilder.standard().build();

    public static String getOutboundIpfSqsUrl() {
        return getenv(OUTBOUND_IPF_SQS_URL, x -> x);
    }
    public static String getDbUrl() {
        return getenv(DB_URL, x -> x);
    }
    public static String getDbUserSsmPath() {
        return getenv(DB_USER, x -> x);
    }
    public static String getDbPwdSsmPath() {
        return getenv(DB_PWD, x -> x);
    }
    public static String getInttraLogLevel() {
        return getenv(INTTRA_LOG_LEVEL, x -> x);
    }

    public static String resolveSsmPath(String path) {
        GetParametersRequest paramRequest = new GetParametersRequest()
                .withNames(path)
                .withWithDecryption(true);
        GetParametersResult paramResult =  SSMClient.getParameters(paramRequest);
        return (paramResult != null &&
                paramResult.getParameters() != null &&
                paramResult.getParameters().size() > 0)
                ? paramResult.getParameters().get(0).getValue()
                : null;
    }

    public static AmazonSQS newSQSClient() {
        RetryPolicy retryPolicy = new RetryPolicy(new RetryPolicy.RetryCondition() {
            @Override
            public boolean shouldRetry(AmazonWebServiceRequest amazonWebServiceRequest, AmazonClientException e, int i) {
                return true;
            }},
                new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
                3,
                false);

        ClientConfiguration s3_read_put_copy = new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        return AmazonSQSClientBuilder.standard()
                .withClientConfiguration(s3_read_put_copy)
                .build();
    }

    public static MariaDbPoolDataSource newDbPool(String dbUrl, String user, String password) {
        LocalDateTime now = LocalDateTime.now();
        int minPoolSize = 1;
        int maxPoolSize = 15;
        boolean registerJmxPool = false;
        boolean staticGlobal = true;
        String connectUrl = String.format("%s?user=%s&password=%s&maxPoolSize=%d&minPoolSize=%d&staticGlobal=%s&registerJmxPool=%s", dbUrl, user, password, maxPoolSize, minPoolSize, staticGlobal, registerJmxPool);
        log.debug("Connection String = {}", connectUrl);
        MariaDbPoolDataSource pool = new MariaDbPoolDataSource(connectUrl);
        log.debug("DB Pool duration = {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
        return pool;
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (value != null && value.trim().length() > 0) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

}
