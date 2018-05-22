package com.inttra.mercury.oceanschedules.process.common.eventhandler;

import lombok.Getter;
import lombok.Setter;

/**
 * Holds configuration values for any implemented event handlers
 *
 */
@Getter
@Setter
public class EventHandlerConfig {

    private String errorQueueUrl;
}
