package com.inttra.mercury.reportbridge.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import javax.validation.Valid;

@EqualsAndHashCode(callSuper = false)
public class ReportBridgeConfig extends ApplicationConfiguration {

    @Valid
    @NonNull
    @Getter
    @Setter
    @JsonProperty("bookingFeedConfiguration")
    private FeedConfiguration bookingFeedConfiguration;

    @Valid
    @NonNull
    @Getter
    @Setter
    @JsonProperty("inttraDatabase")
    private DataSourceFactory inttraDatabase;

}
