package com.inttra.mercury.oceanschedules.collector.server;

import com.google.common.io.ByteStreams;
import io.dropwizard.configuration.ConfigurationSourceProvider;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

public class CollectorConfigTransformer implements ConfigurationSourceProvider {
    private final ConfigurationSourceProvider delegate;
    private final Function<String, String> transformationFunction;
    private final List<String> additionalConfigs;

    public CollectorConfigTransformer(ConfigurationSourceProvider delegate, Function<String, String> transformationFunction, List<String> additionalConfigs) {
        this.delegate = delegate;
        this.transformationFunction = transformationFunction;
        this.additionalConfigs = additionalConfigs;
    }

    @Override
    public InputStream open(String path) throws IOException {
        String config = null;
        InputStream in = delegate.open(path);
        config = streamToString(in);
        if (additionalConfigs != null && additionalConfigs.size() > 0) {
            for (String configPath : additionalConfigs) {
                InputStream configStream = delegate.open(configPath);
                if (null == config) {
                    config = streamToString(configStream);
                } else {
                    config = config + System.lineSeparator() + streamToString(configStream);
                }
            }
        }
        final String substituted = transformationFunction.apply(config);
        return new ByteArrayInputStream(substituted.getBytes(StandardCharsets.UTF_8));

    }

    private String streamToString(InputStream in) throws IOException {
        return new String(ByteStreams.toByteArray(in), StandardCharsets.UTF_8);
    }
}
