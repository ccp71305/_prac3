package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.cloudsdk.aws.module.JestModule;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeleteIndexTest {

    private DeleteIndex deleteIndex;
    private BookingConfig bookingConfig;
    private ElasticsearchConfig elasticConfig;
    private JestClient jestClient;
    private Namespace namespace;
    private Bootstrap<BookingConfig> bootstrap;

    @BeforeEach
    void setUp() throws IOException {
        deleteIndex = new DeleteIndex();
        bookingConfig = mock(BookingConfig.class);
        elasticConfig = mock(ElasticsearchConfig.class);
        jestClient = mock(JestClient.class);
        namespace = mock(Namespace.class);
        bootstrap = mock(Bootstrap.class);
        when(jestClient.execute(any())).thenReturn(null);
       
    }

    @Test
    void testConstructor() {
        assertNotNull(new DeleteIndex());
    }

    @Test
    void testRunDeletesIndexAndLogs() throws Exception {
        when(bookingConfig.getElasticsearchConfig()).thenReturn(elasticConfig);

        try (MockedStatic<JestModule> jestModuleMockedStatic = mockStatic(JestModule.class);
             MockedStatic<LoggerFactory> loggerFactoryMockedStatic = mockStatic(LoggerFactory.class)) {

            jestModuleMockedStatic.when(() -> JestModule.newClient(elasticConfig)).thenReturn(jestClient);
            
            Logger logger = mock(Logger.class);
            loggerFactoryMockedStatic.when(() -> LoggerFactory.getLogger(CreateIndex.class)).thenReturn(logger);

            deleteIndex.run(bootstrap, namespace, bookingConfig);

            verify(jestClient, times(1)).execute(any());
        }
    }

    @Test
    void testRunThrowsException() throws Exception {
        when(bookingConfig.getElasticsearchConfig()).thenReturn(elasticConfig);

        try (MockedStatic<JestModule> jestModuleMockedStatic = mockStatic(JestModule.class);
             MockedStatic<LoggerFactory> loggerFactoryMockedStatic = mockStatic(LoggerFactory.class)) {

            jestModuleMockedStatic.when(() -> JestModule.newClient(elasticConfig)).thenReturn(jestClient);

            Logger logger = mock(Logger.class);
            loggerFactoryMockedStatic.when(() -> LoggerFactory.getLogger(CreateIndex.class)).thenReturn(logger);

            doThrow(new RuntimeException("fail")).when(jestClient).execute(any());

            assertThrows(RuntimeException.class, () ->
                    deleteIndex.run(bootstrap, namespace, bookingConfig)
            );
        }
    }
}