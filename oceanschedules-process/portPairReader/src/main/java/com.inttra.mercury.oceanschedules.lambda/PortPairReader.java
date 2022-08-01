package com.inttra.mercury.oceanschedules.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sqs.AmazonSQS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.oceanschedules.lambda.model.MetaData;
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
import java.util.HashMap;
import java.util.Map;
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
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AmazonSQS sqsClient;
    private final AmazonSNS snsClient;
    private final String sqsOSCollectorUrl;
    private final String snsOSCollectorUrl;
    private final String dbPassword;
    private final String dbUser;
    private final String dbUrl;


    public PortPairReader() {
        this(HandlerSupport.newSQSClient(),
                HandlerSupport.newSNSClient(),
                HandlerSupport.getSqsOSCollectorUrl(),
                HandlerSupport.getSnsOSCollectorUrl(),
                HandlerSupport.getDbUrl(),
                HandlerSupport.getDbUserSsmPath(),
                HandlerSupport.getDbPwdSsmPath(),
                HandlerSupport.getInttraLogLevel());
    }


    public PortPairReader(AmazonSQS sqsClient,
                          AmazonSNS snsClient,
                          String sqsOSCollectorUrl,
                          String snsOSCollectorUrl,
                          String dbUrl,
                          String dbUserSsmPath,
                          String dbPwdSsmPath,
                          String inttraLogLevel) {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

        ch.qos.logback.classic.Logger logger = loggerContext.getLogger("com.inttra.mercury");
        logger.setLevel(Level.toLevel(inttraLogLevel));
        objectMapper.registerModule(new JavaTimeModule());

        this.sqsClient = sqsClient;
        this.snsClient = snsClient;
        this.sqsOSCollectorUrl = sqsOSCollectorUrl;
        this.snsOSCollectorUrl = snsOSCollectorUrl;
        this.dbUrl = dbUrl;
        this.dbUser = HandlerSupport.resolveSsmPath(dbUserSsmPath);
        this.dbPassword = HandlerSupport.resolveSsmPath(dbPwdSsmPath);
    }


    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start port pair reader");
        LocalDateTime now = LocalDateTime.now();
        try {
           getPortPairsFromDB();
           sendSnsMessage();
           log.error("SNS notification sent to {} ", snsOSCollectorUrl);
        } catch (Exception e) {
            log.error("Failed to send ANY records to SQS {}", sqsOSCollectorUrl, e);
        }
        log.debug("Finished sending all rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
    }


    private void getPortPairsFromDB() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, String> portPairMap = new HashMap<>();

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
            setInitialSessionState(conn);
            String rootWorkflowId = UUID.randomUUID().toString();
            try (ResultSet rs = executeQuery(conn)) {
                while (rs.next()) {
                    int portPairId = rs.getInt("id");
                    String msgId = UUID.randomUUID().toString();

                    portPairMap.put("id", String.valueOf(portPairId));
                    portPairMap.put("scac", rs.getString("scac"));
                    portPairMap.put("loadPortUnCode", rs.getString("loadPortUnCode"));
                    portPairMap.put("destinationPortUnCode", rs.getString("destinationPortUnCode"));

                    MetaData metaData = MetaData
                            .builder()
                            .messageId(msgId)
                            .workflowId(msgId)
                            .rootWorkflowId(rootWorkflowId)
                            .parentWorkflowId(rootWorkflowId)
                            .bucket(null)
                            .fileName(null)
                            .component(COMPONENT)
                            .timestamp(LocalDateTime.now())
                            .exitStatus(null)
                            .projections(portPairMap)
                            .build();

                    try {
                        sqsClient.sendMessage(sqsOSCollectorUrl, objectMapper.writeValueAsString(metaData));
                        log.info("Sent Port Pair MetaData Workflow ID {} to {}", metaData.getWorkflowId(), sqsOSCollectorUrl);
                    } catch (Exception e) {
                        log.error("Did not send record {} to SQS {}", metaData, sqsOSCollectorUrl, e);
                    }
                }
            } catch (Exception e) {
                log.error("Failed to execute SQL Statement or retrieve data", e);
            }
        } catch (SQLException e) {
            log.error("Failed to get new connection", e);
        }
        log.debug("Finished collecting rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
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
        MetaData snsMetaData = MetaData
                .builder()
                .messageId(UUID.randomUUID().toString())
                .workflowId(UUID.randomUUID().toString())
                .rootWorkflowId(UUID.randomUUID().toString())
                .parentWorkflowId(UUID.randomUUID().toString())
                .bucket(null)
                .fileName(null)
                .component(COMPONENT)
                .timestamp(LocalDateTime.now())
                .exitStatus(null)
                .projections(null)
                .build();

        String snsContent = objectMapper.writeValueAsString(snsMetaData);
        PublishRequest publishRequest = new PublishRequest();
        publishRequest.setTopicArn(snsOSCollectorUrl);
        publishRequest.setMessage(snsContent);
        snsClient.publish(publishRequest);
    }
}
