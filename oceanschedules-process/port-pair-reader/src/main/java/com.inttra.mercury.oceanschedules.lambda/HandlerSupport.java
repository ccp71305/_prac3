package com.inttra.mercury.oceanschedules.lambda;

import com.amazonaws.AmazonClientException;
import com.amazonaws.AmazonWebServiceRequest;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.retry.PredefinedBackoffStrategies;
import com.amazonaws.retry.RetryPolicy;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;


public class HandlerSupport {
    private static final Logger log = LoggerFactory.getLogger(HandlerSupport.class);
    public static final String SQS_OS_COLLECTOR_URL = "portPairCollectorSqsUrl";
    public static final String SNS_OS_COLLECTOR_URL = "snsTopic";
    public static final String DB_USER_SSM_PATH = "dbUser";
    public static final String DB_PWD_SSM_PATH = "dbPassword";
    public static final String DB_URL = "dbUrl";
    public static final String INTTRA_LOG_LEVEL = "inttraLogLevel";
    public static final String ENABLED_SSM_PATH = "enabled";
    public static final AWSSimpleSystemsManagement ssmClient = AWSSimpleSystemsManagementClientBuilder.standard().build();

    public static String getSqsOSCollectorUrl() {
        return getenv(SQS_OS_COLLECTOR_URL, x -> x);
    }
    public static String getSnsOSCollectorUrl() { return getenv(SNS_OS_COLLECTOR_URL, x -> x); }
    public static String getDbUrl() {
        return getenv(DB_URL, x -> x);
    }
    public static String getDbUserSsmPath() {
        return getenv(DB_USER_SSM_PATH, x -> x);
    }
    public static String getDbPwdSsmPath() {
        return getenv(DB_PWD_SSM_PATH, x -> x);
    }
    public static String getInttraLogLevel() {
        return getenv(INTTRA_LOG_LEVEL, x -> x);
    }
    public static String getEnabledSsmPath() {
        return getenv(ENABLED_SSM_PATH, x -> x);
    }

    public static String resolveSsmPath(String path) {
        GetParametersRequest paramRequest = new GetParametersRequest()
                .withNames(path)
                .withWithDecryption(true);
        GetParametersResult paramResult =  ssmClient.getParameters(paramRequest);
        return (paramResult != null &&
                paramResult.getParameters() != null &&
                paramResult.getParameters().size() > 0)
                ? paramResult.getParameters().get(0).getValue()
                : null;
    }

    public static AmazonSQS newSQSClient() {
        ClientConfiguration sqsConfiguration = clientConfigurationWithRetryPolicy();

        return AmazonSQSClientBuilder.standard()
                .withClientConfiguration(sqsConfiguration)
                .build();
    }

    private static ClientConfiguration clientConfigurationWithRetryPolicy() {
        RetryPolicy retryPolicy = new RetryPolicy(new RetryPolicy.RetryCondition() {
            @Override
            public boolean shouldRetry(AmazonWebServiceRequest amazonWebServiceRequest, AmazonClientException e, int i) {
                return true;
            }},
                new PredefinedBackoffStrategies.ExponentialBackoffStrategy(500, 5000),
                3,
                false);

        return new ClientConfiguration()
                .withMaxErrorRetry(3)
                .withRetryPolicy(retryPolicy)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);
    }

    public static AmazonSNS newSNSClient() {
        ClientConfiguration snsConfiguration = clientConfigurationWithRetryPolicy();

        return AmazonSNSClientBuilder.standard()
                .withClientConfiguration(snsConfiguration)
                .build();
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
