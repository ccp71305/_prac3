package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.StreamingOutput;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
public class GeographyManagementService {

    private static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    private static final int BATCH_SIZE_FOR_EXPORTS = 5000;

    private static final String COUNTRY_SHEET_NAME = "Country";
    private static final String SUBDIVISION_SHEET_NAME = "Sub-Division";
    private static final String LOCATION_SHEET_NAME = "Locations";

    private static final int ROW_OFFSET = 1;

    private final GeographyManagementDao geographyManagementDao;


    @Inject
    public GeographyManagementService(GeographyManagementDao geographyManagementDao) {
        this.geographyManagementDao = geographyManagementDao;
    }

    public StreamingOutput getGeographyDataToExport() {

        //create excel writer
        ExcelWriter excelWriter = new ExcelWriter();

        //write country data to Excel sheet
        excelWriter.writeToSheet(ResultSheet.builder()
                                         .name(COUNTRY_SHEET_NAME)
                                         .rowsOffSet(ROW_OFFSET)
                                         .results(Arrays.asList(
                                                 geographyManagementDao.getAllCountry()
                                                 .stream()
                                                 .map(countryDetail -> {
                                                     countryDetail.setAction(String.valueOf(GeographyActionType.EXPORT));
                                                     return countryDetail;
                                                 }).collect(Collectors.toList()).toArray()))
                                         .headerClass(CountryDetail.class)
                                         .addHeaders(true)
                                         .build());

        //write sub-division data to Excel sheet
        excelWriter.writeToSheet(ResultSheet.builder()
                                         .name(SUBDIVISION_SHEET_NAME)
                                         .rowsOffSet(ROW_OFFSET)
                                         .results(Arrays.asList(
                                                  geographyManagementDao.getAllSubDivision()
                                                  .stream().map(countryDetail -> {
                                                     countryDetail.setAction(String.valueOf(GeographyActionType.EXPORT));
                                                     return countryDetail;
                                                  }).collect(Collectors.toList()).toArray()))
                                         .headerClass(SubdivisionDetail.class)
                                         .addHeaders(true)
                                         .build());

        //write location data to Excel sheet
        //due to location data is more than 110k we are writing in chunks
        int counter = 0;        //counter for not iterate more than limit and avoid infinite iteration
        int offset = 0;         //location offset for fetch data from db
        int rowsOffSet = 1;     //location execl sheet row offset

        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            List<LocationDetail> locationData = geographyManagementDao.getBatchedLocations(BATCH_SIZE_FOR_EXPORTS, offset)
                                                    .stream()
                                                    .map(countryDetail -> {
                                                        countryDetail.setAction(String.valueOf(GeographyActionType.EXPORT));
                                                        return countryDetail;
                                                    }).collect(Collectors.toList());
            if (!locationData.isEmpty()) {
                excelWriter.writeToSheet(ResultSheet.builder()
                                                 .name(LOCATION_SHEET_NAME)
                                                 .rowsOffSet(rowsOffSet)
                                                 .results(Arrays.asList(locationData.toArray()))
                                                 .headerClass(LocationDetail.class)
                                                 .addHeaders((offset == 0))
                                                 .build());
                offset = offset + locationData.size();
                rowsOffSet = rowsOffSet + locationData.size();
            } else {
                break;
            }
        }

        StreamingOutput streamingOutput = excelWriter.getWorkBookAsStreaming();

        //dispose excel writer
        /*try {
            excelWriter.close();
        } catch (Exception e) {
            log.error("Error while closing Excel writer: ", e);
        }*/

        return streamingOutput;
    }
}
