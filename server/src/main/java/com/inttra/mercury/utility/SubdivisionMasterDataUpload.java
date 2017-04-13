package com.inttra.mercury.utility;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjector;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.ISubdivisionDao;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Class for uploading Country Master Data
 */
@Log
public class SubdivisionMasterDataUpload {

    private static ISubdivisionDao persistenceLayer;
    private static String csvFile = "masterdata/geography/GeographySubdivision.csv";
    private static String query = "SELECT Id FROM Country where Id = (select countryReferenceId from CountryIdentifier where value = ?)";
    private static PreparedStatement st;

    public SubdivisionMasterDataUpload() {
        final Injector injector = Guice.createInjector(new AppInjector(new NetworkServicesConfiguration(), null));
        persistenceLayer = injector.getInstance(ISubdivisionDao.class);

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

    }

    public void readFile() {
        String line = "";
        String csvSplitBy = ",";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Resources.getResourceAsStream(csvFile)))) {
            while ((line = br.readLine()) != null) {
                // use comma as separator
                String[] subdivision = line.split(csvSplitBy);

                if (subdivision[0].equals("1")) {
                    String subdivisionName = subdivision[3] + "," + subdivision[4];
                    log.info(subdivisionName);
                    addNewSubdivision(subdivision[3], subdivision[2], getCountryID(subdivision[1]));
                } else {
                    log.info(subdivision[3]);
                    addNewSubdivision(subdivision[3], subdivision[2], getCountryID(subdivision[1]));
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getCountryID(String countryCode) throws SQLException {
        String id = "";

        st.setString(new Integer(1), countryCode);

        ResultSet rs = st.executeQuery();
        while (rs.next()) {
            id = rs.getString("Id");
        }

        return id;
    }

    public void addNewSubdivision(String subdivisionName, String ISO3166Code, String CountryId) throws IOException, ParseException {
        String id = UUID.randomUUID().toString();

        final Date date = new Date();

        Identifier<SubdivisionIdentifierType>  subdivisionIdentifierTypeIdentifier = createSubdivisionIdentifier(SubdivisionIdentifierType.ISO3166_2, ISO3166Code);

        List<Identifier<SubdivisionIdentifierType>> identifierList = new ArrayList<Identifier<SubdivisionIdentifierType>>();
        identifierList.add(createSubdivisionIdentifier(SubdivisionIdentifierType.ISO3166_2, ISO3166Code));

        persistenceLayer.addNewSubdivision(new Subdivision()
              .setId(id)
              .setCountryReference(CountryId)
              .setStandardName(subdivisionName)
              .setCreatedBy("admin")
              .setCreatedDateUtc(date)
              .setLastModifiedBy("admin")
              .setLastModifiedDateUtc(date)
              .setStatus("active")
              .setStatusBy("admin")
              .setStatusDateUtc(date)
              .setIdentifiers(identifierList)
        );
    }

    private Identifier<SubdivisionIdentifierType> createSubdivisionIdentifier(SubdivisionIdentifierType code, String value) {
        final String identifier_id = UUID.randomUUID().toString();
        final Date date = new Date();

        final Identifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new Identifier<SubdivisionIdentifierType>();

        subdivisionIdentifierTypeIdentifier.setId(identifier_id);
        subdivisionIdentifierTypeIdentifier.setType(code);
        subdivisionIdentifierTypeIdentifier.setValue(value);
        subdivisionIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        subdivisionIdentifierTypeIdentifier.setEffectiveUntilUtc(date);
        subdivisionIdentifierTypeIdentifier.setCreatedBy("admin");
        subdivisionIdentifierTypeIdentifier.setCreatedDateUtc(date);
        subdivisionIdentifierTypeIdentifier.setLastModifiedBy("admin");
        subdivisionIdentifierTypeIdentifier.setLastModifiedDateUtc(date);
        subdivisionIdentifierTypeIdentifier.setStatus("active");
        subdivisionIdentifierTypeIdentifier.setStatusBy("admin");
        subdivisionIdentifierTypeIdentifier.setStatusDateUtc(date);

        return subdivisionIdentifierTypeIdentifier;
    }

    public static void main(String args[]) {
        SubdivisionMasterDataUpload countryMasterDataUpload = new SubdivisionMasterDataUpload();
        countryMasterDataUpload.readFile();
    }

}
