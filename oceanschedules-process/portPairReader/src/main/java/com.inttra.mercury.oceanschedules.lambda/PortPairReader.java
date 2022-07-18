package com.inttra.mercury.oceanschedules.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PortPairReader {
    private static final String FAILOVER_CODE = "08S02";
    private static final int MAX_RETRIES = 5;
    private static final Logger log = LoggerFactory.getLogger(PortPairReader.class);
    private static final String SQL_QUERY =
            String.join("\n",
                    "SELECT id, scac, loadPortUnCode, destinationPortUnCode, ",
                    "supportedByCarrier, createdDate, createdBy, lastModifiedDate, lastModifiedBy ",
                    "FROM OceanSchedules.CarrierPortPair");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AmazonSQS sqsClient;
    private final String sqsOSCollectorUrl;
    private final String dbPassword;
    private final String dbUser;
    private final String dbUrl;


    public PortPairReader() {
        this(HandlerSupport.newSQSClient(),
                HandlerSupport.getSqsOSCollectorUrl(),
                HandlerSupport.getDbUrl(),
                HandlerSupport.getDbUserSsmPath(),
                HandlerSupport.getDbPwdSsmPath(),
                HandlerSupport.getInttraLogLevel()
        );
    }


    public PortPairReader(AmazonSQS sqsClient,
                          String sqsOSCollectorUrl,
                          String dbUrl,
                          String dbUserSsmPath,
                          String dbPwdSsmPath,
                          String inttraLogLevel) {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();

        ch.qos.logback.classic.Logger logger = loggerContext.getLogger("com.inttra.mercury");
        logger.setLevel(Level.toLevel(inttraLogLevel));
        objectMapper.registerModule(new JavaTimeModule());

        this.sqsClient = sqsClient;
        this.sqsOSCollectorUrl = sqsOSCollectorUrl;
        this.dbUrl = dbUrl;
        this.dbUser = HandlerSupport.resolveSsmPath(dbUserSsmPath);
        this.dbPassword = HandlerSupport.resolveSsmPath(dbPwdSsmPath);
    }


    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start port pair reader");
        LocalDateTime now = LocalDateTime.now();
        try {
            List<PortPair> portPairList = getPortPairsFromDB();
            portPairList.parallelStream().forEach(portPair -> {
                try {
                    sqsClient.sendMessage(sqsOSCollectorUrl, objectMapper.writeValueAsString(portPair));
                    log.info("Sent Port Pair ID {} to {}", portPair.getId(), sqsOSCollectorUrl);
                } catch (Exception e) {
                    log.error("Did not send record {} to SQS {}", portPair, sqsOSCollectorUrl, e);
                }
            });
        } catch (Exception e) {
            log.error("Failed to send ANY records to SQS {}", sqsOSCollectorUrl, e);
        }
        log.debug("Finished sending all rows in: {} ms", Duration.between(now, LocalDateTime.now()).toMillis());
    }


    private List<PortPair> getPortPairsFromDB() {
        LocalDateTime now = LocalDateTime.now();
        List<PortPair> values = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {
            setInitialSessionState(conn);
            try (ResultSet rs = executeQuery(conn)) {
                while (rs.next()) {
                    int portPairId = rs.getInt("id");
                    boolean supportedByCarrier = rs.getBoolean("supportedByCarrier");
                    if (supportedByCarrier) {
                        PortPair portPair = PortPair
                                .builder()
                                .id(portPairId)
                                .scac(rs.getString("scac"))
                                .loadPortUnCode(rs.getString("loadPortUnCode"))
                                .destinationPortUnCode(rs.getString("destinationPortUnCode"))
                                .supportedByCarrier(supportedByCarrier)
                                .createdDate(rs.getTimestamp("createdDate").toLocalDateTime())
                                .createdBy(rs.getString("createdBy"))
                                .lastModifiedDate(rs.getTimestamp("lastModifiedDate").toLocalDateTime())
                                .lastModifiedBy(rs.getString("lastModifiedBy"))
                                .build();
                        values.add(portPair);
                    } else {
                        log.debug("Skipping Port Pair ID {}", portPairId);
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
}
