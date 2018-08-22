package com.inttra.mercury.rates.application.validation;

import com.inttra.mercury.rates.infrastructure.external.ContainerType;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import com.inttra.mercury.rates.infrastructure.external.NetworkParticipant;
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
}
