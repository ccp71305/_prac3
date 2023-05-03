package com.inttra.mercury.bl.resources;

import com.google.common.base.Strings;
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
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

@Singleton
@Path("/ebl")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EblProviderDocumentResource {

    private final EblProviderDocumentService eblProviderDocumentService;

    @Inject
    public EblProviderDocumentResource(EblProviderDocumentService eblProviderDocumentService) {
        this.eblProviderDocumentService = eblProviderDocumentService;
    }

    @GET
    // TODO : add role
    @Path("/documents/summery")
    public List<EblDocument> getEblProviderDocuments(
            @Context SecurityContext sc,
            @QueryParam("fromDate") String fromDate,
            @QueryParam("toDate") String toDate,
            @QueryParam("onlyMyPossession") boolean onlyMyPossession) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        if (Strings.isNullOrEmpty(fromDate) || Strings.isNullOrEmpty(toDate)) {
            throw new BadRequestException("fromDate and toDate parameter is mandatory");
        }
        return eblProviderDocumentService.getEblDocumentSummery(actor.getCompanyId(), fromDate, toDate, onlyMyPossession);
    }

    @GET
    // TODO : add role
    @Path("/documents/file/{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getEblDocuments(
            @Context SecurityContext sc,
            @PathParam("id") String id) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        if (Strings.isNullOrEmpty(id)) {
            throw new BadRequestException("id is mandatory");
        }
        EblDocument document = eblProviderDocumentService.loadEblDocumentFile(actor.getCompanyId(), id);
        if (document == null) {
            throw new NotFoundException("document not found for " + id);
        }
        InputStream inputStream = new ByteArrayInputStream(document.getDocument());
        String fileName = document.getDocumentId() + ".pdf";
        return Response.ok(inputStream)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .build();
    }

    @POST
    @RolesAllowed({"EBL_TRANSACT", "NETWORK_ADMIN"})
    @Path("/wavebl/incomingTitleDocument")
    public Response incomingTitleDocument(
            @Context SecurityContext sc,
            String titleDocumentSummaryADtoJson) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        log.info("incoming document json : {}", titleDocumentSummaryADtoJson);
        TitleDocumentSummaryADto titleDocumentSummaryADto = JsonSupport.fromJson(titleDocumentSummaryADtoJson, TitleDocumentSummaryADto.class);
        validateDocument(titleDocumentSummaryADto);
        EblDocument document = eblProviderDocumentService.saveIncomingDocument(titleDocumentSummaryADto, new Audit(actor));
        log.info("incoming document with [id: {}, inttraCompanyId: {}] saved", document.getHashKey(), titleDocumentSummaryADto.getThirdPartyId());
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
        validateDocument(titleDocumentSummaryADto);
        EblDocument document = eblProviderDocumentService.saveOutgoingDocument(titleDocumentSummaryADto, new Audit(actor));
        log.info("outgoing document with [id: {}, inttraCompanyId: {}] saved", document.getHashKey(), titleDocumentSummaryADto.getThirdPartyId());
        return Response.ok().build();
    }

    private void validateDocument(TitleDocumentSummaryADto titleDocumentSummaryADto) {
        byte[] base64EncodedDocument = titleDocumentSummaryADto.getDocument();
        if (base64EncodedDocument == null || base64EncodedDocument.length == 0) {
            throw new BadRequestException("Document is empty");
        }
        if (titleDocumentSummaryADto.getThirdPartyId() == null) {
            throw new BadRequestException("Inttra Company Id is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getDocumentId())) {
            throw new BadRequestException("Document Id is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getEblNumber())) {
            throw new BadRequestException("EBL Number is empty");
        }
        if (titleDocumentSummaryADto.getTimestamp() == null) {
            throw new BadRequestException("Processing timestamp is empty");
        }
    }

}
