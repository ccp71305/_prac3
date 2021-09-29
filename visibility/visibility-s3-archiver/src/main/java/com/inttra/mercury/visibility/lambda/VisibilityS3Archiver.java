package com.inttra.mercury.visibility.lambda;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.util.StatusPrinter;
import com.amazonaws.services.dynamodbv2.model.OperationType;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class VisibilityS3Archiver implements RequestHandler<SQSEvent, Boolean> {
    private static final Logger log = LoggerFactory.getLogger(VisibilityS3Archiver.class);
    private static final AttributeValue EMPTY_ATTRIBUTE = new AttributeValue();
    private String s3ArchiveBucket;
    private ContainerEventDao containerEventDao;
    private AmazonS3 s3Client;
    private ObjectMapper mapper;

    public VisibilityS3Archiver() {
        this(HandlerSupport.getS3ArchiveBucket(),
                HandlerSupport.getContainerEventDao(),
                HandlerSupport.newS3Client());
    }

    public VisibilityS3Archiver(String s3ArchiveBucket, ContainerEventDao containerEventDao, AmazonS3 s3Client) {
        try {
            // load logback setup manually - AWS lambda not reading XML file from resource
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            try {
                if (Level.ERROR != context.getLogger("ROOT").getLevel()) {
                    JoranConfigurator configurator = new JoranConfigurator();
                    configurator.setContext(context);
                    context.reset();
                    InputStream logbackStream = getClass().getResourceAsStream("logback.xml");
                    if (logbackStream == null) {
                        logbackStream = Files.newInputStream(Paths.get("logback.xml"));
                    }
                    configurator.doConfigure(logbackStream);
                }
            } catch (JoranException je) {
                // StatusPrinter will handle this
            }
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);

            log.info("Init Constructor");
            this.s3ArchiveBucket = s3ArchiveBucket;
            this.containerEventDao = containerEventDao;
            this.s3Client = s3Client;
            this.mapper = new ObjectMapper();
            mapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            JodaModule jodaModule = new JodaModule();
            mapper.registerModule(jodaModule);
        } catch (Exception e) {
            log.error("Failed to initialize", e);
        }

    }

    @Override
    public Boolean handleRequest(SQSEvent sqsEvent, Context context) {
        String dynamoDbId = null;
        ContainerEvent containerEvent = null;
        try {
            for (SQSEvent.SQSMessage sqsMessage : sqsEvent.getRecords()) {
                SNSEvent.SNS sns = mapper.readValue(sqsMessage.getBody(), SNSEvent.SNS.class);
                DynamodbEvent.DynamodbStreamRecord dynamodbStreamRecord = mapper.readValue(sns.getMessage(), DynamodbEvent.DynamodbStreamRecord.class);
                Map<String, AttributeValue> keys = dynamodbStreamRecord.getDynamodb().getKeys();
                dynamoDbId = keys.getOrDefault(HandlerSupport.DYNAMODB_TABLE_PRIMARY_KEY, EMPTY_ATTRIBUTE).getS();
                if (dynamoDbId != null &&
                        dynamoDbId.trim().length() > 0 &&
                        OperationType.INSERT == OperationType.fromValue(dynamodbStreamRecord.getEventName())) {
                    log.info("DDB Id -> {}", dynamoDbId);
                    List<ContainerEvent> containerEvents = containerEventDao.findById(dynamoDbId);
                    if (!(containerEvents == null
                            || containerEvents.isEmpty()
                            || containerEvents.get(0) == null
                            || containerEvents.get(0).getContainerEventSubmission() == null)) {
                        containerEvent = containerEvents.get(0);
                        String containerEventJson = mapper.writeValueAsString(containerEvent);
                        String key = HandlerSupport.createS3Key(containerEvent.getLastModifiedDateUtc(), containerEvent.getHashKey());
                        writeToS3(s3ArchiveBucket, key, containerEventJson);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Failed to process transaction : {}\n", ex.getMessage(), ex);
            throw new VisibilityS3ArchiveException(String.format("Failed to write ContainerEvent to S3 for Key Id -> %s", containerEvent), ex);
        }
        return true;
    }

    private void writeToS3(String s3ArchiveBucketName, String key, String content) {
        s3Client.putObject(s3ArchiveBucketName, key, content);
        String s3Path = String.format("s3://%s/%s", s3ArchiveBucketName, key);
        log.info("Wrote content to location: {}", s3Path);
    }

}
