package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageResult;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class VisibilityOutboundPollerTest  {
    private final String SQS_URL = "sqsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";

    @Mocked
    private AmazonSQS amazonSQS;

    @Mocked
    private DriverManager driverManager;

    @Mocked
    private Connection connection;

    @Mocked
    Statement stmt;

    @Mocked
    ResultSet rs;

    @Test
    public void validRun() throws Exception {
        VisibilityOutboundPoller poller = new VisibilityOutboundPoller(
                amazonSQS,
                SQS_URL,
                DB_URL,
                DB_USER_PATH,
                DB_PWD_PATH,
                LOG_LEVEL
        );
        new Expectations() {{
            DriverManager.getConnection(anyString, anyString, anyString);
            result = connection;

            connection.createStatement();
            result = stmt;

            stmt.executeQuery(anyString);
            result = rs;

            rs.next();
            returns(true, false);

            rs.getInt("integrationProfileFormatId");
            result = 1;

            rs.getInt("transactionCount");
            result = 1;

            rs.getLong("lastExecutionDatetime");
            result = 0;

            rs.getBoolean("locked");
            result = false;

            rs.getLong("lastTransactionCreationDatetime");
            result = 1;

            rs.getInt("locked");
            result = 0;

            rs.getInt("transactionsPerFile");
            result = 1;

            rs.getInt("timeLimitInMinutes");
            result = 1;

            amazonSQS.sendMessage(anyString, anyString);
            result = new SendMessageResult();
        }};

        poller.handleRequest(new ScheduledEvent());

        new Verifications() {{
            amazonSQS.sendMessage(anyString, anyString); times = 1;
        }};

    }

}