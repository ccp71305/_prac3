package com.inttra.mercury.cam.supply.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MultiSupply {
    @NotNull
    @Valid
    private SupplyDetails details;

    @NotEmpty(message = ErrorMessages.NO_CONTAINERS_SCHEDULED)
    @Valid
    private List<RatedWeeklyQuantity> supplies;

    @JsonIgnore
    @ValidationMethod(message = "No portLocationId specified in supplies for supply by port")
    public boolean isPortPopulatedForSupplyByPort() {
        if (details != null && supplies != null) {
            if (details.getSupplyBy() == SupplyBy.PORT) {
                for (RatedWeeklyQuantity ratedWeeklyQuantity : supplies) {
                    if (ratedWeeklyQuantity.getPortLocationId() == null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
