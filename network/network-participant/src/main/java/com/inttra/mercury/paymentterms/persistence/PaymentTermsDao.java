package com.inttra.mercury.paymentterms.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.paymentterms.model.CompanyPaymentTerms;
import com.inttra.mercury.paymentterms.model.PaymentTerms;
import com.inttra.mercury.paymentterms.model.UserPaymentTerms;

import java.util.List;

@Singleton
public class PaymentTermsDao {

    private PaymentTermsMapper paymentTermsMapper;

    @Inject
    public PaymentTermsDao(PaymentTermsMapper paymentTermsMapper) {
        this.paymentTermsMapper = paymentTermsMapper;

    }


    public CompanyPaymentTerms enrollCompany(CompanyPaymentTerms companyPaymentTerms) {

        int rowCount = paymentTermsMapper.enrollCompany(companyPaymentTerms);
        return companyPaymentTerms;
    }

    public PaymentTerms getPaymentTerms(int userId, Integer companyId, boolean isLegacyUser) {
        PaymentTerms paymentTerms = null;
        if (isLegacyUser) {
            paymentTerms = paymentTermsMapper.getPaymentTermsForLegacyUser(userId, companyId);

        } else {
            paymentTerms = paymentTermsMapper.getPaymentTermsForMigratedUser(userId, companyId);
        }
        return paymentTerms;

    }


    public void insertUserPaymentTerms(UserPaymentTerms userPaymentTerms) {

        int rowCount = paymentTermsMapper.insertUserPaymentTerms(userPaymentTerms);
    }

    public int toggleCompanyPaymentTermsAcceptance(CompanyPaymentTerms companyPaymentTerms) {
        int rowCount = paymentTermsMapper.toggleCompanyPaymentTermsAcceptance(companyPaymentTerms);
        return rowCount;
    }

    public UserPaymentTerms getUserPaymentTerms(int userId, boolean isLegacyUser) {

        UserPaymentTerms userPaymentTerms = paymentTermsMapper.getUserPaymentTerms(userId, isLegacyUser);
        return userPaymentTerms;
    }

    public CompanyPaymentTerms getCompanyPaymentTerms(int networkParticipantId) {
        CompanyPaymentTerms companyPaymentTerms = paymentTermsMapper.getCompanyPaymentTerms(networkParticipantId);
        return companyPaymentTerms;
    }

    public void updateUserPaymentTerms(UserPaymentTerms userPaymentTerms) {

        paymentTermsMapper.updateUserPaymentTerms(userPaymentTerms);
    }

    public CompanyPaymentTerms unEnrollCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms) {

        paymentTermsMapper.unEnrollCompanyPaymentTerms(companyPaymentTerms);
        return companyPaymentTerms;
    }

    public List<UserPaymentTerms> getUserPaymentTermsForCompany(int networkParticipantId) {
        List<UserPaymentTerms> userPaymentTermsList = paymentTermsMapper.getUserPaymentTermsForCompany(networkParticipantId);
        return userPaymentTermsList;
    }

    public CompanyPaymentTerms unAcceptCompanyPaymentTerms(CompanyPaymentTerms companyPaymentTerms) {
        paymentTermsMapper.unAcceptCompanyPaymentTerms(companyPaymentTerms);
        return companyPaymentTerms;
    }

    public int updateCompanyPaymentTermsById(CompanyPaymentTerms companyPaymentTerms) {
        int rowCount = paymentTermsMapper.updateCompanyPaymentTermsById(companyPaymentTerms);
        return rowCount;
    }


}
