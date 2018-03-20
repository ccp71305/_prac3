package com.inttra.mercury.cam.forecast.service;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import com.inttra.mercury.cam.forecast.validator.PortValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.Collections.emptyList;


@Singleton
public class ForecastExternalDataValidator {

    static final String INVALID_POD = "Cannot find port of discharge for the given id";
    static final String INVALID_POL = "Cannot find port of load for the given id";
    static final String CUSTOMER_NOT_FOUND = "Provided customer does not exist";
    static final String POD_IS_NOT_WATERPORT = "locationId provided as port of discharge is not a water port";
    static final String POL_IS_NOT_WATERPORT = "locationId provided as port of load is not a water port";
    static final String CONTRACT_NOT_FOUND = "Contract with given id=%s does not exists";
    static final String NOT_CARRIER_CONTRACT = "Contract with id=%s does not belong to the carrier with id=%d";
    static final String CONTRACT_NOT_ACTIVE = "Contract with id=%s is not active";
    static final String SERVICE_DOESNT_BELONG_TO_CARRIER = "Service id=%d does not belong to carrier id=%d";
    static final String INVALID_CARRIER = "You do not do business with carrier with id=%d";
    static final String CARRIER_CANT_BE_NULL_FOR_NAC = "Carrier must be specified for NAC rate types";
    static final String ONLY_ONE_FAK_RATE_WO_CARRIER_ALLOWED = "Only one preference without predefined carrier allowed, while %d were added";
    static final String INVALID_CONTAINER_TYPE = "Container type %s does not exist";

    private final CarrierServiceServiceClient carrierServiceServiceClient;
    private final PortValidator portValidator;
    private final ContractValidator contractValidator;

    @Inject
    public ForecastExternalDataValidator(CarrierServiceServiceClient carrierServiceServiceClient,
                                         PortValidator portValidator,
                                         ContractValidator contractValidator) {
        this.carrierServiceServiceClient = carrierServiceServiceClient;
        this.portValidator = portValidator;
        this.contractValidator = contractValidator;
    }

    public void validate(final ForecastDetails forecastDetails,
                         final ForecastExternalData forecastExternalData) throws ValidationException {
        checkNotNull(forecastExternalData);
        final List<String> errors = new ArrayList<>();
        errors.addAll(validateCustomer(forecastExternalData));
        errors.addAll(validateWaterPorts(forecastExternalData));
        errors.addAll(validateAllocationPreferences(forecastDetails, forecastExternalData));
        errors.addAll(validateContainerType(forecastDetails, forecastExternalData));

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public void validateOnExpiration(List<AllocationPreference> allocationPreferences, Map<String, Contract> contracts) {
        List<String> errors = new ArrayList<>();

        allocationPreferences.forEach(allocationPreference -> {
            String contractId = allocationPreference.getContractId();
            if (contractId != null) {
                Contract contract = contracts.get(contractId);
                if (contract != null && contractValidator.hasExpired(contract)) {
                    errors.add(String.format(ErrorMessages.CONTRACT_EXPIRED, contractId));
                }
            }
        });

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private List<String> validateCustomer(final ForecastExternalData forecastExternalData) {
        final Customer customer = forecastExternalData.getCustomer();
        final List<String> errors = new ArrayList<>();
        if (customer == null) {
            errors.add(CUSTOMER_NOT_FOUND);
        }
        return errors;
    }

    private List<String> validateWaterPorts(final ForecastExternalData forecastExternalData) {
        final List<String> errors = new ArrayList<>();
        errors.addAll(validatePort(forecastExternalData.getPortOfLoad(), INVALID_POL, POL_IS_NOT_WATERPORT));
        errors.addAll(validatePort(forecastExternalData.getPortOfDischarge(), INVALID_POD, POD_IS_NOT_WATERPORT));
        return errors;
    }

    private List<String> validatePort(final Geography port,
                                      final String invalidPortMessage,
                                      final String notWaterPortMessage) {
        final List<String> errors = new ArrayList<>();
        if (port == null) {
            errors.add(invalidPortMessage);
        } else {
            if (!portValidator.isSeaPort(port)) {
                errors.add(notWaterPortMessage);
            }
        }
        return errors;
    }

    private List<String> validateAllocationPreferences(final ForecastDetails forecastDetails,
                                                       final ForecastExternalData forecastExternalData) {
        final List<String> errors = new ArrayList<>();
        final Map<String, Contract> contracts = forecastExternalData.getContracts();
        final Map<Integer, Boolean> carriersValidity = forecastExternalData.getCarriersValidity();

        forecastDetails.getAllocationPreferences().forEach(ap -> {
            errors.addAll(validateContract(ap, contracts));
            errors.addAll(validateCarrier(ap.getCarrierParticipantId(), ap.getRateType(), carriersValidity));
            errors.addAll(validateService(ap.getCarrierParticipantId(), ap.getServiceId()));
        });

        errors.addAll(validateAllocationPreferencesList(forecastDetails.getAllocationPreferences()));
        return errors;
    }

    private List<String> validateService(Integer carrierParticipantId, Integer serviceId) {
        final List<String> errors = new ArrayList<>();
        if (serviceId != null) {
            boolean serviceBelongsToCarrier = carrierServiceServiceClient.getServiceById(serviceId).isPresent();
            if (!serviceBelongsToCarrier) {
                errors.add(String.format(SERVICE_DOESNT_BELONG_TO_CARRIER, serviceId, carrierParticipantId));
            }
        }
        return errors;
    }

    private List<String> validateContract(final AllocationPreference allocationPreference,
                                          final Map<String, Contract> contracts) {
        final List<String> errors = new ArrayList<>();
        final String contractId = allocationPreference.getContractId();
        if (contractId != null) {
            final Integer contractCarrierId = allocationPreference.getCarrierParticipantId();
            final Contract contract = contracts.get(contractId);
            if (contract == null) {
                errors.add(String.format(CONTRACT_NOT_FOUND, contractId));
            } else {
                if (contractCarrierId != null && !contractCarrierId.equals(contract.getCarrierParticipantId())) {
                    errors.add(String.format(NOT_CARRIER_CONTRACT, contractId, contractCarrierId));
                }
            }
        }
        return errors;
    }

    private List<String> validateCarrier(final Integer carrierParticipantId,
                                         final RateType preferredRateType,
                                         final Map<Integer, Boolean> carriersValidity) {
        if (carrierParticipantId == null) {
            if (preferredRateType == RateType.NAC) {
                return ImmutableList.of(CARRIER_CANT_BE_NULL_FOR_NAC);
            }
        } else {
            if (carriersValidity == null || !carriersValidity.getOrDefault(carrierParticipantId, false)) {
                return ImmutableList.of(String.format(INVALID_CARRIER, carrierParticipantId));
            }
        }
        return emptyList();
    }

    private List<String> validateContainerType(final ForecastDetails forecastDetails,
                                               final ForecastExternalData forecastExternalData) {
        final List<String> errors = new ArrayList<>();
        if (forecastExternalData.getContainerType() == null) {
            errors.add(String.format(INVALID_CONTAINER_TYPE, forecastDetails.getContainerType()));
        }
        return errors;
    }

    private List<String> validateAllocationPreferencesList(List<AllocationPreference> allocationPreferences) {
        long lowPriorityPreferencesWithoutCarriers = countFAKpreferencesWithNoCarriers(allocationPreferences);

        if (lowPriorityPreferencesWithoutCarriers > 1) {
            return ImmutableList.of(String.format(ONLY_ONE_FAK_RATE_WO_CARRIER_ALLOWED, lowPriorityPreferencesWithoutCarriers));
        }
        return emptyList();
    }

    private long countFAKpreferencesWithNoCarriers(List<AllocationPreference> allocationPreferences) {
        return allocationPreferences.stream()
                .filter(p -> p.getRateType() == RateType.FAK && p.getCarrierParticipantId() == null)
                .count();
    }
}
