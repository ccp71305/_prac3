package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.email.module.EmailSenderConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;

import jakarta.validation.Valid;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class SelfServiceReportConfig extends ApplicationConfiguration {

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory inttraDatabase;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory iwhDatabase;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory redshiftDatabase;

    @Valid
    @NotNull
    @Getter
    @Setter
    private ProcessorConfiguration processorConfiguration;

    @Valid
    @Getter
    @Setter
    @NotBlank
    private String tempFileStorageLocation;

    @Valid
    @Getter
    @Setter
    @NotNull
    private EmailSenderConfig emailSenderConfig;
}
