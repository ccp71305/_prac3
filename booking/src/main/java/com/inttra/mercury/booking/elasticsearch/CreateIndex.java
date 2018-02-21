package com.inttra.mercury.booking.elasticsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.client.JestClient;
import net.sourceforge.argparse4j.inf.Namespace;

public class CreateIndex extends ConfiguredCommand<BookingConfig> {
	
	private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);
	
	public CreateIndex() {
		super("create-index", "Create the booking Elasticsearch index");
	}
	
    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
    	
    	ElasticsearchConfig elasticConfig = bookingConfig.getElasticsearchConfig();
    	
    	JestClient client = JestModule.newClient(elasticConfig);

    	String settings = String.format("{\"settings\":{\"number_of_shards\":%d, \"number_of_replicas\":%d}}",
    			elasticConfig.getNumberOfShards(),
    			elasticConfig.getNumberOfReplicas());

    	client.execute(new io.searchbox.indices.CreateIndex.Builder(ElasticsearchSupport.INDEX_NAME).settings(settings).build());
    	
    	logger.info(String.format("Created index %s", ElasticsearchSupport.INDEX_NAME));
    	
    }

}
