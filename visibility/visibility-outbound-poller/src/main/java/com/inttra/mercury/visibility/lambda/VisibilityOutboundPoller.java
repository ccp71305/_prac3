package com.inttra.mercury.visibility.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import org.mariadb.jdbc.MariaDbPoolDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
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
    private final MariaDbPoolDataSource dbPool;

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
        this(sqsClient,
                HandlerSupport.newDbPool(
                        dbUrl,
                        HandlerSupport.resolveSsmPath(dbUserSsmPath),
                        HandlerSupport.resolveSsmPath(dbPwdSsmPath)
                ),
                outboundIpfSqsUrl,
                inttraLogLevel
        );
    }

    public VisibilityOutboundPoller(AmazonSQS sqsClient,
                                    MariaDbPoolDataSource dbPool,
                                    String outboundIpfSqsUrl,
                                    String inttraLogLevel) {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

        ch.qos.logback.classic.Logger logger = loggerContext.getLogger("com.inttra.mercury");
        logger.setLevel(Level.toLevel(inttraLogLevel));
        this.sqsClient = sqsClient;
        this.outboundIpfSqsUrl = outboundIpfSqsUrl;
        this.dbPool = dbPool;
    }

    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start outbound poller");
        LocalDateTime now = LocalDateTime.now();
        try {
            List<OutboundThreshold> thresholdList = getIPFReadyForOutbound();
            thresholdList.parallelStream().forEach(threshold -> {
                try {
                    sqsClient.sendMessage(outboundIpfSqsUrl, objectMapper.writeValueAsString(threshold));
                    log.info("Sent IPF ID {} to {}", threshold.getIntegrationProfileFormatId(), outboundIpfSqsUrl);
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
        try (Connection connection = dbPool.getConnection()) {
            connection.setReadOnly(true);
            try (Statement stmt = connection.createStatement()) {
                try (ResultSet rs = stmt.executeQuery(SQL_QUERY)) {
                    while (rs.next()) {
                        int ipfId = rs.getInt("integrationProfileFormatId");
                        int transactionCount = rs.getInt("transactionCount");
                        long lastExecutionDatetimeMills = rs.getLong("lastExecutionDatetime");
                        boolean locked = rs.getBoolean("locked");
                        if (transactionCount > 0 && (!locked || exceededExecutionPeriod(lastExecutionDatetimeMills))) {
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
                            values.add(outboundThreshold);
                        } else {
                            log.debug("Skipping IPF ID {} - transactionCount = {}, lastExecution = {}", ipfId, transactionCount, new Date(lastExecutionDatetimeMills));
                        }
                    }
                } catch (Exception e) {
                    log.error("Failed to execute SQL Statement or retrieve data", e);
                }
            } catch (SQLException e) {
                log.error("Failed to create SQL Statement", e);
            }
        } catch (SQLException e) {
            log.error("Failed to get new connection", e);
        }
        log.debug("Finished collecting rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
        return values;
    }

    private boolean exceededExecutionPeriod(Long lastExecutionTimeMillis) {
        Instant lastExecutionTime = Instant.ofEpochMilli(lastExecutionTimeMillis);
        double minutes = Duration.between(lastExecutionTime, Instant.now()).toSeconds() / 60.0;
        int minutesSinceLastExecution =  (int)Math.ceil(minutes);
        return (minutesSinceLastExecution > MAX_MINUTES_BETWEEN_EXECUTIONS);
    }
}
