package com.inttra.mercury.oceanschedules.process.storage;

import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesReporterConfig;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.S3Config;
import com.inttra.mercury.oceanschedules.process.parser.ReportLine;
import static com.inttra.mercury.oceanschedules.process.parser.ReportLine.HEADER_STRING;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Slf4j
public class S3StorageManager {

    private static final String LINE_SEPARATOR = System.getProperty("line.separator");
    private static final String SLASH = "/";
    private static final String HYPHEN = "-";
    private static final String COMMA = Pattern.quote(",");
    private static final String CSV_EXTENSION = ".csv";
    private static final String REPORT_PROCESS_DATE_PATTERN = "yyyy-MM-dd-HH-mm-ss";
    private final String timeInUtc = ZonedDateTime.ofInstant(ZonedDateTime.now().toInstant(), ZoneId.of("UTC"))
            .format(DateTimeFormatter.ofPattern(REPORT_PROCESS_DATE_PATTERN));
    private final String inputS3Bucket;
    private final String inputS3BucketPrefix;
    private final String outputS3Bucket;
    private final String outputS3BucketPrefix;
    private final String reportFileName;
    private final String todaysDate = timeInUtc;
    private final String reportProcessDateTime = timeInUtc;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public S3StorageManager(OceanSchedulesReporterConfig oceanSchedulesReporterConfig, S3WorkspaceService s3WorkspaceService) {
        this.s3WorkspaceService = s3WorkspaceService;
        S3Config s3Config = oceanSchedulesReporterConfig.getS3Config();
        this.inputS3Bucket = s3Config.getInputS3Bucket();
        this.inputS3BucketPrefix = s3Config.getInputS3BucketPrefix();
        this.outputS3Bucket = s3Config.getOutputS3Bucket();
        this.outputS3BucketPrefix = s3Config.getOutputS3BucketPrefix();
        this.reportFileName = s3Config.getReportFileName();
    }

    public List<String> getS3ObjectListingKeysByToday() {
        ObjectListing objectListing = s3WorkspaceService.getObjectListing(inputS3Bucket, inputS3BucketPrefix, null);
        List<S3ObjectSummary> s3ObjectSummaries = extractObjectSummaries(objectListing);
        while (objectListing.isTruncated()) {
            s3ObjectSummaries.addAll(populateRemainingBatchObjectListings(objectListing));
        }
        if (s3ObjectSummaries != null) {
            return s3ObjectSummaries.stream()
                    .filter((S3ObjectSummary s3ObjectSummary) -> s3ObjectSummary.getKey().contains(todaysDate))
                    .map((S3ObjectSummary s3ObjectSummary) -> {
                        return s3ObjectSummary.getKey();
                    }).filter(Objects::nonNull).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public List<String> getContent(String key) {
        if (key != null) {
            String content = s3WorkspaceService.getContent(inputS3Bucket, key);
            if (content != null) {
                return Arrays.asList(content.split(COMMA));
            }
        }
        return Collections.emptyList();
    }

    public void writeReportFileToS3(List<ReportLine> reportData) {
        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append(HEADER_STRING).append(LINE_SEPARATOR);
        if (reportData != null && !reportData.isEmpty()) {
            reportData.stream().filter(Objects::nonNull).forEach((ReportLine reportLine) -> {
                contentBuilder.append(reportLine.toString()).append(LINE_SEPARATOR);
            });
        } else {
            contentBuilder.append("Nothing to report").append(LINE_SEPARATOR);
        }
        s3WorkspaceService.putObject(outputS3Bucket, getS3OutputDateFilenameString(), contentBuilder.toString());
    }

    private List<S3ObjectSummary> extractObjectSummaries(ObjectListing objectListing) {
        if (objectListing == null) {
            return null;
        }
        return objectListing.getObjectSummaries();
    }

    private List<S3ObjectSummary> populateRemainingBatchObjectListings(ObjectListing objectListing) {
        ObjectListing nextObjectListingBatch = s3WorkspaceService.getNextObjectListingBatch(objectListing);
        List<S3ObjectSummary> nextS3ObjectSummaries = extractObjectSummaries(nextObjectListingBatch);
        if (nextS3ObjectSummaries == null) {
            return Collections.emptyList();
        }
        return nextS3ObjectSummaries;
    }

    private String getS3OutputDateFilenameString() {
        System.out.println("todaysDate - " + todaysDate);
        return outputS3BucketPrefix + SLASH + todaysDate + SLASH + reportFileName + HYPHEN + reportProcessDateTime + CSV_EXTENSION;
    }
}
