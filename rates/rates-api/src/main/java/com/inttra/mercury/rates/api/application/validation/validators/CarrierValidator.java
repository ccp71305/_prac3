package com.inttra.mercury.rates.api.application.validation.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.application.validation.Validator;
import com.inttra.mercury.rates.api.domain.model.Carrier;
import com.inttra.mercury.rates.api.infrastructure.NetworkParticipantClient;
import com.inttra.mercury.rates.api.infrastructure.external.NetworkParticipant;

import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class CarrierValidator implements Validator<Carrier, NetworkParticipant> {
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public CarrierValidator(NetworkParticipantClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    @Override
    public Result<NetworkParticipant> validate(Carrier carrier) {
        if (carrier == null || isBlank(carrier.getScac())) {
            return Result.failure("Carrier SCAC cannot be blank");
        }
        Optional<NetworkParticipant> networkParticipantByScac = networkParticipantClient.findNetworkParticipantByScac(carrier.getScac());
        return networkParticipantByScac.map(Result::success)
                .orElseGet(() -> Result.failure("Cannot resolve carrier by scac: " + carrier.getScac()));
    }
}
