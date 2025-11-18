package com.inttra.mercury.shippinginstruction.service;

import com.amazonaws.util.StringUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.dynamodb.SIDraftDao;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.shippinginstruction.model.Common.Cargo;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import com.inttra.mercury.shippinginstruction.model.Common.ShipmentSummary;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.model.SIDraftResponse;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.resources.SIAcknowledgementRequest;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class SIService {

    public static final int ALLOWED_HS_CODE_LENGTH = 14;
    private SIElasticSearchService SIElasticSearchService;
    private EDIReconcileDao ediReconcileDao;
    private SIDraftDao siDraftDao;
    private  NetworkService networkService;
    private SIInttraService siInttraService;

    private SIDao siDao;

    @Inject
    public SIService(SIElasticSearchService SIElasticSearchService, EDIReconcileDao ediReconcileDao, SIDraftDao siDraftDao,
            NetworkService networkService, SIInttraService siInttraService, SIDao siDao) {
        this.SIElasticSearchService = SIElasticSearchService;
        this.ediReconcileDao = ediReconcileDao;
        this.siDraftDao = siDraftDao;
        this.networkService = networkService;
        this.siInttraService = siInttraService;
        this.siDao = siDao;
    }

    private LocalDateTime calculateFromDateTime(int daysInRange) {
        return LocalDate.now().atStartOfDay().minusDays(daysInRange);
    }

    public SummaryResponse getSISummary(Integer companyId, int daysInRange) {
        try {
            LocalDateTime fromDateTime = calculateFromDateTime(daysInRange);
            ElasticSearchResponse elasticSearchResponse = SIElasticSearchService.getSISummary(companyId, fromDateTime);
            List<EDIReconcile> records = new ArrayList<>();
            if (elasticSearchResponse.getInttraRefIds() != null && elasticSearchResponse.getInttraRefIds().size() > 0)
                records = ediReconcileDao.getEDIReconcile(elasticSearchResponse.getInttraRefIds());
            return buildResponse(elasticSearchResponse, records);
        } catch (Exception ex) {
            String errorMsg = String.format("Error in SI Service. CompanyId : %s, DaysInRange : %s, Error ->", companyId, daysInRange);
            log.error(errorMsg + ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    private SummaryResponse buildResponse(ElasticSearchResponse elasticSearchResponse, List<EDIReconcile> records) {
        return new SummaryResponse(elasticSearchResponse.getSubmittedStatusCount(),
                elasticSearchResponse.getAmendedStatusCount(),
                getCountByStatus(records, SIAcknowledgementStatus.ACCEPTED),
                getCountByStatus(records, SIAcknowledgementStatus.REJECTED),
                getCountByStatus(records, SIAcknowledgementStatus.PENDING),
                getNAAckCounts(elasticSearchResponse.getInttraRefIds(), records));
    }

    private long getCountByStatus(List<EDIReconcile> records, SIAcknowledgementStatus acknowledgementStatus) {
        return records.stream()
                .filter(ediReconcile -> ediReconcile.getAckStatus() != null)
                .filter(ediReconcile -> SIAcknowledgementStatus.fromValue(ediReconcile.getAckStatus()) == acknowledgementStatus)
                .count();
    }

    private long getNAAckCounts(List<String> siIds, List<EDIReconcile> ediReconciles) {
        List<String> reconciledSIIds = ediReconciles.stream().map(EDIReconcile::getSiId).collect(Collectors.toList());
        long nonReconciledSiIdCounts = siIds.stream().filter(siId -> !reconciledSIIds.contains(siId)).count();
        return nonReconciledSiIdCounts +
                ediReconciles.stream()
                        .filter(ediReconcile ->
                                Strings.isNullOrEmpty(ediReconcile.getAckStatus()) ||
                                        SIAcknowledgementStatus.fromValue(ediReconcile.getAckStatus()) == SIAcknowledgementStatus.NOACK)
                        .count();
    }

    public boolean updateSIAcknowledge(String siInttraRef, InttraPrincipal actor, SIAcknowledgementRequest request) {
        List<SIVersion> siVersions = siDao.findByInttraReferenceNumber(request.getSiInttraReference());
        if (siVersions == null || siVersions.isEmpty()) {
            throw new NotFoundException("SI not found " + request.getSiInttraReference());
        } else {
            if (!actor.getCompanyId().equals(Integer.valueOf(siVersions.get(0).getCarrierId()))) {
                throw new ForbiddenException("No permission to update this SI");
            }
        }
        log.info("SI InttraReference : {}, Status : {}", siInttraRef, request.getStatus());
        return ediReconcileDao.acceptOrRejectSI(siInttraRef, request.getStatus());
    }

    /**
     * Generate a new Draft ID as a 32 character hex string without dashes.
     */
    static final String calcSIDraftId() {
        return UUID.randomUUID().toString().replaceAll("\\-", "");
    }

    public SIDraftResponse save(SIDraft siDraft) {
        // Defensive null checks for cargo and parties
        if (siDraft.getCargo() == null) {
            siDraft.setCargo(Collections.emptyList());
        }
        if (siDraft.getParties() == null) {
            siDraft.setParties(Collections.emptyList());
        }
        resolvePackageTypes(siDraft);
        resolveCarrierScac(siDraft);
        calculateSummary(siDraft);
        return siDraftDao.save(calcSIDraftId(), siDraft);
    }

    public SIDraftResponse getSIDraftByID(String siDraftID) {
        return siDraftDao.getSIDraftByID(siDraftID);
    }

    public SIDraftResponse getSIDraftByDraftID(String draftID) {
        return siDraftDao.getSIDraftByDraftID(draftID);
    }

    public SIDraftResponse updateSIID(String siDraftID,String siID){ return  siDraftDao.updateSIID(siDraftID,siID);}

    public SIDraftResponse updateDraftID(String siDraftID,String draftId){ return  siDraftDao.updateDraftID(siDraftID,draftId);}

    private void resolveCarrierScac(SIDraft siDraft) {
        if (siDraft.getParties() == null) {
            return;
        }
        Optional<Party> carrierParty = siDraft.getParties().stream()
                .filter(Objects::nonNull)
                .filter(party -> party.getRole() == PartyRole.Carrier)
                .filter(party -> ! StringUtils.isNullOrEmpty(party.getAlias()))
                .findFirst();
        if(carrierParty.isPresent() && carrierParty.get().getInttraCompanyId() == null) {
            Optional<NetworkParticipant> networkParticipant = networkService.getNetworkParticipant(carrierParty.get().getAlias());
            if(networkParticipant.isPresent() && networkParticipant.get().getInttraCompanyId() != null){
                carrierParty.get().setInttraCompanyId(networkParticipant.get().getInttraCompanyId());
                siDraft.getParties().stream()
                        .filter(Objects::nonNull)
                        .filter(party -> party.getRole() == PartyRole.Carrier)
                        .filter(party -> ! StringUtils.isNullOrEmpty(party.getAlias()))
                        .map(party -> carrierParty)
                        .collect(Collectors.toList());
            }
        }
    }

    private void calculateSummary(SIDraft siDraft){
        int packageCount = 0;
        Double totalVolume = 0.0;
        Double totalWeight = 0.0;
        int containerCount = 0;
        if(siDraft.getEquipments() != null){
            containerCount = siDraft.getEquipments().size();
        }
        if(siDraft.getCargo() != null) {
            for (Cargo cargo : siDraft.getCargo()) {
                if(cargo.getSplitGoodsDetails() != null) {
                    for (SplitGoodsDetails splitGoodsDetails : cargo.getSplitGoodsDetails()) {
                        if (splitGoodsDetails.getPackageCount() != null) {
                            packageCount = packageCount + splitGoodsDetails.getPackageCount();
                        }
                        if (splitGoodsDetails.getGrossVolume() != null) {
                            totalVolume = totalVolume + Double.valueOf(splitGoodsDetails.getGrossVolume());
                        }
                        if (splitGoodsDetails.getGrossWeight() != null) {
                            totalWeight = totalWeight + Double.valueOf(splitGoodsDetails.getGrossWeight());
                        }
                    }
                }
                //
                List<String> hsCodes = cargo != null ? cargo.getHsCode() : null;
                // Only accept first HS Code and only allow 14 chars
                if (hsCodes != null && !hsCodes.isEmpty()) {
                    String hsCode = cargo.getHsCode().get(0);
                    if (Strings.isNullOrEmpty(hsCode)) {
                        cargo.setHsCode(Collections.emptyList());
                    } else if (hsCode.length() > ALLOWED_HS_CODE_LENGTH) {
                        cargo.setHsCode(List.of(hsCode.substring(0, ALLOWED_HS_CODE_LENGTH)));
                    } else {
                        cargo.setHsCode(List.of(hsCode));
                    }
                }
            }
        }
        ShipmentSummary shipmentSummary = ShipmentSummary.builder().totalContainerCount(containerCount)
                .totalPackageCount(packageCount).totalVolume(totalVolume).totalWeight(totalWeight).build();
        siDraft.setShipmentSummary(shipmentSummary);
    }

    private void resolvePackageTypes(SIDraft siDraft) {
        Set<String> packageTypeCodes = new HashSet<String>();

        if (siDraft.getCargo() != null) {
            siDraft.getCargo().forEach(x -> {
                if (x.getPackageTypeCode() != null) {
                    packageTypeCodes.add(x.getPackageTypeCode());
                }
            });
        }
        Map<String, PackageType> packageTypeMap = siInttraService.getPackageTypesByCodes(packageTypeCodes);
        if (siDraft.getCargo() != null) {
            siDraft.getCargo().forEach(x -> {
                if (x.getPackageTypeCode() != null) {
                    PackageType packageType = packageTypeMap.get(x.getPackageTypeCode());
                    if (packageType != null) {
                        x.setPackageTypeCode(String.valueOf(packageType.getPackageTypeId()));
                        x.setPackageTypeDescription(packageType.getDescription());
                    }
                }
            });
        }
    }

    public PackageType getPackageType(String packageTypeCode) {
        return siInttraService.getPackageType(packageTypeCode);
    }

    public SIDetailForBillOfLading findSIForBillOfLading(Integer carrierId, String blNumber) {
        return siInttraService.findSIDetailForBillOfLading(carrierId, blNumber);
    }
}
