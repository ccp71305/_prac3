package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.carrierconnections.CompanyInfo;
import com.inttra.mercury.connections.model.carrierconnections.ConnectionRequestStatusType;
import com.inttra.mercury.connections.model.carrierconnections.StatusReason;
import com.inttra.mercury.connections.persistence.mapper.CarrierConnectionMapper;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CarrierConnectionDao {

    private CarrierConnectionMapper mapper;

    @Inject
    public CarrierConnectionDao(CarrierConnectionMapper mapper) {
        this.mapper = mapper;
    }

    public List<NetworkParticipant> getAvailableCarrier(String customerRegisteredCountry) {
        return mapper.getAvailableCarriers(customerRegisteredCountry);
    }

    public Optional<LOAFile> getLoaFile(int fileId) {
        return Optional.ofNullable(getLoaFileInternal(fileId));
    }

    private LOAFile getLoaFileInternal(int fileId) {
        return mapper.getLOAFile(fileId);
    }

    public LOAFile addLoaFile(LOAFile loaFile) {
        mapper.insertLoaFile(loaFile);
        return getLoaFileInternal(loaFile.getId());
    }

    public LOAFile updateLoaFile(LOAFile loaFile) {
        if(getLoaFile(loaFile.getId()).isPresent()) {
            mapper.updateLoaFile(loaFile);
            return mapper.getLOAFile(loaFile.getId());
        }
        else {
            throw new NotFoundException("No LOA file found for ID: " + loaFile.getId());
        }
    }

    public void deleteLoaFile(int fileId) {
        if(getLoaFile(fileId).isPresent()) {
            mapper.deleteLoaFile(fileId);
        }
        else {
            throw new NotFoundException("No LOA file found for ID: " + fileId);
        }
    }

    public List<CarrierConnectionRequest> getCarrierConnectionRequestsByCustomer(List<Integer> customerNetworkParticipantIds,
                                                                                 List<Integer> carrierNetworkParticipantIds,
                                                                                 List<String> sortByFieldNames,
                                                                                 String carrierName,
                                                                                 String status,
                                                                                 String loaStatus,
                                                                                 String sortOrder,
                                                                                 int offset,
                                                                                 int batchSize) {
        return mapper.getCarrierConnectionRequestsByCustomer(customerNetworkParticipantIds,
                carrierNetworkParticipantIds,
                sortByFieldNames,
                carrierName,
                status,
                loaStatus,
                sortOrder,
                offset,
                batchSize);
    }

    public int getCarrierConnectionRequestsCountByCustomer(List<Integer> customerNetworkParticipantIds, List<Integer> carrierNetworkParticipantIds, String carrierName,
                                                           String status,
                                                           String loaStatus) {
        return mapper.getCarrierConnectionRequestsCountByCustomer(customerNetworkParticipantIds,  carrierNetworkParticipantIds, carrierName, status, loaStatus);
    }

    public int getCarrierConnectionRequestsCountByCarrier(List<Integer> carrierNetworkParticipantIds,
                                                          List<Integer> customerNetworkParticipantIds,
                                                          String status,
                                                          LocalDate fromDate,
                                                          LocalDate toDate,
                                                          String customerCountryName) {
        return mapper.getCarrierConnectionRequestsCountByCarrier(carrierNetworkParticipantIds, customerNetworkParticipantIds, status, fromDate, toDate, customerCountryName);
    }

    public List<CarrierConnectionRequest> getCarrierConnectionRequestsByCarrier(List<Integer> carrierNetworkParticipantIds,
                                                                                List<Integer> customerNetworkParticipantIds,
                                                                                String status,
                                                                                LocalDate fromDate,
                                                                                LocalDate toDate,
                                                                                String customerCountryName,
                                                                                List<String> sortByFieldNames,
                                                                                String sortOrder,
                                                                                int offset,
                                                                                int batchSize) {
        return mapper.getCarrierConnectionRequestsCarrier(carrierNetworkParticipantIds, customerNetworkParticipantIds, status,
                fromDate, toDate, customerCountryName, sortByFieldNames, sortOrder, offset, batchSize);
    }

    public Optional<CarrierConnectionRequest> getCarrierConnectionRequestById(int id) {
        return Optional.ofNullable(mapper.getCarrierConnectionRequestById(id));
    }

    public Optional<CarrierConnectionRequest> getCarrierConnectionRequestByPartnership(int customerNetworkParticipantId, int carrierNetworkParticipantId) {
        return Optional.ofNullable(mapper.getCarrierConnectionRequestByPartnership(customerNetworkParticipantId, carrierNetworkParticipantId));
    }

    public CarrierConnectionRequest addCarrierConnectionRequest(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.insertCarrierConnectionRequest(carrierConnectionRequest);
        mapper.insertCarrierConnectionRequestDataFields(carrierConnectionRequest);
        mapper.insertCarrierConnectionRequestServiceModules(carrierConnectionRequest);
        return mapper.getCarrierConnectionRequestById(carrierConnectionRequest.getId());
    }

    public CarrierConnectionRequest updateCarrierConnectionRequest(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.updateCarrierConnectionRequest(carrierConnectionRequest);

        // refresh DataFields
        refreshDataFields(carrierConnectionRequest);

        // refresh Service Modules
        refreshServiceModules(carrierConnectionRequest);

        return mapper.getCarrierConnectionRequestById(carrierConnectionRequest.getId());

    }

    public void refreshServiceModules(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.deleteServiceModuleForRequest(carrierConnectionRequest.getId());
        mapper.insertCarrierConnectionRequestServiceModules(carrierConnectionRequest);
    }

    public void refreshDataFields(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.deleteDataFieldsForRequest(carrierConnectionRequest.getId());
        mapper.insertCarrierConnectionRequestDataFields(carrierConnectionRequest);
    }

    public void updateCarrierConnectionStatus(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.updateCarrierConnectionRequestStatus(carrierConnectionRequest.getId(), carrierConnectionRequest.getStatus().getType());

        mapper.deleteStatusReasonForRequest(carrierConnectionRequest.getId());
        if(carrierConnectionRequest.getStatus().getType().isHasReasons()
                && carrierConnectionRequest.getReasonIds() != null
                && !carrierConnectionRequest.getReasonIds().isEmpty()) {
            mapper.insertCarrierConnectionRequestStatusReasons(carrierConnectionRequest);
        }
    }

    public Optional<CompanyInfo> getCompanyInfo(int networkParticipantId) {
        return Optional.ofNullable(mapper.getCompanyInfo(networkParticipantId));
    }

    public List<StatusReason> getStatusReasonList(ConnectionRequestStatusType mappingStatus) {
        return mapper.getStatusReasonList(mappingStatus.name());
    }

    public List<Integer> getExistingAssociatedCarrierNpIdList(int customerNetworkParticipantId) {
        return mapper.getExistingAssociatedCarrierNpIdList(customerNetworkParticipantId);
    }

    public void updateAudit(CarrierConnectionRequest carrierConnectionRequest) {
        mapper.updateAudit(carrierConnectionRequest);
    }

    public void deleteConnectionRequest(CarrierConnectionRequest carrierConnectionRequest) {
        if(carrierConnectionRequest.getId() > 0) {
            mapper.deleteConnectionStatusReason(carrierConnectionRequest.getId());
            mapper.deleteConnectionServices(carrierConnectionRequest.getId());
            mapper.deleteConnectionDataFields(carrierConnectionRequest.getId());

            if(carrierConnectionRequest.getLoaId() != null && carrierConnectionRequest.getLoaId() > 0) {
                mapper.deleteConnectionLOA(carrierConnectionRequest.getLoaId().intValue());
            }

            mapper.deleteConnectionRequest(carrierConnectionRequest.getId());
        }

    }
}
