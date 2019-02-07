package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class RateDataValidated {
    private final NetworkParticipant rateOwner;
    private final NetworkParticipant carrier;
    private final Geography origin;
    private final Geography destination;
    private final List<Geography> routing;
    private final ContainerType containerType;
    private final MoveType moveType;
}
