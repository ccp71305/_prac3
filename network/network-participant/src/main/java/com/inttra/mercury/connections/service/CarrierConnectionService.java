package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.common.base.Supplier;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.LOAFile;
import com.inttra.mercury.connections.model.carrierconnections.ServiceModule;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.connections.model.connectionrules.DataFieldRequiredType;
import com.inttra.mercury.connections.persistence.CarrierConnectionDao;
import com.inttra.mercury.connections.persistence.ConnectionInttraRepository;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.services.GeographyService;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.connections.service.Utils.validateAndGetNetworkParticipantAsCarrier;
import static com.inttra.mercury.connections.service.Utils.validateAndGetNetworkParticipantAsCustomer;
import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserAsAdmin;

@Slf4j
public class CarrierConnectionService {

    private NetworkParticipantService networkParticipantService;
    private ConnectionRulesService connRulesService;
    private ConnectionInttraRepository connInttraDao;
    private CarrierConnectionDao carrierConnectionDao;
    private GeographyService geographyService;


    @Inject
    public CarrierConnectionService(NetworkParticipantService networkParticipantService,
                                    ConnectionInttraRepository connInttraDao,
                                    ConnectionRulesService connRulesService,
                                    CarrierConnectionDao carrierConnectionDao,
                                    GeographyService geographyService) {

        this.networkParticipantService = networkParticipantService;
        this.connRulesService = connRulesService;
        this.connInttraDao = connInttraDao;
        this.carrierConnectionDao = carrierConnectionDao;
        this.geographyService = geographyService;

    }

    public List<NetworkParticipant> getAvailableCarriers(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId) {
        NetworkParticipant customerNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        validateLoggedInUserAsAdmin(inttraPrincipal, customerNetworkParticipant);

        // TODO: Exclude Carriers with already connection requests.
        return carrierConnectionDao.getAvailableCarrier(getNetworkParticipantAddressCountry(customerNetworkParticipant));
    }

    public List<ServiceModule> getModules(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId, int carrierNetworkParticipantId) {
        // Validate Customer, Carrier and loggedInUser has AdminRule

        List<ServiceModule> resultList = new ArrayList<>();
        NetworkParticipant custNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        NetworkParticipant carrNetworkParticipant = validateAndGetNetworkParticipantAsCarrier(() -> networkParticipantService.getNetworkParticipantById(carrierNetworkParticipantId));
        validateLoggedInUserAsAdmin(inttraPrincipal, custNetworkParticipant);
        List<ModuleType> participantModules = getModules(custNetworkParticipant.getInttraCompanyId(), carrNetworkParticipant.getInttraCompanyId());
        ServiceModule.DEFAULT_SERVICE_MODULES.forEach(serviceModule -> {
            ServiceModule copyOfServiceModule = JsonSupport.deepCopy(serviceModule);
            if (CollectionSupport.collectionHas(participantModules, copyOfServiceModule.getModule())) {
                copyOfServiceModule.setEnabled(true);
            }
            resultList.add(copyOfServiceModule);
        });
        return resultList;
    }

    public List<DataField> getDataFields(InttraPrincipal inttraPrincipal, int customerNetworkParticipantId, int carrierNetworkParticipantId) {
        // Validate Customer, Carrier and loggedInUser has AdminRule
        NetworkParticipant custNetworkParticipant = validateAndGetNetworkParticipantAsCustomer(() -> networkParticipantService.getNetworkParticipantById(customerNetworkParticipantId));
        NetworkParticipant carrNetworkParticipant = validateAndGetNetworkParticipantAsCarrier(() -> networkParticipantService.getNetworkParticipantById(carrierNetworkParticipantId));
        validateLoggedInUserAsAdmin(inttraPrincipal, custNetworkParticipant);
        return getDataFields(custNetworkParticipant, carrNetworkParticipant);

    }

    public void deleteLoaFile(InttraPrincipal inttraPrincipal, int fileId) {
        log.info("Deleting LOA File with ID: " + fileId);
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        carrierConnectionDao.deleteLoaFile(fileId);
    }

    public LOAFile updateLOAFile(InttraPrincipal inttraPrincipal, byte[] newFileAsByteArr, String fileName, int fileId) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        LOAFile fileInDB = getLOAFile(fileId);
        return carrierConnectionDao.updateLoaFile(LOAFile.builder()
                .id(fileInDB.getId())
                .file(newFileAsByteArr)
                .fileName(fileName)
                .fileSize(newFileAsByteArr.length)
                .lastModifiedBy(inttraPrincipal.getId())
                .build());
    }

    public LOAFile addLoaFile(InttraPrincipal inttraPrincipal,  byte[] fileAsByteArr, String fileName) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        return carrierConnectionDao.addLoaFile(LOAFile.builder().file(fileAsByteArr)
                .fileName(fileName)
                .fileSize(fileAsByteArr.length)
                .createdBy(inttraPrincipal.getId())
                .lastModifiedBy(inttraPrincipal.getId())
                .build());
    }

    public LOAFile getLOAFile(InttraPrincipal inttraPrincipal, int fileId) {
        NetworkParticipant loggedInUserNp = validateLoggedInUserAsAdmin(inttraPrincipal, getLoggedInUserNetworkParticipantSupplier(inttraPrincipal));
        // Todo: Validation if LOA belongs to either customer Or Carrier. (Validate from the Carrier Connection Request)
        return getLOAFile(fileId);
    }

    private LOAFile getLOAFile(int fileId) {
        return carrierConnectionDao.getLoaFile(fileId).orElseThrow(() -> new NotFoundException("No LOA File Found with fileID: " + fileId));
    }


    private List<ModuleType> getModules(Integer customerInttraCompanyId, Integer carrierInttraCompanyId) {
        return connInttraDao.getServiceCode(customerInttraCompanyId, carrierInttraCompanyId)
                .stream().filter(code -> !Strings.isNullOrEmpty(code))
                .map(legacyCode -> ModuleType.fromLegacyCode(legacyCode))
                .collect(Collectors.toList());
    }

    private List<DataField> getDataFields(NetworkParticipant customerNetworkParticipant, NetworkParticipant carrierNetworkParticipant) {
        List<ConnectionRule> carrierConnectionRules =  connRulesService.findConnectionRules(carrierNetworkParticipant.getId(), null, true);
        Country customerRegAddressCountry = Country.builder().standardName(getNetworkParticipantAddressCountry(customerNetworkParticipant)).build();
        Supplier<Optional<Country>> customerRegAddressCountrySupplier = () -> Optional.ofNullable(geographyService.getCountry(customerRegAddressCountry));

        Map<String, DataField> dataFieldMap = carrierConnectionRules.stream().filter(connectionRule -> connectionRule.matchesCustomerRegisteredAddress(customerRegAddressCountrySupplier))
                .map(ConnectionRule::getFields).findFirst().orElse(DataField.getDefaultDataFields(customerRegAddressCountrySupplier))
                .stream().collect(Collectors.toMap(dField -> dField.getFieldName(), dataField -> dataField));

        // Add Gov Tax Id field Id not present
        if(!dataFieldMap.containsKey(DataField.GOVT_TAX_ID.getFieldName())) {
            dataFieldMap.put(DataField.GOVT_TAX_ID.getFieldName(), DataField.getGovtTaxId(customerRegAddressCountrySupplier));
        }

        if(!dataFieldMap.containsKey(DataField.CUSTOMER_COMMENTS.getFieldName())) {
            dataFieldMap.put(DataField.CUSTOMER_COMMENTS.getFieldName(), DataField.CUSTOMER_COMMENTS);
        }

        return dataFieldMap.values().stream().map(dataField -> {
            if(dataField.getIsRequired() == null) {
                dataField.setIsRequired(DataFieldRequiredType.O);
            }
            return dataField;
        }).collect(Collectors.toList());
    }

    private String getNetworkParticipantAddressCountry(NetworkParticipant networkParticipant) {
        return Optional.ofNullable(networkParticipant.getAddress())
                .stream().flatMap(List::stream)
                .map(Address::getCountry)
                .findFirst().orElseThrow(() -> new IllegalStateException("Country is not found for NetworkParticipantId: " + networkParticipant.getId()));
    }

    private Supplier<Optional<NetworkParticipant>> getLoggedInUserNetworkParticipantSupplier(InttraPrincipal inttraPrincipal) {
        if (inttraPrincipal.getNetworkParticipantId() != null && inttraPrincipal.getNetworkParticipantId() > 0) {
            return () -> networkParticipantService.getNetworkParticipantById(inttraPrincipal.getNetworkParticipantId());
        }
        return () -> Optional.ofNullable(networkParticipantService.getNetworkParticipant(inttraPrincipal.getCompanyId().toString()));
    }
}
