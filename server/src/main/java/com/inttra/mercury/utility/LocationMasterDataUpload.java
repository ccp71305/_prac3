package com.inttra.mercury.utility;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjector;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationFunction;
import com.inttra.mercury.model.location.LocationIdentifierType;
import com.inttra.mercury.persistence.ILocationDao;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.*;
import java.text.ParseException;
import java.util.*;
import java.util.Date;

/**
 * Utility to upload Location Master Data
 */
@Log(topic = "LocationMasterDataUpload")
public class LocationMasterDataUpload {

    private static ILocationDao persistenceLayer;
    private static String csvFile = "masterdata/geography/GeographyLocation.csv";

//    private static String query = "SELECT Id FROM Country where Id = (select countryReferenceId from CountryIdentifier where value = ?)";
    private static String query = "SELECT Id FROM Country where lower(standardName) = lower(?)";
    private static PreparedStatement st;

    HashMap<Integer, String> functions = new HashMap();

    public LocationMasterDataUpload() {
        final Injector injector = Guice.createInjector(new AppInjector(new NetworkServicesConfiguration(), null));
        persistenceLayer = injector.getInstance(ILocationDao.class);

        String url = "jdbc:mysql://network.cwn04vp6nhxu.us-east-1.rds.amazonaws.com/Network";
        String username = "admin";
        String password = "password";

        System.out.println("Connecting database...");

        try {
            Connection connection = DriverManager.getConnection(url, username, password);

            st = connection.prepareStatement(query);
            System.out.println("Database connected!");
        } catch (SQLException e) {
            e.printStackTrace();
        }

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

    public void readFile() throws ParseException {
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
                    log.info(locationName + "," + location[2] + "," + location[3] + "," + location[4] + "," + getSubdivisionId(location[8]) + "," + getCountryId(location[10]) + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(locationName,location[2],location[3],location[4],getSubdivisionId(location[8]),getCountryId(location[10]),functionList,null,null,null);
                } else {
                    for (int i = 11; i < 19; i++) {
                        if (!location[i].equals("-")) {
                            functionList.add(functions.get(i));
                        }
                    }
                    log.info("Location Name:" + location[5]);
                    log.info("Country Name:" + location[9]);
                    log.info(location[5] + "," + location[2] + "," + location[3] + "," + location[4] + "," + getSubdivisionId(location[7]) + "," + getCountryId(location[9]) + "," + functionList + "," + null + "," + null + "," + null);
                    //addNewLocation(location[5], location[2], location[3], location[4], getSubdivisionId(location[6]), getCountryId(location[8]), functionList, location[21], location[22], location[18] );
                    addNewLocation(location[5],location[2],location[3],location[4],getSubdivisionId(location[7]),getCountryId(location[9]),functionList,null,null,null);
                }
            }
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }

    private String getSubdivisionId(String s) {
        return null;
    }

    private String getCountryId(String countryName) throws SQLException {
        String id = "";

        log.info(countryName);

        st.setString(1, countryName);

        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            id = rs.getString("Id");
        }

        return id;
    }

    public void addNewLocation(String locationName, String ISOAlpha2Code, String ISOAlpha3Code, String ISOAlpha5Code,
                               String subdivisionId, String countryId, List<String> functions, String latitude, String longitude, String status)
          throws IOException, ParseException {
        String id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        final Date date = new Date();

        List<Identifier<LocationIdentifierType>> identifierList = new ArrayList<Identifier<LocationIdentifierType>>();
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha2, ISOAlpha2Code));
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha3, ISOAlpha3Code));
        identifierList.add(createLocationIdentifier(LocationIdentifierType.ISO3166Alpha5, ISOAlpha5Code));

        persistenceLayer.addNewLocation(new Location()
              .setId(id)
              .setStandardName(locationName)
              .setCreatedBy("admin")
              .setCreatedDateUtc(date)
              .setLastModifiedBy("admin")
              .setLastModifiedDateUtc(date)
              .setStatus("active")
              .setStatusBy("admin")
              .setStatusDateUtc(date)
              .setIdentifiers(identifierList)
              .setFunctions(createLocationFunction(functions))
        );
    }

    private Identifier<LocationIdentifierType> createLocationIdentifier(LocationIdentifierType code, String value) {
        final String identifier_id = UUID.randomUUID().toString();
        final Date date = new Date();

        final Identifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new Identifier<LocationIdentifierType>();

        locationIdentifierTypeIdentifier.setId(identifier_id);
        locationIdentifierTypeIdentifier.setType(code);
        locationIdentifierTypeIdentifier.setValue(value);
        locationIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        locationIdentifierTypeIdentifier.setEffectiveUntilUtc(date);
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
            final String identifier_id = UUID.randomUUID().toString();
            final Date date = new Date();

            LocationFunction locationFunction = new LocationFunction();
            locationFunction.setId(identifier_id);
            locationFunction.setFunctionCode(function);
            locationFunction.setCreatedBy("admin");
            locationFunction.setCreatedDateUtc(date);
            locationFunction.setLastModifiedBy("admin");
            locationFunction.setLastModifiedDateUtc(date);

            locationFunctions.add(locationFunction);
        });

        return locationFunctions;
    }


    public static void main(String args[]) {
        LocationMasterDataUpload locationMasterDataUpload = new LocationMasterDataUpload();
        try {
            locationMasterDataUpload.readFile();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

}
