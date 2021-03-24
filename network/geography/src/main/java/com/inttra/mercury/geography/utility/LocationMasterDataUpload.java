package com.inttra.mercury.geography.utility;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import io.dropwizard.servlets.tasks.Task;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility to upload Location Master Data
 */
@Log(topic = "LocationMasterDataUpload")
public class LocationMasterDataUpload extends Task {

    @Inject
    private CountryResource countryResource;

    @Inject
    private SubdivisionResource subdivisionResource;

    @Inject
    private LocationResource instance;

    private String countryCode = "";
    private int countryId = 0;

    private static String csvFile = "com/inttra/mercury/geography/masterdata/GeographyLocation.csv";

    private static HashMap<Integer, String> functions = new HashMap();

    public LocationMasterDataUpload(){
        super("LocationMasterDataUpload");

        functions.put(9, "unknown");
        functions.put(10, "port");
        functions.put(11, "railTerminal");
        functions.put(12, "roadTerminal");
        functions.put(13, "airport");
        functions.put(14, "postExchangeOffice");
        functions.put(15, "multiModalICD");
        functions.put(16, "fixedTransportFunctions");
        functions.put(17, "borderCrossing");
    }

    @Override
    public void execute(Map<String, List<String>> parameters, PrintWriter printWriter) throws Exception {
        readAndLoadFile();
    }

    public void readAndLoadFile() throws ParseException {
        String line = "";
        String csvSplitBy = ",";
        //TODO: manage the resources
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Resources.getResourceAsStream(csvFile)))) {
            while ((line = br.readLine()) != null) {
                // use comma as separator
                String[] location = line.split(csvSplitBy);
                List<String> functionList = new ArrayList<>();

                if (location[0].equals("1")) {
                    for (int i = 10; i < 17; i++) {
                        if (!location[i].equals("-")) {
                            functionList.add(functions.get(i));
                        }
                    }
                    String locationName=location[5] + "," + location[6];
                    locationName = locationName.replace("\"", "");
                    log.info("Location Name:" + locationName);
                    log.info("Country Name:" + location[8]);
                    int countryId = getCountryId(location[2]);

                    log.info(locationName + "," + location[4] + "," + getSubdivisionId(location[7], countryId) + "," + countryId + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(locationName, location[4],getSubdivisionId(location[7], countryId),countryId,functionList,null,null,null);
                } else {
                    for (int i = 9; i < 16; i++) {
                        if (!location[i].equals("-")) {
                            functionList.add(functions.get(i+1));
                        }
                    }
                    log.info("Location Name:" + location[5]);
                    log.info("Country Name:" + location[7]);
                    int countryId = getCountryId(location[2]);
                    log.info(location[5] + "," + location[4] + "," + getSubdivisionId(location[6], countryId) + "," + countryId + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(location[5], location[4],getSubdivisionId(location[6], countryId ), countryId,functionList,null,null,null);
                }
            }
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }

    private Integer getSubdivisionId(String subdivisionCode, int countryId) {
        Integer id = null;

        System.out.println("Subdivision Code: " + subdivisionCode);

        List<Subdivision> subdivisions = null;

        if (!Strings.isNullOrEmpty(subdivisionCode)) {
            subdivisions = subdivisionResource.getSubdivision(null, countryId, null, null, null, subdivisionCode, null);
        }

        if (subdivisions!=null && subdivisions.size() > 0) {
            id = subdivisions.get(0).getId();
        }

        System.out.println("Subdivision Id: " + id);

        return id;
    }

    private int getCountryId(String countryCode) throws SQLException {
        int id = 0;

        System.out.println("Country Name: " + countryCode);

        if (countryCode.equals(this.countryCode)) {
            id = this.countryId;
        } else {
            List<Country> country = countryResource.getCountry(null, null, null, null, countryCode, null, null, null);

            if (country != null && country.size() > 0) {
                id = country.get(0).getId();
            }

            System.out.println("Country Id: " + id);
            this.countryId = id;
            this.countryCode = countryCode;
        }

        return id;
    }

    public void addNewLocation(String locationName, String UNLOCODE,
                               Integer subdivisionId, int countryId, List<String> functions, String latitude, String longitude, String status)
          throws IOException, ParseException {

        final Date date = new Date();

        List<GeographyIdentifier<LocationIdentifierType>> identifierList = new ArrayList<GeographyIdentifier<LocationIdentifierType>>();
        identifierList.add(createLocationIdentifier(LocationIdentifierType.UNLOCODE, UNLOCODE));

        instance.addNewLocation(Location.builder()
              .countryReference(countryId)
              .subdivisionReference(subdivisionId)
              .standardName(locationName)
              .createdBy("admin")
              .createdDateUtc(date)
              .lastModifiedBy("admin")
              .lastModifiedDateUtc(date)
              .status("active")
              .statusBy("admin")
              .statusDateUtc(date)
              .identifiers(identifierList)
              .functions(createLocationFunction(functions)).build()
        );
    }

    private GeographyIdentifier<LocationIdentifierType> createLocationIdentifier(LocationIdentifierType code, String value) {
        final Date date = new Date();

        final GeographyIdentifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new GeographyIdentifier<LocationIdentifierType>();

        locationIdentifierTypeIdentifier.setType(code);
        locationIdentifierTypeIdentifier.setValue(value);
        locationIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        locationIdentifierTypeIdentifier.setCreatedBy("admin");
        locationIdentifierTypeIdentifier.setCreatedDateUtc(date);
        locationIdentifierTypeIdentifier.setLastModifiedBy("admin");
        locationIdentifierTypeIdentifier.setLastModifiedDateUtc(date);
        locationIdentifierTypeIdentifier.setStatus("active");
        locationIdentifierTypeIdentifier.setStatusBy("admin");
        locationIdentifierTypeIdentifier.setStatusDateUtc(date);

        return locationIdentifierTypeIdentifier;
    }

    private List<LocationFunction> createLocationFunction(List<String> functions) {

        List<LocationFunction> locationFunctions = new ArrayList<>();

        functions.forEach(function -> {
            final Date date = new Date();

            LocationFunction locationFunction = new LocationFunction();
            locationFunction.setFunctionCode(function);
            locationFunction.setCreatedBy("admin");
            locationFunction.setCreatedDateUtc(date);
            locationFunction.setLastModifiedBy("admin");
            locationFunction.setLastModifiedDateUtc(date);

            locationFunctions.add(locationFunction);
        });

        return locationFunctions;
    }

}
