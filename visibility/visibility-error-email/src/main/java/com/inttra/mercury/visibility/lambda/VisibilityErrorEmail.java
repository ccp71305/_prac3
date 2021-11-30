package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisibilityErrorEmail {
    private static final Logger log = LoggerFactory.getLogger(VisibilityErrorEmail.class);
    private String env;

    public VisibilityErrorEmail() {
        this(HandlerSupport.getEnvironment());
    }

    public VisibilityErrorEmail(String env) {
        this.env = env;
    }

    public void handleRequest(ScheduledEvent scheduledEvent) {
        log.info("Start automated error email");
    }

}
