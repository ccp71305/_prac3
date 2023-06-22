package com.inttra.mercury.providers.common.model.status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Optional;

@AllArgsConstructor
@Data
@EqualsAndHashCode
public class Transition {
    private Optional<Status> fromStatus;
    private Status toStatus;
}
