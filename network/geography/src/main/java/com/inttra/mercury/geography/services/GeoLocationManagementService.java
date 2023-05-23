package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.excel.impl.ExcelWriter;
import com.inttra.mercury.excel.impl.ResultSheet;
import com.inttra.mercury.geography.model.CountryDetail;
import com.inttra.mercury.geography.model.LocationDetail;
import com.inttra.mercury.geography.model.SubdivisionDetail;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;


@Slf4j
@Singleton
public class GeoLocationManagementService {

    private static final int MAX_ITERATIONS_FOR_EXPORTS = 100;
    private static final int BATCH_SIZE_FOR_EXPORTS = 5000;

    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;
    private ExcelWriter excelWriter;


    @Inject
    public GeoLocationManagementService(CountryDao countryDao,
                                        SubdivisionDao subdivisionDao,
                                        LocationDao locationDao,
                                        ExcelWriter excelWriter) {
        this.countryDao = countryDao;
        this.subdivisionDao = subdivisionDao;
        this.locationDao = locationDao;
        this.excelWriter = excelWriter;
    }

    public Response getGeographyDataToExport() {

        ResultSheet countrySheet = getResultSheet("Country", 1, getAllCountryToExport(), CountryDetail.class, true);
        excelWriter.writeToSheet(countrySheet);

        ResultSheet subDivisionSheet = getResultSheet("Sub-Division", 1, getAllSubDivisionToExport(), SubdivisionDetail.class, true);
        excelWriter.writeToSheet(subDivisionSheet);

        //due to location data is more than 110k we are writing in chunks
        int counter = 0;
        int offset = 0;
        int rowsOffSet = 1;
        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            List<LocationDetail> locationData = getAllLocationsToExport(offset);
            if (locationData.size() > 0) {
                ResultSheet locationSheet = null;
                if ((offset == 0)) {
                    locationSheet = getResultSheet("Locations", rowsOffSet, locationData, LocationDetail.class, true);
                } else {
                    locationSheet = getResultSheet("Locations", rowsOffSet, locationData, LocationDetail.class, false);
                }
                excelWriter.writeToSheet(locationSheet);
                offset = offset + locationData.size();
                rowsOffSet = rowsOffSet + locationData.size();
            } else {
                break;
            }
        }

        StreamingOutput streamingOutput = excelWriter.getWorkBookAsStreaming();

        return Response.ok(streamingOutput)
                .header("Content-Type", "application/vnd.ms-excel")
                .header("Content-Disposition", "attachment; filename=geomasterdata.xlsx")
                .build();
    }


    public List<CountryDetail> getAllCountryToExport() {
        return countryDao.getAllCountryToExport();
    }

    public List<SubdivisionDetail> getAllSubDivisionToExport() {
        return subdivisionDao.getAllSubDivisionToExport();
    }
    public List<LocationDetail> getAllLocationsToExport (int offset) {
        return locationDao.getAllLocationsToExportWithLimit(BATCH_SIZE_FOR_EXPORTS, offset);
    }

    public ResultSheet getResultSheet(String sheetName, int rowsOffSet, List<?> results, Class<?> headerClass, boolean addHeaders) {
        return ResultSheet.builder()
                .name(sheetName)
                .rowsOffSet(rowsOffSet)
                .results(Arrays.asList(results.toArray()))
                .headerClass(headerClass)
                .addHeaders(addHeaders)
                .build();
    }
}
