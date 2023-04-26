package com.inttra.mercury.bl.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.service.EblProviderDocumentService;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;

@Singleton
@Path("/ebl")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EblProviderDocumentResource {

    private EblProviderDocumentService eblProviderDocumentService;

    @Inject
    public EblProviderDocumentResource(EblProviderDocumentService eblProviderDocumentService) {
        this.eblProviderDocumentService = eblProviderDocumentService;
    }

    @GET
    @Path("/documents")
    public List<EblDocument> getEblProviderDocuments(
            @Context SecurityContext sc,
            @QueryParam("fromDate") String fromDate,
            @QueryParam("endDate") String endDate) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        // TODO : implement document search api
        return Collections.emptyList();
    }

    @POST
    @RolesAllowed({"EBL_TRANSACT", "NETWORK_ADMIN"})
    @Path("/wavebl/incomingTitleDocument")
    public Response incomingTitleDocument(
            @Context SecurityContext sc,
            TitleDocumentSummaryADto titleDocumentSummaryADto) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        log.info("incoming document json : {}", JsonSupport.toJsonString(titleDocumentSummaryADto));
        Audit audit = new Audit(actor);
        eblProviderDocumentService.validateDocument(titleDocumentSummaryADto);
        eblProviderDocumentService.saveIncomingDocument(titleDocumentSummaryADto, audit);
        return Response.ok().build();
    }

    @POST
    @RolesAllowed({"EBL_TRANSACT", "NETWORK_ADMIN"})
    @Path("/wavebl/outgoingTitleDocument")
    public Response outgoingTitleDocument(
            @Context SecurityContext sc,
            TitleDocumentSummaryADto titleDocumentSummaryADto) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        log.info("outgoing document json : {}", JsonSupport.toJsonString(titleDocumentSummaryADto));
        Audit audit = new Audit(actor);
        eblProviderDocumentService.validateDocument(titleDocumentSummaryADto);
        eblProviderDocumentService.saveOutgoingDocument(titleDocumentSummaryADto, audit);
        return Response.ok().build();
    }

}
