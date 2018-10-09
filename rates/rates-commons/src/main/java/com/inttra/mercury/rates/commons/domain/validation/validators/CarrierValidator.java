package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class CarrierValidator implements Validator<Carrier, NetworkParticipant> {
    private final NetworkParticipantByScacClient networkParticipantByScacClient;

    @Inject
    public CarrierValidator(NetworkParticipantByScacClient networkParticipantByScacClient) {
        this.networkParticipantByScacClient = networkParticipantByScacClient;
    }

    @Override
    public Result<NetworkParticipant> validate(Carrier carrier) {
        if (carrier == null || isBlank(carrier.getScac())) {
            return Result.failure("Carrier SCAC cannot be blank");
        }
        try {
            NetworkParticipant networkParticipantByScac =
                    networkParticipantByScacClient.getNetworkParticipantByScac(carrier.getScac());
            return Result.success(networkParticipantByScac);
        } catch (NetworkParticipantNotFoundException e) {
            return Result.failure("Cannot resolve carrier by scac: " + carrier.getScac());
        }
    }
}
