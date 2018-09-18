package com.inttra.mercury.booking.networkservices.geography;

import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class GeographyCacheKey {

    private LocationIdentifierType identifierType;

    private String identifierValue;

    private Integer geographyId;

    private Integer ownerId;

}
