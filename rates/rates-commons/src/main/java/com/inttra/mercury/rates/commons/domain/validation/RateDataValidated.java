package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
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
