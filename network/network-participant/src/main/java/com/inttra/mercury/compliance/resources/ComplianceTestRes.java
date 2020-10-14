package com.inttra.mercury.compliance.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.Contact;
import com.inttra.mercury.rps.model.ContactType;
import com.inttra.mercury.rps.model.EndUserDesignationType;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerIn;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.PartnerType;
import com.inttra.mercury.rps.model.PartnerTypeType;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import lombok.extern.java.Log;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.Collections;
import java.util.concurrent.ExecutionException;

@Singleton
@Path("/compliancetest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class ComplianceTestRes {

    private RestrictedPartyScreeningService restrictedPartyScreeningService;

    @Inject
    public ComplianceTestRes(RestrictedPartyScreeningService restrictedPartyScreeningService) {
        this.restrictedPartyScreeningService = restrictedPartyScreeningService;
    }


    @POST
    @Timed
    public PartnerOutboundResponse postComplianceCallToRps() throws ExecutionException, InterruptedException {

        IntegrationMessageControl integrationMessageControl = IntegrationMessageControl.builder()
                .action(Action.PARTIAL_UPDATE)
                .businessKey(BusinessKey.builder().partnerId("878787").build())
                .build();
        PartnerIn partnerIn = PartnerIn.builder()
                .addressLine1("12A")
                .addressLine2("Victory Ave")
                .city("Parsippany")
                .countryCode("US")
                .active("Y")
                .name("INTTRA International")
                .postalCode("07054")
                .partnerId("878787")
                .skipNewDPL("Y")
                .endUserDesignation(EndUserDesignationType.CIVIL)
                .contacts(Collections.singletonList(Contact.builder().contactName("test").contactType(ContactType.IC).email("sandeep.gonthkar@inttra.com").build()))
                .partnerTypes(Collections.singletonList(PartnerType.builder().partnerType(PartnerTypeType.SHIP_TO).build()))
                .build();

        PartnerInboundRequest inbound = PartnerInboundRequest.builder()
                .integrationMessageControl(integrationMessageControl)
                .partnerIn(partnerIn)
                .build();

        return restrictedPartyScreeningService.screenParty(inbound);
    }
}
