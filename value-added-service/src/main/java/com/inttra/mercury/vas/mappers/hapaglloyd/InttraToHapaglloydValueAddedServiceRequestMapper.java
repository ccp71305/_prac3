package com.inttra.mercury.vas.mappers.hapaglloyd;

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
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class InttraToHapaglloydValueAddedServiceRequestMapper implements InttraToCarrierValueAddedServiceRequestMapper<HapagLloydValueAddedServiceRequest> {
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
        hapagLloydValueAddedServiceRequest.setRateAgreementNumber(inttraValueAddedServiceRequest.getContractOrTariffNumber());
        hapagLloydValueAddedServiceRequest.setLanguage(Language.ENGLISH);
        mapRoutingOfShipment(inttraValueAddedServiceRequest, hapagLloydValueAddedServiceRequest);
        mapContainerGroup(inttraValueAddedServiceRequest, hapagLloydValueAddedServiceRequest);

        return hapagLloydValueAddedServiceRequest;
    }

    private void mapPartyFunctions(Map<PartyRole, Integer> codedParties, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        if (codedParties != null && codedParties.size() > 0) {
            PartyFunctions partyFunctions = new PartyFunctions();
            if (codedParties.get(PartyRole.Shipper) != null) {
                partyFunctions.setShipper(codedParties.get(PartyRole.Shipper));
            }

            if (codedParties.get(PartyRole.Consignee) != null) {
                partyFunctions.setConsignee(codedParties.get(PartyRole.Consignee));
            }

            if (codedParties.get(PartyRole.ContractParty) != null) {
                partyFunctions.setContractParty(codedParties.get(PartyRole.ContractParty));
            }

            if (codedParties.get(PartyRole.Forwarder) != null) {
                partyFunctions.setForwarder(codedParties.get(PartyRole.Forwarder));
            }

            if (codedParties.get(PartyRole.MainNotifyParty) != null) {
                partyFunctions.setNotifyParty(codedParties.get(PartyRole.MainNotifyParty));
            }

            if (codedParties.get(PartyRole.FirstAdditionalNotifyParty) != null) {
                partyFunctions.setAdditionalNotifyParty1(codedParties.get(PartyRole.FirstAdditionalNotifyParty));
            }

            if (codedParties.get(PartyRole.SecondAdditionalNotifyParty) != null) {
                partyFunctions.setAdditionalNotifyParty2(codedParties.get(PartyRole.SecondAdditionalNotifyParty));
            }

            hapagLloydValueAddedServiceRequest.setPartyFunctions(partyFunctions);

        }
    }

    private void mapRoutingOfShipment(ValueAddedServiceRequest inttraValueAddedServiceRequest, HapagLloydValueAddedServiceRequest hapagLloydValueAddedServiceRequest) {
        RoutingOfShipment routingOfShipment = new RoutingOfShipment();
        routingOfShipment.setPlaceOfCarrierReceipt(inttraValueAddedServiceRequest.getPlaceOfReceipt());
        routingOfShipment.setPlaceOfCarrierDelivery(inttraValueAddedServiceRequest.getPlaceOfDelivery());
        routingOfShipment.setEarliestDepartureDate(DateTime.parse(inttraValueAddedServiceRequest.getDepartureDate()));
        routingOfShipment.setLatestDeliveryDate(DateTime.parse(inttraValueAddedServiceRequest.getLatestDeliveryDate()));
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
            containerGroup.setContainerIsoSizeType(container.getIsoCode());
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

}
