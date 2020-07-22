package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.csbooking.service.APIConstants;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.csbooking.service.APIConstants.*;

public class PartnerMapper {
    static String COMMA_SEPERATOR = ", ";
    private static final String CARRIER_PARTY_TYPE = "Carrier";

    List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> buildTransactionHeaderPartners(String inttraReference,
                                                                                        List<Equipment> equipments,
                                                                                        List<TransactionParty> parties) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> transactionHeaderPartners = new ArrayList<>();
        AtomicInteger index = new AtomicInteger();
        transactionHeaderPartners = equipments.stream()
                .map(Equipment::getHaulage)
                .filter(Objects::nonNull)
                .map(EquipmentHaulage::getPoints)
                .flatMap(Collection::stream)
                .filter(point -> Objects.nonNull(point.getHaulageParty()))
                .map(point -> buildTransactionParty(point.getHaulageParty(), inttraReference, index.incrementAndGet()))
                .collect(Collectors.toList());

        transactionHeaderPartners.addAll(parties.stream()
                .map(party -> buildTransactionParty(party, inttraReference, index.incrementAndGet()))
                .collect(Collectors.toList()));

        return transactionHeaderPartners;
    }

    private TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER buildTransactionParty(TransactionParty party, String inttraRef, int index) {
        TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER transactionHeaderPartner = new TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER();
        transactionHeaderPartner.setISACTIVE(new JAXBElement<>(new QName(APIConstants.IS_ACTIVE),
                String.class, ACTIVE_Y));
        transactionHeaderPartner.setPTNRTYPE(party.getPartyRole());
        transactionHeaderPartner.setPTNRORGCODE(COMPANY_CODE);
        String partyId = party.getPartyId() != null ? party.getPartyId() : (inttraRef + PARTY_ID_STRING + (++index));
        transactionHeaderPartner.setPTNRID(partyId);
        if(!CARRIER_PARTY_TYPE.equals(party.getPartyRole())) {
            transactionHeaderPartner.setFREETEXT(new JAXBElement<>(new QName(APIConstants.FREE_TEXT),
                    String.class, buildPartyFreeText(party)));
        }
        return transactionHeaderPartner;
    }

    String buildPartyFreeText(TransactionParty party) {
        String partyName = "";
        if (party.getPartyName() != null) {
            partyName = party.getPartyName();
        }
        String address = buildAddress(party);
        String contacts = Optional.ofNullable(party.getContacts())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(Contact::getName)
                .collect(Collectors.joining(COMMA_SEPERATOR));

        String freeText = "";
        for (String val : Arrays.asList(partyName, address, contacts)) {
            if (!com.google.common.base.Strings.isNullOrEmpty(val)) {
                freeText = freeText + val + "; ";
            }
        }
        return freeText.length() > 0 ? freeText.substring(0, freeText.length() - 2) : "";

    }

    private String buildAddress(TransactionParty party) {
        String address = "";
        if (party.getAddress() != null) {
            if (party.getAddress().getUnstructuredAddress01() != null)
                address = address + party.getAddress().getUnstructuredAddress01() + COMMA_SEPERATOR;
            if (party.getAddress().getUnstructuredAddress02() != null)
                address = address + party.getAddress().getUnstructuredAddress02() + COMMA_SEPERATOR;
            if (party.getAddress().getUnstructuredAddress03() != null)
                address = address + party.getAddress().getUnstructuredAddress03() + COMMA_SEPERATOR;
            if (party.getAddress().getUnstructuredAddress04() != null)
                address = address + party.getAddress().getUnstructuredAddress04() + COMMA_SEPERATOR;
            if (party.getAddress().getStreet01() != null)
                address = address + party.getAddress().getStreet01() + COMMA_SEPERATOR;
            if (party.getAddress().getStreet02() != null)
                address = address + party.getAddress().getStreet02() + COMMA_SEPERATOR;
            if (party.getAddress().getCity() != null)
                address = address + party.getAddress().getCity() + COMMA_SEPERATOR;
            if (party.getAddress().getState() != null)
                address = address + party.getAddress().getState() + COMMA_SEPERATOR;
            if (party.getAddress().getPostalCode() != null)
                address = address + party.getAddress().getPostalCode() + COMMA_SEPERATOR;
            if (party.getAddress().getCountry() != null && party.getAddress().getCountry().getCountryName() != null)
                address = address + party.getAddress().getCountry().getCountryName() + COMMA_SEPERATOR;
            if (party.getAddress().getCountry() != null && party.getAddress().getCountry().getCountryCodeValue() != null)
                address = address + party.getAddress().getCountry().getCountryCodeValue() + COMMA_SEPERATOR;
        }
        return address.endsWith(COMMA_SEPERATOR) ? address.substring(0, address.length() - COMMA_SEPERATOR.length()) : address;
    }
}