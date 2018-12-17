package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.AllocationPreferenceValidator;

import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CARRIER_AND_CONTRACT_REQUIRED_FOR_NAC;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.NAC_AFTER_FAK_NOT_ALLOWED;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toSet;

public class AllocationPreferenceListMapper implements ExcelRowMapper<List<AllocationPreference>> {

    private final AllocationPreferenceValidator allocationPreferencesValidator;
    private final AllocationPreferenceMapper allocationPreferenceMapper;

    @Inject
    public AllocationPreferenceListMapper(final AllocationPreferenceValidator allocationPreferencesValidator,
                                          final AllocationPreferenceMapper allocationPreferenceMapper) {
        this.allocationPreferencesValidator = allocationPreferencesValidator;
        this.allocationPreferenceMapper = allocationPreferenceMapper;
    }

    @Override
    public Result<List<AllocationPreference>> map(ExcelRow row, ExcelRow headers, TenantContext tenantContext) {
        Result<AllocationPreference> preference1Result = allocationPreferenceMapper.map(0, row, tenantContext);
        Result<AllocationPreference> preference2Result = allocationPreferenceMapper.map(1, row, tenantContext);
        Result<AllocationPreference> preference3Result = allocationPreferenceMapper.map(2, row, tenantContext);

        List<Result<AllocationPreference>> mappingResults = asList(preference1Result, preference2Result, preference3Result);

        if (mappingResults.stream().anyMatch(Result::isFailure)) {
            return Result.failure(mappingResults.stream().flatMap(result -> result.getErrors().stream())
                    .collect(toSet()));
        }

        List<AllocationPreference> preferences = mappingResults.stream()
                .filter(Result::isPresent)
                .map(Result::get)
                .collect(toList());

        List<ErrorString> errors = validate(preferences);

        if (errors.isEmpty()) {
            return Result.success(preferences);
        }

        return Result.failure(errors);
    }

    private List<ErrorString> validate(List<AllocationPreference> preferences) {
        List<ErrorString> errors = new ArrayList<>();
        if (!allocationPreferencesValidator.isFAKWithoutCarrierTheLastOne(preferences)) {
            errors.add(wrap(NAC_AFTER_FAK_NOT_ALLOWED));
        }

        boolean validNACPreferences = preferences.stream()
                .filter(preference -> preference.getRateType() == RateType.NAC)
                .allMatch(allocationPreferencesValidator::hasCarrierAndContract);

        if (!validNACPreferences) {
            errors.add(wrap(CARRIER_AND_CONTRACT_REQUIRED_FOR_NAC));
        }

        return errors;
    }
}
