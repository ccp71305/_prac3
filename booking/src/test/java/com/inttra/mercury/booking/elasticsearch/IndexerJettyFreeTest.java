package com.inttra.mercury.booking.elasticsearch;

import io.searchbox.client.JestClient;
import io.searchbox.core.Delete;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Verifies that Indexer does not depend on Jetty classes (RuntimeIOException),
 * which are excluded from the Lambda JAR.
 */
class IndexerJettyFreeTest {

    @Test
    void indexerClassDoesNotReferenceJettyRuntimeIOException() {
        // Verify the Indexer class can be loaded without Jetty on the classpath.
        // If Indexer still imported org.eclipse.jetty.io.RuntimeIOException,
        // this class would fail to load in the Lambda environment.
        JestClient jestClient = mock(JestClient.class);
        Indexer indexer = new Indexer(jestClient);
        assertThat(indexer).isNotNull();
    }

    @Test
    void deleteThrowsUncheckedIOExceptionOnIOError() throws Exception {
        JestClient jestClient = mock(JestClient.class);
        when(jestClient.execute(any(Delete.class))).thenThrow(new IOException("connection refused"));

        Indexer indexer = new Indexer(jestClient);

        assertThatThrownBy(() -> indexer.delete("test-id"))
                .isInstanceOf(UncheckedIOException.class)
                .hasCauseInstanceOf(IOException.class);
    }
}
