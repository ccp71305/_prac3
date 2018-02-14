package com.inttra.mercury.entitlements.providers.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

public class EntitlementsService {

    private final EntitlementsDao entitlementsDao;

    @Inject
    public EntitlementsService(EntitlementsDao entitlementsDao) {
        this.entitlementsDao = entitlementsDao;
    }

    public void checkEntitlements(int networkParticipantId, String rootPath) {
        List<Entitlement> entitlements = entitlementsDao.getEntitlements(networkParticipantId);

        if (entitlements.size() == 0) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        } else {
            List<String> allowedRootPaths = entitlements.stream().map(Entitlement::getRootPath).collect(Collectors.toList());
            if (!allowedRootPaths.contains(rootPath)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
        }
    }

    //TODO: Revalidate the entitlements for network
    public void checkEntitlementsForSessionKeyGrant(String rootPath) {
        if (!("network".equals(rootPath) || "oceanschedules".equals(rootPath))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return entitlementsDao.getEntitlements(networkParticipantId);
    }

}
