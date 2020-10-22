package com.inttra.mercury.rps.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;

@Slf4j
@Singleton
public class RestrictedPartyScreeningService {

    private final ServiceDefinition rpsServiceDefinition;
    private final Client client;


    @Inject
    public RestrictedPartyScreeningService(final ServiceDefinition rpsServiceDefinition) {
        this.rpsServiceDefinition = rpsServiceDefinition;

        HttpAuthenticationFeature feature = HttpAuthenticationFeature.basicBuilder()
                .nonPreemptive()
                .credentials(rpsServiceDefinition.getClientId(), rpsServiceDefinition.getClientSecret())
                .build();

        ClientConfig clientConfig = new ClientConfig();
        clientConfig.register(feature) ;

        this.client = ClientBuilder.newClient(clientConfig);
    }

    public PartnerOutboundResponse screenParty(PartnerInboundRequest inbound) {
        String inbound_Xml = buildInboundXml(inbound);
        long startTime = System.currentTimeMillis();
        Response response = this.client
                                .target(rpsServiceDefinition.getUri())
                                .request()
                                .post(Entity.entity(inbound_Xml, MediaType.APPLICATION_XML_TYPE));
        log.info(String.format("Time taken to screen partnerId %s is %s ms", inbound.getPartner_Id(), System.currentTimeMillis() - startTime));
        if(Response.Status.OK.getStatusCode() == response.getStatus()) {
            return response.readEntity(PartnerOutboundResponse.class);
        }
        else {
            String error = String.format("Error: During RPS API Call.. ResponseCode %s , Message : %s", response.getStatusInfo().getStatusCode(), response.getStatusInfo().getReasonPhrase());
            log.error(error);
            throw new RuntimeException(error);
        }
    }

    public String buildInboundXml(PartnerInboundRequest inbound) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(PartnerInboundRequest.class);
            Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
            jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter sw = new StringWriter();

            //Write XML to StringWriter
            jaxbMarshaller.marshal(inbound, sw);
            return sw.toString();
        } catch (Exception e) {
            log.error("Error while generating Xml request: ", e);
            throw new BadRequestException(e);
        }
    }
}
