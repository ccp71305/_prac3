package com.inttra.mercury.utility;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjector;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.persistence.ICountryDao;
import lombok.extern.java.Log;
import org.apache.ibatis.io.Resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.util.*;

/**
 * Class for uploading Country Master Data
 */
@Log
public class CountryMasterDataUpload {

    private static ICountryDao persistenceLayer;
    private static String csvFile = "masterdata/geography/GeographyCountry.csv";

    public CountryMasterDataUpload() {
        final Injector injector = Guice.createInjector(new AppInjector(new NetworkServicesConfiguration(), null));
        persistenceLayer = injector.getInstance(ICountryDao.class);
    }

    public void readFile() throws ParseException {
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
        String id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        final Date date = new Date();

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = createCountryIdentifier(CountryIdentifierType.ISOAlpha2, ISOAlpha2Code);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISOAlpha2, ISOAlpha2Code));
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISOAlpha3, ISOAlpha3Code));
        identifierList.add(createCountryIdentifier(CountryIdentifierType.ISONumericUNM49, ISONumericUNM49));

        persistenceLayer.addNewCountry(new Country()
              .setId(id)
              .setStandardName(countryName)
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

    private Identifier<CountryIdentifierType> createCountryIdentifier(CountryIdentifierType code, String value) {
        final String identifier_id = UUID.randomUUID().toString();
        final Date date = new Date();

        final Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();

        countryIdentifierTypeIdentifier.setId(identifier_id);
        countryIdentifierTypeIdentifier.setType(code);
        countryIdentifierTypeIdentifier.setValue(value);
        countryIdentifierTypeIdentifier.setEffectiveFromUtc(date);
        countryIdentifierTypeIdentifier.setEffectiveUntilUtc(date);
        countryIdentifierTypeIdentifier.setCreatedBy("admin");
        countryIdentifierTypeIdentifier.setCreatedDateUtc(date);
        countryIdentifierTypeIdentifier.setLastModifiedBy("admin");
        countryIdentifierTypeIdentifier.setLastModifiedDateUtc(date);
        countryIdentifierTypeIdentifier.setStatus("active");
        countryIdentifierTypeIdentifier.setStatusBy("admin");
        countryIdentifierTypeIdentifier.setStatusDateUtc(date);

        return countryIdentifierTypeIdentifier;
    }

    public static void main(String args[]) {
        CountryMasterDataUpload countryMasterDataUpload = new CountryMasterDataUpload();
        try {
            countryMasterDataUpload.readFile();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

}
