package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
public class SupplyExternalDataValidator {
    public static final String CONNECTION_TYPE_CARRIER = "carrier";

    public static final String NOT_CONNECTED_CARRIER = "The carrier is connected to your company";
    public static final String NO_CARRIER = "The carrier does not exist";
    public static final String CONTRACT_NOT_FOUND = "Contract is not found";
    public static final String CONTRACT_NOT_FOR_CARRIER = "Contract does not reference the carrier";
    public static final String NO_GLOBAL_COMPANY = "Cannot find global parent company";
    public static final String NO_CARRIER_SERVICE = "Carrier service not found";
    public static final String CARRIER_SERVICE_NOT_OF_CARRIER = "Carrier Service does not belong to the Carrier";
    public static final String NO_PORT = "Port id = %d is not found";
    public static final String PORT_NOT_OF_CARRIER_SERVICE = "Port %d does not belong to carrier service";
    public static final String INVALID_INPUT = "Invalid validation input, supply details are null";
    public static final String CARRIER_SERVICE_NO_PORTS = "Invalid Carrier service: no ports in the service";

    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public SupplyExternalDataValidator(NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public void validate(MultiSupply multiSupply, MultiSupplyExternalData data) throws ValidationException {
        List<String> nullChecks = validateNulls(data, multiSupply);
        if (!nullChecks.isEmpty()) {
            throw new ValidationException(nullChecks);
        }

        final List<String> errors = new ArrayList<>();
        validateCarrier(data.getCarrier(), data.getGlobalParticipantId(), errors);
        validateContract(data.getContract(), data.getCarrier(), data.getGlobalParticipantId(), errors);
        validateCarrierService(multiSupply, data.getCarrierService(), data.getCarrier(), errors);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private List<String> validateNulls(MultiSupplyExternalData collectedData, MultiSupply multiSupply) {
        List<String> errors = new ArrayList<>();
        if (collectedData == null || multiSupply == null ||
                multiSupply.getDetails() == null || multiSupply.getSupplies() == null) {
            errors.add(INVALID_INPUT);
            return errors;
        }
        if (collectedData.getGlobalParticipantId() == null) {
            errors.add(NO_GLOBAL_COMPANY);
        }
        if (collectedData.getCarrier() == null) {
            errors.add(NO_CARRIER);
        }
        if (collectedData.getContract() == null) {
            errors.add(CONTRACT_NOT_FOUND);
        }
        final CarrierService carrierService = collectedData.getCarrierService();
        if (carrierService == null) {
            errors.add(NO_CARRIER_SERVICE);
        } else if (carrierService.getPorts() == null) {
            errors.add(CARRIER_SERVICE_NO_PORTS);
        }

        final List<Seaport> seaports = collectedData.getSeaports();
        if (SupplyBy.PORT.equals(multiSupply.getDetails().getSupplyBy()) && seaports != null) {
            Set<Integer> portLocationIds = seaports.stream().map(Seaport::getLocationId)
                    .collect(Collectors.toSet());
            List<RatedWeeklyQuantity> supplies = multiSupply.getSupplies();
            supplies.forEach(supply -> {
                if (!portLocationIds.contains(supply.getPortLocationId())) {
                    errors.add(String.format(NO_PORT, supply.getPortLocationId()));
                }
            });
        }
        return errors;
    }

    private void validateCarrierService(MultiSupply multiSupply, CarrierService carrierService, NetworkParticipant carrier, List<String> errors) {
        if (carrierService.getCarrierParticipantId() != carrier.getId()) {
            errors.add(CARRIER_SERVICE_NOT_OF_CARRIER);
        } else if (SupplyBy.PORT.equals(multiSupply.getDetails().getSupplyBy())) {
            validatePortsBelongToCarrierService(multiSupply.getSupplies(), carrierService.getPorts(), errors);
        }
    }

    private void validatePortsBelongToCarrierService(List<RatedWeeklyQuantity> supplies, List<CarrierServicePort> carrierServicePorts, List<String> errors) {
        Set<Integer> servicePortsLocationIds = carrierServicePorts.stream().map(CarrierServicePort::getLocationId)
                .collect(Collectors.toSet());
        for (RatedWeeklyQuantity each : supplies) {
            if (!servicePortsLocationIds.contains(each.getPortLocationId())) {
                errors.add(String.format(PORT_NOT_OF_CARRIER_SERVICE, each.getPortLocationId()));
            }
        }
    }

    private void validateContract(Contract contract, NetworkParticipant carrier, Integer globalParticipantId, List<String> errors) {
        if (contract.getGlobalParticipantId() != globalParticipantId)
            if (contract.getCarrierParticipantId() != carrier.getId()) {
                errors.add(CONTRACT_NOT_FOR_CARRIER);
            }
    }

    private void validateCarrier(NetworkParticipant carrier, Integer globalParticipantId, List<String> errors) {
        Map<Integer, Boolean> idToFlag = networkParticipantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId,
                CONNECTION_TYPE_CARRIER, ImmutableList.of(carrier.getId()));
        Boolean isValid = idToFlag.getOrDefault(carrier.getId(), false);
        if (!isValid) {
            errors.add(NOT_CONNECTED_CARRIER);
        }
    }
}
