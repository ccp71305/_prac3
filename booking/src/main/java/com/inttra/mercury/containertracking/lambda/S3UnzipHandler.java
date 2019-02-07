package com.inttra.mercury.containertracking.lambda;

import java.io.FilterInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.event.S3EventNotification.S3Entity;
import com.amazonaws.services.s3.event.S3EventNotification.S3EventNotificationRecord;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;
import com.inttra.mercury.booking.lambda.HandlerSupport;
import com.inttra.mercury.util.CollectionSupport;

public class S3UnzipHandler {

	private static final Logger logger = LoggerFactory.getLogger(S3UnzipHandler.class);
	
	static {
		HandlerSupport.configureLogging();
	}
	
	public static final String ENVIRONMENT_PROPERTY = "environment";
	
	public static final String S3_SOURCE_BUCKET_PROPERTY = "s3SourceBucket";
	
	public static final String S3_SOURCE_OBJECT_KEY_PATTERN_PROPERTY = "s3SourceObjectKeyPattern";

	public static final String S3_TARGET_BUCKET_PROPERTY = "s3TargetBucket";
	
	public static final String MAX_RETRIES_PROPERTY = "maxRetries";
	
	public static final String ZIP_ENTRY_NAME_PATTERNS_PROPERTY = "zipEntryNamePatterns";
	
	public static final List<Pattern> DEFAULT_ZIP_ENTRY_NAME_PATTERNS = CollectionSupport.list(
			Pattern.compile("(IFTSTA_IN_HEADER)(_.*)"),
			Pattern.compile("(IFTSTA_IN_STATUS_REF)(_.*)"),
			Pattern.compile("(IFTSTA_IN_CONSIGN_STATUS)(_.*)"),
			Pattern.compile("(IFTSTA_IN_STATUS_DATE)(_.*)"),
			Pattern.compile("(IFTSTA_IN_STATUS_LOC)(_.*)"),
			Pattern.compile("(IFTSTA_IN_STATUS_TRANS)(_.*)"),
			Pattern.compile("(IFTSTA_IN_STATUS_EQUIP)(_.*)"));
	
	private String environment;
	
	private String s3TargetBucket;
	
	private String s3SourceBucket;
	
	private Pattern s3SourceObjectKeyPattern;
	
	private List<Pattern> zipEntryNamePatterns = new ArrayList<Pattern>();
	
	private AmazonS3 s3;
	
	private TransferManager transferManager;
	
	public S3UnzipHandler() {
		this(HandlerSupport.getenv(ENVIRONMENT_PROPERTY, x -> x),
				HandlerSupport.getenv(S3_TARGET_BUCKET_PROPERTY, x -> x),
				AmazonS3ClientBuilder.standard()
				.withClientConfiguration(new ClientConfiguration()
						.withMaxErrorRetry(HandlerSupport.getenv(MAX_RETRIES_PROPERTY, Integer::parseInt, 5)))
				.build(),
				HandlerSupport.getenv(S3_SOURCE_BUCKET_PROPERTY, x -> x),
				HandlerSupport.getenv(S3_SOURCE_OBJECT_KEY_PATTERN_PROPERTY, x -> Pattern.compile(x), Pattern.compile("(TT_)(.*)(\\.zip)")),
				HandlerSupport.getenv(ZIP_ENTRY_NAME_PATTERNS_PROPERTY, 
						x -> Arrays.stream(x.split("\\s+"))
						.map(y -> Pattern.compile(y))
						.collect(Collectors.toList()),
						DEFAULT_ZIP_ENTRY_NAME_PATTERNS));
	}
	
	public S3UnzipHandler(String environment, String s3TargetBucket, AmazonS3 s3, String s3SourceBucket, Pattern s3SourceObjectKeyPattern, List<Pattern> zipEntryNamePatterns) {
		this.environment = environment;
		this.s3TargetBucket = s3TargetBucket;
		this.s3 = s3;
		this.transferManager = TransferManagerBuilder.standard().withS3Client(s3).build();
		this.s3SourceBucket = s3SourceBucket;
		this.s3SourceObjectKeyPattern = s3SourceObjectKeyPattern;
		this.zipEntryNamePatterns = zipEntryNamePatterns;
	}

	public boolean handle(S3Event s3Event) throws Exception {
		for (S3EventNotificationRecord s3Notification : s3Event.getRecords()) {
			S3Entity s3Entity = s3Notification.getS3();
			String bucket = s3Entity.getBucket().getName();
			String key = s3Entity.getObject().getUrlDecodedKey();
			if ("ObjectCreated:Put".equals(s3Notification.getEventName()) && isS3SourceMatch(bucket, key)) {
				logger.info(String.format("Processing %s", key));
				S3Object object = s3.getObject(new GetObjectRequest(bucket, key));
				extractFromZip(object);
			}
			else {
				logger.debug(String.format("Ignoring %s", s3Notification));
			}
		}
		return true;
	}
	
	private static final class CloseSuppressor extends FilterInputStream {
		public CloseSuppressor(InputStream in) {
			super(in);
		}
		@Override
		public void close() {
			// no-op, prevent TransferManager from closing the underlying ZipInputStream
		}
	}
	
	void extractFromZip(S3Object object) throws Exception {
		try (S3ObjectInputStream in = object.getObjectContent(); ZipInputStream zipIn = new ZipInputStream(in)) {
			ZipEntry entry;
			while ((entry = zipIn.getNextEntry()) != null) {
				String entryName = entry.getName();
				if (isZipEntryMatch(entryName)) {
					String key = calcKey(object.getKey(), entryName);
					ObjectMetadata objectMetadata = new ObjectMetadata();
					objectMetadata.setContentLength(entry.getSize());
					objectMetadata.setContentType("application/octet-stream");
					Upload upload = transferManager.upload(s3TargetBucket, key, new CloseSuppressor(zipIn), objectMetadata);
					upload.waitForCompletion();
					logger.info(String.format(String.format("Extracted %s to %s", entryName, key)));
				}
				else {
					logger.info(String.format("Ignoring zip entry with name %s, not in patterns %s", entry.getName(), zipEntryNamePatterns));
				}
			}
		}
	}
	
	boolean isS3SourceMatch(String bucket, String key) {
		if (bucket.equals(s3SourceBucket)) {
			if (s3SourceObjectKeyPattern.matcher(key).matches()) {
				logger.info(String.format("S3 entity %s matches", key, s3SourceObjectKeyPattern));
				return true;
			}
			else {
				logger.info(String.format("Ignoring S3 entity with key %s, doesn't match pattern %s", key, s3SourceObjectKeyPattern));
				return false;
			}
		}
		else {
			logger.info(String.format("Ignoring S3 entity with bucket %s, doesn't match source bucket %s", bucket, s3SourceBucket));
			return false;
		}
	}
	
	boolean isZipEntryMatch(String entryName) {
		return zipEntryNamePatterns.stream()
				.filter(x -> x.matcher(entryName).matches())
				.findFirst()
				.isPresent();
	}
	
	String calcKey(String zipKey, String entryName) {
		// will be called with the S3 key of the original zip, which may contain slashes,
		// so convert it to a partition key that doesn't look like a S3 path component
		String partitionKey = zipKey.replaceAll("/", "_");
		return zipEntryNamePatterns.stream()
				.map(x -> x.matcher(entryName))
				.filter(m -> m.matches())
				.findFirst()
				.map(m -> String.format("%s/%s/zip=%s/%s", environment, m.group(1), partitionKey, entryName)) // database/table name/partition key/file name
				.orElse(null);
	}		

}
