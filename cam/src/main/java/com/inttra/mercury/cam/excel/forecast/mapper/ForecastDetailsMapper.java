package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.validator.PortValidator;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POD_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CANT_FIND_POL_BY_UNLOCODE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CUSTOMER_ALIAS_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_CONTAINER_TYPE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POD_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.POL_IS_NOT_SEAPORT;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SAME_POL_AND_POD;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
public class ForecastDetailsMapper implements ExcelRowMapper<ForecastDetails> {

    private final AllocationPreferenceListMapper allocationPreferenceListMapper;
    private final GeographyClient geographyClient;
    private final NetworkParticipantServiceClient networkParticipantClient;
    private final PortValidator portValidator;

    @Inject
    public ForecastDetailsMapper(AllocationPreferenceListMapper allocationPreferenceListMapper,
                                 GeographyClient geographyClient,
                                 NetworkParticipantServiceClient networkParticipantClient,
                                 PortValidator portValidator) {
        this.allocationPreferenceListMapper = allocationPreferenceListMapper;
        this.geographyClient = geographyClient;
        this.networkParticipantClient = networkParticipantClient;
        this.portValidator = portValidator;
    }

    @Override
    public Result<ForecastDetails> map(ExcelRow row, ExcelRow headers, User user) {
        Result<Integer> customerParticipantIdResult = getCustomerParticipantId(row, user);
        Result<Seaport> portOfLoadResult = getPoL(row);
        Result<Seaport> portOfDischargeResult = getPoD(row);
        Result<List<AllocationPreference>> allocationPreferencesResult = allocationPreferenceListMapper.map(row, headers, user);
        Result<String> containerType = getContainerType(row);

        List<Result<?>> mappingResults = asList(customerParticipantIdResult, portOfLoadResult, portOfDischargeResult, allocationPreferencesResult, containerType);

        boolean failuresPresent = mappingResults.stream().anyMatch(Result::isFailure);

        if (failuresPresent) {
            return Result.failure(mappingResults.stream()
                    .flatMap(result -> result.getErrors().stream())
                    .collect(toList()));
        }

        ForecastDetails details = new ForecastDetails();
        details.setCustomerParticipantId(customerParticipantIdResult.get());
        details.setPortOfLoad(portOfLoadResult.get());
        details.setPortOfDischarge(portOfDischargeResult.get());
        details.setAllocationPreferences(allocationPreferencesResult.get());

        details.setContainerType(containerType.get());
        details.setCustomerName(row.getColumnValue(ExcelColumn.CUSTOMER_NAME));
        details.setComments(row.getColumnValue(ExcelColumn.COMMENTS));

        if (portOfDischargeResult.get().getLocationId() == portOfLoadResult.get().getLocationId()) {
            return Result.failure(SAME_POL_AND_POD);
        }

        return Result.success(details);
    }

    private Result<Seaport> getPoL(ExcelRow row) {
        String unlocCode = row.getColumnValue(ExcelColumn.PORT_OF_LOAD);

        if (isBlank(unlocCode)) {
            return Result.failure(ErrorMessages.POL_IS_REQUIRED);
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(unlocCode);

        Result<Seaport> result;

        if (portLocation.isPresent()) {
            boolean seaPort = portValidator.isSeaPort(portLocation.get());
            if (!seaPort) {
                result = Result.failure(POL_IS_NOT_SEAPORT);
            } else {
                result = Result.success(new Seaport(portLocation.get().getLocationId()));
            }

        } else {
            result = Result.failure(String.format(CANT_FIND_POL_BY_UNLOCODE, unlocCode));
        }

        return result;
    }

    private Result<Seaport> getPoD(ExcelRow row) {
        String unlocCode = row.getColumnValue(ExcelColumn.PORT_OF_DISCHARGE);

        if (isBlank(unlocCode)) {
            return Result.failure(ErrorMessages.POD_IS_REQUIRED);
        }

        Optional<Geography> portLocation = geographyClient.getByUnlocCode(unlocCode);

        Result<Seaport> result;

        if (portLocation.isPresent()) {
            boolean seaPort = portValidator.isSeaPort(portLocation.get());
            if (!seaPort) {
                result = Result.failure(POD_IS_NOT_SEAPORT);
            } else {
                result = Result.success(new Seaport(portLocation.get().getLocationId()));
            }

        } else {
            result = Result.failure(String.format(CANT_FIND_POD_BY_UNLOCODE, unlocCode));
        }

        return result;
    }

    private Result<Integer> getCustomerParticipantId(ExcelRow row, User user) {
        String customerAlias = row.getColumnValue(ExcelColumn.CUSTOMER_ALIAS);
        if (isBlank(customerAlias)) {
            return Result.failure(ErrorMessages.CUSTOMER_ALIAS_IS_REQUIRED);
        }

        Optional<Integer> customerParticipantId = Optional.empty();
        try {
            Integer globalParticipantId = networkParticipantClient.getGlobalParticipantId(user.getCompanyId());
            Optional<Alias> aliasOpt = networkParticipantClient.findAlias(customerAlias, globalParticipantId);
            customerParticipantId = aliasOpt.flatMap(alias -> Optional.of(alias.getRefId()));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return customerParticipantId.map(Result::success)
                .orElseGet(() -> Result.failure(String.format(CUSTOMER_ALIAS_IS_INVALID, customerAlias)));
    }

    private Result<String> getContainerType(ExcelRow row) {
        try {
            String containerTypeRawStr = row.getColumnValue(ExcelColumn.CONTAINER_TYPE);
            return Result.success(ExcelDataParseUtil.parseContainerTypeCode(containerTypeRawStr));
        } catch (RuntimeException e) {
            return Result.failure(INVALID_CONTAINER_TYPE);
        }
    }
}
