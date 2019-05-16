package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddonDataValidated {
    private Geography addonLocation;
    private Geography portLocation;
    private ContainerType containerType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveUntil;
}
