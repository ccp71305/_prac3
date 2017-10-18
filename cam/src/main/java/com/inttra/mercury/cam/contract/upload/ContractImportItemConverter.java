package com.inttra.mercury.cam.contract.upload;

import com.inttra.mercury.cam.contract.model.Commitment;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Class is responsible for initial conversion and basic validation of csv record.
 * Single instance used for converting all records of single import.
 */
public class ContractImportItemConverter implements Function<ContractCsvRecord, ContractImportItem> {
    static final String CANNOT_PARSE_START_DATE = "Cannot parse start date";
    static final String CANNOT_PARSE_EXPIRATION_DATE = "Cannot parse expiration date";
    static final String CANNOT_PARSE_RATE_TYPE = "Cannot parse rate type";
    static final String CANNOT_PARSE_MQC = "Cannot parse mqc";
    static final String CANNOT_RESOLVE_ALIAS = "Cannot resolve alias";
    static final String CONTRACT_NUMBER_BLANK = "Contract number cannot be blank";
    static final String CANNOT_FIND_CARRIER = "Cannot find carrier by SCAC";
    static final String CARRIER_SCAC_BLANK = "Carrier SCAC cannot be blank";
    static final String CONTRACT_ALREADY_EXISTS = "Contract already exists";

    private final Integer globalParticipantId;
    private final Map<String, NetworkParticipant> scacToParticipantId;
    private final Map<String, Integer> aliasToParticipantId;

    ContractImportItemConverter(Integer globalParticipantId, Map<String, NetworkParticipant> scacToParticipantId, Map<String, Integer> aliasToParticipantId) {
        this.globalParticipantId = globalParticipantId;
        this.scacToParticipantId = scacToParticipantId;
        this.aliasToParticipantId = aliasToParticipantId;
    }

    @Override
    public ContractImportItem apply(ContractCsvRecord contractCsvRecord) {
        Contract contract = new Contract();
        contract.setGlobalParticipantId(globalParticipantId);

        List<ContractValidationError> validationErrors = new ArrayList<>();

        try {
            contract.setEffectiveFrom(LocalDate.parse(contractCsvRecord.getStartDate()));
        } catch (Exception e) {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.START_DATE, CANNOT_PARSE_START_DATE));
        }

        try {
            contract.setEffectiveUntil(LocalDate.parse(contractCsvRecord.getExpirationDate()));
        } catch (Exception e) {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.EXPIRATION_DATE, CANNOT_PARSE_EXPIRATION_DATE));
        }

        setCarrierByScac(contractCsvRecord.getCarrierScac(), contract, validationErrors);
        setContractNumber(contractCsvRecord.getContractNumber(), contract, validationErrors);
        contract.setComments(contractCsvRecord.getComment());

        Commitment commitment = new Commitment();
        try {
            commitment.setRateType(RateType.valueOf(contractCsvRecord.getRateType()));
        } catch (Exception e) {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.RATE_TYPE, CANNOT_PARSE_RATE_TYPE));
        }

        try {
            commitment.setMqcsInTEUs(Integer.parseInt(contractCsvRecord.getMqc()));
        } catch (Exception e) {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.MQC, CANNOT_PARSE_MQC));
        }

        setAccountByAlias(commitment, contractCsvRecord.getAccountAlias(), validationErrors);

        ArrayList<Commitment> commitments = new ArrayList<>();
        commitments.add(commitment);
        contract.setCommitments(commitments);
        contract.setUniqueId(contract.constructPrimaryKey());

        ContractImportItem row = new ContractImportItem();
        row.setContract(contract);
        row.setCsvRecord(contractCsvRecord);
        row.setValidationErrors(validationErrors);
        return row;
    }

    private void setAccountByAlias(Commitment commitment, String accountAlias, List<ContractValidationError> validationErrors) {
        if (StringUtils.isNotBlank(accountAlias)) {
            final Integer accountId = aliasToParticipantId.get(accountAlias);
            if (accountId == null) {
                validationErrors.add(new ContractValidationError(ContractCsvRecord.ACCOUNT_ALIAS, CANNOT_RESOLVE_ALIAS));
            }
            commitment.setAccountId(accountId);
            commitment.setAccountName(accountAlias);
        }
    }

    private void setContractNumber(String contractNumber, Contract contract, List<ContractValidationError> validationErrors) {
        if (StringUtils.isNotBlank(contractNumber)) {
            contract.setContractNumber(contractNumber);
        } else {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_BLANK));
        }
    }

    private void setCarrierByScac(String carrierScac, Contract contract, List<ContractValidationError> validationErrors) {
        if (StringUtils.isNotBlank(carrierScac)) {
            NetworkParticipant carrier = scacToParticipantId.get(carrierScac);
            if (carrier != null) {
                contract.setCarrierParticipantId(carrier.getId());
                contract.setCarrierName(carrier.getName());
            } else {
                validationErrors.add(new ContractValidationError(ContractCsvRecord.CARRIER_SCAC, CANNOT_FIND_CARRIER));
            }
        } else {
            validationErrors.add(new ContractValidationError(ContractCsvRecord.CARRIER_SCAC, CARRIER_SCAC_BLANK));
        }
    }
}
