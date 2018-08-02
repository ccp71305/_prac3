package com.inttra.mercury.rates.infrastructure.aliases.location;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationAlias {
    private Integer ownerId;
    private String locationName;
    private String alias;
}
