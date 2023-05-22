package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.excel.ExcelWriter;
import com.inttra.mercury.geography.excel.ResultSheet;
import com.inttra.mercury.geography.model.CountryDetail;
import com.inttra.mercury.geography.model.LocationDetail;
import com.inttra.mercury.geography.model.SubdivisionDetail;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import java.io.IOException;
import java.io.OutputStream;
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

        StreamingOutput streamingOutput = new StreamingOutput() {
            @Override
            public void write(OutputStream output) throws IOException, WebApplicationException {
                Workbook workbook = excelWriter.createWorkbook();
                ResultSheet countrySheet = getResultSheet("Country", 1, getAllCountryToExport(), CountryDetail.class);
                excelWriter.writeToSheet(workbook, countrySheet);

                ResultSheet subDivisionSheet = getResultSheet("Sub-Division", 1, getAllSubDivisionToExport(), SubdivisionDetail.class);
                excelWriter.writeToSheet(workbook, subDivisionSheet);

                ResultSheet locationSheet = getResultSheet("Locations", 1, getAllLocationsToExport(), LocationDetail.class);
                excelWriter.writeToSheet(workbook, locationSheet);

                workbook.write(output);
                output.flush();
                workbook.close();
            }
        };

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

    public List<LocationDetail> getAllLocationsToExport() {
        List<LocationDetail> locationData = new LinkedList<>();
        int counter = 0;
        int offset = 0;
        while (counter <= MAX_ITERATIONS_FOR_EXPORTS) {
            counter++;
            List<LocationDetail> tempData = locationDao.getAllLocationsToExportWithLimit(BATCH_SIZE_FOR_EXPORTS, offset);
            if (tempData.size() > 0) {
                locationData.addAll(tempData);
                offset = offset + tempData.size();
            } else {
                break;
            }
        }
        return locationData;
    }


    ResultSheet getResultSheet(String sheetName, int rowsOffSet, List<?> results, Class<?> headerClass) {
        return ResultSheet.builder()
                .name(sheetName)
                .rowsOffSet(rowsOffSet)
                .results(Arrays.asList(results.toArray()))
                .headerClass(headerClass)
                .build();
    }

}
