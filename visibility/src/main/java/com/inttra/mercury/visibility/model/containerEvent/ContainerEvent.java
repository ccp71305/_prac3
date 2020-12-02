package com.inttra.mercury.visibility.model.containerEvent;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContainerEvent {
    private ContainerEventSubmission containerEventSubmission;
    private ContainerEventEnrichedProperties enrichedProperties;
}
