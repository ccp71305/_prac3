package com.inttra.mercury.oceanschedules.process.common.listener.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * SQS queue that is subscribed to SNS topic receives message in this format.
 * The actual body is the message field.
 * <p>
 * <a href="http://docs.aws.amazon.com/sns/latest/dg/SendMessageToSQS.html">http://docs.aws.amazon.com/sns/latest/dg/SendMessageToSQS.html</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class SNSNotification {

    @JsonProperty("Type")
    private String type;

    @JsonProperty("MessageId")
    private String messageId;

    @JsonProperty("TopicArn")
    private String topicArn;

    @JsonProperty("Subject")
    private String subject;

    @JsonProperty("Message")
    private String message;
}
