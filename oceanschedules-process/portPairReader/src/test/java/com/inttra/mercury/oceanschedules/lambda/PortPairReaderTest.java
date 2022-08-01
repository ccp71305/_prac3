package com.inttra.mercury.oceanschedules.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sns.AmazonSNS;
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

public class PortPairReaderTest {
    private final String SQS_URL = "sqsUrl";
    private final String SNS_URL = "snsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";

    @Mocked
    private AmazonSQS amazonSQS;

    @Mocked
    private AmazonSNS amazonSNS;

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
        PortPairReader poller = new PortPairReader(
                amazonSQS,
                amazonSNS,
                SQS_URL,
                SNS_URL,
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

            rs.getInt("id");
            result = 1;

            rs.getString("scac");
            result = "MSCU";

            rs.getString("loadPortUnCode");
            result = "AUMEL";

            rs.getString("destinationPortUnCode");
            result = "USLAX";

            amazonSQS.sendMessage(anyString, anyString);
            result = new SendMessageResult();
        }};

        poller.handleRequest(new ScheduledEvent());

        new Verifications() {{
            amazonSQS.sendMessage(anyString, anyString); times = 1;
        }};
    }
}
