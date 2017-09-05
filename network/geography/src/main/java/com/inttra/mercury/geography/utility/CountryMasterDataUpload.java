package com.inttra.mercury.geography.utility;

import com.google.common.collect.ImmutableMultimap;
import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.servlets.tasks.Task;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.text.ParseException;
import java.util.*;

/**
 * Class for uploading Country Master Data
 */
@Log
public class CountryMasterDataUpload extends Task{

    @Inject
    private CountryResource instance;

    @Inject
    private CountryDao countryDao;

    @Inject
    private SubdivisionDao subdivisionDao;

    @Inject
    private LocationDao locationDao;

    private static String csvFile = "com/inttra/mercury/geography/masterdata/GeographyCountry.csv";


    public CountryMasterDataUpload(){
        super("CountryMasterDataUpload");
    }

    @Override
    public void execute(ImmutableMultimap<String, String> parameters, PrintWriter printWriter) throws Exception {
        try {
            locationDao.deleteAllLocation();
            subdivisionDao.deleteAllSubdivision();
            countryDao.deleteAllCountry();

            readAndLoadFile();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private void readAndLoadFile() throws ParseException {
        String line = "";
        String csvSplitBy = ",";
        //TODO: manage the resources
        try (BufferedReader br = new BufferedReader(new InputStreamReader(Resources.getResourceAsStream(csvFile)))) {
            while ((line = br.readLine()) != null) {
                // use comma as separator
                String[] country = line.split(csvSplitBy);
                log.info("first char:" + country[0]);
                if (country[0].equals("1")) {
                    String countryName=country[1] + "," + country[2];
                    countryName = countryName.replace("\"", "");
                    log.info("Country Name:" + countryName);
                    addNewCountry(countryName, country[3], country[4], country[5]);
                } else {
                    log.info("Country Name:" + country[1]);
                    addNewCountry(country[1], country[2], country[3], country[4]);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addNewCountry(String countryName, String ISOAlpha2Code, String ISOAlpha3Code, String ISONumericUNM49) throws IOException, ParseException {
        final Date date = new Date();

        List<GeographyIdentifier<CountryIdentifierType>> identifierList =
                new ArrayList<GeographyIdentifier<CountryIdentifierType>>();
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISOAlpha2, ISOAlpha2Code));
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISOAlpha3, ISOAlpha3Code));
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISONumericUNM49, ISONumericUNM49));

        instance.addNewCountry(Country.builder()
              .standardName(countryName)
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

    private GeographyIdentifier<CountryIdentifierType> createCountryIdentifier(CountryIdentifierType code, String value) {
        final Date date = new Date();

        final GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();

        countryIdentifierTypeIdentifier.setType(code);
        countryIdentifierTypeIdentifier.setValue(value);
        countryIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        countryIdentifierTypeIdentifier.setCreatedBy("admin");
        countryIdentifierTypeIdentifier.setCreatedDateUtc(date);
        countryIdentifierTypeIdentifier.setLastModifiedBy("admin");
        countryIdentifierTypeIdentifier.setLastModifiedDateUtc(date);
        countryIdentifierTypeIdentifier.setStatus("active");
        countryIdentifierTypeIdentifier.setStatusBy("admin");
        countryIdentifierTypeIdentifier.setStatusDateUtc(date);

        return countryIdentifierTypeIdentifier;
    }

}
