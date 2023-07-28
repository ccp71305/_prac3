package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.common.model.Container;
import com.inttra.mercury.visibility.inbound.service.ContainerTrackingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;

@Path("/")
@Slf4j
@Deprecated
public class VisibilityResource {

    private final ContainerTrackingService containerTrackingService;

    @Inject
    public VisibilityResource(ContainerTrackingService containerTrackingService) {
        this.containerTrackingService = containerTrackingService;
    }

    @GET
    @Timed
    @Path("/containers")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> getContainers(@Context SecurityContext sc,
                                         @QueryParam("inttra_reference") String inttraReference,
                                         @QueryParam("bill_of_lading") String billOfLading,
                                         @QueryParam("booking_number") String bookingNumber,
                                         @QueryParam("equipment_id") String equipmentId,
                                         @QueryParam("broad_search_key") String broadSearchKey) {
        final InttraPrincipal principal = (InttraPrincipal) sc.getUserPrincipal();
        Integer companyId = principal.getCompanyId();
        if (inttraReference != null) {
            return containerTrackingService.searchContainerEventsByBkInttraReference(toUpperCaseAndTrim(inttraReference), companyId);
        } else if (bookingNumber != null) {
            return containerTrackingService.searchContainerEventsByBookingNumber(toUpperCaseAndTrim(bookingNumber), companyId);
        } else if (billOfLading != null) {
            return containerTrackingService.searchContainerEventsByBillOfLading(toUpperCaseAndTrim(billOfLading), companyId);
        } else if (equipmentId != null) {
            return containerTrackingService.searchContainerEventsByEquipmentId(toUpperCaseAndTrim(equipmentId), companyId);
        } else if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(toUpperCaseAndTrim(broadSearchKey), companyId);
        }
        return Collections.emptyList();
    }

    private static String toUpperCaseAndTrim(String input) {
        if (StringUtils.isBlank(input)) {
            throw new WebApplicationException("No event found", Response.Status.NOT_FOUND);
        }
        return input.trim().toUpperCase();
    }

}
