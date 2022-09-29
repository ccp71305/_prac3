package com.inttra.mercury.oceanschedules.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageBatchRequest;
import com.amazonaws.services.sqs.model.SendMessageBatchRequestEntry;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PortPairReader {
    private static final String FAILOVER_CODE = "08S02";
    private static final int MAX_RETRIES = 5;
    private static final Logger log = LoggerFactory.getLogger(PortPairReader.class);
    private static final String SQL_QUERY =
            String.join("\n",
                    "SELECT id, scac, loadPortUnCode, destinationPortUnCode ",
                    "FROM OceanSchedules.CarrierPortPair WHERE supportedByCarrier = 1 ");

    private static final String COMPONENT = "oceanschedules-port-pair-reader";
    private final AmazonSQS sqsClient;
    private final AmazonSNS snsClient;
    private final String sqsOSCollectorUrl;
    private final String snsOSCollectorUrl;
    private final String dbPassword;
    private final String dbUser;
    private final String dbUrl;
    private final Boolean enabled;
    private static final String PORT_PAIR_JSON =
            "{" +
                    "\"scac\": \"%s\"," +
                    "\"loadPortUnCode\": \"%s\"," +
                    "\"destinationPortUnCode\": \"%s\"" +
                    "}";

    public PortPairReader() {
        this(HandlerSupport.newSQSClient(),
                HandlerSupport.newSNSClient(),
                HandlerSupport.getSqsOSCollectorUrl(),
                HandlerSupport.getSnsOSCollectorUrl(),
                HandlerSupport.getDbUrl(),
                HandlerSupport.getDbUserSsmPath(),
                HandlerSupport.getDbPwdSsmPath(),
                HandlerSupport.getInttraLogLevel(),
                HandlerSupport.getEnabledSsmPath());
    }


    public PortPairReader(AmazonSQS sqsClient,
                          AmazonSNS snsClient,
                          String sqsOSCollectorUrl,
                          String snsOSCollectorUrl,
                          String dbUrl,
                          String dbUserSsmPath,
                          String dbPwdSsmPath,
                          String inttraLogLevel,
                          String enabledSsmPath) {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

        ch.qos.logback.classic.Logger logger = loggerContext.getLogger("com.inttra.mercury");
        logger.setLevel(Level.toLevel(inttraLogLevel));

        this.sqsClient = sqsClient;
        this.snsClient = snsClient;
        this.sqsOSCollectorUrl = sqsOSCollectorUrl;
        this.snsOSCollectorUrl = snsOSCollectorUrl;
        this.dbUrl = dbUrl;
        this.dbUser = HandlerSupport.resolveSsmPath(dbUserSsmPath);
        this.dbPassword = HandlerSupport.resolveSsmPath(dbPwdSsmPath);
        this.enabled = Boolean.parseBoolean(HandlerSupport.resolveSsmPath(enabledSsmPath));
    }


    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start port pair reader");
        LocalDateTime now = LocalDateTime.now();
        try {
            if (enabled) {
                log.info("Lambda is enabled. Sending port pairs to SQS");
                List<SendMessageBatchRequestEntry> sqsRequests = getPortPairsFromDB();
                sendToSqs(sqsRequests);
                sendSnsMessage();
                log.info("SNS notification sent to {} ", snsOSCollectorUrl);
            } else {
                log.warn("Lambda is disabled. DID NOT SEND PORT PAIRS TO SQS");
            }
        } catch (Exception e) {
            log.error("Failed to send ANY records to SQS {}", sqsOSCollectorUrl, e);
        }
        log.debug("Finished sending all rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
    }


    private List<SendMessageBatchRequestEntry> getPortPairsFromDB() {
        LocalDateTime now = LocalDateTime.now();
        List<SendMessageBatchRequestEntry> idList = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
            conn.setAutoCommit(false);
            setInitialSessionState(conn);
            try (ResultSet rs = executeQuery(conn)) {
                while (rs.next()) {
                    String json = String.format(PORT_PAIR_JSON,
                            rs.getString("scac"),
                            rs.getString("loadPortUnCode"),
                            rs.getString("destinationPortUnCode"));
                    idList.add(new SendMessageBatchRequestEntry(
                            UUID.randomUUID().toString(), json));
                }
            } catch (Exception e) {
                log.error("Failed to execute SQL Statement or retrieve data", e);
            }
        } catch (SQLException e) {
            log.error("Failed to get new connection", e);
        }
        log.debug("Finished collecting rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
        return idList;
    }


    private void sendToSqs(List<SendMessageBatchRequestEntry> ids) {
        LocalDateTime now = LocalDateTime.now();
        log.info("Start SQS : {}", now);
        List<List<SendMessageBatchRequestEntry>> idLists = Lists.partition(ids, 10);
        idLists.parallelStream().forEach(requestList -> {
            SendMessageBatchRequest send_batch_request = new SendMessageBatchRequest()
                    .withQueueUrl(sqsOSCollectorUrl)
                    .withEntries(requestList);
            try {
                sqsClient.sendMessageBatch(send_batch_request);
            } catch (Exception e) {
                log.error("Did not send SQS requests {} to SQS {}", requestList, sqsOSCollectorUrl, e);
            }
        });
        log.info("End SQS in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
    }


    private void setInitialSessionState(Connection conn) throws SQLException {
        // Your code here for the initial connection setup.
        try (Statement stmt1 = conn.createStatement()) {
            stmt1.executeUpdate("SET time_zone = \"+00:00\"");
        }
    }


    // A better executing query method when autocommit is set as the default value - true.
    private ResultSet executeQuery(Connection conn) throws SQLException {
        // Record the times of retry.
        int retries = 0;

        while (true) {
            try {
                Statement stmt = conn.createStatement();
                return stmt.executeQuery(PortPairReader.SQL_QUERY);
            } catch (SQLException e) {
                // If the attempt to connect has failed MAX_RETRIES times,
                // throw the exception to inform users of the failed connection.
                if (retries > MAX_RETRIES) {
                    throw e;
                }

                // Failover has occurred and the driver has failed over to another instance successfully.
                if (FAILOVER_CODE.equalsIgnoreCase(e.getSQLState())) {
                    // Reconfigure the connection.
                    setInitialSessionState(conn);
                    // Re-execute that query again.
                    retries++;

                } else {
                    // If some other exception occurs, throw the exception.
                    throw e;
                }
            }
        }
    }


    private void sendSnsMessage() throws IOException {
        PublishRequest publishRequest = new PublishRequest(snsOSCollectorUrl, "port-pair-completed");
        snsClient.publish(publishRequest);
    }
}
