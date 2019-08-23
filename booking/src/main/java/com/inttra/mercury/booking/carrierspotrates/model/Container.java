package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Container {
    private String size;
    private String height;
    private ContainerType type;
    private String iso;
    private String name;
    private String label;
    private boolean isOperational;

}
