package com.inttra.mercury.booking.config;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
public class WatermillConfig {


    @NotNull
    @NotEmpty
    private String   aperakWatermillSQS;

    @NotNull
    private Integer watermillInttraCompanyId;

    private Integer reprocessBatchSize;

    private String reprocessS3OutputLocation;

    private String reprocessOutputFileName;

}
