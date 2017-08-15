package com.inttra.mercury.geography.utility;

import com.google.common.collect.ImmutableMultimap;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.geography.resources.SubdivisionResource;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.servlets.tasks.Task;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.io.Resources;

import javax.sound.midi.SysexMessage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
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
public class SubdivisionMasterDataUpload extends Task {

    @Inject
    private CountryResource countryResource;

    @Inject
    private SubdivisionResource instance;

    private static String csvFile = "com/inttra/mercury/geography/masterdata/GeographySubdivision.csv";


    public SubdivisionMasterDataUpload(){
        super("SubdivisionMasterDataUpload");
    }

    @Override
    public void execute(ImmutableMultimap<String, String> parameters, PrintWriter printWriter) throws Exception {
        readAndLoadFile();
    }

    public void readAndLoadFile() {
        String line = "";
        String csvSplitBy = ",";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Resources.getResourceAsStream(csvFile)))) {
            while ((line = br.readLine()) != null) {
                // use comma as separator
                String[] subdivision = line.split(csvSplitBy);

                if (subdivision[0].equals("1")) {
                    String subdivisionName = subdivision[3] + "," + subdivision[4];
                    System.out.println(subdivisionName);
                    addNewSubdivision(subdivisionName, subdivision[2], getCountryID(subdivision[1]));
                } else {
                    System.out.println(subdivision[3]);
                    addNewSubdivision(subdivision[3], subdivision[2], getCountryID(subdivision[1]));
                }


            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getCountryID(String countryCode) throws SQLException {
        int id = 0;

        System.out.println("Country Code: " + countryCode);

        List<Country> country = countryResource.getCountry(null,null,null,null, countryCode, null,null, null);

        if (country!=null && country.size() > 0) {
            id = country.get(0).getId();
        }

        System.out.println("Country Id: " + id);

        return id;
    }

    public void addNewSubdivision(String subdivisionName, String ISO3166Code, int CountryId) throws IOException, ParseException {
        final Date date = new Date();

        List<GeographyIdentifier<SubdivisionIdentifierType>> identifierList = new ArrayList<GeographyIdentifier<SubdivisionIdentifierType>>();
        identifierList.add(createSubdivisionIdentifier(SubdivisionIdentifierType.ISO3166_2, ISO3166Code));

        instance.addNewSubdivision(Subdivision.builder()
              .countryReference(CountryId)
              .standardName(subdivisionName)
              .createdBy("admin")
              .createdDateUtc(date)
              .lastModifiedBy("admin")
              .lastModifiedDateUtc(date)
              .status("active")
              .statusBy("admin")
              .statusDateUtc(date)
              .identifiers(identifierList).build()
        );
    }

    private GeographyIdentifier<SubdivisionIdentifierType> createSubdivisionIdentifier(SubdivisionIdentifierType code, String value) {
        final Date date = new Date();

        final GeographyIdentifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new GeographyIdentifier<SubdivisionIdentifierType>();

        subdivisionIdentifierTypeIdentifier.setType(code);
        subdivisionIdentifierTypeIdentifier.setValue(value);
        subdivisionIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        subdivisionIdentifierTypeIdentifier.setCreatedBy("admin");
        subdivisionIdentifierTypeIdentifier.setLastModifiedBy("admin");
        subdivisionIdentifierTypeIdentifier.setStatus("active");
        subdivisionIdentifierTypeIdentifier.setStatusBy("admin");
        subdivisionIdentifierTypeIdentifier.setStatusDateUtc(date);

        return subdivisionIdentifierTypeIdentifier;
    }

}
