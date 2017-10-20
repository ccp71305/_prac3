package com.inttra.mercury.cam.contract.csv.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Value;
import org.apache.commons.csv.CSVRecord;

@Value
public class ContractCsvRecord {
    public static final String CARRIER_SCAC = "Carrier ID";
    public static final String CONTRACT_NUMBER = "Contract Number";
    public static final String START_DATE = "Start Date";
    public static final String EXPIRATION_DATE = "Expiration Date";
    public static final String COMMENT = "Comment";
    public static final String RATE_TYPE = "Rate Type";
    public static final String MQC = "MQC";
    public static final String ACCOUNT_ALIAS = "Account Alias";

    public static String[] HEADER = {
            CARRIER_SCAC, CONTRACT_NUMBER, START_DATE,
            EXPIRATION_DATE, COMMENT, RATE_TYPE, MQC, ACCOUNT_ALIAS};
    private final long rowNumber;

    @JsonProperty(CARRIER_SCAC)
    private final String carrierScac;

    @JsonProperty(CONTRACT_NUMBER)
    private final String contractNumber;

    @JsonProperty(START_DATE)
    private final String startDate;

    @JsonProperty(EXPIRATION_DATE)
    private final String expirationDate;

    @JsonProperty(COMMENT)
    private final String comment;

    @JsonProperty(RATE_TYPE)
    private final String rateType;

    @JsonProperty(MQC)
    private final String mqc;

    @JsonProperty(ACCOUNT_ALIAS)
    private final String accountAlias;


    public ContractCsvRecord(CSVRecord record) {
        rowNumber = record.getRecordNumber();
        //contract
        carrierScac = record.get(CARRIER_SCAC);
        contractNumber = record.get(CONTRACT_NUMBER);
        startDate = record.get(START_DATE);
        expirationDate = record.get(EXPIRATION_DATE);
        comment = record.get(COMMENT);

        // commitment
        rateType = record.get(RATE_TYPE);
        mqc = record.get(MQC);
        accountAlias = record.get(ACCOUNT_ALIAS);
    }
}
