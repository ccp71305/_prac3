package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.dynamodb.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.TransactWithDocument;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.model.IDynamoItemBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryItemBuilder;
import com.inttra.mercury.model.location.LocationItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.CountryResource;
import com.inttra.mercury.resources.impl.LocationResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

  /**
   * Configures GUICE to know what to inject for each interface.
   */
  protected void configure() {
    bind(ICountryDao.class).to(CountryDaoImpl.class);
    bind(ICountryResource.class).to(CountryResource.class);
    bind(ILocationDao.class).to(LocationDaoImpl.class);
    bind(ILocationResource.class).to(LocationResource.class);
    bind(INetworkParticipantDao.class).to(NetworkParticipantDaoImpl.class);
    bind(INetworkParticipantResource.class).to(NetworkParticipantResource.class);
    bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
    bind(ISubdivisionResource.class).to(SubdivisionResource.class);
    bind(ITransact.class).to(MongoTransact.class);
    bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
    bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<NetworkParticipant>>(){}).to(new TypeLiteral<TransactWithDocument<NetworkParticipant>>(){});
    bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>(){}).to(new TypeLiteral<TransactWithDocument<Country>>(){});
    bind(IDynamoItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);
    bind(IDynamoItemBuilder.class).annotatedWith(Names.named("CountryItemBuilder")).to(CountryItemBuilder.class);
    bind(SubdivisionItemBuilder.class).annotatedWith(Names.named("SubdivisionItemBuilder")).to(SubdivisionItemBuilder.class);
    bind(LocationItemBuilder.class).annotatedWith(Names.named("LocationItemBuilder")).to(LocationItemBuilder.class);
    //TODO: Change Names.named to annotations
  }
}