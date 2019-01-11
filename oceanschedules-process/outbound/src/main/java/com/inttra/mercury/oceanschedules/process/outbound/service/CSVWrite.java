package com.inttra.mercury.oceanschedules.process.outbound.service;


import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.opencsv.CSVWriter;
import org.apache.parquet.Strings;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVWrite {

    public static void writeCSVFiles(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) throws IOException {
        generateFirstCSVFile(sparkPortPairScheduleGroupList);
        generateSecondCSVFile(sparkPortPairScheduleGroupList);
        generateThirdCSVFile(sparkPortPairScheduleGroupList);
        generateFourthCSVFile(sparkPortPairScheduleGroupList);
    }

    public static void generateFirstCSVFile(List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) throws IOException {
        String filepath = "/tmp/employee.csv";
        FileWriter sw = new FileWriter(new File(filepath));
        CSVWriter writer = new CSVWriter(sw);
        String[] headers = new String[]{"Sender_ID", "Receiver_ID", "Message_Version", "Message_Function_Type", "Message_ID", "Message_Date", "Total_Number_Of_Records"};
        writer.writeNext(headers);
        String[] sqlCommand = new String[]{"EXEC SQL ALTER SESSION SET NLS_DATE_FORMAT = 'YYYYMMDDHH24MISS'"};
        writer.writeNext(sqlCommand);
        String deltaFlag = sparkPortPairScheduleGroupList.get(0).get(0).get(0).getDeltaFlag();
        String messageFunctionType = !Strings.isNullOrEmpty(deltaFlag) ? "REISSUE" : "DELTA";
        List<List<DeltaPortPairSchedule>> deltaList = sparkPortPairScheduleGroupList.get(0);
        for(List<DeltaPortPairSchedule> deltaPortPairScheduleList: deltaList) {
            
        }
        String[] dataRow = new String[]{"INTTRA", "test", "1.0", messageFunctionType, "1", ""}

    }
}
