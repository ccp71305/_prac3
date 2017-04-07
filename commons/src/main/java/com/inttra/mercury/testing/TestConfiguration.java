package com.inttra.mercury.testing;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import io.dropwizard.Configuration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Data;

@Data
public class TestConfiguration extends NetworkServicesConfiguration {
    private boolean embedded;
}
