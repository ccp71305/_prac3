package com.inttra.mercury.booking.bridge.mq;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MQConfig {
    @JsonProperty
    @NotNull
    private String hostName;

    @JsonProperty
    @NotNull
    private int port;

    @JsonProperty
    @NotNull
    private String channel;

    private String userId;

    private String password;

    @JsonProperty
    @NotNull
    private String queueMgrName;

    @JsonProperty
    @NotNull
    private String queueName;

    @JsonProperty
    @NotNull
    private String backoutQueue;

    @JsonProperty
    @NotNull
    private int backoutThreshold;
}
