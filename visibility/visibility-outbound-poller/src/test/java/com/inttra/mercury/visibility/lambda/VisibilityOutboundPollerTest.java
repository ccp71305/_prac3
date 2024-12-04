package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class VisibilityOutboundPollerTest  {
    private final String SQS_URL = "sqsUrl";
    private final String DB_URL = "dbUrl";
    private final String DB_USER_PATH = "pathToDbUser";
    private final String DB_PWD_PATH = "pathToDbPwd";
    private final String LOG_LEVEL = "DEBUG";

    @Mock
    private AmazonSQS amazonSQS;

    @Mock
    private DriverManager driverManager;

    @Mock
    private Connection connection;

    @Mock
    Statement stmt;

    @Mock
    ResultSet rs;

    @Test
    public void validRun() throws Exception {
            try(MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class);
                MockedStatic<HandlerSupport> handlerSupport = mockStatic(HandlerSupport.class)){
                driverManager.when(()-> DriverManager.getConnection(anyString(), anyString(), anyString())).thenReturn(connection);
                handlerSupport.when(()->  HandlerSupport.resolveSsmPath(anyString())).thenReturn("path");
                doReturn(stmt).when(connection).createStatement();
                doReturn(rs).when(stmt).executeQuery(anyString());
                doReturn(true, false).when(rs).next();
                doReturn(1).when(rs).getInt(eq("integrationProfileFormatId"));
                doReturn(1).when(rs).getInt(eq("transactionCount"));
                doReturn(0L).when(rs).getLong(eq("lastExecutionDatetime"));
                doReturn(1L).when(rs).getLong(eq("lastTransactionCreationDatetime"));
                doReturn(1).when(rs).getInt(eq("transactionsPerFile"));
                doReturn(1).when(rs).getInt(eq("timeLimitInMinutes"));
                doReturn(1).when(rs).getInt(eq("locked"));
                VisibilityOutboundPoller poller = new VisibilityOutboundPoller(
                        amazonSQS,
                        SQS_URL,
                        DB_URL,
                        DB_USER_PATH,
                        DB_PWD_PATH,
                        LOG_LEVEL
                );
                poller.handleRequest(new ScheduledEvent());
                verify(amazonSQS, times(1)).sendMessage(anyString(), anyString());
            }
    }

    @Test
    public void testInvalidRun() throws Exception {
        try(MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class);
            MockedStatic<HandlerSupport> handlerSupport = mockStatic(HandlerSupport.class)){
            driverManager.when(()-> DriverManager.getConnection(anyString(), anyString(), anyString())).thenReturn(connection);
            handlerSupport.when(()->  HandlerSupport.resolveSsmPath(anyString())).thenReturn("path");
            doReturn(stmt).when(connection).createStatement();
            doThrow(new SQLException("test", "08S02", new Throwable())).when(stmt).executeQuery(anyString());
            VisibilityOutboundPoller poller = new VisibilityOutboundPoller(
                    amazonSQS,
                    SQS_URL,
                    DB_URL,
                    DB_USER_PATH,
                    DB_PWD_PATH,
                    LOG_LEVEL
            );
            poller.handleRequest(new ScheduledEvent());
            verify(amazonSQS, never()).sendMessage(anyString(), anyString());
        }
    }
}