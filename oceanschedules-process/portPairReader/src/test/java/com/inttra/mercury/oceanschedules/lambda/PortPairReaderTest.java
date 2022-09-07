package com.inttra.mercury.oceanschedules.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageBatchRequest;
import com.amazonaws.services.sqs.model.SendMessageBatchResult;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;


public class PortPairReaderTest {
    private final String SQS_URL = "sqsUrl";
    private final String SNS_URL = "snsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";
    private final String ENABLED_PATH = "pathToEnableFlag";

    private PortPairReader portPairReader;
    @Mocked
    AWSSimpleSystemsManagementClientBuilder ssmClientBuilder;

    @Mocked
    private AWSSimpleSystemsManagement ssmClient;
    @Mocked
    private GetParametersRequest paramRequest;
    @Mocked
    private AmazonSQS sqsClient;

    @Mocked
    private AmazonSNS snsClient;

    @Mocked
    private DriverManager driverManager;

    @Mocked
    private Connection connection;

    @Mocked
    Statement stmt;

    @Mocked
    ResultSet rs;

    @Mocked
    SendMessageBatchResult sendMessageBatchResult;
    @Mocked
    ScheduledEvent scheduledEvent;

    @Test
    public void enabledHandleRequest() throws Exception {
        GetParametersResult parametersResult = new GetParametersResult().withParameters(List.of(
                new Parameter()
                        .withName("anyName")
                        .withType("string")
                        .withValue("true")));

        new Expectations() {{
            AWSSimpleSystemsManagementClientBuilder.standard().build();
            result = ssmClient;

            ssmClient.getParameters((GetParametersRequest)any);
            result = parametersResult;

            driverManager.getConnection(anyString, anyString, anyString);
            result = connection;

            connection.createStatement();
            result = stmt;

            stmt.executeQuery(anyString);
            result = rs;

            rs.next();
            returns(true, false);

            rs.getString("scac");
            result = "scac";

            rs.getString("loadPortUnCode");
            result = "load";

            rs.getString("destinationPortUnCode");
            result = "drop";

            sqsClient.sendMessageBatch((SendMessageBatchRequest)any);
            result = sendMessageBatchResult;
        }};

        portPairReader = new PortPairReader(
                sqsClient,
                snsClient,
                SQS_URL,
                SNS_URL,
                DB_URL,
                DB_USER_PATH,
                DB_PWD_PATH,
                LOG_LEVEL,
                ENABLED_PATH
        );
        portPairReader.handleRequest(scheduledEvent);
        new Verifications() {{
            snsClient.publish((PublishRequest) any);
        }};
    }

    @Test
    public void disabledHandleRequest() throws Exception {
        GetParametersResult parametersResult = new GetParametersResult().withParameters(List.of(
                new Parameter()
                        .withName("anyName")
                        .withType("string")
                        .withValue("false")));

        new Expectations() {{
            AWSSimpleSystemsManagementClientBuilder.standard().build();
            result = ssmClient;

            ssmClient.getParameters((GetParametersRequest)any);
            result = parametersResult;
        }};

        portPairReader = new PortPairReader(
                sqsClient,
                snsClient,
                SQS_URL,
                SNS_URL,
                DB_URL,
                DB_USER_PATH,
                DB_PWD_PATH,
                LOG_LEVEL,
                ENABLED_PATH
        );
        portPairReader.handleRequest(scheduledEvent);
        new Verifications() {{
            snsClient.publish((PublishRequest) any); times = 0;
        }};
    }

}
