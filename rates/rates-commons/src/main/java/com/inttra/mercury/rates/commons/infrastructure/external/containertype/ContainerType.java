package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContainerType {
    private int id;

    private String typeCode;

    private String groupCode;

    private String shortDescription;

    private String displayCategory;
}