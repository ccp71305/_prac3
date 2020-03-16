package com.inttra.mercury.entitlements.providers.inttra;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class EntitlementsService {

    public static final String AUTH = "auth";
    public static final String NETWORK = "network";
    public static final String OCEANSCHEDULES = "oceanschedules";
    public static final String BOOKING = "booking";

    public static final String AUTH_ENTITLEMENT = "Auth";

    private final EntitlementsDao entitlementsDao;
    private List<Entitlement> masterEntitlements;

    @Inject
    public EntitlementsService(EntitlementsDao entitlementsDao) {
        this.entitlementsDao = entitlementsDao;
        this.masterEntitlements = entitlementsDao.getAllEntitlements();
    }

    public void checkEntitlements(int networkParticipantId, String rootPath) {
        List<Entitlement> entitlements = entitlementsDao.getEntitlements(networkParticipantId);

        //Note: /auth or auth service would skip entitlement check as it is universally needed and access is provided if you have valid credentials.
        if (rootPath.equals(AUTH)) {
            return;
        }

        if (entitlements.size() == 0) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        } else {
            List<String> allowedRootPaths = entitlements.stream().map(Entitlement::getRootPath).collect(Collectors.toList());
            if (!allowedRootPaths.contains(rootPath)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
        }
    }

    public void checkEntitlements(Set<String> principalEntitlements, String rootPath) {
        if (rootPath.equals(AUTH)) {
            return;
        }

        if (principalEntitlements.size() == 0) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        } else {
            List<String> allowedRootPaths = masterEntitlements.stream()
                    .filter(entitlement -> principalEntitlements.contains(entitlement.getModule()))
                    .map(Entitlement::getRootPath)
                    .collect(Collectors.toList());

            if (!allowedRootPaths.contains(rootPath)) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }
        }
    }

    public void checkLegacyUserEntitlements(String rootPath) {
        if (!(AUTH.equals(rootPath) || NETWORK.equals(rootPath) || OCEANSCHEDULES.equals(rootPath) || BOOKING.equals(rootPath))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    //TODO: Revalidate the entitlements for network
    public void checkEntitlementsForSessionKeyGrant(String rootPath) {
        if (!(AUTH.equals(rootPath) || NETWORK.equals(rootPath) || OCEANSCHEDULES.equals(rootPath))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return entitlementsDao.getEntitlements(networkParticipantId);
    }

    //TODO Deprecate this in separate PR. 
    public String getEntitlementsString(String inttraCompanyId) {
        List<Entitlement> entitlementsList = entitlementsDao.getEntitlements(inttraCompanyId);
        Set<String> entitlements = entitlementsList.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        entitlements.add(AUTH_ENTITLEMENT);
        return Joiner.on(" ").join(entitlements);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        return entitlementsDao.getEntitlements(inttraCompanyId);
    }

    //TODO Deprecate this in separate PR.
    public Set<String> getEntitlementModulesSet(String inttraCompanyId) {
        List<Entitlement> entitlementList = getEntitlements(inttraCompanyId);
        if (entitlementList != null && !entitlementList.isEmpty()) {
            return entitlementList.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    //TODO Deprecate this in separate PR
    public Set<String> getEntitlementModules(String inttraCompanyId) {
        List<Entitlement> entitlements = entitlementsDao.getEntitlements(inttraCompanyId);
        if (entitlements != null && entitlements.size() > 0) {
            return entitlements.stream().map(Entitlement::getModule).collect(Collectors.toSet());
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

}
