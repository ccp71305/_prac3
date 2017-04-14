package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.subdivision.model.Subdivision;

/**
 * Configures GUICE to inject implementations for the specified interfaces.
 */
public class AppInjectorTest extends AbstractModule {

    /**
     * Configures GUICE to know what to inject for each interface.
     */
    public void configure() {
        bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);
    }
}