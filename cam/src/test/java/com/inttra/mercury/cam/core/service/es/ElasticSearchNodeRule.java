package com.inttra.mercury.cam.core.service.es;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.config.HttpClientConfig;
import org.junit.rules.TestRule;
import org.junit.runner.Description;
import org.junit.runners.model.Statement;
import pl.allegro.tech.embeddedelasticsearch.EmbeddedElastic;
import pl.allegro.tech.embeddedelasticsearch.PopularProperties;

import java.io.File;
import java.net.ServerSocket;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import static java.util.concurrent.TimeUnit.MINUTES;

public class ElasticSearchNodeRule implements TestRule {
    private final String clusterName;
    private final int httpPort;
    private EmbeddedElastic embeddedElastic;
    private JestClient jestClient;
    private List<Consumer<JestClient>> actions = new ArrayList<>();

    public ElasticSearchNodeRule() {
        this.clusterName = "test" + new Random().nextInt();
        this.httpPort = findFreePort();
    }

    public ElasticSearchNodeRule addAction(Consumer<JestClient> clientAction) {
        actions.add(clientAction);
        return this;
    }

    @Override
    public Statement apply(final Statement base, final Description description) {
        return new Statement() {
            @Override
            public void evaluate() throws Throwable {
                startNode();
                try {
                    base.evaluate();
                } finally {
                    stopNode();
                }
            }
        };
    }

    private void startNode() throws Exception {
        URL esDist = getClass().getClassLoader().getResource("es/elasticsearch-5.3.3.zip");
        if (esDist == null) {
            throw new RuntimeException("ES distribution is not found.");
        }
        embeddedElastic = EmbeddedElastic.builder()
                .withDownloadUrl(esDist)
                .withEsJavaOpts("-Xms32m -Xmx128m")
                .withSetting(PopularProperties.HTTP_PORT, httpPort)
                .withSetting(PopularProperties.CLUSTER_NAME, clusterName)
                .withStartTimeout(2, MINUTES)
                .withInstallationDirectory(new File(System.getProperty("java.io.tmpdir"), "embedded-es-temp-" + clusterName))
                .build();

        embeddedElastic.start();

        JestClientFactory jestClientFactory = new JestClientFactory();
        HttpClientConfig clientConfig = new HttpClientConfig.Builder("http://127.0.0.1:" + getHttpPort())
                .build();
        jestClientFactory.setHttpClientConfig(clientConfig);
        jestClient = jestClientFactory.getObject();

        actions.forEach(action -> action.accept(jestClient));
        refresh();
    }

    public void refresh() {
        if (embeddedElastic != null) {
            embeddedElastic.refreshIndices();
        }
    }

    public JestClient client() {
        return jestClient;
    }

    private void stopNode() throws Exception {
        jestClient.close();
        embeddedElastic.stop();
    }

    public int getHttpPort() {
        return httpPort;
    }


    private int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}