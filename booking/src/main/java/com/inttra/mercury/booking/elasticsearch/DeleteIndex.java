package com.inttra.mercury.booking.elasticsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.client.JestClient;
import net.sourceforge.argparse4j.inf.Namespace;

public class DeleteIndex extends ConfiguredCommand<BookingConfig> {

	private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);
	
	public DeleteIndex() {
		super("delete-index", "Delete the booking Elasticsearch index");
	}
	
    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
    	
    	ElasticSearchServiceConfig elasticConfig = bookingConfig.getElasticsearchConfig();

    	JestClient client = JestModule.newClient(elasticConfig);

    	client.execute(new io.searchbox.indices.DeleteIndex.Builder(ElasticsearchSupport.INDEX_NAME).build());
    	
    	logger.info(String.format("Deleted index %s", ElasticsearchSupport.INDEX_NAME));
    }

}
