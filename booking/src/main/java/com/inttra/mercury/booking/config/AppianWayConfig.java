package com.inttra.mercury.booking.config;

import javax.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

@Data
public class AppianWayConfig {

    @NotNull
    @NotEmpty
    private String s3WorkSpaceLocation;

    @NotNull
    @NotEmpty
    private String transformerSQSUrl;
}
