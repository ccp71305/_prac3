package com.inttra.mercury.cam.excel.forecast.mapper;

import com.google.inject.Inject;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractByIdFinder;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.message.ErrorString;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.excel.ContractNumber;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.Result;
import com.inttra.mercury.cam.excel.forecast.ExcelColumn;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.validator.ContractValidator;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.core.service.message.ErrorString.wrap;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_EXPIRED;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_NUMBER_IS_INVALID;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.CONTRACT_WITHOUT_CARRIER;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.INVALID_RATE_TYPE_PREFERENCE;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SERVICE_DOESNT_BELONG_TO_CARRIER;
import static com.inttra.mercury.cam.core.validation.ErrorMessages.SERVICE_WITHOUT_CARRIER;
import static com.inttra.mercury.cam.excel.ExcelDataParseUtil.parseContract;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.CONTRACT_NUMBER_INVALID;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class AllocationPreferenceMapper {

    private final CarrierServiceServiceClient carrierServiceClient;
    private final CarrierMapper carrierMapper;
    private final ContractValidator contractValidator;
    private final ContractByIdFinder contractByIdFinder;

    @Inject
    public AllocationPreferenceMapper(final CarrierServiceServiceClient carrierServiceClient,
                                      final CarrierMapper carrierMapper,
                                      final ContractValidator contractValidator,
                                      final ContractByIdFinder contractByIdFinder) {
        this.carrierServiceClient = carrierServiceClient;
        this.carrierMapper = carrierMapper;
        this.contractValidator = contractValidator;
        this.contractByIdFinder = contractByIdFinder;
    }

    public Result<AllocationPreference> map(int preferenceIndex, ExcelRow valuesRow, TenantContext tenantContext) {
        int startColumnIndex = ExcelColumn.AP_START_COLUMN + ExcelColumn.AP_COLUMN_AMOUNT * preferenceIndex;
        String rateTypeStr = valuesRow.getColumnValue(startColumnIndex + ExcelColumn.AP_RATE_TYPE);
        String contractStr = valuesRow.getColumnValue(startColumnIndex + ExcelColumn.AP_CONTRACT);
        String serviceNameStr = valuesRow.getColumnValue(startColumnIndex + ExcelColumn.AP_PREFERRED_SERVICE);
        String carrierNameStr = valuesRow.getColumnValue(startColumnIndex + ExcelColumn.AP_CARRIER);

        Result<RateType> rateTypeResult = getRateType(rateTypeStr);

        if (rateTypeResult.isSuccess() && !rateTypeResult.isPresent()) {
            return Result.success();
        }

        Result<Void> contractCanOnlyExistWithCarrier = contractCanOnlyExistWithCarrier(contractStr, carrierNameStr);
        Result<Void> serviceCanOnlyExistWithCarrier = serviceCanOnlyExistWithCarrier(serviceNameStr, carrierNameStr);
        Result<ContractNumber> contractNumberResult = getContractNumber(contractStr, tenantContext);
        Result<NetworkParticipant> carrierParticipantResult = carrierMapper.map(carrierNameStr, tenantContext);
        Result<CarrierService> carrierServiceResult = carrierParticipantResult
                .map(participant -> getCarrierService(participant, serviceNameStr)).orElse(Result.success());

        List<Result<?>> mappingResults = asList(rateTypeResult, contractNumberResult, carrierParticipantResult,
                carrierServiceResult, serviceCanOnlyExistWithCarrier, contractCanOnlyExistWithCarrier);

        if (mappingResults.stream().anyMatch(Result::isFailure)) {
            List<ErrorString> errors = mappingResults.stream()
                    .flatMap(result -> result.getErrors().stream())
                    .collect(toList());
            return Result.failure(errors);
        }

        AllocationPreference allocationPreference = new AllocationPreference();

        contractNumberResult.ifSuccess(contract -> {
            allocationPreference.setContractId(generateContractId(contract, tenantContext));
            allocationPreference.setContractNumber(contract.getNumber());
        });

        allocationPreference.setRateType(rateTypeResult.get());
        allocationPreference.setCarrierParticipantId(carrierParticipantResult.map(NetworkParticipant::getId).orElse(null));
        allocationPreference.setCarrierName(carrierParticipantResult.map(NetworkParticipant::getName).orElse(null));
        allocationPreference.setServiceId(carrierServiceResult.map(CarrierService::getId).orElse(null));
        allocationPreference.setServiceName(carrierServiceResult.map(CarrierService::getName).orElse(null));

        return Result.success(allocationPreference);
    }

    private Result<Void> contractCanOnlyExistWithCarrier(String contract, String carrier) {
        return StringUtils.isBlank(contract) || StringUtils.isNotBlank(carrier)
                ? Result.success()
                : Result.failure(wrap(CONTRACT_WITHOUT_CARRIER));
    }

    private Result<Void> serviceCanOnlyExistWithCarrier(String service, String carrier) {
        return StringUtils.isBlank(service) || StringUtils.isNotBlank(carrier)
                ? Result.success()
                : Result.failure(wrap(SERVICE_WITHOUT_CARRIER));
    }

    private Result<RateType> getRateType(String rateTypeStr) {
        if (isBlank(rateTypeStr)) {
            return Result.success();
        }

        if (!RateType.FAK.name().equals(rateTypeStr) && !RateType.NAC.name().equals(rateTypeStr)) {
            return Result.failure(wrap(INVALID_RATE_TYPE_PREFERENCE, rateTypeStr));
        } else {
            return Result.success(RateType.valueOf(rateTypeStr));
        }
    }

    private Result<CarrierService> getCarrierService(NetworkParticipant carrierParticipant, String serviceStr) {
        if (StringUtils.isBlank(serviceStr)) {
            return Result.success();
        }
        List<CarrierService> services = carrierServiceClient.findServicesBy(carrierParticipant.getId(), null, null, null, serviceStr);

        if (services.isEmpty()) {
            return Result.failure(wrap(SERVICE_DOESNT_BELONG_TO_CARRIER, serviceStr, carrierParticipant.getScacCode()));
        }
        return Result.success(services.get(0));
    }

    private String generateContractId(ContractNumber contract, TenantContext tenantContext) {
        return Contract.constructPrimaryKey(tenantContext.getGlobalParticipantId(), contract.getNumber(), contract.getEffectiveFrom(), contract.getEffectiveUntil());
    }

    private Result<ContractNumber> getContractNumber(String contractStr, TenantContext tenantContext) {
        if (isBlank(contractStr)) {
            return Result.success();
        }

        ContractNumber contractNumber;
        try {
            contractNumber = parseContract(contractStr);
        } catch (RuntimeException e) {
            return Result.failure(wrap(CONTRACT_NUMBER_INVALID, contractStr));
        }

        Optional<Contract> contract = contractByIdFinder
                .getContractById(contractNumber.getNumber(), contractNumber.getEffectiveFrom(), contractNumber.getEffectiveUntil(), tenantContext.getCompanyId());

        boolean exists = contract.isPresent();
        boolean hasExpired = contract.map(contractValidator::hasExpired).orElse(false);

        List<ErrorString> errors = new ArrayList<>();

        if (!exists) {
            errors.add(wrap(CONTRACT_NUMBER_IS_INVALID, contractNumber.getNumber()));
        } else if (hasExpired) {
            errors.add(wrap(CONTRACT_EXPIRED, contractNumber.getNumber()));
        }

        if (errors.isEmpty()) {
            return Result.success(contractNumber);
        } else {
            return Result.failure(errors);
        }
    }
}
