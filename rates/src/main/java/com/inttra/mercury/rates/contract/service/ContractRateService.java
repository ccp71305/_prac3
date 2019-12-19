package com.inttra.mercury.rates.contract.service;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.contract.client.TMClient;
import com.inttra.mercury.rates.contract.model.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.TMContainer;
import com.inttra.mercury.rates.contract.model.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class ContractRateService {
    private final GeographyClient geographyClient;
    private final NetworkParticipantClient networkParticipantClient;
    private final SubscriptionClient subscriptionClient;
    private final TMClient tmClient;
    private final ISOContainerToTmContainer isoContainerToTmContainer;

    @Inject
    public ContractRateService(GeographyClient geographyClient,
                               NetworkParticipantClient networkParticipantClient,
                               SubscriptionClient subscriptionClient,
                               TMClient tmClient,
                               ISOContainerToTmContainer isoContainerToTmContainer) {
        this.geographyClient = geographyClient;
        this.networkParticipantClient = networkParticipantClient;
        this.subscriptionClient = subscriptionClient;
        this.tmClient = tmClient;
        this.isoContainerToTmContainer = isoContainerToTmContainer;
    }

    public List<BatchFreightCalculationList> getRates(Integer inttraCompanyId,
                                                      String commodity,
                                                      String containers,
                                                      String originUnLoc,
                                                      String destinationUnloc) {
        String keyword = getFirstKeyword(commodity);
        Set<TMContainerDetail> containerSet = getContainers(containers);
        Geography origin = getLocation(originUnLoc, "Origin");
        Geography destination = getLocation(destinationUnloc, "Destination");
        Subscription subscription = getSubscription(inttraCompanyId);

        return containerSet
                .parallelStream()
                .map(tmContainerDetail -> tmClient.submitRequest(subscription, keyword, tmContainerDetail, origin, destination))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

    }

    private String getFirstKeyword(String commodity) {
        if (Strings.isNullOrEmpty(commodity)) {
            return null;
        }
        return commodity.trim().split(" +")[0];
    }

    private Geography getLocation(String unloc, String locationType) {
        Geography geography = geographyClient.getLocationByUncode(unloc);
        if (geography == null) {
            throw new WebApplicationException(String.format("%s has an invalid un location code %s", locationType, unloc), Response.Status.BAD_REQUEST);
        }
        return geography;
    }

    private Subscription getSubscription(Integer inttraCompanyId) {
        if (inttraCompanyId == null) {
            throw new WebApplicationException("Could not find INTTRA Company ID for current user", Response.Status.BAD_REQUEST);
        }

        NetworkParticipant networkParticipant = networkParticipantClient.getByInttraCompanyId(inttraCompanyId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Could not find INTTRA Company ID for current user", Response.Status.BAD_REQUEST);
        }

        // If current networkParticipant has a global parent Id
        // AND the global parent ID does not reference itself,
        // Then get network participant for the global parent id
        if (networkParticipant.getGlobalParentId() != null &&
                networkParticipant.getGlobalParentId() != networkParticipant.getId()) {
            NetworkParticipant parent = networkParticipantClient.getById(networkParticipant.getGlobalParentId());
            if (parent == null) {
                throw new WebApplicationException("Could not find INTTRA Company ID for current user", Response.Status.BAD_REQUEST);
            }
            return getSubscription(parent.getInttraCompanyId());
        }

        // Found the highest level parent. So now get the Rates Subscription
        Subscription subscription = subscriptionClient.getSubscriptionByInttraCompanyId(networkParticipant.getInttraCompanyId());
        if (subscription == null ||
                subscription.getWebHookActions() == null ||
                subscription.getWebHookActions().isEmpty() ||
                subscription.getWebHookActions().get(0) == null ||
                subscription.getWebHookActions().get(0).getActionParameters() == null ||
                subscription.getWebHookActions().get(0).getActionParameters().isEmpty() ||
                Strings.isNullOrEmpty(subscription.getWebHookActions().get(0).getRefId())) {
            throw new WebApplicationException("Could not find subscription for current user", Response.Status.BAD_REQUEST);
        }
        return subscription;
    }

    private Set<TMContainerDetail> getContainers(String containers) {
        if (Strings.isNullOrEmpty(containers)) {
            throw new WebApplicationException("At least one Container quantity 'x' ISO Type must be provided.", Response.Status.BAD_REQUEST);
        }
        StringBuilder errorMessage = new StringBuilder();
        Set<TMContainerDetail> containerSet = new HashSet<>();
        List<String> containerTypeQtyList = Lists.newArrayList(containers.split(",")) ;
        for (String containerQtyType : containerTypeQtyList) {
            String[] parts = containerQtyType.split("x");
            if (parts.length != 2) {
                errorMessage.append(String.format("Could not parse '%s' into quantity and ISO Container Code", containerQtyType));
                continue;
            }
            if (isInvalidInt(parts[0]) ) {
                errorMessage.append(String.format("Quantity '%s' is invalid. Value should be a valid integer, up to 5 digits", parts[0]));
                continue;
            }
            TMContainer tmContainer =  isoContainerToTmContainer.getTMContainerFromIsoContainerCode(parts[1]);
            if (tmContainer == null) {
                errorMessage.append(String.format("Could not resolve ISO Container Code '%s' into a TM Container", parts[1]));
                continue;
            }
            containerSet.add(new TMContainerDetail(Integer.parseInt(parts[0]), tmContainer.getContainerType(), tmContainer.getContainerSize()));
        }
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage.toString(), Response.Status.BAD_REQUEST);
        }
        return containerSet;
    }

    private boolean isInvalidInt(String value) {
        if (value == null) {
            return true;
        }
        int length = value.length();
        if (length == 0 || length > 5) {
            return true;
        }
        for (int i=0; i < length; i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return true;
            }
        }
        return false;
    }
}
