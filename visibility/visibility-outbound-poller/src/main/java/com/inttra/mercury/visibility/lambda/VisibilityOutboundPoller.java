package com.inttra.mercury.visibility.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VisibilityOutboundPoller {
    private static final String FAILOVER_CODE = "08S02";
    private static final int MAX_RETRIES = 5;
    private static final int MAX_MINUTES_BETWEEN_EXECUTIONS = 30;
    private static final Logger log = LoggerFactory.getLogger(VisibilityOutboundPoller.class);
    private static final String SQL_QUERY =
            String.join("\n",
            "SELECT integrationProfileFormatId, transactionCount, lastExecutionDatetime, ",
                     "lastTransactionCreationDatetime, locked, transactionsPerFile, timeLimitInMinutes ",
                     "FROM ContainerEvent.OutboundThreshold");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AmazonSQS sqsClient;
    private final String outboundIpfSqsUrl;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPasswrod;

    public VisibilityOutboundPoller() {
        this(HandlerSupport.newSQSClient(),
                HandlerSupport.getOutboundIpfSqsUrl(),
                HandlerSupport.getDbUrl(),
                HandlerSupport.getDbUserSsmPath(),
                HandlerSupport.getDbPwdSsmPath(),
                HandlerSupport.getInttraLogLevel()
        );
    }

    public VisibilityOutboundPoller(AmazonSQS sqsClient,
                                    String outboundIpfSqsUrl,
                                    String dbUrl,
                                    String dbUserSsmPath,
                                    String dbPwdSsmPath,
                                    String inttraLogLevel) {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

        ch.qos.logback.classic.Logger logger = loggerContext.getLogger("com.inttra.mercury");
        logger.setLevel(Level.toLevel(inttraLogLevel));
        this.sqsClient = sqsClient;
        this.outboundIpfSqsUrl = outboundIpfSqsUrl;
        this.dbUrl = dbUrl;
        this.dbUser = HandlerSupport.resolveSsmPath(dbUserSsmPath);
        this.dbPasswrod = HandlerSupport.resolveSsmPath(dbPwdSsmPath);
    }

    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start outbound poller");
        LocalDateTime now = LocalDateTime.now();
        try {
            List<OutboundThreshold> thresholdList = getIPFReadyForOutbound();
            thresholdList.parallelStream().forEach(threshold -> {
                try {
                    sqsClient.sendMessage(outboundIpfSqsUrl, objectMapper.writeValueAsString(threshold));
                } catch (Exception e) {
                    log.error("Did not send record {} to SQS {}", threshold, outboundIpfSqsUrl, e);
                }
            });
        } catch (Exception e) {
            log.error("Failed to send ANY records to SQS {}", outboundIpfSqsUrl, e);
        }
        log.debug("Finished sending all rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
    }

    private List<OutboundThreshold> getIPFReadyForOutbound() {
        LocalDateTime now = LocalDateTime.now();
        List<OutboundThreshold> values = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPasswrod)) {
            setInitialSessionState(conn);
            try (ResultSet rs = executeQuery(conn, SQL_QUERY)) {
                while (rs.next()) {
                    int ipfId = rs.getInt("integrationProfileFormatId");
                    int transactionCount = rs.getInt("transactionCount");
                    long lastExecutionDatetimeMills = rs.getLong("lastExecutionDatetime");

                    boolean exceededPeriod =  exceededExecutionPeriod(lastExecutionDatetimeMills);
                    if (transactionCount > 0 || exceededPeriod) {
                        OutboundThreshold outboundThreshold = OutboundThreshold
                                .builder()
                                .integrationProfileFormatId(ipfId)
                                .transactionCount(transactionCount)
                                .lastExecutionDatetime(lastExecutionDatetimeMills)
                                .lastTransactionCreationDatetime(rs.getLong("lastTransactionCreationDatetime"))
                                .locked(rs.getInt("locked"))
                                .transactionsPerFile(rs.getInt("transactionsPerFile"))
                                .timeLimitInMinutes(rs.getInt("timeLimitInMinutes"))
                                .build();
                        log.info("Sending IPF ID {} to SQS, transactionCount = {}, lastExecution = {} ( {} ) -> exceed execution period: {}", ipfId, transactionCount, lastExecutionDatetimeMills, new Date(lastExecutionDatetimeMills), exceededPeriod);
                        values.add(outboundThreshold);
                        log.debug("Processing IPF ID {} - transactionCount = {}, lastExecution = {} ({})", ipfId, transactionCount, lastExecutionDatetimeMills, new Date(lastExecutionDatetimeMills));
                    } else {
                        log.debug("Skipping IPF ID {} - transactionCount = {}, lastExecution = {}, ( {} )", ipfId, transactionCount, lastExecutionDatetimeMills, new Date(lastExecutionDatetimeMills));
                    }
                }
            } catch (Exception e) {
                log.error("Failed to execute SQL Statement or retrieve data", e);
            }
        } catch (SQLException e) {
            log.error("Failed to get new connection", e);
        }
        log.debug("Finished collecting rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
        return values;
    }

    private void setInitialSessionState(Connection conn) throws SQLException {
        // Your code here for the initial connection setup.
        try (Statement stmt1 = conn.createStatement()) {
            stmt1.executeUpdate("SET time_zone = \"+00:00\"");
        }
    }

    // A better executing query method when autocommit is set as the default value - true.
    private ResultSet executeQuery(Connection conn, String query) throws SQLException {
        // Record the times of retry.
        int retries = 0;

        while (true) {
            try {
                Statement stmt = conn.createStatement();
                return stmt.executeQuery(query);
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

    private boolean exceededExecutionPeriod(Long lastExecutionTimeMillis) {
        Instant lastExecutionTime = Instant.ofEpochMilli(lastExecutionTimeMillis);
        double minutes = Duration.between(lastExecutionTime, Instant.now()).toSeconds() / 60.0;
        int minutesSinceLastExecution =  (int)Math.ceil(minutes);
        return (minutesSinceLastExecution > MAX_MINUTES_BETWEEN_EXECUTIONS);
    }
}
