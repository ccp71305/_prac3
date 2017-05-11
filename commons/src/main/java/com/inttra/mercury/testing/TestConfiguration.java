package com.inttra.mercury.testing;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;

@Data
public class TestConfiguration extends ApplicationConfiguration {
    private boolean embedded;
}
