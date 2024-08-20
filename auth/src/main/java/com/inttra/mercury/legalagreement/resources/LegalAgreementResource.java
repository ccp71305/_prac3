package com.inttra.mercury.legalagreement.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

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
    @Path("/{id}")
    public LegalAgreement getLegalAgreement(@PathParam("id") int legalAgreementId) {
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
    @Path("/{id}")
    public void deleteLegalAgreement(@PathParam("id") int legalAgreementId) {
        legalAgreementDao.deleteLegalAgreement(legalAgreementId);
    }

}
