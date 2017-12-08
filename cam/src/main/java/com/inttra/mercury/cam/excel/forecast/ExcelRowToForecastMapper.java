package com.inttra.mercury.cam.excel.forecast;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POD_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POL_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_RATE_TYPE_PREFERENCE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NO_CONTAINERS_SCHEDULED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SERVICE_DOESNT_BELONG_TO_CARRIER;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.apache.commons.lang3.math.NumberUtils.isDigits;

@Slf4j
@Singleton
public class ExcelRowToForecastMapper {

    private static final DateTimeFormatter DATE_FORMATTER = new DateTimeFormatterBuilder().parseCaseInsensitive()
            .appendPattern("dd-MMM-yyyy")
            .toFormatter();

    private GeographyClient geographyClient;
    private NetworkParticipantServiceClient networkParticipantClient;
    private CarrierServiceServiceClient carrierServiceClient;

    @Inject
    public ExcelRowToForecastMapper(GeographyClient geographyClient,
                                    NetworkParticipantServiceClient networkParticipantClient,
                                    CarrierServiceServiceClient carrierServiceClient) {
        this.geographyClient = geographyClient;
        this.networkParticipantClient = networkParticipantClient;
        this.carrierServiceClient = carrierServiceClient;
    }

    public Result<MultiForecast> convert(ForecastExcelRow forecastRow, Integer globalParticipantId) {
        Result<List<AllocationPreference>> allocationPreferencesResult = collectAllocationPreferences(forecastRow, globalParticipantId);
        Result<List<WeeklyQuantity>> weeklyQuantitiesResult = collectWeeklyQuantities(forecastRow);
        Result<Integer> customerParticipantIdResult = getCustomerParticipantId(globalParticipantId, forecastRow.getCustomerAlias());
        Result<Seaport> portOfLoadResult = getPoL(forecastRow.getPortOfLoad());
        Result<Seaport> portOfDischarge = getPoD(forecastRow.getPortOfDischarge());

        MultiForecast multiForecast = new MultiForecast();
        weeklyQuantitiesResult.ifPresent(multiForecast::setForecasts);

        ForecastDetails details = new ForecastDetails();
        customerParticipantIdResult.ifPresent(details::setCustomerParticipantId);
        allocationPreferencesResult.ifPresent(details::setAllocationPreferences);
        portOfLoadResult.ifPresent(details::setPortOfLoad);
        portOfDischarge.ifPresent(details::setPortOfDischarge);

        details.setContainerType(forecastRow.getContainerType());
        details.setCustomerName(forecastRow.getCustomerName());
        details.setComments(forecastRow.getComments());

        multiForecast.setDetails(details);

        List<String> errors = ImmutableList.<String>builder()
                .addAll(allocationPreferencesResult.getErrors())
                .addAll(weeklyQuantitiesResult.getErrors())
                .addAll(customerParticipantIdResult.getErrors())
                .addAll(portOfLoadResult.getErrors())
                .addAll(portOfDischarge.getErrors())
                .build();

        if (errors.isEmpty()) {
            return Result.of(multiForecast);
        }

        return Result.errors(errors);
    }

    private Result<Seaport> getPoL(String portUnlocCode) {
        if (isBlank(portUnlocCode)) {
            return Result.errors(ErrorMessages.POL_IS_REQUIRED);
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(portUnlocCode);

        return portLocation.map(geography -> Result.of(new Seaport(geography.getLocationId())))
                .orElseGet(() -> Result.errors(String.format(CANT_FIND_POL_BY_UNLOCODE, portUnlocCode)));
    }

    private Result<Seaport> getPoD(String portUnlocCode) {
        if (isBlank(portUnlocCode)) {
            return Result.errors(ErrorMessages.POD_IS_REQUIRED);
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(portUnlocCode);

        return portLocation.map(geography -> Result.of(new Seaport(geography.getLocationId())))
                .orElseGet(() -> Result.errors(String.format(CANT_FIND_POD_BY_UNLOCODE, portUnlocCode)));
    }

    private Result<List<WeeklyQuantity>> collectWeeklyQuantities(ForecastExcelRow record) {
        List<String> errors = new ArrayList<>();
        Map<String, String> weekYearQuantity = record.getWeekYearQuantity();

        if (weekYearQuantity.isEmpty()) {
            return Result.errors(NO_CONTAINERS_SCHEDULED);
        }

        List<WeeklyQuantity> weeklyQuantities = weekYearQuantity.entrySet().stream()
                .map(e -> {
                    String quantityStr = e.getValue();
                    int quantity = -1;
                    if (!isDigits(quantityStr)) {
                        errors.add(CONTAINER_QUANTITY_INVALID);
                    } else {
                        quantity = Integer.valueOf(e.getValue());
                    }

                    Integer yearAndWeek = Integer.valueOf(e.getKey());

                    return new WeeklyQuantity(yearAndWeek, quantity);
                })
                .collect(toList());

        if (errors.isEmpty()) {
            return Result.of(weeklyQuantities);
        }

        return Result.errors(ImmutableList.copyOf(errors));
    }

    private Result<List<AllocationPreference>> collectAllocationPreferences(ForecastExcelRow record, Integer globalParticipantId) {

        List<String> errors = new ArrayList<>();

        List<AllocationPreference> allocationPreferences = new ArrayList<>();

        for (ForecastExcelRow.AllocationPreference preference : record.getAllocationPreferences()) {
            if (isNotBlank(preference.getRateType())) {
                Result<AllocationPreference> allocationPreferenceResult = toAllocationPreference(globalParticipantId,
                        preference.getRateType(),
                        preference.getContractNumber(),
                        preference.getContractEffectiveFrom(),
                        preference.getContractEffectiveTo(),
                        preference.getCarrierScac(),
                        preference.getPreferredService());

                allocationPreferenceResult.ifPresent(allocationPreferences::add);
                errors.addAll(allocationPreferenceResult.getErrors());
            }
        }

        if (errors.isEmpty()) {
            return Result.of(allocationPreferences);
        }
        return Result.errors(errors);
    }

    private Result<CarrierService> findService(NetworkParticipant carrierParticipant, String serviceName) {
        List<CarrierService> services = carrierServiceClient.findServicesBy(carrierParticipant.getId(), null, null, null, serviceName);

        if (services.isEmpty()) {
            return Result.errors(String.format(SERVICE_DOESNT_BELONG_TO_CARRIER, serviceName, carrierParticipant.getScacCode()));
        }
        return Result.of(services.get(0));
    }

    private Result<AllocationPreference> toAllocationPreference(Integer globalParticipantId, String rateType, String contractNumber, String contractEffectiveFrom, String contractEffectiveTo, String carrierScac, String serviceName) {
        List<String> errors = new ArrayList<>();

        RateType rate = null;
        if (!RateType.FAK.name().equals(rateType) && !RateType.NAC.name().equals(rateType)) {
            errors.add(String.format(INVALID_RATE_TYPE_PREFERENCE, rateType));
        } else {
            rate = RateType.valueOf(rateType);
        }

        AllocationPreference allocationPreference = new AllocationPreference();
        allocationPreference.setRateType(rate);

        if (isNotBlank(contractNumber)) {
            LocalDate effectiveFrom = StringUtils.isNotEmpty(contractEffectiveFrom) ? LocalDate.parse(contractEffectiveFrom, DATE_FORMATTER) : null;
            LocalDate effectiveTo = StringUtils.isNotEmpty(contractEffectiveTo) ? LocalDate.parse(contractEffectiveTo, DATE_FORMATTER) : null;
            String contractId = Contract.constructPrimaryKey(globalParticipantId, contractNumber, effectiveFrom, effectiveTo);
            allocationPreference.setContractId(contractId);
            allocationPreference.setContractNumber(contractNumber);
        }

        if (isNotBlank(carrierScac)) {
            Optional<NetworkParticipant> carrierParticipantOptional = networkParticipantClient.findNetworkParticipantByScac(carrierScac);
            if (carrierParticipantOptional.isPresent()) {
                NetworkParticipant carrierParticipant = carrierParticipantOptional.get();
                allocationPreference.setCarrierParticipantId(carrierParticipant.getId());
                allocationPreference.setCarrierName(carrierParticipant.getName());

                if (isNotBlank(serviceName)) {
                    Result<CarrierService> serviceResult = findService(carrierParticipant, serviceName);

                    serviceResult.ifPresent(service -> {
                        allocationPreference.setServiceName(service.getName());
                        allocationPreference.setServiceId(service.getId());
                    });

                    errors.addAll(serviceResult.getErrors());
                }
            } else {
                errors.add(String.format(ErrorMessages.CARRIER_SCAC_IS_INVALID, carrierScac));
            }
        }

        if (errors.isEmpty()) {
            return Result.of(allocationPreference);
        } else {
            return Result.errors(errors);
        }
    }

    private Result<Integer> getCustomerParticipantId(Integer globalParticipantId, String customerAlias) {
        if (isBlank(customerAlias)) {
            return Result.errors(ErrorMessages.CUSTOMER_ALIAS_IS_REQUIRED);
        }

        Optional<Integer> customerParticipantId = Optional.empty();
        try {
            Optional<Alias> aliasOpt = networkParticipantClient.findAlias(customerAlias, globalParticipantId);
            customerParticipantId = aliasOpt.flatMap(alias -> Optional.of(alias.getRefId()));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return customerParticipantId.map(Result::of)
                .orElseGet(() -> Result.errors(String.format(CUSTOMER_ALIAS_IS_INVALID, customerAlias)));
    }

}
