package com.inttra.mercury.cam.supply.model;

import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class MultiSupply {
    @NotNull
    @Valid
    private SupplyDetails details;
    @NotEmpty
    @Valid
    private List<RatedWeeklyQuantity> supplies;
}
