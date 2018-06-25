package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.core.model.ContainerType;
import lombok.Builder;
import lombok.Data;
import lombok.Value;

@Data
@Builder
public class RichContainer {
    private Container container;
    private ContainerType containerType;
}
