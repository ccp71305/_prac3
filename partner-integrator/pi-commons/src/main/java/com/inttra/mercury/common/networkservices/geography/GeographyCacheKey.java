package com.inttra.mercury.common.networkservices.geography;

import com.inttra.mercury.common.networkservices.geography.model.LocationIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
@ToString
public class GeographyCacheKey {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    private Integer geographyId;

    private Integer ownerId;

}
