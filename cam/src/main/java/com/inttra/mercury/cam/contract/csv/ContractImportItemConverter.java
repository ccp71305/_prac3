package com.inttra.mercury.cam.contract.csv;

import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import com.inttra.mercury.cam.contract.csv.model.ContractImportItem;
import com.inttra.mercury.cam.contract.csv.model.ContractImportValidationError;
import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Class is responsible for initial conversion and basic validation of csv record.
 * Single instance used for converting all records of single import.
 */
public class ContractImportItemConverter implements Function<ContractCsvRecord, ContractImportItem> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d/M/yyyy");
    public static final Pattern CONTRACT_NUMBER_REGEX = Pattern.compile("[a-zA-Z0-9_. -]{1,35}");

    static final String CANNOT_PARSE_START_DATE = "Cannot parse start date, dd/MM/YYYY format is required";
    static final String CANNOT_PARSE_EXPIRATION_DATE = "Cannot parse expiration date, dd/MM/YYYY format is required";
    static final String CANNOT_PARSE_RATE_TYPE = "Cannot parse rate type (possible values: FAK, NAC)";
    static final String CANNOT_PARSE_MQC = "Cannot parse MQC";
    static final String CANNOT_RESOLVE_ALIAS = "Cannot resolve connected participant by alias";
    static final String CONTRACT_NUMBER_BLANK = "Contract number cannot be blank";
    static final String CANNOT_FIND_CARRIER = "Cannot find carrier by SCAC connected to company";
    static final String CARRIER_SCAC_BLANK = "Carrier SCAC cannot be blank";
    public static final String CONTRACT_NUMBER_WRONG_FORMAT = "Contract number is of wrong format";

    private final CustomerService customerService;
    private final Integer globalParticipantId;
    private final Map<String, NetworkParticipant> scacToParticipantId;

    public ContractImportItemConverter(CustomerService customerService, Integer globalParticipantId, Map<String, NetworkParticipant> scacToParticipantId) {
        this.globalParticipantId = globalParticipantId;
        this.scacToParticipantId = scacToParticipantId;
        this.customerService = customerService;
    }

    @Override
    public ContractImportItem apply(ContractCsvRecord contractCsvRecord) {
        final List<ContractImportValidationError> validationErrors = new ArrayList<>();

        Contract contract = new Contract();
        contract.setGlobalParticipantId(globalParticipantId);

        parseLocalDate(contractCsvRecord.getStartDate(), ContractCsvRecord.START_DATE, CANNOT_PARSE_START_DATE, validationErrors)
                .ifPresent(contract::setEffectiveFrom);

        parseLocalDate(contractCsvRecord.getExpirationDate(), ContractCsvRecord.EXPIRATION_DATE, CANNOT_PARSE_EXPIRATION_DATE, validationErrors)
                .ifPresent(contract::setEffectiveUntil);

        setCarrierByScac(contractCsvRecord.getCarrierScac(), contract, validationErrors);
        setContractNumber(contractCsvRecord.getContractNumber(), contract, validationErrors);
        contract.setComments(contractCsvRecord.getComment());
        contract.setUniqueId(contract.constructPrimaryKey());

        contract.setCommitments(getCommitments(contractCsvRecord, validationErrors));

        return new ContractImportItem(contractCsvRecord, validationErrors, contract);
    }

    private List<Commitment> getCommitments(ContractCsvRecord contractCsvRecord, List<ContractImportValidationError> validationErrors) {
        Commitment commitment = new Commitment();
        setRateType(contractCsvRecord.getRateType(), commitment, validationErrors);
        setMqc(contractCsvRecord.getMqc(), commitment, validationErrors);
        if (commitment.getRateType() == RateType.NAC) {
            setAccountByAlias(commitment, contractCsvRecord.getAccountAlias(), validationErrors);
        }

        final List<Commitment> commitments = new ArrayList<>();
        commitments.add(commitment);
        return commitments;
    }

    private void setMqc(String mqc, Commitment commitment, List<ContractImportValidationError> validationErrors) {
        try {
            commitment.setMqcsInTEUs(Integer.parseInt(mqc));
        } catch (Exception e) {
            validationErrors.add(new ContractImportValidationError(ContractCsvRecord.MQC, CANNOT_PARSE_MQC));
        }
    }

    private void setRateType(String rateType, Commitment commitment, List<ContractImportValidationError> validationErrors) {
        try {
            commitment.setRateType(RateType.valueOf(rateType));
        } catch (Exception e) {
            validationErrors.add(new ContractImportValidationError(ContractCsvRecord.RATE_TYPE, CANNOT_PARSE_RATE_TYPE));
        }
    }

    private Optional<LocalDate> parseLocalDate(String dateValue, String columnName, String errorMessage, List<ContractImportValidationError> validationErrors) {
        if (StringUtils.isBlank(dateValue)) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(dateValue, DATE_FORMATTER));
        } catch (Exception e) {
            validationErrors.add(new ContractImportValidationError(columnName, errorMessage));
            return Optional.empty();
        }
    }

    private void setAccountByAlias(Commitment commitment, String accountAlias, List<ContractImportValidationError> validationErrors) {
        if (StringUtils.isNotBlank(accountAlias)) {
            final Optional<Customer> accountOptional = customerService.getByAlias(globalParticipantId, accountAlias);
            if (accountOptional.isPresent()) {
                Customer customer = accountOptional.get();
                commitment.setAccountKey(customer.getCustomerKey());
                commitment.setAccountName(customer.getName());
            } else {
                validationErrors.add(new ContractImportValidationError(ContractCsvRecord.ACCOUNT_ALIAS, CANNOT_RESOLVE_ALIAS));
            }
        }
    }

    private void setContractNumber(String contractNumber, Contract contract, List<ContractImportValidationError> validationErrors) {
        if (StringUtils.isNotBlank(contractNumber)) {
            if (!CONTRACT_NUMBER_REGEX.matcher(contractNumber).matches()) {
                validationErrors.add(new ContractImportValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_WRONG_FORMAT));
            } else {
                contract.setContractNumber(contractNumber);
            }
        } else {
            validationErrors.add(new ContractImportValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_BLANK));
        }
    }

    private void setCarrierByScac(String carrierScac, Contract contract, List<ContractImportValidationError> validationErrors) {
        if (StringUtils.isNotBlank(carrierScac)) {
            NetworkParticipant carrier = scacToParticipantId.get(carrierScac);
            if (carrier != null) {
                contract.setCarrierParticipantId(carrier.getId());
                contract.setCarrierName(carrier.getName());
            } else {
                validationErrors.add(new ContractImportValidationError(ContractCsvRecord.CARRIER_SCAC, CANNOT_FIND_CARRIER));
            }
        } else {
            validationErrors.add(new ContractImportValidationError(ContractCsvRecord.CARRIER_SCAC, CARRIER_SCAC_BLANK));
        }
    }
}
