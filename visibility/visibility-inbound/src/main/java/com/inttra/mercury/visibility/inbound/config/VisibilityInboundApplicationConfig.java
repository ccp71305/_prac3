package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

public class VisibilityInboundApplicationConfig extends VisibilityApplicationConfig {

    @Getter
    @Setter
    private InboundProcessorConfig inboundProcessorConfig;

    @Getter
    @Setter
    private ESTrackingConfig esTrackingConfig;

    @Getter
    @Setter
    private EmailSenderConfig emailSenderConfig;

    @Getter
    @Setter
    private DataSourceFactory inttraDatabase;

    @Getter
    @Setter
    private DataSourceFactory database;

    @Getter
    @Setter
    private DataSourceFactory readOnlyDatabase;

    @Getter
    @Setter
    private S3WorkspaceConfig s3WorkspaceConfig;

    @Getter
    @Setter
    private CargoVisibilityConfig cargoVisibilityConfig;
}