package com.inttra.mercury.oceanschedules.collector.server;

import io.dropwizard.configuration.ConfigurationSourceProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollectorConfigTransformerTest {

    @Mock
    private ConfigurationSourceProvider delegate;

    @Mock
    private Function<String, String> transformationFunction;

    private CollectorConfigTransformer configTransformer;

    @BeforeEach
    void setUp() {
        // Default setup with no additional configs
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, Collections.emptyList());
    }

    @Test
    void testConstructor() {
        assertNotNull(configTransformer);
    }

    @Test
    void testOpenWithNoAdditionalConfigs() throws IOException {
        // Arrange
        String path = "config.yaml";
        String originalConfig = "server:\n  port: 8080";
        String transformedConfig = "server:\n  port: 9090";

        when(delegate.open(path)).thenReturn(new ByteArrayInputStream(originalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(originalConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(path);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(delegate).open(path);
        verify(transformationFunction).apply(originalConfig);
    }

    @Test
    void testOpenWithSingleAdditionalConfig() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additionalPath = "additional.yaml";
        String mainConfig = "server:\n  port: 8080";
        String additionalConfig = "logging:\n  level: INFO";
        String mergedConfig = mainConfig + System.lineSeparator() + additionalConfig;
        String transformedConfig = "transformed";

        List<String> additionalConfigs = Collections.singletonList(additionalPath);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additionalPath)).thenReturn(new ByteArrayInputStream(additionalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(mergedConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(mainPath);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(delegate).open(mainPath);
        verify(delegate).open(additionalPath);
        verify(transformationFunction).apply(mergedConfig);
    }

    @Test
    void testOpenWithMultipleAdditionalConfigs() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additional1 = "additional1.yaml";
        String additional2 = "additional2.yaml";
        String additional3 = "additional3.yaml";
        
        String mainConfig = "server:\n  port: 8080";
        String config1 = "logging:\n  level: INFO";
        String config2 = "database:\n  url: jdbc:mysql";
        String config3 = "cache:\n  enabled: true";
        
        String mergedConfig = mainConfig 
                + System.lineSeparator() + config1
                + System.lineSeparator() + config2
                + System.lineSeparator() + config3;
        String transformedConfig = "transformed-all";

        List<String> additionalConfigs = Arrays.asList(additional1, additional2, additional3);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additional1)).thenReturn(new ByteArrayInputStream(config1.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additional2)).thenReturn(new ByteArrayInputStream(config2.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additional3)).thenReturn(new ByteArrayInputStream(config3.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(mergedConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(mainPath);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(delegate).open(mainPath);
        verify(delegate).open(additional1);
        verify(delegate).open(additional2);
        verify(delegate).open(additional3);
        verify(transformationFunction).apply(mergedConfig);
    }

    @Test
    void testOpenWithNullAdditionalConfigs() throws IOException {
        // Arrange
        String path = "config.yaml";
        String originalConfig = "server:\n  port: 8080";
        String transformedConfig = "transformed";

        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, null);

        when(delegate.open(path)).thenReturn(new ByteArrayInputStream(originalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(originalConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(path);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(delegate).open(path);
        verify(transformationFunction).apply(originalConfig);
    }

    @Test
    void testOpenWithEmptyAdditionalConfigs() throws IOException {
        // Arrange
        String path = "config.yaml";
        String originalConfig = "server:\n  port: 8080";
        String transformedConfig = "transformed";

        when(delegate.open(path)).thenReturn(new ByteArrayInputStream(originalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(originalConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(path);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(delegate).open(path);
        verify(transformationFunction).apply(originalConfig);
    }

    @Test
    void testTransformationFunctionIsApplied() throws IOException {
        // Arrange
        String path = "config.yaml";
        String originalConfig = "key: ${VALUE}";
        String transformedConfig = "key: actual_value";

        when(delegate.open(path)).thenReturn(new ByteArrayInputStream(originalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(originalConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(path);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
        verify(transformationFunction).apply(originalConfig);
    }

    @Test
    void testStreamToStringHandlesUTF8() throws IOException {
        // Arrange
        String path = "config.yaml";
        String originalConfig = "key: 日本語テスト";
        String transformedConfig = "key: transformed日本語";

        when(delegate.open(path)).thenReturn(new ByteArrayInputStream(originalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(originalConfig)).thenReturn(transformedConfig);

        // Act
        InputStream result = configTransformer.open(path);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(transformedConfig, resultString);
    }

    @Test
    void testOpenWithIOException() throws IOException {
        // Arrange
        String path = "config.yaml";
        when(delegate.open(path)).thenThrow(new IOException("File not found"));

        // Act & Assert
        assertThrows(IOException.class, () -> configTransformer.open(path));
    }

    @Test
    void testOpenWithAdditionalConfigIOException() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additionalPath = "additional.yaml";
        String mainConfig = "server:\n  port: 8080";

        List<String> additionalConfigs = Collections.singletonList(additionalPath);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additionalPath)).thenThrow(new IOException("Additional config not found"));

        // Act & Assert
        assertThrows(IOException.class, () -> configTransformer.open(mainPath));
    }

    @Test
    void testConfigMergingOrder() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additional1 = "additional1.yaml";
        String additional2 = "additional2.yaml";
        
        String mainConfig = "config1: main";
        String config1 = "config2: additional1";
        String config2 = "config3: additional2";
        
        String expectedMerged = mainConfig 
                + System.lineSeparator() + config1
                + System.lineSeparator() + config2;

        List<String> additionalConfigs = Arrays.asList(additional1, additional2);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additional1)).thenReturn(new ByteArrayInputStream(config1.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additional2)).thenReturn(new ByteArrayInputStream(config2.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InputStream result = configTransformer.open(mainPath);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(expectedMerged, resultString);
        verify(transformationFunction).apply(expectedMerged);
    }

    @Test
    void testEmptyMainConfig() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additionalPath = "additional.yaml";
        String mainConfig = "";
        String additionalConfig = "logging:\n  level: INFO";
        String mergedConfig = mainConfig + System.lineSeparator() + additionalConfig;

        List<String> additionalConfigs = Collections.singletonList(additionalPath);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additionalPath)).thenReturn(new ByteArrayInputStream(additionalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InputStream result = configTransformer.open(mainPath);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(mergedConfig, resultString);
    }

    @Test
    void testEmptyAdditionalConfig() throws IOException {
        // Arrange
        String mainPath = "main.yaml";
        String additionalPath = "additional.yaml";
        String mainConfig = "server:\n  port: 8080";
        String additionalConfig = "";
        String mergedConfig = mainConfig + System.lineSeparator() + additionalConfig;

        List<String> additionalConfigs = Collections.singletonList(additionalPath);
        configTransformer = new CollectorConfigTransformer(delegate, transformationFunction, additionalConfigs);

        when(delegate.open(mainPath)).thenReturn(new ByteArrayInputStream(mainConfig.getBytes(StandardCharsets.UTF_8)));
        when(delegate.open(additionalPath)).thenReturn(new ByteArrayInputStream(additionalConfig.getBytes(StandardCharsets.UTF_8)));
        when(transformationFunction.apply(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        InputStream result = configTransformer.open(mainPath);
        String resultString = new String(result.readAllBytes(), StandardCharsets.UTF_8);

        // Assert
        assertEquals(mergedConfig, resultString);
    }
}
