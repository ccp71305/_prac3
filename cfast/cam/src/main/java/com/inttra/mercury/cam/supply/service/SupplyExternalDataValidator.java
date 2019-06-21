package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Singleton;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.ConnectionType;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CARRIER_SERVICE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_PORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.PORT_NOT_IN_SERVICE;
import static java.util.Arrays.asList;

@Singleton
public class SupplyExternalDataValidator {
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final GeographyClient geographyClient;
    private final ContractValidator contractValidator;

    @Inject
    public SupplyExternalDataValidator(NetworkParticipantServiceClient networkParticipantServiceClient,
                                       ContractValidator contractValidator,
                                       GeographyClient geographyClient) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractValidator = contractValidator;
        this.geographyClient = geographyClient;
    }

    public void validate(MultiSupply multiSupply, MultiSupplyExternalData data) throws ValidationException {
        List<String> nullChecks = validateNoData(data, multiSupply);
        if (!nullChecks.isEmpty()) {
            throw new ValidationException(nullChecks);
        }

        Result<Void> carrierConnected = validateCarrier(data.getCarrier(), data.getGlobalParticipantId());
        Result<Void> contractValid = validateContract(data.getContract(), data.getCarrier());
        Result<Void> validateCarrierService = validateCarrierService(multiSupply,
                data.getCarrierService(),
                data.getCarrier(),
                data.getSeaports());
        Result<Void> validation = Result.collectErrors(asList(carrierConnected, contractValid, validateCarrierService));

        if (validation.isFailure()) {
            List<String> errors = validation.getErrors().stream()
                    .map(ErrorString::asString)
                    .distinct()
                    .collect(Collectors.toList());
            throw new ValidationException(errors);
        }
    }

    private List<String> validateNoData(MultiSupplyExternalData collectedData, MultiSupply multiSupply) {
        List<ErrorString> errors = new ArrayList<>();
        NetworkParticipant carrier = collectedData.getCarrier();
        if (carrier == null) {
            errors.add(wrap(ErrorMessages.CARRIER_INVALID));
        }

        if (collectedData.getContract() == null) {
            errors.add(wrap(ExcelErrorMessages.CONTRACT_NOT_FOUND));
        }

        final CarrierService carrierService = collectedData.getCarrierService();

        if (carrier != null) {
            if (carrierService == null) {
                errors.add(wrap(INVALID_CARRIER_SERVICE, carrier.getScacCode()));
            } else if (carrierService.getPorts() == null) {
                errors.add(wrap(INVALID_CARRIER_SERVICE, carrier.getScacCode()));
            }
        }

        final List<Seaport> seaports = collectedData.getSeaports();
        if (SupplyBy.PORT.equals(multiSupply.getDetails().getSupplyBy())) {
            validatePorts(multiSupply.getSupplies(), seaports)
                    .ifFailure(errors::addAll);
        }
        return errors.stream()
                .map(ErrorString::asString)
                .collect(Collectors.toList());
    }

    private Result<Void> validatePorts(List<RatedWeeklyQuantity> supplies, List<Seaport> seaports) {
        Set<Integer> portLocationIds = seaports.stream()
                .map(Seaport::getLocationId)
                .collect(Collectors.toSet());
        List<Result<?>> collect = supplies.stream().map(supply -> {
            if (!portLocationIds.contains(supply.getPortLocationId())) {
                return Result.failure(wrap(INVALID_PORT));
            }
            return Result.success();
        }).collect(Collectors.toList());
        return Result.collectErrors(collect);
    }

    private Result<Void> validateCarrierService(MultiSupply multiSupply, CarrierService carrierService,
                                                NetworkParticipant carrier, List<Seaport> seaports) {
        if (!Objects.equals(carrierService.getCarrierParticipantId(), carrier.getId())) {
            return Result.failure(wrap(ErrorMessages.SERVICE_DOESNT_BELONG_TO_CARRIER,
                    carrierService.getName(), carrier.getScacCode()));
        } else if (SupplyBy.PORT.equals(multiSupply.getDetails().getSupplyBy())) {
            return validatePortsBelongToCarrierService(multiSupply.getSupplies(), carrierService, seaports);
        }
        return Result.success();
    }

    private Result<Void> validatePortsBelongToCarrierService(List<RatedWeeklyQuantity> supplies,
                                                             CarrierService carrierService,
                                                             List<Seaport> seaports) {
        final Set<Integer> servicePortsLocationIds = carrierService.getPorts().stream()
                .map(CarrierServicePort::getLocationId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        final List<Result<?>> collect = supplies.stream().map(supply -> {
            final Set<Integer> allPortIdsForLocation = getEquivalentPortsForSupply(supply);

            final Optional<Seaport> seaportOptional = seaports.stream()
                    .filter(seaport -> allPortIdsForLocation.contains(seaport.getLocationId()))
                    .findAny();

            if (Collections.disjoint(servicePortsLocationIds, allPortIdsForLocation) && seaportOptional.isPresent()) {
                return Result.failure(wrap(PORT_NOT_IN_SERVICE, seaportOptional.get().getUnlocCode(), carrierService.getName()));
            }

            return Result.success();
        }).collect(Collectors.toList());
        return Result.collectErrors(collect);
    }

    private Set<Integer> getEquivalentPortsForSupply(final RatedWeeklyQuantity supply) {
        if (supply == null) {
            return Collections.emptySet();
        }

        final Integer portLocationId = supply.getPortLocationId();

        return ImmutableSet.<Integer>builder()
            .add(portLocationId)
            .addAll(getAliasesForLocationId(portLocationId))
            .build();
    }

    private Set<Integer> getAliasesForLocationId(final Integer portLocationId) {
        if (portLocationId == null) {
            return Collections.emptySet();
        }

        final Optional<Geography> geographyById = geographyClient.getGeographyById(portLocationId);
        return geographyById
                .map(geography -> geography.getPortsOfEquivalence().stream()
                    .map(Geography::getLocationId)
                    .collect(Collectors.toSet()))
                .orElse(Collections.emptySet());
    }

    private Result<Void> validateContract(Contract contract, NetworkParticipant carrier) {
        if (!Objects.equals(contract.getCarrierParticipantId(), carrier.getId())) {
            return Result.failure(wrap(ErrorMessages.CONTRACT_NUMBER_IS_INVALID, contract.getContractNumber()));
        } else if (contractValidator.hasExpired(contract)) {
            return Result.failure(wrap(ErrorMessages.CONTRACT_EXPIRED, contract.getContractNumber()));
        }
        return Result.success();
    }

    private Result<Void> validateCarrier(NetworkParticipant carrier, Integer globalParticipantId) {
        Map<Integer, Boolean> idToFlag = networkParticipantServiceClient.verifyConnectionBetweenParticipants(globalParticipantId,
                ConnectionType.CARRIER.getType(), ImmutableList.of(carrier.getId()));
        Boolean isValid = idToFlag.getOrDefault(carrier.getId(), false);
        if (!isValid) {
            return Result.failure(wrap(ErrorMessages.CARRIER_UNCONFIGURED, carrier.getScacCode()));
        }
        return Result.success();
    }
}
