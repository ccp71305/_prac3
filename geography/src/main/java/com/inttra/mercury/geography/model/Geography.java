package com.inttra.mercury.geography.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;
import java.util.Optional;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Geography {

    private int locationId;

    private String locationName;

    private String subdivisionName;

    private String countryName;

    private List<Identifier<LocationIdentifierType>> identifiers;

    public String toString() {
        String result = this.locationId + "|" + this.locationName + "|" + this.subdivisionName + "|" + this.countryName + "|";
        if (identifiers != null) {
            Optional<Identifier<LocationIdentifierType>> identifier = identifiers.stream()
                    .filter(i -> i.getType() == LocationIdentifierType.ISO3166Alpha5
                    && i.getEffectiveUntilUtc() == null)
                    .findFirst();
            result += identifier.flatMap(x -> Optional.of(x.getValue().toUpperCase())).orElse("");
        }
        return result;
    }
}


