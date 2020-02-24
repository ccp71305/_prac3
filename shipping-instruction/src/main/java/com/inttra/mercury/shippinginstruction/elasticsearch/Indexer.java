package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.core.Delete;
import io.searchbox.core.Index;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.io.RuntimeIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;

@Slf4j
public class Indexer {
    private static final Logger logger = LoggerFactory.getLogger(Indexer.class);
    private JestClient jestClient;

    @Inject
    public Indexer(JestClient jestClient) {
        this.jestClient = jestClient;
    }

    @Timed
    public IndexedSI index(SIContract si, String siId) {
        IndexedSI indexedSI = new IndexedSI(si, siId);
        String json = JsonSupport.toJson(indexedSI);
        try {
            jestClient.execute(new Index.Builder(json)
                    .index(ElasticsearchSupport.INDEX_NAME)
                    .type(ElasticsearchSupport.TYPE_NAME)
                    .id(si.getInttraReference())
                    .build());
        } catch (IOException e) {
            throw new RuntimeIOException(e);
        }

        logger.info(String.format("Indexed si %s", indexedSI.getId()));
        return indexedSI;
    }

    public void delete(String id) {
        try {
            jestClient.execute(new Delete.Builder(id)
                    .index(ElasticsearchSupport.INDEX_NAME)
                    .type(ElasticsearchSupport.TYPE_NAME)
                    .build());
        } catch (IOException e) {
            throw new RuntimeIOException(e);
        }
        logger.info(String.format("Deleted si %s", id));
    }
}
