package com.inttra.mercury.containertracking.athena;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.datapipeline.DataPipeline;
import com.amazonaws.services.datapipeline.DataPipelineClient;
import com.amazonaws.services.datapipeline.model.ActivatePipelineRequest;
import com.amazonaws.services.datapipeline.model.ParameterValue;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

public class ImportEvents extends ConfiguredCommand<BookingConfig> {
	
	private static final Logger logger = LoggerFactory.getLogger(ImportEvents.class);

	public ImportEvents() {
		super("import-events", "Import container tracking events from a zip file in S3");
	}
	
	@Override
	public void configure(Subparser subparser) {

		super.configure(subparser);

		subparser.addArgument("-b", "--bucket-name").dest("bucket").type(String.class).required(true)
		.help("S3 bucket containing Zip file to load");

		subparser.addArgument("-k", "--object-key").dest("key").type(String.class).required(true)
		.help("Name of Zip file to load");
		
	}

	@Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {

		ContainerTrackingConfig containerTrackingConfig = bookingConfig.getContainerEventsConfig();

		run(containerTrackingConfig, namespace.getString("bucket"), namespace.get("key"));
	}
	
	public void run(ContainerTrackingConfig containerTrackingConfig, String bucket, String key) throws Exception {

		DataPipeline client = DataPipelineClient.builder().withRegion(AthenaSupport.calcRegion(containerTrackingConfig)).build();
		
		ActivatePipelineRequest request = new ActivatePipelineRequest()
				.withPipelineId(containerTrackingConfig.getDataPipelineId())
				.withParameterValues(new ParameterValue().withId("myEventZipBucket").withStringValue(bucket),
						new ParameterValue().withId("myEventZipKey").withStringValue(key));
		
		client.activatePipeline(request);
		
		logger.info(String.format("Activated pipeline %s", containerTrackingConfig.getDataPipelineId()));

	}
	

}
