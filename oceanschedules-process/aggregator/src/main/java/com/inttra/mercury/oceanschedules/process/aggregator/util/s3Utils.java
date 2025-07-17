package com.inttra.mercury.oceanschedules.process.aggregator.util;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Slf4j

public class s3Utils {
    private static final String S3_PATH_FORMAT = "s3a://%s/%s/%s/%s";


    public static @Nullable String getLatestDateFolder(List<String> subFolders, String processDate, boolean secondLatestFolder) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<LocalDate> dates = subFolders.stream()
                .map(subfolder -> {
                    String[] subFolderSplit = subfolder.split("/");
                    String dateFolder = subFolderSplit[subFolderSplit.length - 1];
                    try {
                        return LocalDate.parse(dateFolder, formatter);
                    } catch (Exception e) {
                        log.warn("Invalid date format in subfolder: {}. Expected format is yyyy-MM-dd", dateFolder);
                        return null;
                    }
                }).filter(Objects::nonNull)
                .sorted(Comparator.reverseOrder())
                .toList();

        if (dates.isEmpty()) {
            return null;
        }
        if (secondLatestFolder) {
            if (dates.size() > 1) {
                return formatter.format(dates.get(1));
            }else{
                log.warn("No previous date outbound available for delta processing for process date {} .",processDate);
                return null;
            }
        }
        return formatter.format(dates.get(0));
    }

    public static String getS3PathForFolder(String bucket, String folder) {
        if (!folder.endsWith("/")) {
            folder += "/";
        }
        return "s3a://" + bucket + "/" + folder;
    }


    /**
     * Constructs the S3 path for aggregator output.
     *
     * @param scac        the SCAC code
     * @param processDate the process date
     * @return the S3 path as a string
     */
    public static String getS3Path(String s3WorkspaceBucket, String scac, String processDate, String path) {
        return String.format(S3_PATH_FORMAT, s3WorkspaceBucket, path, scac, processDate);
    }


}
