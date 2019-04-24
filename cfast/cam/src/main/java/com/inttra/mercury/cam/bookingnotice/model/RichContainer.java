package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.core.model.ContainerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RichContainer {
    private Container container;
    private ContainerType containerType;
}
