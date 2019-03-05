package com.inttra.atlantida.network.txtracking;

import com.google.inject.AbstractModule;
import com.google.inject.Key;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.event.id.RetryingTxTrackingEventByIdClient;
import com.inttra.atlantida.network.txtracking.event.id.TxTrackingEventByIdServiceClient;
import com.inttra.atlantida.network.txtracking.event.reprocess.ReprocessEventServiceClient;
import com.inttra.atlantida.network.txtracking.event.reprocess.RetryingReprocessEventSericeClient;
import com.inttra.atlantida.network.txtracking.workflow.id.RetryingTxTrackingByIdClient;
import com.inttra.atlantida.network.txtracking.workflow.id.TxTrackingByIdServiceClient;
import com.inttra.atlantida.network.txtracking.workflow.keyvalue.RetryingTxTrackingByKeyValueClient;
import com.inttra.atlantida.network.txtracking.workflow.keyvalue.TxTrackingByKeyValueServiceClient;

import javax.ws.rs.client.Client;

public class TxTrackingModule extends AbstractModule {
    private final NetworkServiceConfig networkServiceConfig;

    public TxTrackingModule(NetworkServiceConfig networkServiceConfig) {
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    protected void configure() {
        bind(TxTrackingByIdClient.class).annotatedWith(Bindings.Retryer.class).to(RetryingTxTrackingByIdClient.class);
        bind(TxTrackingByIdClient.class).to(Key.get(TxTrackingByIdClient.class, Bindings.Retryer.class));

        bind(TxTrackingByKeyValueClient.class).annotatedWith(Bindings.Retryer.class).to(RetryingTxTrackingByKeyValueClient.class);
        bind(TxTrackingByKeyValueClient.class).to(Key.get(TxTrackingByKeyValueClient.class, Bindings.Retryer.class));

        bind(TxTrackingEventByIdClient.class).annotatedWith(Bindings.Retryer.class).to(RetryingTxTrackingEventByIdClient.class);
        bind(TxTrackingEventByIdClient.class).to(Key.get(TxTrackingEventByIdClient.class, Bindings.Retryer.class));

        bind(TxTrackingReprocessEventClient.class).annotatedWith(Bindings.Retryer.class).to(RetryingReprocessEventSericeClient.class);
        bind(TxTrackingReprocessEventClient.class).to(Key.get(TxTrackingReprocessEventClient.class, Bindings.Retryer.class));
    }

    @Provides
    @Singleton
    @Bindings.Raw
    TxTrackingByIdClient createRawTxTrackingByIdClient(Client jerseyClient, AuthClient authClient) {
        return new TxTrackingByIdServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Raw
    TxTrackingByKeyValueClient createRawTxTrackingByTextClient(Client jerseyClient, AuthClient authClient) {
        return new TxTrackingByKeyValueServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Raw
    TxTrackingEventByIdClient createRawTxTrackingEventByIdClient(Client jerseyClient, AuthClient authClient) {
        return new TxTrackingEventByIdServiceClient(jerseyClient, authClient, networkServiceConfig);
    }

    @Provides
    @Singleton
    @Bindings.Raw
    TxTrackingReprocessEventClient createRawTxTrackingReprocessEventClient(Client jerseyClient, AuthClient authClient) {
        return new ReprocessEventServiceClient(jerseyClient, authClient, networkServiceConfig);
    }
}
