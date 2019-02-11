package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;

@Value
@Builder
public class AddonDataValidated {
    private final Geography addonLocation;
    private final Geography portLocation;
    private final ContainerType containerType;
    private final LocalDate effectiveFrom;
    private final LocalDate effectiveUntil;
}
