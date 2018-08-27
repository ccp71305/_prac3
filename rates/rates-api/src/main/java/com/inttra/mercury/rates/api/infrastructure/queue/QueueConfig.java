package com.inttra.mercury.rates.api.infrastructure.queue;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Min;

@Data
public class QueueConfig {
    @NotBlank
    private String queueName;
    @Min(1)
    private int maxMessages;
    @Min(1)
    private int visibilityTimeoutSeconds;
    @Min(1)
    private int waitTimeSeconds;
}
