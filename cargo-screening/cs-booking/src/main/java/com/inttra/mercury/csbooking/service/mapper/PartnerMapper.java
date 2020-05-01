package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.TRANSACTIONHEADERTYPE;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.csbooking.service.APIConstants;

import javax.xml.bind.JAXBElement;
import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.csbooking.service.APIConstants.*;

public class PartnerMapper {
    List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> buildTransactionHeaderPartners(String inttraReference,
                                                                                        List<Equipment> equipments,
                                                                                        List<TransactionParty> parties) {
        List<TRANSACTIONHEADERTYPE.TRANSACTIONHEADERPARTNER> transactionHeaderPartners = new ArrayList<>();
        int index = 0;
        for (Equipment equipment : equipments) {
            List<HaulagePoint> points = equipment.getHaulage() != null ? equipment.getHaulage().getPoints() : Collections.emptyList();
            for (HaulagePoint point : points) {
                if (point.getHaulageParty() != null)
                    transactionHeaderPartners.add(buildTransactionParty(point.getHaulageParty(), inttraReference, ++index));
            }
        }
        for (TransactionParty party : parties) {
            if (!("Booker".equals(party.getPartyRole()) || "Carrier".equals(party.getPartyRole())))
                transactionHeaderPartners.add(buildTransactionParty(party, inttraReference, ++index));
        }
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
        transactionHeaderPartner.setFREETEXT(new JAXBElement<>(new QName(APIConstants.FREE_TEXT),
                String.class, buildPartyFreeText(party)));
        return transactionHeaderPartner;
    }

    private String buildPartyFreeText(TransactionParty party) {
        String freeText = "";

        if (party.getPartyName() != null) {
            freeText = freeText + party.getPartyName();
        }

        if (party.getAddress() != null) {
            if (party.getAddress().getUnstructuredAddress01() != null)
                freeText = freeText + party.getAddress().getUnstructuredAddress01();
            if (party.getAddress().getUnstructuredAddress02() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress02();
            if (party.getAddress().getUnstructuredAddress03() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress03();
            if (party.getAddress().getUnstructuredAddress04() != null)
                freeText = freeText + " , " + party.getAddress().getUnstructuredAddress04();
            if (party.getAddress().getStreet01() != null)
                freeText = freeText + party.getAddress().getStreet01();
            if (party.getAddress().getStreet02() != null)
                freeText = freeText + " , " + party.getAddress().getStreet01();
            if (party.getAddress().getCity() != null)
                freeText = freeText + "," + party.getAddress().getCity();
            if (party.getAddress().getCountry() != null)
                freeText = freeText + "," + party.getAddress().getCountry().getCountryName();
            if (party.getAddress().getPostalCode() != null)
                freeText = freeText + "," + party.getAddress().getPostalCode();
            if (party.getAddress().getState() != null)
                freeText = freeText + "," + party.getAddress().getState();
        }

        String contacts = Optional.ofNullable(party.getContacts())
                .orElseGet(Collections::emptyList)
                .stream()
                .map(Contact::getName)
                .collect(Collectors.joining(","));

        freeText = freeText + " " + contacts;
        return freeText;
    }
}