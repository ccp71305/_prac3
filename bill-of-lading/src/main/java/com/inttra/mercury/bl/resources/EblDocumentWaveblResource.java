package com.inttra.mercury.bl.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.service.providers.WaveblDocumentService;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Base64;

@Singleton
@Path("/ebl/wavebl")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EblDocumentWaveblResource {

    private final WaveblDocumentService waveblDocumentService;

    @Inject
    public EblDocumentWaveblResource(WaveblDocumentService waveblDocumentService) {
        this.waveblDocumentService = waveblDocumentService;
    }

    @GET
    @RolesAllowed({"EBL_ACTION_USER", "NETWORK_ADMIN", "COMPANY_USER_ADMIN", "800020"})
    @Path("/actionpage/{id}")
    public String getLightWaveUrl(
            @Context SecurityContext sc,
            @PathParam("id") String id) {
        User user = (User) sc.getUserPrincipal();
        if (Strings.isNullOrEmpty(id)) {
            throw new BadRequestException("id is mandatory");
        }
        return waveblDocumentService.generateActionPageUrl(user.getCompanyId(), user.getLoginName(), id);
    }

    @POST
    @RolesAllowed({"EBL_TRANSACT", "NETWORK_ADMIN"})
    @Path("/incomingTitleDocument")
    public Response incomingTitleDocument(
            @Context SecurityContext sc,
            String titleDocumentSummaryADtoJson) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        log.info("incoming document json : {}", titleDocumentSummaryADtoJson);
        //TODO : validate wavebl provider name
        //TODO: ability to reprocess failed payload string
        TitleDocumentSummaryADto titleDocumentSummaryADto = JsonSupport.fromJson(titleDocumentSummaryADtoJson, TitleDocumentSummaryADto.class);
        validateDocument(titleDocumentSummaryADto);
        EblDocument document = waveblDocumentService.saveIncomingDocument(titleDocumentSummaryADto, new Audit(actor));
        log.info("incoming document with id: {}, inttraCompanyId: {} saved", document.getHashKey(), titleDocumentSummaryADto.getThirdPartyId());
        return Response.ok().build();
    }

    @POST
    @RolesAllowed({"EBL_TRANSACT", "NETWORK_ADMIN"})
    @Path("/outgoingTitleDocument")
    public Response outgoingTitleDocument(
            @Context SecurityContext sc,
            String titleDocumentSummaryADtoStr) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        log.info("outgoing document json : {}", titleDocumentSummaryADtoStr);
        //TODO : validate wavebl provider name
        //TODO: reprocess failed payload string
        TitleDocumentSummaryADto titleDocumentSummaryADto = JsonSupport.fromJson(titleDocumentSummaryADtoStr, TitleDocumentSummaryADto.class);
        validateDocument(titleDocumentSummaryADto);
        EblDocument document = waveblDocumentService.saveOutgoingDocument(titleDocumentSummaryADto, new Audit(actor));
        log.info("outgoing document with id: {}, inttraCompanyId: {} saved", document.getHashKey(), titleDocumentSummaryADto.getThirdPartyId());
        return Response.ok().build();
    }

    private void validateDocument(TitleDocumentSummaryADto titleDocumentSummaryADto) {
        byte[] base64EncodedDocument = titleDocumentSummaryADto.getDocument();
        byte[] base64EncodedDocumentMachineData = titleDocumentSummaryADto.getDocumentMachineData();
        if (ArrayUtils.isEmpty(base64EncodedDocument) && ArrayUtils.isEmpty(base64EncodedDocumentMachineData)) {
            throw new BadRequestException("Document and DocumentMachineData are empty");
        }
        if (!ArrayUtils.isEmpty(base64EncodedDocument)) {
            try {
                Base64.getDecoder().decode(base64EncodedDocument);
            } catch (Exception e) {
                log.error("Unable to decode document");
                throw new BadRequestException("Not able to decode document");
            }
        }
        if (!ArrayUtils.isEmpty(base64EncodedDocumentMachineData)) {
            try {
                Base64.getDecoder().decode(base64EncodedDocumentMachineData);
            } catch (Exception e) {
                log.error("Unable to decode documentMachineData");
                throw new BadRequestException("Not able to decode documentMachineData");
            }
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
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getStatus())) {
            throw new BadRequestException("Status is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getConsigneeName())) {
            throw new BadRequestException("ConsigneeName is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getShipperName())) {
            throw new BadRequestException("ShipperName is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getIssuerName())) {
            throw new BadRequestException("IssuerName is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getFrom())) {
            throw new BadRequestException("From is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getTo())) {
            throw new BadRequestException("To is empty");
        }
        if (Strings.isNullOrEmpty(titleDocumentSummaryADto.getAccessToken())) {
            throw new BadRequestException("AccessToken is empty");
        }
    }

}
