package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class MultiSupply {
    @NotNull
    @Valid
    private SupplyDetails details;
    @NotEmpty
    @Valid
    private List<RatedWeeklyQuantity> supplies;

    @JsonIgnore
    public List<Supply> toSupplies() {
        return supplies.stream().map(s -> createSupply(details, s))
                .collect(Collectors.toList());
    }

    private Supply createSupply(SupplyDetails details, RatedWeeklyQuantity ratedWeeklyQuantity) {
        Supply supply = new Supply();
        supply.setDetails(details);
        supply.setRateType(ratedWeeklyQuantity.getRateType());
        supply.setYearAndWeek(ratedWeeklyQuantity.getYearAndWeek());
        supply.setTeuQuantity(ratedWeeklyQuantity.getTeuQuantity());
        supply.setPortLocationId(ratedWeeklyQuantity.getPortLocationId());
        return supply;
    }
}
