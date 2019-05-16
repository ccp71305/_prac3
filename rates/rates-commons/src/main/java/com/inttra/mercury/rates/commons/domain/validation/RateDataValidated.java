package com.inttra.mercury.rates.commons.domain.validation;

import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateDataValidated {
    private NetworkParticipant rateOwner;
    private NetworkParticipant carrier;
    private Geography origin;
    private Geography destination;
    private Geography portOfLoad;
    private Geography portOfDischarge;
    private ContainerType containerType;
    private MoveType moveType;
}
