package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Location {
    public static final String UNLOCODE = "UNLOCODE";

    private int id;

    private String standardName;

    private List<LocationFunction> functions;

    private List<LocationIdentifier> identifiers;
}
