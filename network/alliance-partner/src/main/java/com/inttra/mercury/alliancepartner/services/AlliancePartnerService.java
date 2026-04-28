package com.inttra.mercury.alliancepartner.services;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerType;
import com.inttra.mercury.alliancepartner.model.Partnership;
import com.inttra.mercury.alliancepartner.persistance.AlliancePartnerDao;
import com.inttra.mercury.alliancepartner.util.AlliancePartnerExportUtil;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;

@Singleton
public class AlliancePartnerService {

    private final AlliancePartnerDao alliancePartnerDao;
    private final MercuryCompanyService mercuryCompanyService;
    private final AuditTrailService auditTrailService;

    @Inject
    public AlliancePartnerService(AlliancePartnerDao alliancePartnerDao, MercuryCompanyService mercuryCompanyService,
            AuditTrailService auditTrailService) {
        this.alliancePartnerDao = alliancePartnerDao;
        this.mercuryCompanyService = mercuryCompanyService;
        this.auditTrailService = auditTrailService;
    }

    public AlliancePartnerDao getAlliancePartnerDao() {
        return alliancePartnerDao;
    }

    public AlliancePartner getAlliancePartner(Integer id) {
        return alliancePartnerDao.getAlliancePartner(id);
    }

    public List<AlliancePartner> searchAlliancePartner(Integer partnerCompanyId, String partnerCompanyName, String country,
            String city, Integer associatedCompanyId, String associatedCompanyName) {
        if (partnerCompanyId == null && StringUtils.isBlank(partnerCompanyName) && StringUtils.isBlank(country) && StringUtils.isBlank(city)
                && associatedCompanyId == null && StringUtils.isBlank(associatedCompanyName)) {
            throw new WebApplicationException("At least one search criteria must be provided",
                    Response.Status.BAD_REQUEST);
        }
        return alliancePartnerDao.searchAlliancePartner(partnerCompanyId, partnerCompanyName, country, city, associatedCompanyId, associatedCompanyName);
    }

    @Transactional
    public AlliancePartner mapPartners(Integer alliancePartnerId, AlliancePartner alliancePartner,
            InttraPrincipal inttraPrincipal) {

        validatePartnerMapping(alliancePartnerId, alliancePartner);
        AlliancePartner existingAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        alliancePartnerDao.mapPartners(alliancePartnerId, alliancePartner, inttraPrincipal.calcFullName());
        AlliancePartner updatedAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        auditTrailService
            .addAuditTrails(existingAlliancePartner.getAuditTrailsOnUpdate(inttraPrincipal, updatedAlliancePartner));
        return updatedAlliancePartner;
    }

    @Transactional
    public AlliancePartner demapPartners(Integer alliancePartnerId, Integer networkParticipantId,
            InttraPrincipal inttraPrincipal) {

        if (alliancePartnerId == null || alliancePartnerId <= 0) {
            throw new WebApplicationException("Alliance Partner id must be provided", Response.Status.BAD_REQUEST);
        }
        if (networkParticipantId == null || networkParticipantId <= 0) {
            throw new WebApplicationException("Network Participant id must be provided", Response.Status.BAD_REQUEST);
        }
        AlliancePartner existingPartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        if (existingPartner == null) {
            throw new WebApplicationException("Alliance Partner not found for id: " + alliancePartnerId,
                    Response.Status.BAD_REQUEST);
        }

        List<Integer> mappedAlliancePartnerIds = alliancePartnerDao
                .getMappedAlliancePartnerIdsByNetworkParticipantId(networkParticipantId);
        if (mappedAlliancePartnerIds == null || mappedAlliancePartnerIds.isEmpty()
                || !mappedAlliancePartnerIds.contains(alliancePartnerId)) {
            throw new WebApplicationException(
                    "Network participant : " + networkParticipantId + " is not mapped to alliance partner id: "
                            + alliancePartnerId,
                    Response.Status.BAD_REQUEST);
        }

        alliancePartnerDao.demapPartners(alliancePartnerId, networkParticipantId);
        AlliancePartner updatedAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        auditTrailService.addAuditTrails(existingPartner.getAuditTrailsOnUpdate(inttraPrincipal, updatedAlliancePartner));
        return updatedAlliancePartner;
    }

    private void validatePartnerMapping(Integer alliancePartnerId, AlliancePartner alliancePartner) {
        if (alliancePartnerId == null || alliancePartner == null || alliancePartner.getId() == null) {
            throw new WebApplicationException("Alliance Partner id must be provided", Response.Status.BAD_REQUEST);
        }
        if (!alliancePartnerId.equals(alliancePartner.getId())) {
            throw new WebApplicationException("Path parameter id and payload id must match",
                    Response.Status.BAD_REQUEST);
        }

        AlliancePartner existingPartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        if (existingPartner == null) {
            throw new WebApplicationException("Alliance Partner with id " + alliancePartnerId + " does not exist",
                    Response.Status.BAD_REQUEST);
        }

        if (alliancePartner.getAssociatedNetworkParticipants() == null
                || alliancePartner.getAssociatedNetworkParticipants().isEmpty()) {
            throw new WebApplicationException("At least one associated network participant must be provided",
                    Response.Status.BAD_REQUEST);
        }
        if (alliancePartner.getAssociatedNetworkParticipants().stream().anyMatch(np -> np.getId() <= 0)) {
            throw new WebApplicationException("Associated network participants must have a valid id",
                    Response.Status.BAD_REQUEST);
        }

        if (alliancePartner.getAssociatedNetworkParticipants().stream()
                .anyMatch(np -> np.getId() == existingPartner.getNetworkParticipant().getId())) {
            throw new WebApplicationException(
                    "Associated network participant cannot be the same as the Alliance Partner network participant",
                    Response.Status.BAD_REQUEST);
        }

        alliancePartner.setAssociatedNetworkParticipants(
                getUniqueAssociatedNetworkParticipants(alliancePartner.getAssociatedNetworkParticipants()));

        if (existingPartner.getAssociatedNetworkParticipants() != null
                && hasAnyExistingAssociatedParticipant(existingPartner, alliancePartner)) {
            throw new WebApplicationException(
                    "One or more associated network participants are already mapped to this Alliance Partner",
                    Response.Status.BAD_REQUEST);
        }

        for (NetworkParticipant incomingParticipant : alliancePartner.getAssociatedNetworkParticipants()) {
            NetworkParticipant existingNetworkParticipant = mercuryCompanyService
                    .getNetworkParticipantById(incomingParticipant.getId());
            if (existingNetworkParticipant == null) {
                throw new WebApplicationException(
                        "Network Participant with id " + incomingParticipant.getId() + " does not exist",
                        Response.Status.BAD_REQUEST);
            } else {
                if (!existingNetworkParticipant.getStatus().equalsIgnoreCase("Active")) {
                    throw new WebApplicationException(
                            "Company " + existingNetworkParticipant.getName() + " ("
                                    + existingNetworkParticipant.getInttraCompanyId() + ") is not active",
                            Response.Status.BAD_REQUEST);

                }
            }

        }

    }

    private boolean hasAnyExistingAssociatedParticipant(AlliancePartner existingPartner,
            AlliancePartner alliancePartner) {
        Set<Integer> existingAssociatedIds = new HashSet<>();
        for (NetworkParticipant participant : existingPartner.getAssociatedNetworkParticipants()) {
            existingAssociatedIds.add(participant.getId());
        }

        return alliancePartner.getAssociatedNetworkParticipants().stream()
                .anyMatch(participant -> existingAssociatedIds.contains(participant.getId()));
    }

    private List<NetworkParticipant> getUniqueAssociatedNetworkParticipants(
            List<NetworkParticipant> associatedNetworkParticipants) {
        Map<Integer, NetworkParticipant> uniqueById = new LinkedHashMap<>();

        for (NetworkParticipant participant : associatedNetworkParticipants) {
            if (!uniqueById.containsKey(participant.getId())) {
                uniqueById.put(participant.getId(), participant);
            }
        }

        return List.copyOf(uniqueById.values());
    }

    @Transactional
    public AlliancePartner createAlliancePartner(AlliancePartner alliancePartner, InttraPrincipal inttraPrincipal) {
        Date now = new Date();
        alliancePartner.setCreatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setUpdatedBy(inttraPrincipal.calcFullName());
        alliancePartner.setCreatedOn(now);
        alliancePartner.setUpdatedOn(now);
        alliancePartnerDao.insertAlliancePartner(alliancePartner);
        AlliancePartner createdAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartner.getId());
        auditTrailService.addAuditTrails(createdAlliancePartner.getAuditTrailsOnCreation(inttraPrincipal));
        return createdAlliancePartner;
    }

    @Transactional
    public AlliancePartner editAlliancePartner(Integer alliancePartnerId, AlliancePartner alliancePartner,
            InttraPrincipal inttraPrincipal) {
        if (alliancePartnerId == null || alliancePartnerId <= 0 || alliancePartner == null
                || alliancePartner.getId() == null || !alliancePartnerId.equals(alliancePartner.getId())) {
            throw new WebApplicationException("Path parameter id and payload id must match",
                    Response.Status.BAD_REQUEST);
        }
        if (StringUtils.isBlank(alliancePartner.getAlliancePartnerType())) {
            throw new WebApplicationException("AlliancePartnerType must be provided", Response.Status.BAD_REQUEST);
        }
        if (!AlliancePartnerType.isValid(alliancePartner.getAlliancePartnerType())) {
            throw new WebApplicationException(
                    "Invalid AlliancePartnerType: " + alliancePartner.getAlliancePartnerType(),
                    Response.Status.BAD_REQUEST);
        }
        alliancePartner.setAlliancePartnerType(AlliancePartnerType.normalize(alliancePartner.getAlliancePartnerType()));

        AlliancePartner existingAlliancePartner = alliancePartnerDao.getAlliancePartner(alliancePartnerId);
        if (existingAlliancePartner == null) {
            throw new WebApplicationException("Alliance Partner with id " + alliancePartnerId + " does not exist",
                    Response.Status.BAD_REQUEST);
        }

        if (existingAlliancePartner.getAlliancePartnerType()
                .equalsIgnoreCase(alliancePartner.getAlliancePartnerType())) {
            throw new WebApplicationException("No changes detected in AlliancePartnerType",
                    Response.Status.BAD_REQUEST);
        }

        AlliancePartner duplicateAlliancePartner = alliancePartnerDao.findAlliancePartnerByNetworkParticipantIdAndType(
            existingAlliancePartner.getNetworkParticipant().getId(),
            alliancePartner.getAlliancePartnerType());
        if (duplicateAlliancePartner != null
            && (duplicateAlliancePartner.getId() == null
                || !duplicateAlliancePartner.getId().equals(alliancePartnerId))) {
            throw new WebApplicationException(
                "An alliance partner already exists for Company "
                    + existingAlliancePartner.getNetworkParticipant().getInttraCompanyId()
                    + " with type " + alliancePartner.getAlliancePartnerType(),
                Response.Status.BAD_REQUEST);
        }

        AlliancePartner updatedAlliancePartner = alliancePartnerDao.editAlliancePartner(alliancePartnerId, alliancePartner,
            inttraPrincipal.calcFullName());
        auditTrailService.addAuditTrails(existingAlliancePartner.getAuditTrailsOnUpdate(inttraPrincipal, updatedAlliancePartner));
        return updatedAlliancePartner;
    }

    public AlliancePartner findAlliancePartnerByNetworkParticipantIdAndType(Integer networkParticipantId, String alliancePartnerType) {
        return alliancePartnerDao.findAlliancePartnerByNetworkParticipantIdAndType(networkParticipantId, alliancePartnerType);
    }

    public StreamingOutput getAlliancePartnerDataToExport(List<Integer> alliancePartnerIds) {
        return outputStream -> {
            try (Workbook workbook = new XSSFWorkbook()) {
                AlliancePartnerExportUtil.buildExportWorkbook(workbook,
                        alliancePartnerDao.exportAlliancePartners(alliancePartnerIds));
                workbook.write(outputStream);
                outputStream.flush();
            } catch (IOException exception) {
                throw new WebApplicationException("Failed to generate alliance partner export file",
                        Response.Status.BAD_REQUEST);
            }
        };
    }

    public List<Partnership> getPartnerships(Integer inttraCompanyId, Integer networkParticipantId) {
        Integer resolvedNetworkParticipantId = networkParticipantId;
        if (resolvedNetworkParticipantId == null && inttraCompanyId != null) {
            NetworkParticipant networkParticipant = mercuryCompanyService
                    .getNetworkParticipantByInttraCompanyId(inttraCompanyId.toString());
            if (networkParticipant == null || networkParticipant.getId() <= 0) {
                throw new WebApplicationException(
                        "Network Participant not found for inttraCompanyId: " + inttraCompanyId,
                        Response.Status.BAD_REQUEST);
            }
            resolvedNetworkParticipantId = networkParticipant.getId();
        }
        return alliancePartnerDao.getPartnerships(resolvedNetworkParticipantId);
    }
}
