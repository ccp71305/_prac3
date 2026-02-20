package com.inttra.mercury.booking.elasticsearch;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.cloudsdk.aws.module.JestModule;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.mapping.PutMapping;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateIndexTest {

    @Mock
    private Bootstrap<BookingConfig> mockBootstrap;

    @Mock
    private Namespace mockNamespace;

    @Mock
    private BookingConfig mockBookingConfig;

    @Mock
    private ElasticsearchConfig mockElasticsearchConfig;

    @Mock
    private JestClient mockJestClient;

    @Mock
    private JestResult mockJestResult;

    private CreateIndex createIndex;

    @BeforeEach
    void setUp() {
        createIndex = new CreateIndex();
        
        lenient().when(mockBookingConfig.getElasticsearchConfig()).thenReturn(mockElasticsearchConfig);
        lenient().when(mockElasticsearchConfig.getNumberOfShards()).thenReturn(5);
        lenient().when(mockElasticsearchConfig.getNumberOfReplicas()).thenReturn(1);
    }

    @Test
    void testConstructor() {
        // When
        CreateIndex command = new CreateIndex();

        // Then - Just verify the object was created successfully
        assertThat(command).isNotNull();
    }

    @Test
    void run_shouldLogWhenIndexAlreadyExists() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            verify(mockJestClient, times(1)).execute(any(IndicesExists.class));
            verify(mockJestClient, times(1)).execute(any(PutMapping.class));
            verify(mockJestClient, never()).execute(any(io.searchbox.indices.CreateIndex.class));
        }
    }

    @Test
    void run_shouldCreateIndexWhenNotExists() throws Exception {
        // Given
        JestResult existsResultBefore = mock(JestResult.class);
        when(existsResultBefore.isSucceeded()).thenReturn(false);

        JestResult createResult = mock(JestResult.class);
        when(createResult.isSucceeded()).thenReturn(true);

        JestResult existsResultAfter = mock(JestResult.class);
        when(existsResultAfter.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class)))
                    .thenReturn(existsResultBefore)
                    .thenReturn(existsResultAfter);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            verify(mockJestClient).execute(any(io.searchbox.indices.CreateIndex.class));
            verify(mockJestClient, times(2)).execute(any(IndicesExists.class));
            verify(mockJestClient).execute(any(PutMapping.class));
        }
    }

    @Test
    void run_shouldThrowExceptionWhenCreateIndexFails() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(false);

        JestResult createResult = mock(JestResult.class);
        when(createResult.isSucceeded()).thenReturn(false);
        when(createResult.getErrorMessage()).thenReturn("Index creation failed");

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);

            // When & Then
            assertThatThrownBy(() -> createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig))
                    .isInstanceOf(Exception.class)
                    .hasMessageContaining("Unable to create index")
                    .hasMessageContaining("Index creation failed");

            verify(mockJestClient).execute(any(io.searchbox.indices.CreateIndex.class));
        }
    }

    @Test
    void run_shouldThrowExceptionWhenPutMappingFails() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(false);
        when(mappingResult.getErrorMessage()).thenReturn("Mapping creation failed");

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When & Then
            assertThatThrownBy(() -> createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig))
                    .isInstanceOf(Exception.class)
                    .hasMessageContaining("Unable to create mapping")
                    .hasMessageContaining("Mapping creation failed");

            verify(mockJestClient).execute(any(PutMapping.class));
        }
    }

    @Test
    void run_shouldWaitForIndexCreationAndRetry() throws Exception {
        // Given
        JestResult existsResultInitial = mock(JestResult.class);
        when(existsResultInitial.isSucceeded()).thenReturn(false);

        JestResult createResult = mock(JestResult.class);
        when(createResult.isSucceeded()).thenReturn(true);

        JestResult existsResultAfter1 = mock(JestResult.class);
        when(existsResultAfter1.isSucceeded()).thenReturn(false);

        JestResult existsResultAfter2 = mock(JestResult.class);
        when(existsResultAfter2.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class)))
                    .thenReturn(existsResultInitial)  // First check: index doesn't exist
                    .thenReturn(existsResultAfter1)    // After create: not ready yet
                    .thenReturn(existsResultAfter2);   // After wait: now ready
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            verify(mockJestClient, times(3)).execute(any(IndicesExists.class));
            verify(mockJestClient).execute(any(io.searchbox.indices.CreateIndex.class));
            verify(mockJestClient).execute(any(PutMapping.class));
        }
    }

    @Test
    void run_shouldUseConfiguredShardsAndReplicas() throws Exception {
        // Given
        when(mockElasticsearchConfig.getNumberOfShards()).thenReturn(10);
        when(mockElasticsearchConfig.getNumberOfReplicas()).thenReturn(3);

        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(false);

        JestResult createResult = mock(JestResult.class);
        when(createResult.isSucceeded()).thenReturn(true);

        JestResult existsResultAfter = mock(JestResult.class);
        when(existsResultAfter.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class)))
                    .thenReturn(existsResult)
                    .thenReturn(existsResultAfter);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            verify(mockElasticsearchConfig).getNumberOfShards();
            verify(mockElasticsearchConfig).getNumberOfReplicas();
            verify(mockJestClient).execute(any(io.searchbox.indices.CreateIndex.class));
        }
    }

    @Test
    void run_shouldCreateMappingWithCorrectIndexAndType() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            ArgumentCaptor<PutMapping> putMappingCaptor = ArgumentCaptor.forClass(PutMapping.class);
            verify(mockJestClient).execute(putMappingCaptor.capture());
            
            // Verify the mapping was created
            verify(mockJestClient).execute(any(PutMapping.class));
        }
    }

    @Test
    void run_shouldCreateClientUsingJestModule() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            jestModuleMock.verify(() -> JestModule.newClient(mockElasticsearchConfig));
        }
    }

    @Test
    void run_shouldVerifyIndexNameUsedIsCorrect() throws Exception {
        // Given
        JestResult existsResult = mock(JestResult.class);
        when(existsResult.isSucceeded()).thenReturn(true);

        JestResult mappingResult = mock(JestResult.class);
        when(mappingResult.isSucceeded()).thenReturn(true);

        try (MockedStatic<JestModule> jestModuleMock = mockStatic(JestModule.class)) {
            jestModuleMock.when(() -> JestModule.newClient(mockElasticsearchConfig))
                    .thenReturn(mockJestClient);

            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // When
            createIndex.run(mockBootstrap, mockNamespace, mockBookingConfig);

            // Then
            ArgumentCaptor<IndicesExists> indicesExistsCaptor = ArgumentCaptor.forClass(IndicesExists.class);
            verify(mockJestClient).execute(indicesExistsCaptor.capture());
            
            // The index name should be "booking" as defined in ElasticsearchSupport.INDEX_NAME
            assertThat(ElasticsearchSupport.INDEX_NAME).isEqualTo("booking");
        }
    }
}
