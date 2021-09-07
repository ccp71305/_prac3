package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContainerEventTableQueryResults {
    private List<ContainerEvent> containerEventList = new ArrayList<>();
    private List<ContainerTrackingEvent> containerTrackingEventList = new ArrayList<>();
}
