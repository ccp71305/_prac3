package com.inttra.mercury.booking.cargoscreen.config;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
public class SQSConfig {
    @Min(1)
    @Max(10)
    private int messagesPerRead;
    private int waitInSeconds;

    private String url;
    private String dlqUrl;
}
