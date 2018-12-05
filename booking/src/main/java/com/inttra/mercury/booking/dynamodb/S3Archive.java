package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.containertracking.athena.ImportEvents;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

public class S3Archive extends ConfiguredCommand<BookingConfig> {

	private static final Logger logger = LoggerFactory.getLogger(ImportEvents.class);

	public S3Archive() {
		super("s3archive", "Archive (or re-archive) all details for a given booking to S3");
	}

	@Override
	public void configure(Subparser subparser) {

		super.configure(subparser);

		subparser.addArgument("-i", "--inttra-reference-number").dest("inttraReferenceNumber").type(String.class).required(true)
		.help("INTTRA reference number of booking to rearchive");

	}

	@Override
	protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
			BookingConfig bookingConfig) throws Exception {

		ClientConfiguration noRetriesConfig = new ClientConfiguration().withMaxErrorRetry(0);
		AmazonS3 s3 = AmazonS3ClientBuilder.standard().withClientConfiguration(noRetriesConfig).build();
    	DynamoDbConfig dynamoDbConfig = bookingConfig.getDynamoDbConfig();
        AmazonDynamoDB client = DynamoSupport.newClient(dynamoDbConfig);
        DynamoDBMapper mapper = DynamoSupport.newMapper(client, dynamoDbConfig);
		BookingDetailDao bookingDetailDao = new BookingDetailDao(mapper, DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig));
		
		String inttraReferenceNumber = namespace.get("inttraReferenceNumber");
		String s3ArchiveBucket = bookingConfig.getS3ArchiveBucket();
		logger.info(String.format("Archiving payloads for booking %s to s3://%s", inttraReferenceNumber, s3ArchiveBucket));

		List<BookingDetail> details = bookingDetailDao.findByInttraReferenceNumber(inttraReferenceNumber);

		S3ArchiveHandler s3ArchiveHandler = new S3ArchiveHandler(bookingDetailDao, s3ArchiveBucket, s3, null, null);
		s3ArchiveHandler.writeToS3(details);
		
	}
	
}
