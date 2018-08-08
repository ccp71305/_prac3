package com.inttra.mercury.rates.infrastructure.queue;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Min;

@Data
public class QueueConfig {
    @NotBlank
    private String queueUrl;
    @Min(1)
    private int maxMessages;
    @Min(1)
    private int readVisibilityTimeout;
    @Min(1)
    private int waitTime;
}
