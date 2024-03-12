package com.inttra.mercury.webbl.resource;

import com.amazonaws.services.sqs.model.Message;
import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.model.BLVersion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Singleton;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.mockito.Mockito;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Web BL", description = "Web BL Service APIs")
@Singleton
public class WebBLResource {

    WebBLPDFInboundProcessorTask webBLPDFInboundProcessorTask;

    @Inject
    public WebBLResource(WebBLPDFInboundProcessorTask webBLPDFInboundProcessorTask) {
        this.webBLPDFInboundProcessorTask = webBLPDFInboundProcessorTask;
    }


    @GET
    @Timed
    @Path("/{blNumber}")
    @Operation(summary = "Retrieve webbl by bl number. ")
    @Parameters({@Parameter(name = "Authorization", description = "Provide your access token for authorization", required = true, example = "Bearer <your-token-here>", in = ParameterIn.HEADER)})
    public BLVersion getBillofLading(@Context SecurityContext sc,
                                     @PathParam("blNumber") String blNumber) throws Exception {
        Consumer<Message> successCallback = mock(Consumer.class);
        Message message = Mockito.mock(Message.class);
        when(message.getBody()).thenReturn(WebBLResource.loadResource("meta_data.json"));
        Future<?> f =  webBLPDFInboundProcessorTask.process(List.of(message), successCallback);
        return BLVersion.builder().build();
    }

    public static String loadResource(String fileName) throws Exception {
        try (InputStream inputStream = WebBLResource.class.getClassLoader().getResourceAsStream(fileName)) {
            return IOUtils.toString(inputStream, Charset.defaultCharset());
        } catch (Exception e) {
            throw e;
        }
    }

    public static void main(String... args) {
        System.out.println(UUID.randomUUID());
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        System.out.println(expiresOn.toInstant().toEpochMilli());
        System.out.println(String.format("m_%d_%s_%s", System.currentTimeMillis(), "FinalTransmission",
                Strings.nullToEmpty("612661")));
    }
}
