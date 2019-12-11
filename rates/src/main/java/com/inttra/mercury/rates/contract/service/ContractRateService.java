package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.contract.model.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.BatchRequestFreightCalculation;
import com.inttra.mercury.rates.contract.model.RequestFreightCalculation;
import com.inttra.mercury.rates.contract.model.TMContainer;
import com.inttra.mercury.rates.contract.model.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.GeographyClient;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.ActionParameterType;
import com.inttra.mercury.subscription.model.RatesParameters;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.ProcessingException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Singleton
@Slf4j
public class ContractRateService {
    private static final DateTimeFormatter ACCESS_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String PARSING_ERROR = "Parsing_SchemaValidation_Failure";
    private static final String PROCESS_ERROR = "RequestFreightCalculationFailed";
    private static final String XML_PARAMETER = "XML";
    private static final XmlMapper XML_MAPPER = new XmlMapper();
    private static final GenericType<String> RESPONSE_TYPE = new GenericType<String>() {};

    private final GeographyClient geographyClient;
    private final NetworkParticipantClient networkParticipantClient;
    private final SubscriptionClient subscriptionClient;
    private final ExternalClient externalClient;

    @Inject
    public ContractRateService(GeographyClient geographyClient,
                               NetworkParticipantClient networkParticipantClient,
                               SubscriptionClient subscriptionClient,
                               ExternalClient externalClient) {
        this.geographyClient = geographyClient;
        this.networkParticipantClient = networkParticipantClient;
        this.subscriptionClient = subscriptionClient;
        this.externalClient = externalClient;
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ofPattern("yyyyMMdd")));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public List<BatchFreightCalculationList> getRates(Integer inttraCompanyId,
                                                      String commodity,
                                                      String containers,
                                                      String originUnLoc,
                                                      String destinationUnloc) {
        if (Strings.isNullOrEmpty(commodity)) {
            throw new WebApplicationException("Commodity is required", Response.Status.BAD_REQUEST);
        }
        Set<TMContainerDetail> containerSet = splitContainers(containers);
        Geography origin = getLocation(originUnLoc, "Origin");
        Geography destination = getLocation(destinationUnloc, "Destination");
        Subscription subscription = getSubscription(inttraCompanyId);

        return containerSet
                .parallelStream()
                .map(tmContainerDetail -> {
                    return submitRequest(subscription, commodity, tmContainerDetail, origin, destination);
                })
                .collect(Collectors.toList());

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
                subscription.getWebHookActions().get(0).getActionParameters().isEmpty()) {
            throw new WebApplicationException("Could not find subscription for current user", Response.Status.BAD_REQUEST);
        }
        return subscription;
    }

    private BatchFreightCalculationList submitRequest(Subscription subscription,
                                                      String commodity,
                                                      TMContainerDetail tmContainerDetail,
                                                      Geography origin,
                                                      Geography destination) {
        String url = null;
        try {
            url = subscription.getWebHookActions().get(0).getRefId();
            final MultivaluedMap<String, String> params = buildRequestParameter(subscription, commodity, tmContainerDetail, origin, destination);
            final String xmlResponse = externalClient.post(url, params, null, 1, RESPONSE_TYPE);
            if (xmlResponse.contains(PARSING_ERROR) || xmlResponse.contains(PROCESS_ERROR)) {
                throw new ProcessingException(xmlResponse);
            }

            return XML_MAPPER.readValue(xmlResponse, BatchFreightCalculationList.class);
        } catch (WebApplicationException e) {
            throw new WebApplicationException("Could not process request", Response.Status.BAD_REQUEST);
        } catch (IOException | ProcessingException e) {
            log.error("TM XML Request failed with response: {}", e.getMessage());
            throw new WebApplicationException("Could not process request", Response.Status.BAD_REQUEST);
        }
    }

    private MultivaluedMap<String, String> buildRequestParameter(Subscription subscription,
                                                                 String commodity,
                                                                 TMContainerDetail tmContainerDetail,
                                                                 Geography origin,
                                                                 Geography destination) {
        try {
            List<ActionParameter> actionParameters = subscription.getWebHookActions().get(0).getActionParameters();
            Map<String, String> parameters = actionParameters
                    .stream()
                    .filter(actionParameter -> actionParameter.getActionParameterType().equals(ActionParameterType.PARAMETER))
                    .collect(Collectors.toMap(ActionParameter::getName, ActionParameter::getValue));
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
            RequestFreightCalculation request = RequestFreightCalculation.builder()
                    .userId(parameters.get(RatesParameters.tmUser.name()))
                    .password(parameters.get(RatesParameters.tmPassword.name()))
                    .accessDate(Integer.valueOf(now.format(ACCESS_DATE_FORMAT)))
                    .reference_ID(String.valueOf(now.toEpochSecond()))
                    .commodityKeyword1(commodity)
                    .containerSize(tmContainerDetail.getContainerSize())
                    .containerType(tmContainerDetail.getContainerType())
                    .numberOfContainers(tmContainerDetail.getQuantity())
                    .originType("P")
                    .origin(origin.getLocationName())
                    .originCountry(origin.getCountryName())
                    .destinationType("P")
                    .destination(destination.getLocationName())
                    .destinationCountry(destination.getCountryName())
                    .build();

            BatchRequestFreightCalculation batchRequestFreightCalculation = BatchRequestFreightCalculation.builder()
                    .requestFreightCalculation(request)
                    .build();

            String requestAsXml = XML_MAPPER.writeValueAsString(batchRequestFreightCalculation);
            final MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
            params.add(XML_PARAMETER, requestAsXml);
            return params;
        } catch (JsonProcessingException e) {
            log.error("Failed converting request to XML", e);
            throw new WebApplicationException("Could not process request", Response.Status.BAD_REQUEST);
        }
    }

    private Set<TMContainerDetail> splitContainers(String containers) {
        if (Strings.isNullOrEmpty(containers)) {
            throw new WebApplicationException("At least one Container quantity 'x' ISO Type must be provided.", Response.Status.BAD_REQUEST);
        }
        StringBuilder errorMessage = new StringBuilder();
        Set<TMContainerDetail> containerSet = new HashSet<>();
        List<String> containerTypeQtyList = Lists.newArrayList(containers.split(",")) ;
        for (String containerQtyType : containerTypeQtyList) {
            String[] parts = containerQtyType.trim().split("x");
            if (parts.length != 2 || !StringUtils.isNumeric(parts[0])) {
                errorMessage.append(String.format("Could not parse '%s' into quantity and container type.\n", containerQtyType));
                continue;
            }
            TMContainer tmContainer = getTMContainer(parts[1].trim());
            if (tmContainer == null) {
                errorMessage.append(String.format("Could not resolve '%s' into a container type.\n", parts[1]));
                continue;
            }
            containerSet.add(new TMContainerDetail(Integer.parseInt(parts[0]), tmContainer.getContainerType(), tmContainer.getContainerSize()));
        }
        if (errorMessage.length() > 0) {
            throw new WebApplicationException(errorMessage.toString(), Response.Status.BAD_REQUEST);
        }
        return containerSet;
    }

    //TODO: define how mapping from ISO Container Code to TM Container Type and Size should work
    private TMContainer getTMContainer(String isoContainerType) {
        String size = isoContainerType.substring(0,2);
        String type = isoContainerType.substring(2);
        return new TMContainer(type, size);
    }
}
