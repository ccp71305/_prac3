package com.inttra.mercury.cam.excel.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.excel.ExcelConversionException;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTAINER_QUANTITY_INVALID;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.apache.commons.lang3.math.NumberUtils.isDigits;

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

    public MultiForecast convert(ForecastExcelRow forecastRow, User user) {
        Integer globalParticipantId = getGlobalParticipantId(user.getCompanyId());
        List<AllocationPreference> allocationPreferences = collectAllocationPreferences(forecastRow, globalParticipantId);
        List<WeeklyQuantity> weeklyQuantities = collectWeeklyQuantities(forecastRow);

        MultiForecast multiForecast = new MultiForecast();
        multiForecast.setForecasts(weeklyQuantities);

        ForecastDetails details = new ForecastDetails();
        details.setAllocationPreferences(allocationPreferences);
        details.setPortOfLoad(getSeaport(forecastRow.getPortOfLoad()).orElse(null));
        details.setPortOfDischarge(getSeaport(forecastRow.getPortOfDischarge()).orElse(null));
        details.setCustomerParticipantId(getCustomerParticipantId(globalParticipantId, forecastRow.getCustomerAlias()));
        details.setContainerType(forecastRow.getContainerType());
        details.setCustomerName(forecastRow.getCustomerName());
        details.setComments(forecastRow.getComments());

        multiForecast.setDetails(details);

        return multiForecast;
    }

    private Optional<Seaport> getSeaport(String portUnlocCode) {
        return geographyClient.getByUnlocCode(portUnlocCode)
                .map(location -> new Seaport(location.getLocationId()));
    }


    private List<WeeklyQuantity> collectWeeklyQuantities(ForecastExcelRow record) {
        return record.getWeekYearQuantity().entrySet().stream()
                .map(e -> {
                    String quantityStr = e.getValue();

                    if (!isDigits(quantityStr)) {
                        throw new ExcelConversionException(CONTAINER_QUANTITY_INVALID);
                    }

                    Integer yearAndWeek = Integer.valueOf(e.getKey());
                    Integer quantity = Integer.valueOf(e.getValue());

                    return new WeeklyQuantity(yearAndWeek, quantity);
                })
                .collect(toList());
    }

    private List<AllocationPreference> collectAllocationPreferences(ForecastExcelRow record, Integer globalParticipantId) {
        List<AllocationPreference> allocationPreferences = new ArrayList<>();

        String ap1RateType = record.getAp1RateType();

        if (isNotBlank(ap1RateType)) {
            allocationPreferences.add(toAllocationPreference(globalParticipantId,
                    ap1RateType,
                    record.getAp1ContractNumber(),
                    record.getAp1ContractEffectiveFrom(),
                    record.getAp1ContractEffectiveTo(),
                    record.getAp1CarrierScac(),
                    record.getAp1PreferredService()));
        }

        String ap2RateType = record.getAp2RateType();

        if (isNotBlank(ap2RateType)) {
            allocationPreferences.add(toAllocationPreference(globalParticipantId,
                    ap2RateType,
                    record.getAp2ContractNumber(),
                    record.getAp2ContractEffectiveFrom(),
                    record.getAp2ContractEffectiveTo(),
                    record.getAp2CarrierScac(),
                    record.getAp2PreferredService()));
        }

        String ap3RateType = record.getAp3RateType();

        if (isNotBlank(ap3RateType)) {
            allocationPreferences.add(toAllocationPreference(globalParticipantId,
                    ap3RateType,
                    record.getAp3ContractNumber(),
                    record.getAp3ContractEffectiveFrom(),
                    record.getAp3ContractEffectiveTo(),
                    record.getAp3CarrierScac(),
                    record.getAp3PreferredService()));
        }

        return allocationPreferences;
    }

    private CarrierService findService(Integer carrierId, String serviceName) {
        List<CarrierService> services = carrierServiceClient.findServicesBy(carrierId, null, null, null, serviceName);

        if (services.isEmpty()) {
            throw new ExcelConversionException(String.format("Can't find service: '%s' for carrierId=%s", serviceName, carrierId));
        }
        return services.get(0);
    }

    private AllocationPreference toAllocationPreference(Integer globalParticipantId, String rateType, String contractNumber, String contractEffectiveFrom, String contractEffectiveTo, String carrierScac, String serviceName) {
        RateType rate = RateType.valueOf(rateType);

        AllocationPreference allocationPreference = new AllocationPreference();
        allocationPreference.setRateType(rate);

        if (isNotBlank(contractNumber)) {
            LocalDate effectiveFrom = StringUtils.isNotEmpty(contractEffectiveFrom)? LocalDate.parse(contractEffectiveFrom, DATE_FORMATTER) :null;
            LocalDate effectiveTo   = StringUtils.isNotEmpty(contractEffectiveTo)  ? LocalDate.parse(contractEffectiveTo, DATE_FORMATTER)   :null;
            String contractId = Contract.constructPrimaryKey(globalParticipantId, contractNumber, effectiveFrom, effectiveTo);
            allocationPreference.setContractId(contractId);
            allocationPreference.setContractNumber(contractNumber);
        }

        if (isNotBlank(carrierScac)) {
            NetworkParticipant carrierParticipant = networkParticipantClient.findNetworkParticipantByScac(carrierScac)
                    .orElseThrow(() -> new ExcelConversionException("Unable to find carrier with SCAC: " + carrierScac));
            allocationPreference.setCarrierParticipantId(carrierParticipant.getId());
            allocationPreference.setCarrierName(carrierParticipant.getName());

            if (isNotBlank(serviceName)) {
                CarrierService service = findService(carrierParticipant.getId(), serviceName);
                allocationPreference.setServiceName(service.getName());
                allocationPreference.setServiceId(service.getId());
            }
        }

        return allocationPreference;
    }

    private Integer getCustomerParticipantId(Integer globalParticipantId, String customerAlias) {
        try {
            Optional<Alias> aliasOpt = networkParticipantClient.findAlias(customerAlias, globalParticipantId);
            return aliasOpt.map(Alias::getRefId)
                    .orElseThrow(() -> new ExcelConversionException("Unable to find customer for given alias: " + customerAlias));
        } catch (Exception e) {
            throw new ExcelConversionException("Unable to find customer for given alias: " + customerAlias);
        }
    }

    private Integer getGlobalParticipantId(Integer companyId) {
        try {
            return networkParticipantClient.getGlobalParticipantId(companyId);
        } catch (NetworkParticipantNotFoundException e) {
            throw new ExcelConversionException("Unable to find global network participant for user's companyId: " + companyId);
        }
    }
}
