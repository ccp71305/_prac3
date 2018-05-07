package com.inttra.mercury.legalagreement.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Path("/legalagreement")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class LegalAgreementResource {

    private final LegalAgreementDao legalAgreementDao;

    @Inject
    public LegalAgreementResource(LegalAgreementDao legalAgreementDao){
        this.legalAgreementDao = legalAgreementDao;
    }

    @GET
    @Path("/{legalAgreementId}")
    public LegalAgreement getLegalAgreement(@PathParam("legalAgreementId") int legalAgreementId) {
        return legalAgreementDao.getLegalAgreementById(legalAgreementId);
    }

    @GET
    @Path("/latest")
    public LegalAgreement getLatestLegalAgreement() {
        return legalAgreementDao.getLatestLegalAgreement();
    }

    @GET
    public List<LegalAgreement> getAllLegalAgreements() {
        return legalAgreementDao.getAllLegalAgreements();
    }

    @POST
    public void addLegalAgreement(LegalAgreement legalAgreement) {
        legalAgreementDao.addNewLegalAgreement(legalAgreement);
    }

    @DELETE
    @Path("/{legalAgreementId}")
    public void deleteLegalAgreement(@PathParam("legalAgreementId") int legalAgreementId) {
        legalAgreementDao.deleteLegalAgreement(legalAgreementId);
    }

}
