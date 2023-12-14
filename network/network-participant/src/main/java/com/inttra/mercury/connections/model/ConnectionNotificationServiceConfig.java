package com.inttra.mercury.connections.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConnectionNotificationServiceConfig {

    @NotNull
    private Integer invokeNotificationTimeIntervalInHours;

    @NotNull
    private Integer numberOfBatchesToPoll;
}
