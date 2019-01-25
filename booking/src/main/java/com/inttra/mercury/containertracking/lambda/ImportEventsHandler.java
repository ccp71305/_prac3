package com.inttra.mercury.containertracking.lambda;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.s3.event.S3EventNotification.S3Entity;
import com.amazonaws.services.s3.event.S3EventNotification.S3EventNotificationRecord;
import com.inttra.mercury.booking.lambda.HandlerSupport;
import com.inttra.mercury.containertracking.athena.ImportEvents;
import com.inttra.mercury.containertracking.config.ContainerTrackingConfig;

public class ImportEventsHandler {

	private static final Logger logger = LoggerFactory.getLogger(ImportEvents.class);

	static {
		HandlerSupport.configureLogging();
	}

	public static final String DATA_PIPELINE_ID_PROPERTY = "dataPipelineId";
	
	public static final String S3_SOURCE_OBJECT_KEY_PATTERN_PROPERTY = "s3SourceObjectKeyPattern";

	private String dataPipelineId;
	
	private Pattern s3SourceObjectKeyPattern;
	
	public ImportEventsHandler() {
		this(HandlerSupport.getenv(DATA_PIPELINE_ID_PROPERTY, x -> x),
			HandlerSupport.getenv(S3_SOURCE_OBJECT_KEY_PATTERN_PROPERTY, x -> Pattern.compile(x), Pattern.compile("(TT_)(.*)(\\.zip)")));
	}
	
	public ImportEventsHandler(String dataPipelineId, Pattern s3SourceObjectKeyPattern) {
		this.dataPipelineId = dataPipelineId;
		this.s3SourceObjectKeyPattern = s3SourceObjectKeyPattern;
	}

	public boolean handle(S3Event s3Event) throws Exception {
		for (S3EventNotificationRecord s3Notification : s3Event.getRecords()) {
			S3Entity s3Entity = s3Notification.getS3();
			String bucket = s3Entity.getBucket().getName();
			String key = s3Entity.getObject().getUrlDecodedKey();
			String eventName = s3Notification.getEventName();
			if (eventName != null && eventName.startsWith("ObjectCreated:") && isS3SourceMatch(bucket, key)) {
				logger.info(String.format("Processing %s", key));
				new ImportEvents().run(ContainerTrackingConfig.builder().dataPipelineId(dataPipelineId).build(), bucket, key);
			}
			else {
				logger.info(String.format("Ignoring %s", s3Notification));
			}
		}
		return true;
	}

	boolean isS3SourceMatch(String bucket, String key) {
		if (s3SourceObjectKeyPattern.matcher(key).matches()) {
			logger.info(String.format("S3 entity %s matches", key, s3SourceObjectKeyPattern));
			return true;
		}
		else {
			logger.info(String.format("Ignoring S3 entity with key %s, doesn't match pattern %s", key, s3SourceObjectKeyPattern));
			return false;
		}
	}

}
