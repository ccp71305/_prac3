package com.inttra.mercury.booking.config;

import javax.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class TransformerRouterConfig {

    @NotNull
    @NotEmpty
    private String s3BucketName;

    @NotNull
    @NotEmpty
    private String sqsUrl;
}
