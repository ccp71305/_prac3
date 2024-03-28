package com.inttra.mercury.shippinginstruction.elasticsearch;

import com.inttra.mercury.shippinginstruction.config.SIApplicationConfig;
import com.inttra.mercury.shippinginstruction.config.ESConfiguration;
import com.inttra.mercury.module.JestModule;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.indices.IndicesExists;
import io.searchbox.indices.mapping.PutMapping;
import net.sourceforge.argparse4j.inf.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;

public class CreateIndex extends ConfiguredCommand<SIApplicationConfig> {
	
	private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);
	
	public CreateIndex() {
		super("create-index", "Create the si Elasticsearch index");
	}
	
    @Override
    protected void run(Bootstrap<SIApplicationConfig> bootstrap, Namespace namespace,
					   SIApplicationConfig siConfig) throws Exception {

		ESConfiguration elasticConfig = siConfig.getSiElasticSearch();
    	
    	JestClient client = JestModule.newClient(elasticConfig);

		JestResult exists = client.execute(new IndicesExists.Builder(ElasticsearchSupport.INDEX_NAME).build());	
		if (exists.isSucceeded()) {
			logger.info(String.format("Index %s already exists", ElasticsearchSupport.INDEX_NAME));
		}
		else {
			
			String settingsJson = String.format(getResourceAsString("elasticsearch/settings.json"),
					elasticConfig.getNumberOfShards(),
					elasticConfig.getNumberOfReplicas());

			JestResult createResult = client.execute(new io.searchbox.indices.CreateIndex.Builder(ElasticsearchSupport.INDEX_NAME).settings(settingsJson).build());

			if (!createResult.isSucceeded()) {
				throw new Exception(String.format("Unable to create index: %s", createResult.getErrorMessage()));
			}

			int count = 0;
			do {
				// give Elasticsearch a few seconds to process the create request before defining the mapping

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
		}

    	String mappingJson = getResourceAsString("elasticsearch/mappings.json");
    	
		JestResult mappingResult = client.execute(new PutMapping.Builder(ElasticsearchSupport.INDEX_NAME,
    			ElasticsearchSupport.MAPPING_NAME,
    			mappingJson).build());
    	
		if (!mappingResult.isSucceeded()) {
			throw new Exception(String.format("Unable to create mapping: %s", mappingResult.getErrorMessage()));
		}
		
		logger.info(String.format("Created mapping %s", ElasticsearchSupport.MAPPING_NAME));
    	
    }
    
	@SuppressWarnings("resource")
	private String getResourceAsString(String resource) throws IOException {
		try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource); 
				Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
			return scanner.hasNext() ? scanner.next() : "";
		}
	}
}
