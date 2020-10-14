package com.inttra.mercury.rps.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rps.model.PartnerInbound;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.InvocationCallback;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;
import java.util.concurrent.Future;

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

    public String screenParty(PartnerInbound inbound) {
        String inbound_Xml = buildInboundXml(inbound);
        final StringBuilder sb = new StringBuilder();
        try {
            Future<Response> responseFuture =  client.target(rpsServiceDefinition.getUri())
                    .request()
                    .async()
                    .post(Entity.entity(inbound_Xml, MediaType.APPLICATION_XML_TYPE), new InvocationCallback<Response>() {

                        @Override
                        public void completed(Response response) {
                            System.out.println(response.readEntity(String.class));
                            sb.append(response.readEntity(String.class));
                        }

                        @Override
                        public void failed(Throwable throwable) {
                            sb.append(throwable.toString());
                        }
                    });
            String responeStr = sb.toString();
            return responeStr;
        }
        catch (Exception ex){
            log.error("Exception during RPS call: " , ex);
            throw new RuntimeException(ex);
        }

    }

    public String buildInboundXml(PartnerInbound inbound) {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(PartnerInbound.class);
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
