package com.inttra.mercury.testing;

import com.inttra.mercury.config.NetworkServicesConfiguration;
import lombok.Data;

@Data
public class TestConfiguration extends NetworkServicesConfiguration {
    private boolean embedded;
}
