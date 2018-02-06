package com.inttra.mercury.oceanschedules.process.commons.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.OwnerEntityType;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.alias.model.ReferencedEntityType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.ws.rs.core.MultivaluedHashMap;

@Slf4j
@Singleton
public class AliasServiceImpl implements AliasService {
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public AliasServiceImpl(@Named(PATH_KEY) String path, NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public Alias getReferencedEntityId(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, String alias) {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>(1);
        paramsMap.putSingle("alias", alias);

        return client.get(composePath(ownerType, ownerId, refType), paramsMap, Alias.class);
    }

    @Override
    @ExternalCall
    public Alias getAliasBetween(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType, int refId) {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>(1);
        paramsMap.putSingle("refId", refId);

        return client.get(composePath(ownerType, ownerId, refType), paramsMap, Alias.class);
    }

    private String composePath(OwnerEntityType ownerType, int ownerId, ReferencedEntityType refType) {
        return path + "/" + ownerType.name() + "/" + ownerId + "/" + refType.name();
    }
}
