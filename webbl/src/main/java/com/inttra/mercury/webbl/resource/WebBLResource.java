package com.inttra.mercury.webbl.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.util.Json;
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
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


@Path("/")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Web BL", description = "Web BL Service APIs")
@Singleton
public class WebBLResource {

    private final ElasticSearchService elasticSearchService;
    private final BLDao dao;
    WebBLPDFInboundProcessorTask webBLPDFInboundProcessorTask;

    @Inject
    public WebBLResource(WebBLPDFInboundProcessorTask webBLPDFInboundProcessorTask, ElasticSearchService elasticSearchService, BLDao dao) {
        this.webBLPDFInboundProcessorTask = webBLPDFInboundProcessorTask;
        this.elasticSearchService = elasticSearchService;
        this.dao = dao;
    }


    @GET
    @Timed
    @Path("/{carrierId}/{blNumber}")
    @Operation(summary = "Retrieve webbl by bl number. ")
    @Parameters({@Parameter(name = "Authorization", description = "Provide your access token for authorization", required = true, example = "Bearer <your-token-here>", in = ParameterIn.HEADER)})
    public Response getBillofLading(@Context SecurityContext sc,
                                    @PathParam("blNumber") String blNumber, @PathParam("carrierId") Integer carrierId) {

        InttraPrincipal currentUser = (InttraPrincipal) sc.getUserPrincipal();
        if (currentUser != null && currentUser.getCompanyId() != 1000) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        Optional<BLSearchResult> searchResult = elasticSearchService.findBillOfLadingIdByReference(Reference.builder().referenceValue(blNumber).referenceType(ReferenceType.BillOfLadingNumber).build(), carrierId);
        if (searchResult.isPresent()) {
            BLVersion blVersion = getRelavantBLVersion(dao.load(searchResult.get().getId()));
            if (blVersion != null) {
                return Response.ok(Json.fromJsonString(blVersion.getMessage(), BLContract.class)).build();
            }
        }

        return Response.status(Response.Status.NOT_FOUND).build();
    }

    private BLVersion getRelavantBLVersion(List<BLVersion> blVersions) {
        BLVersion blVersion = null;
        if (blVersions != null && !blVersions.isEmpty()) {
            if (blVersions.size() == 1) {
                blVersion = blVersions.get(0);
            } else {
                Optional<BLVersion> finalBLVersion = blVersions.stream()
                        .filter(bl -> bl.getSequenceNumber().contains("FinalTransmission"))
                        .max(Comparator.comparing(BLVersion::getExpiresOn));
                blVersion = finalBLVersion.orElseGet(() -> blVersions.stream().max(Comparator.comparing(BLVersion::getExpiresOn)).orElse(null));

            }
        }
        return blVersion;
    }
}