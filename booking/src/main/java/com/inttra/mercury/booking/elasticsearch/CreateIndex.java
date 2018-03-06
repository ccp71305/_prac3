package com.inttra.mercury.booking.elasticsearch;

import java.io.InputStream;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.kinesisfirehose.model.ElasticsearchIndexRotationPeriod;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.mapping.PutMapping;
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

		JestResult exists = client.execute(new IndicesExists.Builder(ElasticsearchSupport.INDEX_NAME).build());	
		if (exists.isSucceeded()) {
			logger.info(String.format("Index %s already exists, exiting", ElasticsearchSupport.INDEX_NAME));
			return;
		}

    	String settings = String.format("{\"settings\":{\"number_of_shards\":%d, \"number_of_replicas\":%d}}",
    			elasticConfig.getNumberOfShards(),
    			elasticConfig.getNumberOfReplicas());

    	JestResult create = client.execute(new io.searchbox.indices.CreateIndex.Builder(ElasticsearchSupport.INDEX_NAME).settings(settings).build());
    	
    	if (!create.isSucceeded()) {
    		throw new Exception(String.format("Unable to create index: %s", create.getErrorMessage()));
    	}
    	
    	do {
        	// give Elasticsearch a few seconds to process the create request before defining the mapping
    		int count = 0;
    		JestResult waitUntilCreated = client.execute(new IndicesExists.Builder(ElasticsearchSupport.INDEX_NAME).build());
    		if (waitUntilCreated.isSucceeded()) {
    			break;
    		}
    		else {
    			logger.info(String.format("Waiting for index %s to be created ...", ElasticsearchSupport.INDEX_NAME));
    			Thread.sleep(3000);
    			count++;
    		}
    		
    		if (count > 5) {
    			throw new Exception("Failed to create index after 5 tries");
    		}
    		
    	}
    	while (true);

    	logger.info(String.format("Created index %s", ElasticsearchSupport.INDEX_NAME));

    	String json;
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("elasticsearch/mapping.json"); 
				Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
			json = scanner.hasNext() ? scanner.next() : "";
		}
    	
		JestResult mapping = client.execute(new PutMapping.Builder(ElasticsearchSupport.INDEX_NAME,
    			ElasticsearchSupport.BOOKING_MAPPING_NAME,
    			json).build());
    	
		if (!mapping.isSucceeded()) {
			throw new Exception(String.format("Unable to create mapping: %s", mapping.getErrorMessage()));
		}
		
		logger.info(String.format("Created mapping %s", ElasticsearchSupport.BOOKING_MAPPING_NAME));
    	
    }

}
