package com.inttra.mercury.vas.mappers.hapaglloyd;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.mappers.InttraToCarrierValueAddedServiceRequestMapper;
import com.inttra.mercury.vas.model.hapaglloyd.ContainerGroup;
import com.inttra.mercury.vas.model.hapaglloyd.HapagLloydValueAddedServiceRequest;
import com.inttra.mercury.vas.model.hapaglloyd.PartyFunctions;
import com.inttra.mercury.vas.model.hapaglloyd.RoutingOfShipment;
import com.inttra.mercury.vas.model.hapaglloyd.constants.CargoType;
import com.inttra.mercury.vas.model.hapaglloyd.constants.Language;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.constants.PartyRole;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class InttraToHapaglloydValueAddedServiceRequestMapper implements InttraToCarrierValueAddedServiceRequestMapper<HapagLloydValueAddedServiceRequest> {

    private final ContainerTypeClient containerTypeClient;

    @Inject
    public InttraToHapaglloydValueAddedServiceRequestMapper(ContainerTypeClient containerTypeClient) {
        this.containerTypeClient = containerTypeClient;
    }

    /**
     * Maps INTTRA's Value Added Service Request to HL's Value Added Service Request request
     *
     * @param inttraValueAddedServiceRequest Validated INTTRA VAS request
     * @return HL VAS Request
     */
    @Override
    public HapagLloydValueAddedServiceRequest mapRequest(ValueAddedServiceRequest inttraValueAddedServiceRequest, InttraPrincipal actor) {
        if (inttraValueAddedServiceRequest == null) {
            throw new WebApplicationException("Request cannot be null", Response.Status.BAD_REQUEST);
        }
        HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest = new HapagLloydValueAddedServiceRequest();
        hapagLloydValueAddedServiceRequest.setCustomer(actor.getCompanyId());
        mapPartyFunctions(inttraValueAddedServiceRequest.getCodedParties(), hapagLloydValueAddedServiceRequest);
        mapRateAgreementNumber(inttraValueAddedServiceRequest.getContractOrTariffNumber(), hapagLloydValueAddedServiceRequest);
        hapagLloydValueAddedServiceRequest.setLanguage(Language.ENGLISH);
        mapRoutingOfShipment(inttraValueAddedServiceRequest, hapagLloydValueAddedServiceRequest);
        mapContainerGroup(inttraValueAddedServiceRequest, hapagLloydValueAddedServiceRequest);

        return hapagLloydValueAddedServiceRequest;
    }

    private void mapPartyFunctions(Map<PartyRole, Integer> codedParties, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        if (codedParties != null && codedParties.size() > 0) {
            PartyFunctions partyFunctions = new PartyFunctions();

            partyFunctions.setShipper(codedParties.get(PartyRole.Shipper));
            partyFunctions.setConsignee(codedParties.get(PartyRole.Consignee));
            partyFunctions.setContractParty(codedParties.get(PartyRole.ContractParty));
            partyFunctions.setForwarder(codedParties.get(PartyRole.Forwarder));
            partyFunctions.setNotifyParty(codedParties.get(PartyRole.MainNotifyParty));
            partyFunctions.setAdditionalNotifyParty1(codedParties.get(PartyRole.FirstAdditionalNotifyParty));
            partyFunctions.setAdditionalNotifyParty2(codedParties.get(PartyRole.SecondAdditionalNotifyParty));

            hapagLloydValueAddedServiceRequest.setPartyFunctions(partyFunctions);
        }
    }

    private void mapRateAgreementNumber(String contractOrTariffNumber, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        if (StringUtils.isNotBlank(contractOrTariffNumber)) {
            hapagLloydValueAddedServiceRequest.setRateAgreementNumber(contractOrTariffNumber);
        }
    }

    private void mapRoutingOfShipment(ValueAddedServiceRequest inttraValueAddedServiceRequest, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        RoutingOfShipment routingOfShipment = new RoutingOfShipment();
        routingOfShipment.setPlaceOfCarrierReceipt(inttraValueAddedServiceRequest.getPlaceOfReceipt());
        routingOfShipment.setPlaceOfCarrierDelivery(inttraValueAddedServiceRequest.getPlaceOfDelivery());
        routingOfShipment.setEarliestDepartureDate(inttraValueAddedServiceRequest.getDepartureDate());
        routingOfShipment.setLatestDeliveryDate(inttraValueAddedServiceRequest.getLatestDeliveryDate());
        routingOfShipment.setVesselName(inttraValueAddedServiceRequest.getVesselName());
        routingOfShipment.setVesselName(inttraValueAddedServiceRequest.getVesselName());
        hapagLloydValueAddedServiceRequest.setRoutingOfShipment(routingOfShipment);
    }

    private void mapContainerGroup(ValueAddedServiceRequest inttraValueAddedServiceRequest, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        ContainerGroup containerGroup;
        List<ContainerGroup> containerGroups = new ArrayList<>();
        for (Container container : inttraValueAddedServiceRequest.getContainers()) {
            containerGroup = new ContainerGroup();
            containerGroup.setContainerGroupId(1);
            containerGroup.setNumberOfContainers(container.getQuantity());
            containerGroup.setContainerIsoSizeType(containerGroupCode(container.getIsoCode()));
            containerGroup.setCargoType(getCargoType(container));
            containerGroup.setDangerousGoods(container.isHazardous());
            containerGroup.setShippersOwned(container.isShipperOwned());
            containerGroups.add(containerGroup);
        }
        hapagLloydValueAddedServiceRequest.setContainerGroups(containerGroups);
    }

    private CargoType getCargoType(Container container) {
        if (container.isOverSized()) {
            return CargoType.OOG;
        }

        if (container.isRefrigerated()) {
            return CargoType.REEFER;
        }

        if (container.isNonActiveRefrigerated()) {
            return CargoType.NON_OPERATIVE_REEFER;
        }
        return CargoType.DRY;
    }

    private String containerGroupCode(String isoCode) {
        String groupCode = containerTypeClient.getContainerType(isoCode).getGroupCode();
        return StringUtils.isNotBlank(groupCode) ? groupCode : isoCode;
    }

}
