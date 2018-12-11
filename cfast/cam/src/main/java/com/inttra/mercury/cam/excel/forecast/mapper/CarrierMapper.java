package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.validator.PartnershipValidator;

import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_SCAC_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_UNCONFIGURED;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class CarrierMapper {

    private final NetworkParticipantServiceClient networkParticipantClient;
    private final PartnershipValidator partnershipValidator;

    @Inject
    public CarrierMapper(NetworkParticipantServiceClient networkParticipantClient,
                         PartnershipValidator partnershipValidator) {
        this.networkParticipantClient = networkParticipantClient;
        this.partnershipValidator = partnershipValidator;
    }

    public Result<NetworkParticipant> map(String carrierStr, TenantContext tenantContext) {
        if (isBlank(carrierStr)) {
            return Result.success();
        }

        Optional<NetworkParticipant> carrierParticipantOptional;
        try {
            String scac = ExcelDataParseUtil.parseCarrierScac(carrierStr);
            carrierParticipantOptional = networkParticipantClient.findNetworkParticipantByScac(scac);

            if (!carrierParticipantOptional.isPresent()) {
                return Result.failure(wrap(CARRIER_SCAC_IS_INVALID, scac));
            }

        } catch (RuntimeException e) {
            return Result.failure(wrap(CARRIER_SCAC_IS_INVALID, carrierStr));
        }

        Integer globalParticipantId = networkParticipantClient.getGlobalParticipantId(tenantContext.getCompanyId());

        return carrierParticipantOptional
                .map(carrier -> validateConnection(globalParticipantId, carrier))
                .orElseGet(() -> Result.failure(wrap(CARRIER_SCAC_IS_INVALID, carrierStr)));
    }

    private Result<NetworkParticipant> validateConnection(Integer globalParticipantId, NetworkParticipant carrier) {
        Result<NetworkParticipant> result;
        if (partnershipValidator.hasCarrierPartnership(globalParticipantId, carrier.getId())) {
            result = Result.success(carrier);
        } else {
            result = Result.failure(wrap(CARRIER_UNCONFIGURED, carrier.getScacCode()));
        }

        return result;
    }
}
