package com.inttra.mercury.containertracking.athena;

import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.event.S3EventNotification.S3EventNotificationRecord;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.containertracking.lambda.S3UnzipHandler;

import java.util.regex.Pattern;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

public class S3Unzip extends ConfiguredCommand<BookingConfig> {

	public S3Unzip() {
		super("unzip-events", "Extract container tracking data from a ZIP file");
	}
	
	@Override
	public void configure(Subparser subparser) {
		super.configure(subparser);
		subparser.addArgument("-s", "--source-bucket").dest("sourceBucket").type(String.class).required(true)
		.help("");
		subparser.addArgument("-t", "--target-bucket").dest("targetBucket").type(String.class).required(true)
		.help("");
		subparser.addArgument("-e", "--environment").dest("environment").type(String.class).required(true)
		.help("");
		subparser.addArgument("-z", "--zip").dest("zip").type(String.class).required(true)
		.help("");

	}

	@Override
	protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
			BookingConfig bookingConfig) throws Exception {
		
        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
		
		S3UnzipHandler handler = new S3UnzipHandler(namespace.getString("environment"), 
				namespace.getString("targetBucket"),
				s3, 
				namespace.getString("sourceBucket"), 
				Pattern.compile("(.*)(TT_)(.*)(\\.zip)"), 
				S3UnzipHandler.DEFAULT_ZIP_ENTRY_NAME_PATTERNS);
		
		String json = String.format("{\"Records\":[{\"eventTime\":\"1970-01-01T00:00:00.000Z\",\"s3\":{\"object\":{\"key\":\"%s\"},\"bucket\":{\"arn\":\"arn:aws:s3:::%s\",\"name\":\"%s\"},\"s3SchemaVersion\":\"1.0\"},\"eventName\": \"ObjectCreated:Put\"}]}",
				namespace.getString("zip"), namespace.getString("sourceBucket"), namespace.getString("sourceBucket"));
		
		try {
			handler.handle(new S3Event(S3Event.parseJson(json).getRecords()));
		}
		finally {
			s3.shutdown();
		}
				
	}
}
