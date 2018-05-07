package com.inttra.mercury.legalagreement.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;

import java.util.List;

public class LegalAgreementDao {

    @Inject
    private LegalAgreementMapper mapper;

    public List<LegalAgreement> getAllLegalAgreements() {
        return mapper.getAllLegalAgreements();
    }

    public LegalAgreement getLegalAgreementById(int legalAgreementId) {
        return mapper.getLegalAgreementById(legalAgreementId);
    }

    public LegalAgreement getLatestLegalAgreement() {
        return mapper.getLatestLegalAgreement();
    }

    public void addNewLegalAgreement(LegalAgreement legalAgreement) {
        mapper.addLegalAgreement(legalAgreement);
    }

    public void deleteLegalAgreement(int legalAgreementId) {
        mapper.deleteLegalAgreement(legalAgreementId);
    }
}
