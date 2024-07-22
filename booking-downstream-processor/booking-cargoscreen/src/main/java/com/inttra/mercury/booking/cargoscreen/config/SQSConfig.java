package com.inttra.mercury.booking.cargoscreen.config;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Data
public class SQSConfig {
    @Min(1)
    @Max(10)
    private int messagesPerRead;
    private int waitInSeconds;

    private String url;
    private String dlqUrl;
}
