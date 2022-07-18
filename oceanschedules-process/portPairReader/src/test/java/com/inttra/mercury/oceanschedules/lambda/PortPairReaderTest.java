package com.inttra.mercury.oceanschedules.lambda;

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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PortPairReaderTest {
    private final String SQS_URL = "sqsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    Timestamp timestamp = new Timestamp(System.currentTimeMillis());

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
        PortPairReader poller = new PortPairReader(
                amazonSQS,
                SQS_URL,
                DB_URL,
                DB_USER_PATH,
                DB_PWD_PATH,
                LOG_LEVEL
        );
        LocalDateTime localDateTime = LocalDateTime.of(2022, 7, 18, 11, 22, 34);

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

            rs.getBoolean("supportedByCarrier");
            result = true;

            rs.getString("scac");
            result = "MSCU";

            rs.getString("loadPortUnCode");
            result = "AUMEL";

            rs.getString("destinationPortUnCode");
            result = "USLAX";

            rs.getTimestamp("createdDate").toLocalDateTime();
            result = localDateTime;

            rs.getString("createdBy");
            result = "100292";

            rs.getTimestamp("lastModifiedDate").toLocalDateTime();
            result = localDateTime;

            rs.getString("lastModifiedBy");
            result = "100292";

            amazonSQS.sendMessage(anyString, anyString);
            result = new SendMessageResult();
        }};

        poller.handleRequest(new ScheduledEvent());

        new Verifications() {{
            amazonSQS.sendMessage(anyString, anyString); times = 1;
        }};
    }
}
