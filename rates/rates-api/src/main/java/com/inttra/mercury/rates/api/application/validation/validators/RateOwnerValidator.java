package com.inttra.mercury.rates.api.application.validation.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.application.validation.Validator;
import com.inttra.mercury.rates.api.domain.model.RateOwner;
import com.inttra.mercury.rates.api.infrastructure.NetworkParticipantClient;
import com.inttra.mercury.rates.api.infrastructure.external.NetworkParticipant;

import java.util.Optional;

@Singleton
public class RateOwnerValidator implements Validator<RateOwner, NetworkParticipant> {
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public RateOwnerValidator(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    @Override
    public Result<NetworkParticipant> validate(RateOwner value) {
        if (value == null || value.getInttraCompanyId() == null) {
            return Result.failure("Rate owner company id cannot be blank");
        }
        Optional<NetworkParticipant> participant = networkParticipantClient.getNetworkParticipantByInttraCompanyId(value.getInttraCompanyId());
        return participant.map(Result::success)
                .orElseGet(() -> Result.failure("Cannot resolve rate owner by inttraCompanyId: " + value.getInttraCompanyId()));
    }
}
