package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RateDataValidated {
    private final NetworkParticipant rateOwner;
    private final NetworkParticipant carrier;
    private final Geography origin;
    private final Geography destination;
    private final Geography portOfLoad;
    private final Geography portOfDischarge;
    private final ContainerType containerType;
    private final MoveType moveType;
}
