package com.inttra.mercury.oceanschedules.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sqs.AmazonSQS;
import mockit.Mocked;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class PortPairReaderTest {
    private final String SQS_URL = "sqsUrl";
    private final String SNS_URL = "snsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";

    private PortPairReader portPairReader;

    @Mocked
    private AmazonSQS amazonSQS;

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
    ScheduledEvent scheduledEvent;

    private String SQL_QUERY = String.join("\n",
                    "SELECT id, scac, loadPortUnCode, destinationPortUnCode ",
                    "FROM OceanSchedules.CarrierPortPair WHERE supportedByCarrier = 1 ");


    @Before
    public void setUp() throws SQLException {
        connection = DriverManager.getConnection(DB_URL, DB_USER_PATH, DB_PWD_PATH);
        stmt =  connection.createStatement();
        rs = stmt.executeQuery(SQL_QUERY);
        portPairReader = new PortPairReader(
                amazonSQS,
                snsClient,
                SQS_URL,
                SNS_URL,
                DB_URL,
                DB_USER_PATH,
                DB_PWD_PATH,
                LOG_LEVEL
        );
    }

    @Test
    public void testHandleRequest() {
        portPairReader.handleRequest(scheduledEvent);
        Assertions.assertThatNoException();
    }

}
