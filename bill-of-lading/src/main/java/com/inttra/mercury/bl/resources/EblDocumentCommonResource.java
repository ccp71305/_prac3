package com.inttra.mercury.bl.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.service.EblDocumentCommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Singleton
@Path("/ebl/documents")
@Slf4j
public class EblDocumentCommonResource {

    public static final int MAX_DAYS_RANGE = 90;
    private final EblDocumentCommonService eblDocumentCommonService;

    @Inject
    public EblDocumentCommonResource(EblDocumentCommonService eblDocumentCommonService) {
        this.eblDocumentCommonService = eblDocumentCommonService;
    }

    @GET
    @RolesAllowed({"EBL_ACTION_USER", "NETWORK_ADMIN", "COMPANY_USER_ADMIN", "800020"})
    @Path("/summary")
    @Produces(MediaType.APPLICATION_JSON)
    public List<EblDocument> getEblProviderDocuments(
            @Context SecurityContext sc,
            @QueryParam("fromDate") String fromDate,
            @QueryParam("toDate") String toDate,
            @QueryParam("onlyMyPossession") boolean onlyMyPossession) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        if (Strings.isNullOrEmpty(fromDate) || Strings.isNullOrEmpty(toDate)) {
            throw new BadRequestException("fromDate and toDate parameter is mandatory");
        }
        DateTimeFormatter isoFormat = DateTimeFormatter.ISO_DATE_TIME;
        OffsetDateTime fromUTCDate = OffsetDateTime.parse(fromDate + "T00:00:00Z", isoFormat);
        OffsetDateTime toUTCDate = OffsetDateTime.parse(toDate + "T23:59:59Z", isoFormat);
        if (toUTCDate.minusDays(MAX_DAYS_RANGE).isAfter(fromUTCDate)) {
            throw new BadRequestException("Date range is more than 90 days");
        }
        return eblDocumentCommonService.getEblDocumentSummery(actor.getCompanyId(), fromUTCDate, toUTCDate, onlyMyPossession);
    }

    @GET
    @RolesAllowed({"EBL_ACTION_USER", "NETWORK_ADMIN", "COMPANY_USER_ADMIN", "800020"})
    @Path("/history/{eblNumber}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<EblDocument> getEblProviderDocumentsHistory(
            @Context SecurityContext sc,
            @PathParam("eblNumber") String eblNumber) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return eblDocumentCommonService.getEblDocumentHistory(eblNumber, actor.getCompanyId());
    }

    @GET
    @RolesAllowed({"EBL_ACTION_USER", "NETWORK_ADMIN", "COMPANY_USER_ADMIN", "800020"})
    @Path("/downloadfile/{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadEblDocuments(
            @Context SecurityContext sc,
            @PathParam("id") String id) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        if (Strings.isNullOrEmpty(id)) {
            throw new BadRequestException("id is mandatory");
        }
        EblDocument eblDocument = eblDocumentCommonService.loadEblDocumentFile(actor.getCompanyId(), id);
        if (eblDocument == null || ArrayUtils.isEmpty(eblDocument.getDocument())) {
            return Response.noContent().build();
        } else {
            InputStream inputStream = new ByteArrayInputStream(eblDocument.getDocument());
            String fileName = eblDocument.getEblNumber() + eblDocument.getDocumentType().getFileSuffix();
            return Response.ok(inputStream)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .build();
        }
    }

}
