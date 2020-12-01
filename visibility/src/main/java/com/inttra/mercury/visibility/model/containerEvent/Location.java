package com.inttra.mercury.visibility.model.containerEvent;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class Location {
    private LocationIdentifier identifier;
    private String name;
}
