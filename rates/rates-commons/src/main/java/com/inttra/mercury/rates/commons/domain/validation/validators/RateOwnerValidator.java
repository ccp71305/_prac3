package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

@Singleton
public class RateOwnerValidator implements Validator<RateOwner, NetworkParticipant> {
    private final NetworkParticipantByCompanyIdClient networkParticipantByCompanyIdClient;

    @Inject
    public RateOwnerValidator(NetworkParticipantByCompanyIdClient networkParticipantByCompanyIdClient) {
        this.networkParticipantByCompanyIdClient = networkParticipantByCompanyIdClient;
    }

    @Override
    public Result<NetworkParticipant> validate(RateOwner value) {
        if (value == null || value.getInttraCompanyId() == null) {
            return Result.failure("Cannot resolve company by name or alias.");
        }
        try {
            NetworkParticipant participant = networkParticipantByCompanyIdClient
                    .getNetworkParticipantByInttraCompanyId(value.getInttraCompanyId());
            return Result.success(participant);
        } catch (NetworkParticipantNotFoundException e) {
            return Result.failure("Cannot resolve rate owner by inttraCompanyId: " + value.getInttraCompanyId());
        }
    }
}
