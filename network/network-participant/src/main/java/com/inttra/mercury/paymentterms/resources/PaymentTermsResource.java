package com.inttra.mercury.paymentterms.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermStatusType;
import com.inttra.mercury.paymentterms.model.PaymentTermsPopup;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;
import com.inttra.mercury.paymentterms.service.PaymentTermsService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.util.Date;

import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/participant/paymentterms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class PaymentTermsResource {

    private PaymentTermsService paymentTermsService;
    private MercuryCompanyService mercuryCompanyService;

    @Inject
    public PaymentTermsResource(PaymentTermsService paymentTermsService, MercuryCompanyService mercuryCompanyService) {
        this.mercuryCompanyService = mercuryCompanyService;
        this.paymentTermsService = paymentTermsService;

    }

    @POST
    @Timed
    @Path("/enroll")
    public CompanyPaymentTerms enrollCompany(@Context SecurityContext securityContext, CompanyPaymentTerms companyPaymentTerms) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);

        }
        validatePaymentTerms(companyPaymentTerms,true);
        log.info("PaymentTerms:enroll for request {} ",companyPaymentTerms);
        paymentTermsService.enrollCompany(companyPaymentTerms, inttraPrincipal);
        return companyPaymentTerms;
    }

    @PUT
    @Timed
    @Path("/enroll")
    public CompanyPaymentTerms updateEnrollment(@Context SecurityContext securityContext, CompanyPaymentTerms companyPaymentTerms) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);

        }
        if(companyPaymentTerms.getEnrolledDate()==null && companyPaymentTerms.getDeadlineDate() ==null && StringUtils.isBlank(companyPaymentTerms.getEnrollmentStatus())){
            throw new WebApplicationException("Request missing all update fields", Response.Status.BAD_REQUEST);
        }
        validatePaymentTerms(companyPaymentTerms,false);

        int networkParticipantId= companyPaymentTerms.getNetworkParticipantId();
        CompanyPaymentTerms existingCompanyPaymentTerms =paymentTermsService.getCompanyPaymentTerms(networkParticipantId);
        if (StringUtils.isNotBlank(companyPaymentTerms.getEnrollmentStatus())) {
            if (!(PaymentTermStatusType.ENROLLED.getStatus().equals(companyPaymentTerms.getEnrollmentStatus()) || PaymentTermStatusType.UNENROLLED.getStatus().equals(companyPaymentTerms.getEnrollmentStatus()))) {
                throw new WebApplicationException("Invalid Enrollment Status . Allowed values are  " + PaymentTermStatusType.ENROLLED.getStatus() + " , " + PaymentTermStatusType.UNENROLLED.getStatus(), Response.Status.BAD_REQUEST);
            }
        }
        log.info("PaymentTerms:enroll for request {} ",companyPaymentTerms);
        paymentTermsService.updateCompanyPaymentTerms(companyPaymentTerms, existingCompanyPaymentTerms,inttraPrincipal);
        return companyPaymentTerms;
    }
    @GET
    public PaymentTermsPopup getPaymentTerms(@Context SecurityContext securityContext) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        User loggedInUser = (User) inttraPrincipal;
        int userId = loggedInUser.isLegacyUser() ? loggedInUser.getLegacyUserId() : loggedInUser.getUserId();
        return paymentTermsService.getPaymentTerms(userId, loggedInUser.getCompanyId(), loggedInUser.isLegacyUser());
    }

    @GET
    @Path("/contextswitch")
    public Boolean isContextSwitchAllowed(@Context SecurityContext securityContext, @QueryParam("switchCompanyId") Integer switchCompanyId, @QueryParam("switchUserId") Integer switchUserId) {
       log.info("PaymentTerms : isContextSwitchAllowed switchCompanyId {} switchUserId {} ",switchCompanyId,switchUserId);
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (switchCompanyId == null) {
            throw new WebApplicationException("Company Id or User Id missing.", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(String.valueOf(switchCompanyId));
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);

        }
        if (paymentTermsService.contextSwitchAllowed(switchCompanyId, switchUserId,networkParticipant.getId())) {
            return true;
        } else {
            throw new WebApplicationException("Payment Terms not accepted. Cannot perform the Switch.", Response.Status.FORBIDDEN);
        }
    }

    @POST
    @Path("/accept")
    public PaymentTermsPopup acceptPaymentTerms(@Context SecurityContext securityContext) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        User loggedInUser = (User) inttraPrincipal;
        int userId = loggedInUser.isLegacyUser() ? loggedInUser.getLegacyUserId() : loggedInUser.getUserId();
        log.info("Payment Terms accepted by UserId {} isLegacyUser {}  ",userId,loggedInUser.isLegacyUser());
        return paymentTermsService.acceptPaymentTerms(userId, loggedInUser.getCompanyId(), loggedInUser.isLegacyUser(), inttraPrincipal, loggedInUser);
    }


    @PUT
    @Path("/unaccept/{userId}")
    public UserPaymentTerms unacceptUserPaymentTerms(@Context SecurityContext securityContext, @PathParam("userId") int userId) {

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);

        }
        if (userId == 0) {
            throw new WebApplicationException("UserId should not be empty.", Response.Status.BAD_REQUEST);

        }

        log.info("UserPaymentTerms Un-Accepted request by Admin UserId {} for Company User Id {} ", inttraPrincipal.getId(), userId);
        return paymentTermsService.unacceptUserPaymentTerms(inttraPrincipal, userId);
    }

    @PUT
    @Path("/company/unenroll/{inttraCompanyId}")
    public CompanyPaymentTerms unEnrollCompanyPaymentTerms(@Context SecurityContext securityContext, @PathParam("inttraCompanyId") String inttraCompanyId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);

        }
        if (StringUtils.isBlank(inttraCompanyId)) {
            throw new WebApplicationException("InttraCompanyId should not be empty.", Response.Status.BAD_REQUEST);
        }
        if(!StringUtils.isNumeric(inttraCompanyId)){
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);

        }
        CompanyPaymentTerms existingPaymentTerms = paymentTermsService.getCompanyPaymentTerms(networkParticipant.getId());
        if (existingPaymentTerms == null) {
            throw new WebApplicationException("No enrollment info found for company.", Response.Status.BAD_REQUEST);
        }
        log.info("Company {}  Un-Enroll Request  by Admin UserId {} ",inttraCompanyId,inttraPrincipal.getId());

        paymentTermsService.unEnrollCompanyPaymentTerms(existingPaymentTerms, inttraPrincipal, existingPaymentTerms.getEnrollmentStatus());
        return existingPaymentTerms;
    }
    @PUT
    @Path("/company/unaccept/{inttraCompanyId}")
    public CompanyPaymentTerms unacceptCompanyPaymentTerms(@Context SecurityContext securityContext, @PathParam("inttraCompanyId") String inttraCompanyId){
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if (!INTTRA_COMPANY_ID.equalsIgnoreCase(inttraPrincipal.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        if (StringUtils.isBlank(inttraCompanyId)) {
            throw new WebApplicationException("InttraCompanyId should not be empty.", Response.Status.BAD_REQUEST);
        }
        if(!StringUtils.isNumeric(inttraCompanyId)){
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);

        }
        CompanyPaymentTerms existingPaymentTerms = paymentTermsService.getCompanyPaymentTerms(networkParticipant.getId());
        if (existingPaymentTerms == null) {
            throw new WebApplicationException("No enrollment info found for company.", Response.Status.BAD_REQUEST);
        }
        if(existingPaymentTerms.getAcceptedDate() ==null || !existingPaymentTerms.isPaymentTermsAccepted()){
            throw new WebApplicationException("Company Payment Terms not accepted yet.", Response.Status.BAD_REQUEST);
        }
        log.info("CompanyPaymentTerms Un-Accepted by Admin UserId {} for Company Id {} ",inttraPrincipal.getId(),inttraCompanyId);

        paymentTermsService.unacceptCompanyPaymentTerms(existingPaymentTerms, inttraPrincipal, existingPaymentTerms.getAcceptedDate());
        return existingPaymentTerms;
    }
    @GET
    @Path("/company/summary/{networkParticipantId}")
    public CompanyPaymentTerms getPaymentTermsSummary(@Context SecurityContext securityContext,@PathParam("networkParticipantId") int networkParticipantId){
        CompanyPaymentTerms existingPaymentTerms = paymentTermsService.getCompanyPaymentTermDetails(networkParticipantId);
        return existingPaymentTerms;
    }

    @GET
    @Path("/company/details/{networkParticipantId}")
    public CompanyPaymentTerms getPaymentTermsDetails(@Context SecurityContext securityContext,@PathParam("networkParticipantId") int networkParticipantId){
        CompanyPaymentTerms existingPaymentTerms = paymentTermsService.getCompanyPaymentTermDetails(networkParticipantId);
        return existingPaymentTerms;
    }

    private void validatePaymentTerms(CompanyPaymentTerms companyPaymentTerms,boolean isCreate) {
        if (StringUtils.isBlank(companyPaymentTerms.getInttraCompanyId())) {
            throw new WebApplicationException("InttraCompanyId should not be empty.", Response.Status.BAD_REQUEST);
        }

        validateDate(companyPaymentTerms.getEnrolledDate(), "Enrollment Date",isCreate);
        validateDate(companyPaymentTerms.getDeadlineDate(), "Deadline Date",isCreate);
        if (companyPaymentTerms.getDeadlineDate() != null && companyPaymentTerms.getEnrolledDate() != null
                && companyPaymentTerms.getDeadlineDate().before(companyPaymentTerms.getEnrolledDate())) {
            throw new WebApplicationException("Deadline date should not be earlier than Enrollment date.", Response.Status.BAD_REQUEST);
        }
        if(!StringUtils.isNumeric(companyPaymentTerms.getInttraCompanyId())){
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);
        }
        NetworkParticipant networkParticipant = mercuryCompanyService.getNetworkParticipantByInttraCompanyId(companyPaymentTerms.getInttraCompanyId());
        if (networkParticipant == null) {
            throw new WebApplicationException("Invalid InttraCompanyId.", Response.Status.BAD_REQUEST);

        }else{
            if(isCreate && "Inactive".equalsIgnoreCase(networkParticipant.getStatus())){
                throw new WebApplicationException("Company is Inactive. Cannot Enroll.", Response.Status.BAD_REQUEST);
            }
        }
        CompanyPaymentTerms existingPaymentTerms = paymentTermsService.getCompanyPaymentTermDetails(networkParticipant.getId());
        if (existingPaymentTerms != null && isCreate) {
            throw new WebApplicationException("Company already enrolled for Payment Terms.", Response.Status.BAD_REQUEST);
        }else if(existingPaymentTerms==null && !isCreate){
            throw new WebApplicationException("No Enrollment found for Company.", Response.Status.BAD_REQUEST);
        }
        companyPaymentTerms.setNetworkParticipantId(networkParticipant.getId());

    }

    private void validateDate(Date date, String dateType, boolean isCreate) {
        Date currentDate = DateUtils.truncate(new Date(), java.util.Calendar.DAY_OF_MONTH);
        if(isCreate) {
            if (date == null) {
                throw new WebApplicationException(dateType + " must be provided.", Response.Status.BAD_REQUEST);
            }
        }

        if (date!=null && date.before(currentDate)) {
            throw new WebApplicationException("Invalid " + dateType, Response.Status.BAD_REQUEST);
        }
    }
}
