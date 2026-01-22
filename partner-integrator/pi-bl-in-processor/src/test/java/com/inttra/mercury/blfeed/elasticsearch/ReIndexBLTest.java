package com.inttra.mercury.blfeed.elasticsearch;

import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.blfeed.config.ESConfiguration;
import com.inttra.mercury.blfeed.config.ESReindexConfiguration;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.CountResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.aliases.ModifyAliases;
import io.searchbox.indices.mapping.PutMapping;
import io.searchbox.indices.reindex.Reindex;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ReIndexBLTest {

    private ReIndexBL reIndexBL;

    @Mock
    private Bootstrap<BLApplicationConfig> mockBootstrap;

    @Mock
    private Namespace mockNamespace;

    @Mock
    private BLApplicationConfig mockConfig;

    @Mock
    private ESConfiguration mockESConfig;

    @Mock
    private ESReindexConfiguration mockReindexConfig;

    @Mock
    private JestClient mockJestClient;

    @Mock
    private JestResult mockJestResult;

    @Mock
    private CountResult mockCountResult;

    private AutoCloseable closeable;

    @BeforeEach
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        reIndexBL = new ReIndexBL();

        // Setup default mock behavior
        when(mockConfig.getBlElasticSearch()).thenReturn(mockESConfig);
        when(mockConfig.getReindexESConfiguration()).thenReturn(mockReindexConfig);
        when(mockReindexConfig.getTargetIndex()).thenReturn("target-index");
        when(mockReindexConfig.getSourceIndex()).thenReturn("source-index");
        when(mockReindexConfig.getAlias()).thenReturn("bl-alias");
        when(mockESConfig.getNumberOfShards()).thenReturn(5);
        when(mockESConfig.getNumberOfReplicas()).thenReturn(1);
    }

    @AfterEach
    public void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
        System.clearProperty("command");
    }

    @Test
    public void testConstructor_Success() {
        // Act
        ReIndexBL reIndex = new ReIndexBL();

        // Assert
        assertNotNull(reIndex);
    }

    @Test
    public void testRun_WithInvalidCommand_ThrowsException() {
        // Arrange
        System.setProperty("command", "invalid_command");

        // Act & Assert
        Exception exception = assertThrows(Exception.class, () -> {
            reIndexBL.run(mockBootstrap, mockNamespace, mockConfig);
        });
        assertEquals("Invalid command", exception.getMessage());
    }

    @Test
    public void testRun_WithNullCommand_ThrowsException() {
        // Arrange
        System.clearProperty("command");

        // Act & Assert
        assertThrows(Exception.class, () -> {
            reIndexBL.run(mockBootstrap, mockNamespace, mockConfig);
        });
    }

    @Test
    public void testCreateIndex_WhenIndexExists_Success() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult existsResult = mock(JestResult.class);
            when(existsResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);

            JestResult mappingResult = mock(JestResult.class);
            when(mappingResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // Act
            reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockJestClient, times(1)).execute(any(IndicesExists.class));
            verify(mockJestClient, times(1)).execute(any(PutMapping.class));
        }
    }

    @Test
    public void testCreateIndex_WhenIndexDoesNotExist_CreatesIndex() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            // First call to IndicesExists returns false (doesn't exist)
            JestResult existsResultFalse = mock(JestResult.class);
            when(existsResultFalse.isSucceeded()).thenReturn(false);

            // Second call to IndicesExists returns true (created)
            JestResult existsResultTrue = mock(JestResult.class);
            when(existsResultTrue.isSucceeded()).thenReturn(true);

            when(mockJestClient.execute(any(IndicesExists.class)))
                    .thenReturn(existsResultFalse)
                    .thenReturn(existsResultTrue);

            // CreateIndex result
            JestResult createResult = mock(JestResult.class);
            when(createResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);

            // PutMapping result
            JestResult mappingResult = mock(JestResult.class);
            when(mappingResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // Act
            reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockJestClient, times(1)).execute(any(io.searchbox.indices.CreateIndex.class));
            verify(mockJestClient, times(1)).execute(any(PutMapping.class));
        }
    }

    @Test
    public void testCreateIndex_WhenCreateFails_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult existsResult = mock(JestResult.class);
            when(existsResult.isSucceeded()).thenReturn(false);
            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);

            JestResult createResult = mock(JestResult.class);
            when(createResult.isSucceeded()).thenReturn(false);
            when(createResult.getErrorMessage()).thenReturn("Create failed");
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Unable to create index"));
        }
    }

    @Test
    public void testCreateIndex_WhenIndexCreationTimesOut_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            // First IndicesExists call returns false
            JestResult existsResultFalse = mock(JestResult.class);
            when(existsResultFalse.isSucceeded()).thenReturn(false);
            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResultFalse);

            // CreateIndex succeeds
            JestResult createResult = mock(JestResult.class);
            when(createResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Failed to create index after 5 tries"));
        }
    }

    @Test
    public void testCreateIndex_WhenMappingFails_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult existsResult = mock(JestResult.class);
            when(existsResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(IndicesExists.class))).thenReturn(existsResult);

            JestResult mappingResult = mock(JestResult.class);
            when(mappingResult.isSucceeded()).thenReturn(false);
            when(mappingResult.getErrorMessage()).thenReturn("Mapping failed");
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Unable to create mapping"));
        }
    }

    @Test
    public void testValidateIndex_WhenCountsMatch_ReturnsTrue() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            CountResult sourceCountResult = mock(CountResult.class);
            when(sourceCountResult.getCount()).thenReturn(100.0);

            CountResult targetCountResult = mock(CountResult.class);
            when(targetCountResult.getCount()).thenReturn(100.0);

            when(mockJestClient.execute(any(io.searchbox.core.Count.class)))
                    .thenReturn(sourceCountResult)
                    .thenReturn(targetCountResult);

            // Act
            boolean result = reIndexBL.validateIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            assertTrue(result);
            verify(mockJestClient, times(2)).execute(any(io.searchbox.core.Count.class));
        }
    }

    @Test
    public void testValidateIndex_WhenCountsDontMatch_ReturnsFalse() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            CountResult sourceCountResult = mock(CountResult.class);
            when(sourceCountResult.getCount()).thenReturn(100.0);

            CountResult targetCountResult = mock(CountResult.class);
            when(targetCountResult.getCount()).thenReturn(50.0);

            when(mockJestClient.execute(any(io.searchbox.core.Count.class)))
                    .thenReturn(sourceCountResult)
                    .thenReturn(targetCountResult);

            // Act
            boolean result = reIndexBL.validateIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            assertFalse(result);
        }
    }

    @Test
    public void testCopyIndex_WhenReindexFails_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult reindexResult = mock(JestResult.class);
            when(reindexResult.isSucceeded()).thenReturn(false);
            when(reindexResult.getErrorMessage()).thenReturn("Reindex failed");
            when(mockJestClient.execute(any(Reindex.class))).thenReturn(reindexResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.copyIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Unable to load index"));
        }
    }

    @Test
    public void testDeleteIndex_Success() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult deleteResult = mock(JestResult.class);
            when(deleteResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(io.searchbox.indices.DeleteIndex.class))).thenReturn(deleteResult);

            // Act
            reIndexBL.deleteIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockJestClient, times(1)).execute(any(io.searchbox.indices.DeleteIndex.class));
        }
    }

    @Test
    public void testDeleteIndex_WhenDeleteFails_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult deleteResult = mock(JestResult.class);
            when(deleteResult.isSucceeded()).thenReturn(false);
            when(deleteResult.getErrorMessage()).thenReturn("Delete failed");
            when(mockJestClient.execute(any(io.searchbox.indices.DeleteIndex.class))).thenReturn(deleteResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.deleteIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Unable to delete index"));
        }
    }

    @Test
    public void testAliasIndex_Success() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult aliasResult = mock(JestResult.class);
            when(aliasResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(ModifyAliases.class))).thenReturn(aliasResult);

            // Act
            reIndexBL.aliasIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockJestClient, times(1)).execute(any(ModifyAliases.class));
        }
    }

    @Test
    public void testAliasIndex_WhenAliasFails_ThrowsException() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult aliasResult = mock(JestResult.class);
            when(aliasResult.isSucceeded()).thenReturn(false);
            when(aliasResult.getErrorMessage()).thenReturn("Alias failed");
            when(mockJestClient.execute(any(ModifyAliases.class))).thenReturn(aliasResult);

            // Act & Assert
            Exception exception = assertThrows(Exception.class, () -> {
                reIndexBL.aliasIndex(mockBootstrap, mockNamespace, mockConfig);
            });
            assertTrue(exception.getMessage().contains("Unable to create alias"));
        }
    }

    @Test
    public void testValidateIndex_WithZeroCounts_ReturnsTrue() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            CountResult sourceCountResult = mock(CountResult.class);
            when(sourceCountResult.getCount()).thenReturn(0.0);

            CountResult targetCountResult = mock(CountResult.class);
            when(targetCountResult.getCount()).thenReturn(0.0);

            when(mockJestClient.execute(any(io.searchbox.core.Count.class)))
                    .thenReturn(sourceCountResult)
                    .thenReturn(targetCountResult);

            // Act
            boolean result = reIndexBL.validateIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            assertTrue(result);
        }
    }

    @Test
    public void testValidateIndex_WithLargeCounts_ReturnsTrue() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            CountResult sourceCountResult = mock(CountResult.class);
            when(sourceCountResult.getCount()).thenReturn(1000000.0);

            CountResult targetCountResult = mock(CountResult.class);
            when(targetCountResult.getCount()).thenReturn(1000000.0);

            when(mockJestClient.execute(any(io.searchbox.core.Count.class)))
                    .thenReturn(sourceCountResult)
                    .thenReturn(targetCountResult);

            // Act
            boolean result = reIndexBL.validateIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            assertTrue(result);
        }
    }

    @Test
    public void testCreateIndex_VerifiesSettingsFormat() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            when(mockESConfig.getNumberOfShards()).thenReturn(3);
            when(mockESConfig.getNumberOfReplicas()).thenReturn(2);

            JestResult existsResult = mock(JestResult.class);
            when(existsResult.isSucceeded()).thenReturn(false);

            JestResult existsResultTrue = mock(JestResult.class);
            when(existsResultTrue.isSucceeded()).thenReturn(true);

            when(mockJestClient.execute(any(IndicesExists.class)))
                    .thenReturn(existsResult)
                    .thenReturn(existsResultTrue);

            JestResult createResult = mock(JestResult.class);
            when(createResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(io.searchbox.indices.CreateIndex.class))).thenReturn(createResult);

            JestResult mappingResult = mock(JestResult.class);
            when(mappingResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(PutMapping.class))).thenReturn(mappingResult);

            // Act
            reIndexBL.createIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockESConfig, atLeastOnce()).getNumberOfShards();
            verify(mockESConfig, atLeastOnce()).getNumberOfReplicas();
        }
    }

    @Test
    public void testReindexConfiguration_VerifiesAllConfigurationCalls() throws Exception {
        // Arrange
        try (MockedStatic<com.inttra.mercury.module.JestModule> jestModule = mockStatic(com.inttra.mercury.module.JestModule.class)) {
            jestModule.when(() -> com.inttra.mercury.module.JestModule.newClient(any())).thenReturn(mockJestClient);

            JestResult deleteResult = mock(JestResult.class);
            when(deleteResult.isSucceeded()).thenReturn(true);
            when(mockJestClient.execute(any(io.searchbox.indices.DeleteIndex.class))).thenReturn(deleteResult);

            // Act
            reIndexBL.deleteIndex(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig, atLeastOnce()).getBlElasticSearch();
            verify(mockConfig, atLeastOnce()).getReindexESConfiguration();
            verify(mockReindexConfig, atLeastOnce()).getSourceIndex();
        }
    }
}
