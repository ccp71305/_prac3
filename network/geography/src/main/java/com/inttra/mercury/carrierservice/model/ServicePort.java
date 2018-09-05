package com.inttra.mercury.carrierservice.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.geography.model.Continent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServicePort {
    private Integer serviceId;
    private int countryId;
    private int locationId;
    private Direction direction;
    private int portOrder;
    private int transitTime;
    private Continent continent;
}
