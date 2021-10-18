package com.inttra.mercury.watermill.commons.s3;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class S3ObjectWrapper {
    private final String contents;
    private final Map<String, String> userMetaData;
}
