package com.inttra.mercury.booking.cargoscreen.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventLoggingConfig {
    private String snsEventTopicArn;
    private boolean enabled;
}
