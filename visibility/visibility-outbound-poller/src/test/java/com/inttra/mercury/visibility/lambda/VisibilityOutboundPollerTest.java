package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageResult;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Test;
import org.mariadb.jdbc.MariaDbPoolDataSource;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class VisibilityOutboundPollerTest  {
    @Mocked
    private AmazonSQS amazonSQS;

    @Mocked
    private MariaDbPoolDataSource poolDataSource;

    @Mocked
    private Connection connection;

    @Mocked
    Statement stmt;

    @Mocked
    ResultSet rs;

    @Test
    public void validRun() throws Exception {
        String sqsUrl = "sqsUrl";
        VisibilityOutboundPoller poller = new VisibilityOutboundPoller(
                amazonSQS,
                poolDataSource,
                sqsUrl,
                "DEBUG"
        );
        new Expectations() {{
            poolDataSource.getConnection();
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