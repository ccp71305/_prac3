package com.inttra.mercury.bl.resources;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.service.EblDocumentCommonService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.GET;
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
    // TODO : add role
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
    // TODO : add role
    @Path("/history/{eblNumber}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<EblDocument> getEblProviderDocumentsHistory(
            @Context SecurityContext sc,
            @PathParam("eblNumber") String eblNumber) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return eblDocumentCommonService.getEblDocumentHistory(eblNumber, actor.getCompanyId());
    }

    @GET
    // TODO : add role
    @Path("/file/{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response getEblDocuments(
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

//    /**
//     * TODO : update document in case of prod data issue
//     */
//    @POST
//    //@RolesAllowed({"NETWORK_ADMIN"})
//    @Path("/update/{id}/{fieldName}/{value}")
//    public EblDocument updateDocument(
//            @Context SecurityContext sc,
//            @PathParam("id") String id,
//            @PathParam("fieldName") String fieldName,
//            @PathParam("value") String value) {
//        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
//        EblDocument eblDocument = new EblDocument();
//        eblDocument.setHashKey(id);
//        try {
//            Field field = eblDocument.getClass().getDeclaredField(fieldName);
//            field.setAccessible(true);
//            field.set(eblDocument, value);
//            return eblDocumentCommonService.updateDocument(eblDocument, new Audit(actor));
//        } catch (Exception e) {
//            log.error("able able to set value for " + id, e);
//            throw new NotFoundException("not able to set value for " + id);
//        }
//    }
}
