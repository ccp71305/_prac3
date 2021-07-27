package com.inttra.mercury.visibility.inbound.config;

import com.inttra.mercury.visibility.common.config.ESConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ESTrackingConfig extends ESConfiguration {
    private String index;
    private int maxResultSize = 3000;
    private int maxResults = 100;

}
