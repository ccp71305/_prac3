package com.inttra.mercury.registration.archive.util;

import com.google.common.base.Strings;

import java.util.function.Function;

public class HandlerSupport {


    private static final String TABLE_NAME = "tableName";
    private static final String AWS_REGION = "region";
    private static final String S3_BUCKET_NAME = "s3BucketName";

    /**
     * Get an environment property and convert it to the desired type. Will raise
     * an IllegalArgumentException if the property is not set.
     */
    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
    if (!Strings.isNullOrEmpty(value)) {
            return convert.apply(value);
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

    private static String getenv(String key) {
        return getenv(key, x-> x);
    }

    public static String getTableName() {
        return getenv(TABLE_NAME);
    }

    public static String getAWSRegion(){
        return getenv(AWS_REGION);
    }

    public static String getS3BucketName() {
        return getenv(S3_BUCKET_NAME);
    }
}
