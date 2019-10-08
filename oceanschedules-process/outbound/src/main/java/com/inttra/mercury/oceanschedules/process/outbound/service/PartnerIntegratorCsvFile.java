package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class PartnerIntegratorCsvFile {
    private final static String[] COLUM_HEADERS = new String[]
            { "interchangeTimestamp", "documentTimestamp","actionType", "conveyanceReferenceNumber",
                    "companyName", "scacCode", "networkParticipantId", "carrierId", "vesselName",
                    "lloydsNumber", "vesselOwner", "voyageNumber", "alternateVoyageNumber", "serviceName",
                    "hashString", "shortenedScheduleId", "loadPortType", "loadPortUnLocCode", "loadPortName",
                    "loadPortLocationId", "loadPortDepartureDate", "loadPortActualDepartureIndicator",
                    "loadPortArrivalDate", "loadPortActualArrivalIndicator", "destinationPortType",
                    "destinationPortUnLocCode", "destinationPortName", "destinationPortLocationId",
                    "destinationPortArrivalDate", "destinationPortActualArrivalIndicator",
                    "destinationPortDepartureDate", "destinationPortActualDepartureIndicator", "deltaFlag",
                    "validLloydsCode" };

    private final BufferedWriter fileWriter;
    private final StatefulBeanToCsv csvWriter;
    private final String csvFileName;

    public PartnerIntegratorCsvFile(String csvFileName) throws IOException {
        this.csvFileName = csvFileName;
        this.fileWriter = new BufferedWriter(new FileWriter(csvFileName));
        ColumnPositionMappingStrategy mappingStrategy = new ColumnPositionMappingStrategy();
        mappingStrategy.setType(DeltaPortPairSchedule.class);
        mappingStrategy.setColumnMapping(COLUM_HEADERS);

        StatefulBeanToCsvBuilder<DeltaPortPairSchedule> builder = new StatefulBeanToCsvBuilder(fileWriter);
        this.csvWriter =  builder.withMappingStrategy(mappingStrategy).build();

    }

    public String getCsvFileName() {
        return csvFileName;
    }

    public void close() throws IOException {
        fileWriter.close();
    }

    public void write(DeltaPortPairSchedule deltaPortPairSchedule) throws Exception {
        csvWriter.write(deltaPortPairSchedule);
    }

}
