package com.inttra.mercury.paymentterms.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermStatusType;
import com.inttra.mercury.paymentterms.model.PaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTermsPopup;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;
import com.inttra.mercury.paymentterms.persistence.PaymentTermsDao;
import com.inttra.mercury.user.service.MercuryUserService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.mybatis.guice.transactional.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class PaymentTermsService {

    public static final String COMPANY_USER_ADMIN = "COMPANY_USER_ADMIN";

    private PaymentTermsDao paymentTermsDao;

    private AuditTrailService auditTrailService;

    private MercuryUserService mercuryUserService;

    private String dateFormat = "yyyy-MM-dd";

    private String timeStampFormat = "yyyy-MM-dd HH:mm:ss";

    @Inject
    public PaymentTermsService(PaymentTermsDao paymentTermsDao, AuditTrailService auditTrailService, MercuryUserService mercuryUserService) {
        this.paymentTermsDao = paymentTermsDao;
        this.auditTrailService = auditTrailService;
        this.mercuryUserService = mercuryUserService;

    }


    public CompanyPaymentTerms enrollCompany(CompanyPaymentTerms companyPaymentTerms, InttraPrincipal inttraPrincipal) {
        Date modifiedDate = new Date();
        companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
        companyPaymentTerms.setCreatedBy(inttraPrincipal.calcFullName());
        companyPaymentTerms.setCreatedDate(modifiedDate);
        companyPaymentTerms.setLastModifiedDate(modifiedDate);
        companyPaymentTerms.setEnrollmentStatus(PaymentTermStatusType.ENROLLED.getStatus());
        paymentTermsDao.enrollCompany(companyPaymentTerms);

        PaymentTerms paymentTerms = new PaymentTerms();
        paymentTerms.setCompanyPaymentTermsId(companyPaymentTerms.getId());
        paymentTerms.setEnrolledDate(companyPaymentTerms.getEnrolledDate());
        paymentTerms.setEnrollmentStatus(companyPaymentTerms.getEnrollmentStatus());
        paymentTerms.setDeadlineDate(companyPaymentTerms.getDeadlineDate());
        paymentTerms.setCompanyTermsAccepted(companyPaymentTerms.isPaymentTermsAccepted());

        AuditTrail auditTrail = AuditTrail.builder()
                .type(PaymentTerms.class)
                .displayName("Payment Terms")
                .entityId(String.valueOf(companyPaymentTerms.getNetworkParticipantId()))
                .attributeName("Payment Terms")
                .newValue(PaymentTermStatusType.ENROLLED.getStatus())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date()).previousEntity(paymentTerms).additionalInfo(Map.of("deadLineDate", DateFormatUtils.format(companyPaymentTerms.getDeadlineDate(), dateFormat), "enrolledDate", DateFormatUtils.format(companyPaymentTerms.getEnrolledDate(), dateFormat)))
                .build();
        auditTrailService.addAuditTrail(auditTrail);
        return companyPaymentTerms;
    }

    public boolean contextSwitchAllowed(Integer switchCompanyId, Integer switchUserId, int networkParticipantId) {
        Date currentDate = DateUtils.truncate(new Date(), java.util.Calendar.DAY_OF_MONTH);
        if (switchUserId != null && switchUserId != 0) {
            User user = mercuryUserService.getUserById(switchUserId);
            PaymentTermsPopup paymentTermsPopup = getPaymentTerms(switchUserId, switchCompanyId, user.isLegacyUser());
            if (paymentTermsPopup.isDisplayPaymentTerms() && paymentTermsPopup.isDeadlineElapsed()) {
                return false;
            }
        } else {
            CompanyPaymentTerms companyPaymentTerms = getCompanyPaymentTermDetails(networkParticipantId);
            if (companyPaymentTerms != null && !companyPaymentTerms.getStatus().equals(PaymentTermStatusType.UNENROLLED.getStatus())
                    && !companyPaymentTerms.getStatus().contains(PaymentTermStatusType.ACCEPTED.getStatus())
                    && companyPaymentTerms.getDeadlineDate().before(currentDate)) {
                return false;
            }
        }

        return true;
    }

    public PaymentTermsPopup getPaymentTerms(int userId, Integer companyId, boolean isLegacyUser) {
        PaymentTermsPopup paymentTermsPopup = new PaymentTermsPopup();
        PaymentTerms paymentTerms = paymentTermsDao.getPaymentTerms(userId, companyId, isLegacyUser);
        if (paymentTerms == null) {
            paymentTermsPopup.setDisplayPaymentTerms(false);
            paymentTermsPopup.setDeadlineElapsed(false);
        } else {
            log.info("PaymentTerms for User {} Company {} isLegacyUser {} is {}  ", userId, companyId, isLegacyUser, paymentTerms);
            if (paymentTerms.isUserTermsAccepted() || paymentTerms.isCompanyTermsAccepted()) {
                paymentTermsPopup.setDisplayPaymentTerms(false);
                paymentTermsPopup.setDeadlineElapsed(false);
            } else {
                Date currentDate = DateUtils.truncate(new Date(), java.util.Calendar.DAY_OF_MONTH);
                if (paymentTerms.getEnrollmentStatus().equals(PaymentTermStatusType.ENROLLED.getStatus()) && (paymentTerms.getEnrolledDate().before(currentDate) || DateUtils.isSameDay(paymentTerms.getEnrolledDate(), currentDate))) {
                    paymentTermsPopup.setDisplayPaymentTerms(true);
                    if (paymentTerms.getDeadlineDate().before(currentDate) ||  DateUtils.isSameDay(paymentTerms.getDeadlineDate(),currentDate)) {
                        paymentTermsPopup.setDeadlineElapsed(true);
                    }
                }

            }
        }
        log.info("PaymentTermsPopup for User {} Company {} isLegacyUser {} is {}  ", userId, companyId, isLegacyUser, paymentTermsPopup);
        return paymentTermsPopup;
    }

    public CompanyPaymentTerms getCompanyPaymentTerms(int networkParticipantId) {
        return paymentTermsDao.getCompanyPaymentTerms(networkParticipantId);
    }

    public CompanyPaymentTerms getCompanyPaymentTermDetails(int networkParticipantId) {
        CompanyPaymentTerms companyPaymentTerms = paymentTermsDao.getCompanyPaymentTerms(networkParticipantId);
        if (companyPaymentTerms != null) {
            List<UserPaymentTerms> userPaymentTermsList = paymentTermsDao.getUserPaymentTermsForCompany(networkParticipantId);
            if (companyPaymentTerms.isPaymentTermsAccepted()) {
                companyPaymentTerms.setStatus(PaymentTermStatusType.ACCEPTED.getStatus()+ " - All Users");
            }
            if (userPaymentTermsList != null) {
                companyPaymentTerms.setUserPaymentTermsList(userPaymentTermsList);
                if (StringUtils.isBlank(companyPaymentTerms.getStatus())) {
                    boolean userTermsAccepted = userPaymentTermsList.stream().anyMatch(userPaymentTerms -> userPaymentTerms.isPaymentTermsAccepted());
                    if (userTermsAccepted) {
                        companyPaymentTerms.setStatus(PaymentTermStatusType.ACCEPTED.getStatus()+" - Individual Users");
                    }
                }
            }
            if (StringUtils.isBlank(companyPaymentTerms.getStatus()) || PaymentTermStatusType.UNENROLLED.getStatus().equals(companyPaymentTerms.getEnrollmentStatus())) {
                companyPaymentTerms.setStatus(companyPaymentTerms.getEnrollmentStatus());
            }
        }
        return companyPaymentTerms;
    }

    @Transactional
    public PaymentTermsPopup acceptPaymentTerms(int userId, Integer companyId, boolean isLegacyUser, InttraPrincipal inttraPrincipal, User loggedInUser) {
        PaymentTerms paymentTerms = paymentTermsDao.getPaymentTerms(userId, companyId, isLegacyUser);
        CompanyPaymentTerms companyPaymentTerms =paymentTermsDao.getCompanyPaymentTerms(loggedInUser.getNetworkParticipantId());
        if (companyPaymentTerms == null || companyPaymentTerms.getEnrollmentStatus().equals(PaymentTermStatusType.UNENROLLED)) {
            throw new WebApplicationException("Company not enrolled or in Un-Enrolled state.", Response.Status.BAD_REQUEST);
        }

        PaymentTermsPopup paymentTermsPopup = new PaymentTermsPopup();
        Date modifiedDate = new Date();
        UserPaymentTerms userPaymentTerms = new UserPaymentTerms();
        userPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
        userPaymentTerms.setCreatedBy(inttraPrincipal.calcFullName());
        userPaymentTerms.setCreatedDate(modifiedDate);
        userPaymentTerms.setLastModifiedDate(modifiedDate);
        userPaymentTerms.setPaymentTermsAccepted(true);
        userPaymentTerms.setUserId(userId);
        userPaymentTerms.setAcceptedDate(modifiedDate);
        userPaymentTerms.setLegacyUser(isLegacyUser);

        UserPaymentTerms userPaymentTermsFromDB = paymentTermsDao.getUserPaymentTerms(userId, isLegacyUser);
        boolean userTermsUpdated =false;
        if (userPaymentTermsFromDB == null) {
            paymentTermsDao.insertUserPaymentTerms(userPaymentTerms);
            paymentTerms.setUserPaymentTermsId(userPaymentTerms.getId());
            userTermsUpdated=true;
        } else if (!userPaymentTermsFromDB.isPaymentTermsAccepted() || userPaymentTermsFromDB.getAcceptedDate() == null) {
            userTermsUpdated=true;
            paymentTerms.setUserPaymentTermsId(userPaymentTermsFromDB.getId());
            userPaymentTermsFromDB.setPaymentTermsAccepted(true);
            userPaymentTermsFromDB.setAcceptedDate(modifiedDate);
            userPaymentTermsFromDB.setLastModifiedDate(modifiedDate);
            userPaymentTermsFromDB.setLastModifiedBy(inttraPrincipal.calcFullName());
            paymentTermsDao.updateUserPaymentTerms(userPaymentTermsFromDB);
        }else{
            log.warn("Attempt made to accept already accepted UserPaymentTerms by User {} of Company {} " ,userId,companyId);
        }
        if(userTermsUpdated) {
            AuditTrail userPaymentTermsAuditTrail = AuditTrail.builder()
                    .type(PaymentTerms.class)
                    .displayName("PaymentTerms")
                    .entityId(String.valueOf(loggedInUser.getNetworkParticipantId()))
                    .attributeName("PaymentTerms")
                    .newValue("User Accepted Terms")
                    .createdById(inttraPrincipal.getId())
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(paymentTerms)
                    .additionalInfo(Map.of("acceptedDate", DateFormatUtils.format(userPaymentTerms.getAcceptedDate(), timeStampFormat), "acceptedBy", userPaymentTerms.getLastModifiedBy()))
                    .build();
            auditTrailService.addAuditTrail(userPaymentTermsAuditTrail);
        }

        if (loggedInUser.getRoles() != null && !loggedInUser.getRoles().isEmpty() && loggedInUser.getRoles().contains(COMPANY_USER_ADMIN)) {
            if(!companyPaymentTerms.isPaymentTermsAccepted()) {
                log.info("COMPANY_USER_ADMIN {} accepted Payment Terms for company id {} . Legacy User {}  ", userId, companyId, isLegacyUser);
                companyPaymentTerms.setAcceptedDate(modifiedDate);
                companyPaymentTerms.setPaymentTermsAccepted(true);
                companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
                companyPaymentTerms.setLastModifiedDate(modifiedDate);
                companyPaymentTerms.setNetworkParticipantId(loggedInUser.getNetworkParticipantId());
                paymentTermsDao.toggleCompanyPaymentTermsAcceptance(companyPaymentTerms);
                AuditTrail companyPaymentTermsAuditTrail = AuditTrail.builder()
                        .type(PaymentTerms.class)
                        .displayName("PaymentTerms")
                        .entityId(String.valueOf(loggedInUser.getNetworkParticipantId()))
                        .attributeName("PaymentTerms")
                        .newValue("Company Accepted Terms")
                        .createdById(inttraPrincipal.getId())
                        .createdByName(inttraPrincipal.getName())
                        .createdDate(new Date())
                        .previousEntity(paymentTerms)
                        .additionalInfo(Map.of("acceptedDate", DateFormatUtils.format(companyPaymentTerms.getAcceptedDate(), timeStampFormat), "acceptedBy", inttraPrincipal.calcFullName()))
                        .build();
                auditTrailService.addAuditTrail(companyPaymentTermsAuditTrail);
            }else{
                log.warn("Attempt made to accept already accepted CompanyPaymentTerms by User {} of Company {} " ,userId,companyId);
            }
        }


        return paymentTermsPopup;
    }

    @Transactional
    public UserPaymentTerms unacceptUserPaymentTerms(InttraPrincipal inttraPrincipal, int userId) {
        User user = null;
        try {
            user = mercuryUserService.getUserById(userId);
        } catch (WebApplicationException wae) {
            log.error("Exception in unacceptUserPaymentTerms: getUserById ", wae.getMessage());
        }

        if (user == null) {
            throw new WebApplicationException("Invalid userId.", Response.Status.BAD_REQUEST);
        }
        PaymentTerms paymentTerms = paymentTermsDao.getPaymentTerms(userId, user.getCompanyId(), user.isLegacyUser());
        boolean isCompanyAdmin =false;
        if (user.getRoles() != null && !user.getRoles().isEmpty() && user.getRoles().contains(COMPANY_USER_ADMIN)) {
            isCompanyAdmin = true;
            CompanyPaymentTerms companyPaymentTerms = paymentTermsDao.getCompanyPaymentTerms(user.getNetworkParticipantId());
            if (companyPaymentTerms == null) {
                throw new WebApplicationException("No Enrollment found for User Company.", Response.Status.BAD_REQUEST);
            } else if (companyPaymentTerms.getEnrollmentStatus().equals(PaymentTermStatusType.UNENROLLED.getStatus())) {
                throw new WebApplicationException("User Company is in Un-Enrolled state.", Response.Status.BAD_REQUEST);
            }

            if (companyPaymentTerms.isPaymentTermsAccepted() || companyPaymentTerms.getAcceptedDate() != null) {
                Date acceptedDate = companyPaymentTerms.getAcceptedDate();
                String companyTermsAcceptedBy = companyPaymentTerms.getLastModifiedBy();

                companyPaymentTerms.setPaymentTermsAccepted(false);
                companyPaymentTerms.setAcceptedDate(null);
                companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
                companyPaymentTerms.setLastModifiedDate(new Date());
                paymentTermsDao.unAcceptCompanyPaymentTerms(companyPaymentTerms);

                AuditTrail companyPaymentTermsAuditTrail = AuditTrail.builder()
                        .type(PaymentTerms.class)
                        .displayName("PaymentTerms")
                        .entityId(String.valueOf(companyPaymentTerms.getNetworkParticipantId()))
                        .attributeName("PaymentTerms")
                        .newValue("Company Un-Accepted Terms")
                        .previousValue("Company Accepted Terms")
                        .createdById(inttraPrincipal.getId())
                        .createdByName(inttraPrincipal.getName())
                        .createdDate(new Date())
                        .previousEntity(paymentTerms)
                        .additionalInfo(Map.of("acceptedDate", DateFormatUtils.format(acceptedDate, timeStampFormat), "acceptedBy", companyTermsAcceptedBy, "un-acceptedOnBehalfOf", userId + " - " + user.getLoginName()))
                        .build();
                auditTrailService.addAuditTrail(companyPaymentTermsAuditTrail);
            } else {
                log.warn("User un-accept terms invoked for company admin user {} and company terms not in accepted state", user.getUserId());
            }

        }

        UserPaymentTerms userPaymentTerms = paymentTermsDao.getUserPaymentTerms(userId, user.isLegacyUser());

        if ((userPaymentTerms == null || !userPaymentTerms.isPaymentTermsAccepted()) && !isCompanyAdmin) {
            throw new WebApplicationException("UserPaymentTerms not accepted yet.", Response.Status.BAD_REQUEST);
        }
        if(userPaymentTerms!=null && userPaymentTerms.isPaymentTermsAccepted()) {
            Date userAcceptedDateTime = userPaymentTerms.getAcceptedDate();
            String termsAcceptedBy = userPaymentTerms.getLastModifiedBy();
            userPaymentTerms.setPaymentTermsAccepted(false);
            userPaymentTerms.setLastModifiedDate(new Date());
            userPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
            userPaymentTerms.setAcceptedDate(null);
            paymentTermsDao.updateUserPaymentTerms(userPaymentTerms);
            AuditTrail userPaymentTermsAuditTrail = AuditTrail.builder()
                    .type(PaymentTerms.class)
                    .displayName("PaymentTerms")
                    .entityId(String.valueOf(user.getNetworkParticipantId()))
                    .attributeName("PaymentTerms")
                    .newValue("User Un-Accepted Terms")
                    .previousValue("User Accepted Terms")
                    .createdById(inttraPrincipal.getId())
                    .createdByName(inttraPrincipal.getName())
                    .createdDate(new Date())
                    .previousEntity(paymentTerms)
                    .additionalInfo(Map.of("acceptedDate", DateFormatUtils.format(userAcceptedDateTime, timeStampFormat), "acceptedBy", termsAcceptedBy))
                    .build();
            auditTrailService.addAuditTrail(userPaymentTermsAuditTrail);
        }
        return userPaymentTerms;
    }

    @Transactional
    public CompanyPaymentTerms unEnrollCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms, InttraPrincipal inttraPrincipal, String oldEnrollmentStatus) {
        CompanyPaymentTerms existingCompanyPaymentTerms = paymentTermsDao.getCompanyPaymentTerms(companyPaymentTerms.getNetworkParticipantId());
        if (existingCompanyPaymentTerms.isPaymentTermsAccepted() || existingCompanyPaymentTerms.getAcceptedDate() != null) {
            throw new WebApplicationException("CompanyPaymentTerms in Accepted State. Cannot Un-Enroll.", Response.Status.BAD_REQUEST);
        }

        List<UserPaymentTerms> userPaymentTermsList = paymentTermsDao.getUserPaymentTermsForCompany(existingCompanyPaymentTerms.getNetworkParticipantId());
        if (userPaymentTermsList != null && !userPaymentTermsList.isEmpty()) {
            boolean userTermsAccepted = userPaymentTermsList.stream().anyMatch(userPaymentTerms -> userPaymentTerms.isPaymentTermsAccepted());
            if (userTermsAccepted) {
                throw new WebApplicationException("UserPaymentTerms in Accepted state. Cannot Un-Enroll.", Response.Status.BAD_REQUEST);
            }

        }
        PaymentTerms paymentTerms = new PaymentTerms();
        paymentTerms.setCompanyPaymentTermsId(companyPaymentTerms.getId());
        paymentTerms.setEnrolledDate(companyPaymentTerms.getEnrolledDate());
        paymentTerms.setEnrollmentStatus(oldEnrollmentStatus);
        paymentTerms.setDeadlineDate(companyPaymentTerms.getDeadlineDate());
        paymentTerms.setCompanyTermsAccepted(companyPaymentTerms.isPaymentTermsAccepted());


        companyPaymentTerms.setEnrollmentStatus(PaymentTermStatusType.UNENROLLED.getStatus());
        companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
        companyPaymentTerms.setLastModifiedDate(new Date());
        paymentTermsDao.unEnrollCompanyPaymentTerms(companyPaymentTerms);

        AuditTrail companyPaymentTermsAuditTrail = AuditTrail.builder()
                .type(PaymentTerms.class)
                .displayName("PaymentTerms")
                .entityId(String.valueOf(companyPaymentTerms.getNetworkParticipantId()))
                .attributeName("PaymentTerms")
                .newValue(companyPaymentTerms.getEnrollmentStatus())
                .previousValue(oldEnrollmentStatus)
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(paymentTerms)
                .additionalInfo(Map.of("deadlineDate", DateFormatUtils.format(companyPaymentTerms.getDeadlineDate(), dateFormat), "enrolledDate", DateFormatUtils.format(companyPaymentTerms.getEnrolledDate(), dateFormat)))
                .build();
        auditTrailService.addAuditTrail(companyPaymentTermsAuditTrail);


        return companyPaymentTerms;


    }

    @Transactional
    public void unacceptCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms, InttraPrincipal inttraPrincipal, Date acceptedDate) {
        String companyTermsAcceptedBy = companyPaymentTerms.getLastModifiedBy();
        companyPaymentTerms.setPaymentTermsAccepted(false);
        companyPaymentTerms.setAcceptedDate(null);
        companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
        companyPaymentTerms.setLastModifiedDate(new Date());
        paymentTermsDao.unAcceptCompanyPaymentTerms(companyPaymentTerms);

        PaymentTerms paymentTerms = new PaymentTerms();
        paymentTerms.setCompanyPaymentTermsId(companyPaymentTerms.getId());
        paymentTerms.setEnrolledDate(companyPaymentTerms.getEnrolledDate());
        paymentTerms.setCompanyTermsAccepted(true);

        AuditTrail companyPaymentTermsAuditTrail = AuditTrail.builder()
                .type(PaymentTerms.class)
                .displayName("PaymentTerms")
                .entityId(String.valueOf(companyPaymentTerms.getNetworkParticipantId()))
                .attributeName("PaymentTerms")
                .newValue("Company Un-Accepted Terms")
                .previousValue("Company Accepted Terms")
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(paymentTerms)
                .additionalInfo(Map.of("acceptedDate", DateFormatUtils.format(acceptedDate, timeStampFormat), "acceptedBy", companyTermsAcceptedBy))
                .build();
        auditTrailService.addAuditTrail(companyPaymentTermsAuditTrail);

    }

    @Transactional
    public CompanyPaymentTerms updateCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms, CompanyPaymentTerms exitingCompanyPaymentTerms, InttraPrincipal inttraPrincipal) {
        Date modifiedDate = new Date();
        companyPaymentTerms.setLastModifiedBy(inttraPrincipal.calcFullName());
        companyPaymentTerms.setLastModifiedDate(modifiedDate);
        companyPaymentTerms.setId(exitingCompanyPaymentTerms.getId());
        if(companyPaymentTerms.getEnrolledDate() == null){
            companyPaymentTerms.setEnrolledDate(exitingCompanyPaymentTerms.getEnrolledDate());
        }
        if(companyPaymentTerms.getDeadlineDate() == null){
            companyPaymentTerms.setDeadlineDate(exitingCompanyPaymentTerms.getDeadlineDate());
        }
        if(StringUtils.isBlank(companyPaymentTerms.getEnrollmentStatus())){
            companyPaymentTerms.setEnrollmentStatus(exitingCompanyPaymentTerms.getEnrollmentStatus());
        }

        if (companyPaymentTerms.getDeadlineDate().before(companyPaymentTerms.getEnrolledDate())) {
            throw new WebApplicationException("Deadline date should not be earlier than Enrollment date.", Response.Status.BAD_REQUEST);
        }
        paymentTermsDao.updateCompanyPaymentTermsById(companyPaymentTerms);


        PaymentTerms paymentTerms = new PaymentTerms();
        paymentTerms.setCompanyPaymentTermsId(exitingCompanyPaymentTerms.getId());
        paymentTerms.setEnrolledDate(exitingCompanyPaymentTerms.getEnrolledDate());
        paymentTerms.setEnrollmentStatus(exitingCompanyPaymentTerms.getEnrollmentStatus());
        paymentTerms.setDeadlineDate(exitingCompanyPaymentTerms.getDeadlineDate());
        paymentTerms.setCompanyTermsAccepted(exitingCompanyPaymentTerms.isPaymentTermsAccepted());

        AuditTrail companyPaymentTermsAuditTrail = AuditTrail.builder()
                .type(PaymentTerms.class)
                .displayName("PaymentTerms")
                .entityId(String.valueOf(companyPaymentTerms.getNetworkParticipantId()))
                .attributeName("PaymentTerms")
                .newValue(companyPaymentTerms.getEnrollmentStatus())
                .previousValue(exitingCompanyPaymentTerms.getEnrollmentStatus())
                .createdById(inttraPrincipal.getId())
                .createdByName(inttraPrincipal.getName())
                .createdDate(new Date())
                .previousEntity(paymentTerms)
                .additionalInfo(Map.of("enrolledDate", DateFormatUtils.format(companyPaymentTerms.getEnrolledDate(), dateFormat), "deadlineDate", DateFormatUtils.format(companyPaymentTerms.getDeadlineDate(), dateFormat)))
                .build();
        auditTrailService.addAuditTrail(companyPaymentTermsAuditTrail);
        return companyPaymentTerms;

    }
}
