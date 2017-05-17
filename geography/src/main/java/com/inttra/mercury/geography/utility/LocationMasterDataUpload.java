package com.inttra.mercury.geography.utility;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMultimap;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.geography.model.*;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.servlets.tasks.Task;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.sql.*;
import java.text.ParseException;
import java.util.*;
import java.util.Date;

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
    public void execute(ImmutableMultimap<String, String> parameters, PrintWriter printWriter) throws Exception {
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
                    for (int i = 12; i < 20; i++) {
                        if (!location[i].equals("-")) {
                            functionList.add(functions.get(i));
                        }
                    }
                    String locationName=location[5] + "," + location[6];
                    locationName = locationName.replace("\"", "");
                    log.info("Location Name:" + locationName);
                    log.info("Country Name:" + location[9]);
                    int countryId = getCountryId(location[2]);

                    log.info(locationName + "," + location[2] + "," + location[3] + "," + location[4] + "," + getSubdivisionId(location[8], countryId) + "," + countryId + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(locationName,location[2],location[3],location[4],getSubdivisionId(location[8], countryId),countryId,functionList,null,null,null);
                } else {
                    for (int i = 11; i < 19; i++) {
                        if (!location[i].equals("-")) {
                            functionList.add(functions.get(i));
                        }
                    }
                    log.info("Location Name:" + location[5]);
                    log.info("Country Name:" + location[9]);
                    int countryId = getCountryId(location[2]);
                    log.info(location[5] + "," + location[2] + "," + location[3] + "," + location[4] + "," + getSubdivisionId(location[7], countryId) + "," + countryId + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(location[5],location[2],location[3],location[4],getSubdivisionId(location[7], countryId ), countryId,functionList,null,null,null);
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

    public void addNewLocation(String locationName, String ISOAlpha2Code, String ISOAlpha3Code, String ISOAlpha5Code,
                               Integer subdivisionId, int countryId, List<String> functions, String latitude, String longitude, String status)
          throws IOException, ParseException {

        final Date date = new Date();

        List<Identifier<LocationIdentifierType>> identifierList = new ArrayList<Identifier<LocationIdentifierType>>();
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha2, ISOAlpha2Code));
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha3, ISOAlpha3Code));
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha5, ISOAlpha5Code));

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

    private Identifier<LocationIdentifierType> createLocationIdentifier(LocationIdentifierType code, String value) {
        final Date date = new Date();

        final Identifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new Identifier<LocationIdentifierType>();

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
