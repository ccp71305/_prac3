package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.AuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.connectors.db.mongo.MongoTransact;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.subdivision.model.Subdivision;
import org.skife.jdbi.v2.DBI;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjector extends AbstractModule {

    private NetworkServicesConfiguration configuration;
    private DBI dbi;

    public AppInjector(NetworkServicesConfiguration configuration, DBI dbi) {
        this.configuration = configuration;
        this.dbi = dbi;
    }

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    protected void configure() {

        bind(NetworkServicesConfiguration.class).toInstance(configuration);

        bind(IAuroraDBClient.class).to(AuroraDBClient.class);

        // Transact Implementation Type for Persistence
        bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithSQL.class);

    }

    @Provides
    public DBI provideDBI() {
        return dbi;
    }
}