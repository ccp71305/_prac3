package com.inttra.mercury.reportbridge.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

import javax.validation.Valid;

@EqualsAndHashCode(callSuper = false)
public class ReportBridgeConfig extends ApplicationConfiguration {

    @Valid
    @NonNull
    @JsonProperty("bookingFeedConfiguration")
    private FeedConfiguration bookingFeedConfiguration;

    @Valid
    @NonNull
    @JsonProperty("inttraDatabase")
    private DataSourceFactory inttraDatabase;

    @JsonIgnore
    @JsonProperty("inttraDatabase")
    public void setInttraDatabase(DataSourceFactory factory) {
        this.inttraDatabase = factory;
    }

    @JsonIgnore
    @JsonProperty("inttraDatabase")
    public DataSourceFactory getInttraDatabase() {
        return inttraDatabase;
    }

    @JsonIgnore
    @JsonProperty("bookingFeedConfiguration")
    public FeedConfiguration getBookingFeedConfiguration() {
        return bookingFeedConfiguration;
    }

    @JsonIgnore
    @JsonProperty("bookingFeedConfiguration")
    public void setBookingFeedConfiguration(FeedConfiguration bookingFeedConfiguration) {
        this.bookingFeedConfiguration = bookingFeedConfiguration;
    }
}
