package com.inttra.mercury.entitlements.providers.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class EntitlementsService {

    public static final String AUTH = "auth";
    public static final String NETWORK = "network";
    public static final String OCEANSCHEDULES = "oceanschedules";
    public static final String BOOKING = "booking";

    public static final String AUTH_ENTITLEMENT = "Auth";

    private static final String MODULE_VAS = "Vas";
    private static final String MODULE_RATES = "Rates";
    private static final String ROOT_PATH_VAS = "vas";
    private static final String ROOT_PATH_RATES = "rates";
    private static final String MODULE_CONTAINER_EVENT = "ContainerEvent";

    private final EntitlementsDao entitlementsDao;
    private List<Entitlement> masterEntitlements;

    private final List<Entitlement> defaultEntitlements;

    @Inject
    public EntitlementsService(EntitlementsDao entitlementsDao) {
        this.entitlementsDao = entitlementsDao;
        this.masterEntitlements = entitlementsDao.getAllEntitlements();
        this.defaultEntitlements = getDefaultEntitlements();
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
                    .filter(Objects::nonNull)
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
        List<Entitlement> entitlementList = entitlementsDao.getEntitlements(networkParticipantId);
        return addDefaultEntitlement(entitlementList, networkParticipantId);
    }

    public List<Entitlement> getEntitlements(String inttraCompanyId) {
        List<Entitlement> entitlementList = entitlementsDao.getEntitlements(inttraCompanyId);
        return addDefaultEntitlement(entitlementList);
    }

    public boolean isCompanyEBillOfLadingProvider(Integer inttraCompanyId) {
        return entitlementsDao.isCompanyEBillOfLadingProvider(inttraCompanyId);
    }

    private List<Entitlement> getDefaultEntitlements() {
        return Arrays.asList(Entitlement.builder().module(MODULE_VAS).rootPath(ROOT_PATH_VAS).build(),
                Entitlement.builder().module(MODULE_RATES).rootPath(ROOT_PATH_RATES).build(),
                Entitlement.builder().module(MODULE_CONTAINER_EVENT).build());  // containerevent module does not have any path
    }

    private List<Entitlement> addDefaultEntitlement(List<Entitlement> entitlementList) {
        return addDefaultEntitlement(entitlementList, 0);
    }

    private List<Entitlement> addDefaultEntitlement(List<Entitlement> entitlementList, int networkParticipantId) {
        List<Entitlement> resultEntitlementList = new ArrayList<>();
        if (entitlementList != null) {
            resultEntitlementList.addAll(entitlementList);
        }

        for (Entitlement defaultEntitlement : defaultEntitlements) {
            Entitlement dEntitlement = Entitlement.builder().module(defaultEntitlement.getModule())
                    .rootPath(defaultEntitlement.getRootPath())
                    .networkParticipantId(networkParticipantId).build();
            resultEntitlementList.add(dEntitlement);
        }
        return resultEntitlementList;
    }

}
