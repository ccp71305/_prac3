package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.infrastructure.external.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.NetworkParticipant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RateDataValidated {
    private final NetworkParticipant rateOwner;
    private final NetworkParticipant carrier;
    private final Geography origin;
    private final Geography destination;
    private final ContainerType containerType;
    private final MoveType moveType;
}
