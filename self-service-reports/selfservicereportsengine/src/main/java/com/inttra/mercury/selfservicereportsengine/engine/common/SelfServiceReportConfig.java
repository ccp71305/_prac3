package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.email.module.EmailSenderConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
public class SelfServiceReportConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    private DataSourceFactory inttraDatabase;

    @Valid
    @NotNull
    private DataSourceFactory iwhDatabase;

    @Valid
    @NotNull
    private DataSourceFactory redshiftDatabase;

    @Valid
    @NotNull
    private ProcessorConfiguration processorConfiguration;

    @Valid
    @NotBlank
    private String tempFileStorageLocation;

    @NotNull
    private EmailSenderConfig emailSenderConfig;
}
