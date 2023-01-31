package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.connections.persistence.model.mercury.Feature;
import com.inttra.mercury.connections.persistence.model.mercury.Field;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class CarrierConnectionRequestsMigrationService {

    private CarrierConnectionDao carrierConnectionDao;
    private ConnectionInttraRepository connectionInttraRepository;
    private NetworkParticipantService networkParticipantService;
    private ConnectionsAuditTrailService connAuditTrailService;

    @Inject
    public CarrierConnectionRequestsMigrationService(CarrierConnectionDao carrierConnectionDao,
                                                     ConnectionInttraRepository connectionInttraRepository,
                                                     NetworkParticipantService networkParticipantService,
                                                     ConnectionsAuditTrailService connAuditTrailService) {
        this.carrierConnectionDao = carrierConnectionDao;
        this.connectionInttraRepository = connectionInttraRepository;
        this.networkParticipantService = networkParticipantService;
        this.connAuditTrailService = connAuditTrailService;
    }

    public Map<String, String> migrateCustomerConnectionRequests(InttraPrincipal loggedInUser,
                                                                 Integer customerNetworkParticipantId,
                                                                 boolean override,
                                                                 Integer carrierInttraCompanyId,
                                                                 Integer mockedLOAId) {
        log.info("Connection Request Migration for : " + customerNetworkParticipantId);
        Map<String, String> results = new HashMap<>();
        Utils.validateLoggedInUserAsINTTRAAdmin(loggedInUser);

        NetworkParticipant customerNetworkParticipant = networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid networkparticipantId provided" + customerNetworkParticipantId));

        List<Integer> carrierInttraCompanyIdList = carrierInttraCompanyId != null && carrierInttraCompanyId > 0 ? Collections.singletonList(carrierInttraCompanyId) :
                connectionInttraRepository.getBusinessPartners(customerNetworkParticipant.getInttraCompanyId());
        for (Integer carrierCompanyId : carrierInttraCompanyIdList) {
            try {
                NetworkParticipant carrierNetworkParticipant = validateAndGetCarrier(carrierCompanyId);
                String migrationResult = migrateCustomerConnectionRequests(loggedInUser, customerNetworkParticipant, carrierNetworkParticipant, override, mockedLOAId);
                results.put(String.format("%s-%s", customerNetworkParticipant.getInttraCompanyId().toString(), carrierCompanyId.toString()), migrationResult);
            }
            catch (Exception ex) {
                log.error("Error during migration:  ", ex);
                results.put(String.format("%s-%s", customerNetworkParticipant.getInttraCompanyId().toString(), carrierCompanyId.toString()), "Error: " + ex.getMessage());
            }
        }
        return results;
    }

    @Transactional
    private String migrateCustomerConnectionRequests(InttraPrincipal inttraPrincipal,
                                                     NetworkParticipant customerNetworkParticipant,
                                                     NetworkParticipant carrierNetworkParticipant,
                                                     boolean override,
                                                     Integer mockedLOAId) {
        CarrierConnectionRequest carrierConnectionRequestFromBP = connectionInttraRepository.getBusinessPartnershipAsConnectionRequest(customerNetworkParticipant.getInttraCompanyId(),
                carrierNetworkParticipant.getInttraCompanyId());

        String result = "";

        if(carrierConnectionRequestFromBP != null) {

            carrierConnectionRequestFromBP.setCustomerNetworkParticipantId(customerNetworkParticipant.getId());
            carrierConnectionRequestFromBP.setCarrierNetworkParticipantId(carrierNetworkParticipant.getId());

            if(mockedLOAId != null && mockedLOAId > 0) {
                carrierConnectionRequestFromBP.setLoaId(mockedLOAId);
            }

            Optional<CarrierConnectionRequest> carrierConnectionRequestFromNetwork = carrierConnectionDao.getCarrierConnectionRequestByPartnership(customerNetworkParticipant.getId(), carrierNetworkParticipant.getId());

            if (carrierConnectionRequestFromNetwork.isPresent() && !override) {
                return  "Already present AND Override = false";
            }
            else {
                if(carrierConnectionRequestFromNetwork.isPresent()) {
                    carrierConnectionRequestFromBP.setId(carrierConnectionRequestFromNetwork.get().getId());
                    carrierConnectionRequestFromBP.setAuditTrailId(carrierConnectionRequestFromNetwork.get().getAuditTrailId());
                    deleteCarrierConnectionRequest(carrierConnectionRequestFromBP);
                    result = "Deleted And ";
                }

                addCarrierConnectionRequest(inttraPrincipal, carrierConnectionRequestFromBP);
                result = Strings.nullToEmpty(result) + "Added Successfully";
            }
        }

        return result;
    }

    private void addCarrierConnectionRequest(InttraPrincipal inttraPrincipal, CarrierConnectionRequest carrierConnectionRequest) {
        List<Field> fieldList = Collections.singletonList(Field.builder().name("carrierConnectionRequest").displayName("Migrated Request").build());
        ConnectionsAuditTrail auditTrail = connAuditTrailService.save(inttraPrincipal, Feature.CARRIER_CONNECTIONS_UPDATES, fieldList);
        carrierConnectionRequest.setAuditTrailId(auditTrail.getAuditTrailId());
        carrierConnectionDao.addCarrierConnectionRequest(carrierConnectionRequest);
        carrierConnectionDao.updateCarrierConnectionStatus(carrierConnectionRequest);
        carrierConnectionDao.updateAudit(carrierConnectionRequest);
    }

    private void deleteCarrierConnectionRequest(CarrierConnectionRequest carrierConnectionRequest) {
        carrierConnectionDao.deleteConnectionRequest(carrierConnectionRequest);
    }

    private NetworkParticipant validateAndGetCarrier(Integer carrierInttraCompanyId) {
        NetworkParticipant carrierNetworkParticipant = networkParticipantService.getNetworkParticipant(ParticipantIdentifier.builder()
                .type(ParticipantIdentifierType.INTTRACompanyId)
                .inttraCompanyId(carrierInttraCompanyId.toString())
                .build()).orElseThrow(() -> new IllegalArgumentException("Invalid InttraCompanyId provided, " + carrierInttraCompanyId.toString()));

        if(carrierNetworkParticipant.getAddress() == null || carrierNetworkParticipant.getAddress().size() == 0) {
            throw new IllegalStateException("Invalid carrier set up -- Address not found");
        }

        if(!carrierNetworkParticipant.hasCarrierFunctions()) {
            throw new IllegalArgumentException(String.format("Company %s does not have carrier functions:", carrierInttraCompanyId.toString()));
        }

        return carrierNetworkParticipant;
    }
}
