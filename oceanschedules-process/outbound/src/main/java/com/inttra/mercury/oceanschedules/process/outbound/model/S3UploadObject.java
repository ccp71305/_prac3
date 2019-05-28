package com.inttra.mercury.oceanschedules.process.outbound.model;


import com.amazonaws.services.s3.model.ObjectMetadata;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.File;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class S3UploadObject {
    private String localFile;
    private String destinationBucket;
    private String destinationKey;
    private ObjectMetadata metadata;
}
