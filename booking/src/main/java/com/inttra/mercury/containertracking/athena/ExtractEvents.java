package com.inttra.mercury.containertracking.athena;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.athena.AmazonAthena;
import com.amazonaws.services.athena.model.GetQueryExecutionRequest;
import com.amazonaws.services.athena.model.GetQueryExecutionResult;
import com.amazonaws.services.athena.model.QueryExecutionContext;
import com.amazonaws.services.athena.model.QueryExecutionState;
import com.amazonaws.services.athena.model.ResultConfiguration;
import com.amazonaws.services.athena.model.StartQueryExecutionRequest;
import com.amazonaws.services.athena.model.StartQueryExecutionResult;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

public class ExtractEvents extends ConfiguredCommand<BookingConfig> {

	private static final Logger logger = LoggerFactory.getLogger(CreateTables.class);

	public ExtractEvents() {
		super("extract-athena-events", "Query Athena tables for container tracking events");
	}

	@Override
	public void configure(Subparser subparser) {
		super.configure(subparser);
		subparser.addArgument("-z", "--zip").dest("zip").type(String.class).required(true)
		.help("Zip file/partition to query");
	}

	@Override
	protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
			BookingConfig bookingConfig) throws Exception {

		ContainerTrackingConfig containerTrackingConfig = bookingConfig.getContainerEventsConfig();

		run(containerTrackingConfig, namespace.getString("zip"));

	}

	public void run(ContainerTrackingConfig containerTrackingConfig, String zip) throws Exception {
		
		// will be called with the S3 key of the original zip, which may contain slashes,
		// so convert it to a partition key that doesn't look like a S3 path component
		String partition = zip.replaceAll("/", "_");
		
		logger.info(String.format("Querying against partition zip=%s", partition));

		AmazonAthena client = AthenaSupport.newClient(containerTrackingConfig);

		String sql = String.format(AthenaSupport.getResourceAsString("containertracking/athena/extract_events.sql"), 
				containerTrackingConfig.getEnvironment(), partition);

		QueryExecutionContext queryExecutionContext = new QueryExecutionContext().withDatabase(containerTrackingConfig.getEnvironment());

		String outputLocation = String.format("s3://%s/%s/", containerTrackingConfig.getQueryResultsBucket(), zip);

		logger.info(String.format("Output location is %s", outputLocation));

		ResultConfiguration resultConfiguration = new ResultConfiguration().withOutputLocation(outputLocation);	

		StartQueryExecutionRequest startQueryExecutionRequest = new StartQueryExecutionRequest()
				.withQueryString(sql)
				.withQueryExecutionContext(queryExecutionContext)
				.withResultConfiguration(resultConfiguration);

		StartQueryExecutionResult startQueryExecutionResult = client.startQueryExecution(startQueryExecutionRequest);

		String queryExecutionId = startQueryExecutionResult.getQueryExecutionId();

		logger.info(String.format("Started query execution %s", queryExecutionId));

		GetQueryExecutionRequest getQueryExecutionRequest = new GetQueryExecutionRequest().withQueryExecutionId(queryExecutionId);

		GetQueryExecutionResult getQueryExecutionResult = null;
		boolean isQueryStillRunning = true;
		while (isQueryStillRunning) {
			getQueryExecutionResult = client.getQueryExecution(getQueryExecutionRequest);
			String queryState = getQueryExecutionResult.getQueryExecution().getStatus().getState();
			logger.info(String.format("State of query execution %s is %s", queryExecutionId, queryState));
			if (queryState.equals(QueryExecutionState.FAILED.toString())) {
				throw new RuntimeException("Query Failed to run with Error Message: " + getQueryExecutionResult.getQueryExecution().getStatus().getStateChangeReason());
			}
			else if (queryState.equals(QueryExecutionState.CANCELLED.toString())) {
				throw new RuntimeException("Query was cancelled.");
			}
			else if (queryState.equals(QueryExecutionState.SUCCEEDED.toString())) {
				isQueryStillRunning = false;
			}
			else {
				// Sleep an amount of time before retrying again.
				Thread.sleep(2000);
			}
		}
	}

}
