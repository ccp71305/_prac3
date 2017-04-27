package com.inttra.mercury.testing;

import com.inttra.mercury.config.DataSourceConfiguration;
import lombok.Data;

@Data
public class TestConfiguration extends DataSourceConfiguration {
    private boolean embedded;
}
