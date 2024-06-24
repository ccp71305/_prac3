package com.inttra.mercury.common.listener.mq;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;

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
