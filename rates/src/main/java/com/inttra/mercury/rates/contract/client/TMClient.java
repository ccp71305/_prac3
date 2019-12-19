package com.inttra.mercury.rates.contract.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.google.inject.Inject;
import com.inttra.mercury.rates.common.ExternalClient;
import com.inttra.mercury.rates.contract.model.BatchFreightCalculationList;
import com.inttra.mercury.rates.contract.model.BatchRequestFreightCalculation;
import com.inttra.mercury.rates.contract.model.RequestFreightCalculation;
import com.inttra.mercury.rates.contract.model.TMContainerDetail;
import com.inttra.mercury.rates.networkservices.geography.model.Geography;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.ActionParameterType;
import com.inttra.mercury.subscription.model.RatesParameters;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class TMClient {
    
    private static final String PARSING_ERROR = "Parsing_SchemaValidation_Failure";
    private static final String XML_PARAMETER = "XML";
    private static final String INBOUND_XML_DATE_FORMAT = "yyyyMMdd";
    private static final DateTimeFormatter INBOUND_XML_DATE_FORMATTER = DateTimeFormatter.ofPattern(INBOUND_XML_DATE_FORMAT);
    private static final String OUTBOUND_JSON_DATE_FORMAT = "yyyy-MM-dd";
    private static final XmlMapper XML_MAPPER = new XmlMapper();
    private static final GenericType<String> RESPONSE_TYPE = new GenericType<String>() {};

    private final ExternalClient externalClient;

    @Inject
    public TMClient(ExternalClient externalClient) {
        this.externalClient = externalClient;
        XML_MAPPER.setPropertyNamingStrategy(PropertyNamingStrategy.UPPER_CAMEL_CASE);
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(INBOUND_XML_DATE_FORMATTER));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ofPattern(OUTBOUND_JSON_DATE_FORMAT)));
        XML_MAPPER.registerModule(timeModule);
        XML_MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public BatchFreightCalculationList submitRequest(Subscription subscription,
                                                     String commodity,
                                                     TMContainerDetail tmContainerDetail,
                                                     Geography origin,
                                                     Geography destination) {
        try {
            String url = subscription.getWebHookActions().get(0).getRefId();
            final MultivaluedMap<String, String> params = buildRequestParameter(subscription, commodity, tmContainerDetail, origin, destination);
            final String xmlResponse = externalClient.post(url, params, null, 1, RESPONSE_TYPE);
            // If user input resulted in a bad XML document, then throw error
            if (xmlResponse.contains(PARSING_ERROR) ) {
                throw new ProcessingException(xmlResponse);
            }

            BatchFreightCalculationList batchFreightCalculationList =  XML_MAPPER.readValue(xmlResponse, BatchFreightCalculationList.class);
            if (batchFreightCalculationList.getRequestFreightCalculationFailed() != null) {
                // If TM responded with a validation error, then reoky with processing error
                if (batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors() != null &&
                        batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors().getValidationError() != null &&
                        batchFreightCalculationList.getRequestFreightCalculationFailed().getValidationErrors().getValidationError().size() > 0) {
                    throw new ProcessingException(xmlResponse);
                }
                // Otherwise assume search produced no results
                return null;
            }
            return batchFreightCalculationList;
        } catch (WebApplicationException e) {
            throw new WebApplicationException("Could not process request", e, Response.Status.INTERNAL_SERVER_ERROR);
        } catch (IOException | ProcessingException e) {
            log.error("TM XML Request failed with response: {}", e.getMessage());
            throw new WebApplicationException("Could not process request", e, Response.Status.INTERNAL_SERVER_ERROR);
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
                    .accessDate(Integer.valueOf(now.format(INBOUND_XML_DATE_FORMATTER)))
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
            throw new WebApplicationException("Could not process request", e, Response.Status.BAD_REQUEST);
        }
    }

}
