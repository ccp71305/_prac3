package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.dynamodb.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.TransactWithDocument;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class CountryDaoImplTest {

  private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
  private ICountryDao persistenceLayer;

  @Before
  public void beforeEach() {
    final Injector injector = Guice.createInjector(new CountryDaoImplTest.MyModule());
    persistenceLayer = injector.getInstance(ICountryDao.class);
  }

  @Test
  public void addNewCountry() throws IOException, ParseException {
    persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
            .setStandardName("Country"));
  }

  @Test
  public void getCountryById() throws IOException, ParseException {
    persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
            .setStandardName("Country"));

    Country country = (Country) persistenceLayer.getCountryById(SAMPLE_UUID_STRING);
    assertEquals(country.getStandardName(), "Country");
  }

  @Test
  public void getCountry() throws IOException, ParseException {
    persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
            .setStandardName("Country"));

    Country country = (Country) persistenceLayer.getCountry("Country");
    assertEquals(country.getStandardName(), "Country");
  }


  private static class MyModule extends AbstractModule {

    protected void configure() {
      bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

      bind(ICountryDao.class).to(CountryDaoImpl.class);
//      bind(ITransact.class).to(TransactWithMapper.class);
      bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>(){}).to(new TypeLiteral<TransactWithDocument<Country>>(){});
      bind(DynamoItemBuilderFactory.class);
      bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
      bind(CountryItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
      bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
      bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    }
  }
}
