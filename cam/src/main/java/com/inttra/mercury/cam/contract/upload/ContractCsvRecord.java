package com.inttra.mercury.cam.contract.upload;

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
    private final String carrierScac;
    private final String contractNumber;
    private final String startDate;
    private final String expirationDate;
    private final String comment;
    private final String rateType;
    private final String mqc;
    private final String accountAlias;


    ContractCsvRecord(CSVRecord record) {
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
