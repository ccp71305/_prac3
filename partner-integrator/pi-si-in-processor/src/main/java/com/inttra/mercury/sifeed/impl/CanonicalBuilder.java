package com.inttra.mercury.sifeed.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.common.schema.visibility.core.v1.CoreTransactionStateValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocCarriageType;
import com.inttra.mercury.shippinginstruction.model.Channel;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Address;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Country;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIStateType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CanonicalBuilder {

    private static ObjectMapper objectMapper = new ObjectMapper();
    private static String DATE_FORMAT = "yyyyMMddHHmmss";

    /**
     * Map Partner Integrator SI Enum to SI Contract Enum, by enum value
     * @param siContractEnumClass SI Contract Enum Class
     * @param enumValue PI Enum value (as string)
     * @param element Description of element to be mapped
     * @param <E> Type of SI Contract Enum
     * @return SI Contract Enum of type E
     */
    private <E extends Enum<E>> E getSIContractEnumByValue(Class<E> siContractEnumClass, String enumValue, String element) {
        E siContractType = EnumUtils.getEnum(siContractEnumClass, enumValue);
        if (siContractType == null) {
            throw new SIContractMappingException(String.format("Could not map Partner Integrator Enum Type '%s' to SI Contract Enum Type for element '%s'", enumValue, element));
        }
        return siContractType;
    }

    private void setContractDates(SIContract contract, List<PIHdrDateDetailsType> dates) {
        for (PIHdrDateDetailsType date : dates) {
            if (date.getType() == PISIHdrDateTypeValues.CREATION_DATE) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
                LocalDateTime dateTime = LocalDateTime.parse(date.getValue(), formatter);
                contract.setCreationDatetime(new com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date(dateTime));
            } else if (date.getType() == PISIHdrDateTypeValues.MESSAGE_DATE) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
                LocalDateTime dateTime = LocalDateTime.parse(date.getValue(), formatter);
                contract.setMessageDatetime(new com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date(dateTime));
            }
        }
    }

    private void setReferences(SIContract contract, ExportSIPartInt exportSIPartInt) {
        List<PISIHdrReferenceType> references = exportSIPartInt.getTransactions().getTransaction().getContent().getDetails().getReferences().getReference();
        List<SIReference> siReferences = new ArrayList<>();
        for (PISIHdrReferenceType reference : references) {
            try {
                SIReference siReference = new SIReference();
                siReference.setReferenceType(SIReferenceType.valueOf(reference.getType().value().value()));
                siReference.setReferenceValue(reference.getValue());
                siReferences.add(siReference);
            } catch(Exception ex){
                log.error("Invalid References, Ignoring ", ex);
            }
        }
        contract.setReferences(siReferences);
    }

    private void setUnStructuredAddressLines(List<String> addressLines, Address address) {
        int lineNum = 0;
        for (String addressLine : addressLines) {
            if (lineNum == 0) {
                address.setUnstructuredAddress01(addressLine);
            } else if (lineNum == 1) {
                address.setUnstructuredAddress02(addressLine);
            } else if (lineNum == 2) {
                address.setUnstructuredAddress03(addressLine);
            } else if (lineNum == 3) {
                address.setUnstructuredAddress04(addressLine);
            }
        }
    }

    private void setUnstructuredAddress(PISIHdrPartyType party, TransactionParty tp) {
        Address address = new Address();
        if (party.getAddress() != null) {
            if (party.getAddress().getUnstructuredAddress() != null) {
                List<String> addressLines = party.getAddress().getUnstructuredAddress().getAddressLine();
                setUnStructuredAddressLines(addressLines, address);
            }
        }
        tp.setAddress(address);
    }

    private void setStreetLines(PISIHdrPartyType party, Address address) {
        List<String> streetLines = party.getAddress().getStructuredAddress().getStreet();
        int lineNum = 0;
        if (streetLines != null) {
            for (String streetLine : streetLines) {
                if (lineNum == 0) {
                    address.setStreet01(streetLine);
                } else if (lineNum == 1) {
                    address.setStreet02(streetLine);
                }
            }
        }
    }

    private void setStructuredAddress(PISIHdrPartyType party, TransactionParty tp) {
        Address address = new Address();
        if (party.getAddress() != null) {
            if (party.getAddress().getStructuredAddress() != null) {
                setStreetLines(party, address);
                address.setCity(party.getAddress().getStructuredAddress().getCity());
                Country country = new Country();
                if (party.getAddress().getStructuredAddress().getCountry() != null)
                    country.setCountryCodeValue(party.getAddress().getStructuredAddress().getCountry().getValue());
                country.setCountryCodeType(CountryCodeType.ISO);
                address.setCountry(country);
                address.setPostalCode(party.getAddress().getStructuredAddress().getPostalCode());
                address.setState(party.getAddress().getStructuredAddress().getState());
                tp.setAddress(address);
            }
        }
    }

    private void setParties(SIContract contract, ExportSIPartInt exportSIPartInt) {
        List<PISIHdrPartyType> parties = exportSIPartInt.getTransactions().getTransaction().getContent().getDetails().getParties().getParty();
        List<TransactionParty> partyList = new ArrayList<>();
        for (PISIHdrPartyType party : parties) {
            TransactionParty tp = new TransactionParty();
            tp.setPartyRole(party.getRole().value().value());
            if (party.getPartyName() != null && party.getPartyName().size() > 0)
                tp.setPartyName(party.getPartyName().get(0));
            if(party.getPartyIdentifier() != null)
                tp.setPartyINTTRACompanyId(party.getPartyIdentifier().getValue());
            setUnstructuredAddress(party, tp);
            setStructuredAddress(party, tp);
            partyList.add(tp);
        }
        contract.setParties(partyList);
    }

    private void setCarriage(SIContract contract, ExportSIPartInt exportSIPartInt) {
        TransLocCarriageType transportLoc = exportSIPartInt.getTransactions().getTransaction().getContent().getDetails().getTransport().getCarriage();
        /*
        Carriage carriage = new Carriage();
        carriage.setCarrierScac(transportLoc.getCarrierSCAC());
        carriage.setConveyanceNumber(transportLoc.getConveyanceNumber());
        if (transportLoc.getMode() != null)
            carriage.setMode(TransportModeType.valueOf(transportLoc.getMode().value().value()));
        if (transportLoc.getVessel() != null)
            carriage.setVesselName(transportLoc.getVessel().getVesselName());
        carriage.setConveyanceNumber(transportLoc.getConveyanceNumber());
        contract.setTransportCarriage(carriage);
        */
    }

    private void setTransactionLocation(SIContract contract, ExportSIPartInt exportSIPartInt) {
        List<Location> transactionLocations = new ArrayList<Location>();
        List<PITransLocLocationType> transLocations = exportSIPartInt.getTransactions().getTransaction().getContent().getDetails().getTransport().getLocations().getLocationDetails();
        for (PITransLocLocationType transLocation : transLocations) {
            Location loc = null;
            String identifierType =
                    transLocation.getLocation().getLocationIdentifier()!= null ?
                    transLocation.getLocation().getLocationIdentifier().getValue() : null;

            if (transLocation.getLocationType().value().value().equals("PlaceOfDelivery")) {
                loc = Location.builder().identifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfDelivery)
                        .identifierValue(identifierType)
                        .city(transLocation.getLocation().getCity())
                        .locationSystemLiteral(transLocation.getLocation().getLocationSystemLiteral())
                        .build();
            } else if (transLocation.getLocationType().value().value().equals("PlaceOfReceipt")) {
                loc = Location.builder().identifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfReceipt)
                        .identifierValue(identifierType)
                        .city(transLocation.getLocation().getCity())
                        .locationSystemLiteral(transLocation.getLocation().getLocationSystemLiteral())
                        .build();
            } else if (transLocation.getLocationType().value().value().equals("PortOfLoad")) {
                loc = Location.builder().identifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfLoad)
                        .identifierValue(identifierType)
                        .city(transLocation.getLocation().getCity())
                        .locationSystemLiteral(transLocation.getLocation().getLocationSystemLiteral())
                        .build();
            } else if (transLocation.getLocationType().value().value().equals("PortOfDischarge")) {
                loc = Location.builder().identifierType(LocationIdentifierType.UNLOC)
                        .locationType(LocationType.PlaceOfDischarge)
                        .identifierValue(identifierType)
                        .city(transLocation.getLocation().getCity())
                        .locationSystemLiteral(transLocation.getLocation().getLocationSystemLiteral())
                        .build();

            }
            transactionLocations.add(loc);
        }
        contract.setTransactionLocations(transactionLocations);
    }

    public String buildContract(ExportSIPartInt exportSIPartInt) throws Exception {
        SIContract contract = new SIContract();
        CoreTransactionStateValues state = getSITransactionState(exportSIPartInt);
        contract.setSiStateType(state.value().equals("SIOriginal") ? SIStateType.ORIGINAL : SIStateType.REPLACE);
        contract.setChannel(Channel.EDI);
        PISIPropertiesType properties = exportSIPartInt.getTransactions().getTransaction().getContent().getProperties();
        List<PIHdrDateDetailsType> dates = properties.getSITransactionDate();
        setContractDates(contract, dates);
        if(properties.getMoveType() != null)
            contract.setMoveType(MoveType.valueOf(properties.getMoveType().value()));
        if(properties.getServiceType() != null)
            contract.setServiceType(ServiceType.valueOf(properties.getServiceType().value()));
        contract.setVersionId(getSIVersionId(exportSIPartInt));
        contract.setInttraReference(getSIInttraRef(exportSIPartInt));
        setReferences(contract, exportSIPartInt);
        setParties(contract, exportSIPartInt);
        setCarriage(contract, exportSIPartInt);
        setTransactionLocation(contract, exportSIPartInt);
        return objectMapper.writeValueAsString(contract);
    }

    private CoreTransactionStateValues getSITransactionState(ExportSIPartInt exportSIKewill) {
        return exportSIKewill.getTransactions().getTransaction().getContent().getProperties().getSITransactionState().value();
    }

    private String getSIInttraRef(ExportSIPartInt exportSIKewill) {
        for (PITransactionIdentifiersType identifier : exportSIKewill.getTransactions().getTransaction().getContent().getProperties().getSITransactionIdentifiers()) {
            if (identifier.getType() != null && identifier.getType().equals(PITransactionIdentifierTypeValues.INTTRA_REFERENCE)) {
                return identifier.getValue();
            }
        }
        throw new RuntimeException("SI InttraRef not found");
    }

    private String getSIVersionId(ExportSIPartInt exportSIKewill) {
        for (PITransactionIdentifiersType identifier : exportSIKewill.getTransactions().getTransaction().getContent().getProperties().getSITransactionIdentifiers()) {
            if (identifier.getType() != null && identifier.getType().equals(PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER)) {
                return identifier.getValue();
            }
        }
        throw new RuntimeException("SI Version Id not found");
    }
}
