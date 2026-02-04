package com.inttra.mercury.blfeed.elasticsearch;

import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.blfeed.config.ESConfiguration;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.module.JestModule;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.mapping.PutMapping;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateIndexTest {

    @Mock
    private Bootstrap<BLApplicationConfig> bootstrap;

    @Mock
    private Namespace namespace;

    @Mock
    private BLApplicationConfig blConfig;

    @Mock
    private ESConfiguration esConfiguration;

    @Mock
    private JestClient jestClient;

    @Mock
    private JestResult jestResult;

    private CreateIndex createIndex;

    private MockedStatic<JestModule> jestModuleMock;

    @BeforeEach
    void setUp() {
        createIndex = new CreateIndex();
        jestModuleMock = org.mockito.Mockito.mockStatic(JestModule.class);
        jestModuleMock.when(() -> JestModule.newClient(any(ElasticSearchServiceConfig.class)))
                .thenReturn(jestClient);
    }

    @AfterEach
    void tearDown() {
        jestModuleMock.close();
    }

    @Test
    void testConstructor_shouldInitializeWithCorrectNameAndDescription() {
        // Given/When
        CreateIndex command = new CreateIndex();

        // Then
        assertThat(command).isNotNull();
        assertThat(command.getName()).isEqualTo("create-index");
        assertThat(command.getDescription()).isEqualTo("Create the BL Elasticsearch index");
    }

    @Test
    void testRun_whenIndexAlreadyExists_shouldNotCreateIndex() throws Exception {
        // Given
        setupMocksForExistingIndex();

        // When
        createIndex.run(bootstrap, namespace, blConfig);

        // Then
        verify(jestClient).execute(any(IndicesExists.class));
        verify(jestClient).execute(any(PutMapping.class));
        verify(jestClient, never()).execute(any(io.searchbox.indices.CreateIndex.class));
    }

    @Test
    void testRun_whenIndexDoesNotExist_shouldCreateIndexAndMapping() throws Exception {
        // Given
        setupMocksForImmediateIndexCreation();

        // When
        createIndex.run(bootstrap, namespace, blConfig);

        // Then
        verify(jestClient).execute(any(io.searchbox.indices.CreateIndex.class));
        verify(jestClient).execute(any(PutMapping.class));
    }

    @Test
    void testRun_whenIndexCreationFails_shouldThrowException() throws Exception {
        // Given
        setupMocksForFailedIndexCreation();

        // When/Then
        assertThatThrownBy(() -> createIndex.run(bootstrap, namespace, blConfig))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Unable to create index");

        verify(jestClient).execute(any(io.searchbox.indices.CreateIndex.class));
    }

    @Test
    void testRun_whenMappingCreationFails_shouldThrowException() throws Exception {
        // Given
        setupMocksForFailedMappingCreation();

        // When/Then
        assertThatThrownBy(() -> createIndex.run(bootstrap, namespace, blConfig))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Unable to create mapping");

        verify(jestClient).execute(any(PutMapping.class));
    }

    @Test
    void testRun_whenIndexCreationTimesOut_shouldThrowException() throws Exception {
        // Given
        setupMocksForIndexCreationTimeout();

        // When/Then
        assertThatThrownBy(() -> createIndex.run(bootstrap, namespace, blConfig))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("Failed to create index after 5 tries");
    }

    @Test
    void testRun_whenIOExceptionInIndexCheck_shouldPropagateException() throws Exception {
        // Given
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);
        when(jestClient.execute(any(IndicesExists.class))).thenThrow(new IOException("Connection failed"));

        // When/Then
        assertThatThrownBy(() -> createIndex.run(bootstrap, namespace, blConfig))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Connection failed");
    }

    // Helper methods

    private void setupMocksForExistingIndex() throws IOException {
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);

        when(jestResult.isSucceeded()).thenReturn(true);
        when(jestClient.execute(any(IndicesExists.class))).thenReturn(jestResult);
        when(jestClient.execute(any(PutMapping.class))).thenReturn(jestResult);
    }

    private void setupMocksForImmediateIndexCreation() throws IOException {
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);
        when(esConfiguration.getNumberOfShards()).thenReturn(3);
        when(esConfiguration.getNumberOfReplicas()).thenReturn(1);

        JestResult existsResult = mock(JestResult.class);
        JestResult createResult = mock(JestResult.class);
        JestResult waitResult = mock(JestResult.class);
        JestResult mappingResult = mock(JestResult.class);

        when(existsResult.isSucceeded()).thenReturn(false);
        when(createResult.isSucceeded()).thenReturn(true);
        when(waitResult.isSucceeded()).thenReturn(true);
        when(mappingResult.isSucceeded()).thenReturn(true);

        when(jestClient.execute(any(IndicesExists.class)))
                .thenReturn(existsResult)
                .thenReturn(waitResult);
        when(jestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
        when(jestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);
    }

    private void setupMocksForFailedIndexCreation() throws IOException {
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);
        when(esConfiguration.getNumberOfShards()).thenReturn(3);
        when(esConfiguration.getNumberOfReplicas()).thenReturn(1);

        JestResult existsResult = mock(JestResult.class);
        JestResult createResult = mock(JestResult.class);

        when(existsResult.isSucceeded()).thenReturn(false);
        when(createResult.isSucceeded()).thenReturn(false);
        when(createResult.getErrorMessage()).thenReturn("Index creation failed");

        when(jestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
        when(jestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
    }

    private void setupMocksForFailedMappingCreation() throws IOException {
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);

        JestResult existsResult = mock(JestResult.class);
        JestResult mappingResult = mock(JestResult.class);

        when(existsResult.isSucceeded()).thenReturn(true);
        when(mappingResult.isSucceeded()).thenReturn(false);
        when(mappingResult.getErrorMessage()).thenReturn("Mapping creation failed");

        when(jestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);
        when(jestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);
    }

    private void setupMocksForIndexCreationTimeout() throws IOException {
        when(blConfig.getBlElasticSearch()).thenReturn(esConfiguration);
        when(esConfiguration.getNumberOfShards()).thenReturn(3);
        when(esConfiguration.getNumberOfReplicas()).thenReturn(1);

        JestResult existsResult = mock(JestResult.class);
        JestResult createResult = mock(JestResult.class);
        JestResult waitResult = mock(JestResult.class);

        when(existsResult.isSucceeded()).thenReturn(false);
        when(createResult.isSucceeded()).thenReturn(true);
        when(waitResult.isSucceeded()).thenReturn(false);

        when(jestClient.execute(any(IndicesExists.class)))
                .thenReturn(existsResult)
                .thenReturn(waitResult)
                .thenReturn(waitResult)
                .thenReturn(waitResult)
                .thenReturn(waitResult)
                .thenReturn(waitResult);
        when(jestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);
    }
}
