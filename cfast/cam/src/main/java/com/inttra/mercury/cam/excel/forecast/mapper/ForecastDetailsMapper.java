package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.atlantida.helper.ErrorString;
import com.inttra.atlantida.helper.Result;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerByAliasLoader;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Carrier;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POD_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POL_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CONTAINER_TYPE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POD_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POL_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SAME_POL_AND_POD;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.FIELD_LENGTH_EXCEEDED;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
public class ForecastDetailsMapper implements ExcelRowMapper<ForecastDetails> {

    private final AllocationPreferenceListMapper allocationPreferenceListMapper;
    private final GeographyClient geographyClient;
    private final CustomerByAliasLoader customerByAliasLoader;
    private final PortValidator portValidator;
    private final CarrierMapper carrierMapper;

    @Inject
    public ForecastDetailsMapper(AllocationPreferenceListMapper allocationPreferenceListMapper,
                                 GeographyClient geographyClient,
                                 CustomerByAliasLoader customerByAliasLoader, PortValidator portValidator, CarrierMapper carrierMapper) {
        this.allocationPreferenceListMapper = allocationPreferenceListMapper;
        this.geographyClient = geographyClient;
        this.customerByAliasLoader = customerByAliasLoader;
        this.portValidator = portValidator;
        this.carrierMapper = carrierMapper;
    }

    @Override
    public Result<ForecastDetails> map(ExcelRow row, ExcelRow headers, TenantContext tenantContext) {
        Result<Customer> customerResult = getCustomerParticipantKey(row, tenantContext);
        Result<Seaport> portOfLoadResult = getPoL(row);
        Result<Seaport> portOfDischargeResult = getPoD(row);
        Result<List<AllocationPreference>> allocationPreferencesResult = allocationPreferenceListMapper.map(row, headers, tenantContext);
        Result<String> containerType = getContainerType(row);
        Result<List<Carrier>> excludedCarriers = getExcludedCarriers(row, tenantContext);

        Result<String> controlOffice = getLimitedFieldValue("Control Office",
                row.getColumnValue(ExcelColumn.CONTROL_OFFICE),
                ForecastDetails.CONTROL_OFFICE_MAX);

        Result<String> customerPriority = getLimitedFieldValue("Customer Priority",
                row.getColumnValue(ExcelColumn.CUSTOMER_PRIORITY),
                ForecastDetails.CUSTOMER_PRIORITY_MAX);

        Result<String> requiredTransitTime = getLimitedFieldValue("Required T/T",
                row.getColumnValue(ExcelColumn.REQUIRED_TRANSIT),
                ForecastDetails.REQUIRED_TRANSIT_MAX);

        Result<String> requiredFreeTime = getLimitedFieldValue("Required Free Time at Origin/Destination",
                row.getColumnValue(ExcelColumn.REQUIRED_FREE_TIME),
                ForecastDetails.REQUIRED_FREE_TIME_MAX);

        Result<String> requiredEmptyDropOff = getLimitedFieldValue("Required Empty Drop-off",
                row.getColumnValue(ExcelColumn.REQUIRED_EMPTY_DROP_OFF),
                ForecastDetails.REQUIRED_DROP_OFF_MAX);

        Result<String> sellingRate = getLimitedFieldValue("Selling Rate",
                row.getColumnValue(ExcelColumn.SELLING_RATE),
                ForecastDetails.SELLING_RATE_MAX);


        List<Result<?>> mappingResults = asList(customerResult, portOfLoadResult, portOfDischargeResult,
                allocationPreferencesResult, containerType,
                controlOffice, customerPriority, excludedCarriers,
                requiredTransitTime, requiredFreeTime,
                requiredEmptyDropOff, sellingRate);

        boolean failuresPresent = mappingResults.stream().anyMatch(Result::isFailure);

        if (failuresPresent) {
            return Result.failure(mappingResults.stream()
                    .flatMap(result -> result.getErrors().stream())
                    .collect(toList()));
        }

        ForecastDetails details = new ForecastDetails();
        details.setCustomerKey(customerResult.get().getCustomerKey());
        details.setCustomerAlias(customerResult.get().getAlias());
        details.setPortOfLoad(portOfLoadResult.get());
        details.setPortOfDischarge(portOfDischargeResult.get());
        details.setAllocationPreferences(allocationPreferencesResult.get());

        details.setContainerType(containerType.get());
        details.setCustomerName(row.getColumnValue(ExcelColumn.CUSTOMER_NAME));
        details.setComments(row.getColumnValue(ExcelColumn.COMMENTS));

        details.setControlOffice(controlOffice.get());
        details.setCustomerPriority(customerPriority.get());

        excludedCarriers.ifSuccess(details::setCarrierExclusion);
        details.setRequiredTransitTime(requiredTransitTime.get());
        details.setRequiredFreeTime(requiredFreeTime.get());
        details.setRequiredDropOff(requiredEmptyDropOff.get());
        details.setSellingRate(sellingRate.get());

        if (portOfDischargeResult.get().getLocationId() == portOfLoadResult.get().getLocationId()) {
            return Result.failure(wrap(SAME_POL_AND_POD));
        }

        return Result.success(details);
    }

    private Result<String> getLimitedFieldValue(String fieldName, String columnValue, int maxLength) {
        if (columnValue == null) {
            return Result.success();
        }
        if (columnValue.length() > maxLength) {
            return Result.failure(ErrorString.wrap(FIELD_LENGTH_EXCEEDED, fieldName, maxLength));
        } else {
            return Result.success(columnValue);
        }
    }

    private Result<Seaport> getPoL(ExcelRow row) {
        String unlocCode = row.getColumnValue(ExcelColumn.PORT_OF_LOAD);

        if (isBlank(unlocCode)) {
            return Result.failure(wrap(ErrorMessages.POL_IS_REQUIRED));
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(unlocCode);

        Result<Seaport> result;

        if (portLocation.isPresent()) {
            boolean seaPort = portValidator.isSeaPort(portLocation.get());
            if (!seaPort) {
                result = Result.failure(wrap(POL_IS_NOT_SEAPORT));
            } else {
                result = Result.success(new Seaport(portLocation.get().getLocationId()));
            }

        } else {
            result = Result.failure(wrap(CANT_FIND_POL_BY_UNLOCODE, unlocCode));
        }

        return result;
    }

    private Result<Seaport> getPoD(ExcelRow row) {
        String unlocCode = row.getColumnValue(ExcelColumn.PORT_OF_DISCHARGE);

        if (isBlank(unlocCode)) {
            return Result.failure(wrap(ErrorMessages.POD_IS_REQUIRED));
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(unlocCode);

        Result<Seaport> result;

        if (portLocation.isPresent()) {
            boolean seaPort = portValidator.isSeaPort(portLocation.get());
            if (!seaPort) {
                result = Result.failure(wrap(POD_IS_NOT_SEAPORT));
            } else {
                result = Result.success(new Seaport(portLocation.get().getLocationId()));
            }

        } else {
            result = Result.failure(wrap(CANT_FIND_POD_BY_UNLOCODE, unlocCode));
        }

        return result;
    }

    private Result<Customer> getCustomerParticipantKey(ExcelRow row, TenantContext tenantContext) {
        String customerAlias = row.getColumnValue(ExcelColumn.CUSTOMER_ALIAS);
        if (isBlank(customerAlias)) {
            return Result.failure(wrap(ErrorMessages.CUSTOMER_ALIAS_IS_REQUIRED));
        }

        try {
            Optional<Customer> customerOptional = customerByAliasLoader.getByAlias(tenantContext, customerAlias);
            if (customerOptional.isPresent()) {
                Customer customer = customerOptional.get();
                return Result.success(customer);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return Result.failure(wrap(CUSTOMER_ALIAS_IS_INVALID, customerAlias));
    }

    private Result<String> getContainerType(ExcelRow row) {
        String containerTypeRawStr = row.getColumnValue(ExcelColumn.CONTAINER_TYPE);
        try {
            return Result.success(ExcelDataParseUtil.parseContainerTypeCode(containerTypeRawStr));
        } catch (RuntimeException e) {
            return Result.failure(wrap(INVALID_CONTAINER_TYPE, containerTypeRawStr == null ? "" : containerTypeRawStr));
        }
    }

    private Result<List<Carrier>> getExcludedCarriers(ExcelRow row, TenantContext tenantContext) {
        String excludedCarrier = row.getColumnValue(ExcelColumn.CARRIER_EXCLUSION);
        Result<NetworkParticipant> carrierParticipant = carrierMapper.map(excludedCarrier, tenantContext);
        if (carrierParticipant.isFailure()) {
            return Result.failure(carrierParticipant.getErrors());
        } else if (carrierParticipant.isPresent()) {
            Carrier carrier = new Carrier(carrierParticipant.get().getId());
            ArrayList<Carrier> carriers = Lists.newArrayList(carrier);
            return Result.success(carriers);
        }
        return Result.success();
    }
}
