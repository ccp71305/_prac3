package com.inttra.mercury.vas;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.vas.config.ExternalValueAddedServiceDefinition;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.constants.Haulage;
import com.inttra.mercury.vas.model.inttra.constants.Locale;
import com.inttra.mercury.vas.model.inttra.constants.MovementType;
import com.inttra.mercury.vas.model.inttra.constants.VolumeUom;
import com.inttra.mercury.vas.model.inttra.constants.WeightUom;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.vas.networkservices.participant.model.ParticipantIdentifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class TestUtil {

    public static NetworkParticipant createNetworkParticipant(String scac) {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setScacCode(scac);
        networkParticipant.setId(scac.hashCode());
        networkParticipant.setInttraCompanyId(scac.hashCode());
        networkParticipant.setName(scac);
        List<ParticipantIdentifier> identifiers = Arrays.asList(new ParticipantIdentifier(), new ParticipantIdentifier());
        identifiers.get(0).setType("scacCode");
        identifiers.get(0).setValue(scac);
        identifiers.get(1).setType("inttraCompanyId");
        identifiers.get(1).setValue(String.valueOf(scac.hashCode()));
        networkParticipant.setIdentifier(identifiers);
        return networkParticipant;
    }

    public static Geography createGeography(String unloc) {
        Geography geography = new Geography();
        geography.setUnLocode(unloc);
        geography.setLocationName(unloc);
        geography.setCountryName(unloc);
        geography.setSubdivisionName(unloc);
        return geography;
    }

    public static ContainerType createContainerType(String isoTypeCode) {
        ContainerType containerType = new ContainerType();
        containerType.setId(1);
        containerType.setTypeCode(isoTypeCode);
        containerType.setGroupCode(isoTypeCode);
        return containerType;
    }

    public static HSCode createHSCode(String hsValue) {
        HSCode hsCode = new HSCode();
        hsCode.setHsCode(hsValue);
        return hsCode;
    }

    public static ValueAddedServiceRequest createInttraVasRequest(String scac) {
        ValueAddedServiceRequest valueAddedServiceRequest = new ValueAddedServiceRequest();
        valueAddedServiceRequest.setScacCode(scac);
        valueAddedServiceRequest.setPortOfLoad("A");
        valueAddedServiceRequest.setPortOfDischarge("B");
        valueAddedServiceRequest.setPlaceOfReceipt("C");
        valueAddedServiceRequest.setPlaceOfDelivery("D");
        valueAddedServiceRequest.setMovementType(MovementType.DoorToPort);
        valueAddedServiceRequest.setLocale(Locale.FR);
        valueAddedServiceRequest.setHaulage(Haulage.MerchantToCarrier);
        valueAddedServiceRequest.setDepartureDate("2020-01-01");
        Container vasContainer = new Container();
        vasContainer.setTotalNetWeightUom(WeightUom.KG);
        vasContainer.setTotalVolumeUom(VolumeUom.CBM);
        vasContainer.setTotalVolume(1.0);
        vasContainer.setTotalNetWeight(1.0);
        vasContainer.setShipperOwned(true);
        vasContainer.setRefrigerated(true);
        vasContainer.setQuantity(1);
        vasContainer.setOverSized(true);
        vasContainer.setIsoCode("E");
        vasContainer.setHazardous(true);
        vasContainer.setHsCode("F");
        valueAddedServiceRequest.setContainers(List.of(vasContainer));
        return valueAddedServiceRequest;
    }

    public static ExternalValueAddedServiceDefinition createExternalVasDefinition() {
        ExternalValueAddedServiceDefinition definition = new ExternalValueAddedServiceDefinition();
        definition.setName("vas");
        definition.setUri("/vas");
        definition.setScacs(Set.of("scac"));
        definition.setRetries(1);
        definition.setMethod("get");
        return definition;
    }

    public static final <E> E getJsonResource(String resource, TypeReference<E> typeReference) {
        try {
            return JsonSupport.OBJECT_MAPPER.readValue(getResource(resource), typeReference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static final InputStream getResource(String resource) {
        return TestUtil.class.getClassLoader().getResourceAsStream(resource);
    }
}
