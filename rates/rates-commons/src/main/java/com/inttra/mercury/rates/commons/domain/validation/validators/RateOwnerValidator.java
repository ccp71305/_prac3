package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;

import java.util.Optional;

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
            return Result.failure("Rate owner company id cannot be blank");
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
