package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartiesType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRequestedDocumentsType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Class to populate party details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CSOCustomerPartyBuilder extends CBKCustomerPartyBuilder {

    /**
     * Function to populate Parties
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateParties(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPartyBuilder:populateParties]");
        if (null != bkHarmDetailsType.getParties()) {
            PartiesType bkHarmPartiesType = bkHarmDetailsType.getParties();
            if (null != bkHarmPartiesType.getParty()
                    && !bkHarmPartiesType.getParty().isEmpty()) {
                PIBRHdrPartiesType piBRHdrPartiesType = new PIBRHdrPartiesType();
                populateParty(piBRHdrPartiesType, bkHarmPartiesType.getParty(),
                        bookingVO);
                piBRDetailsType.setParties(piBRHdrPartiesType);
            }
        }
        log.debug("[Method Exit][CSOCustomerPartyBuilder:populateParties]");
    }

    /**
     * Function to populate Role.
     *
     * @param piBRHdrPartyType the pi br hdr party type
     * @param bkHarmPartyType  the bk harm party type
     */
    @Override
    protected void populatePartyRole(PIBRHdrPartyType piBRHdrPartyType,
                                     PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CSOCustomerPRocessor:populateRole]");
        super.populatePartyRole(piBRHdrPartyType, bkHarmPartyType);
        String partyRole = bkHarmPartyType.getRole();
        if (null != partyRole) {
            piBRHdrPartyType = getObject(PIBRHdrPartyType.class,
                    piBRHdrPartyType);
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_ULTIMATE_CONSIGNEE
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.ULTIMATE_CONSIGNEE);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_AGENT_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.SHIP_AGENT_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_EXPORTER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.EXPORTER);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_FROM_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_TO_DOOR);
            }
        }
        log.debug("[Method Exit][CSOCustomerPartyBuilder:populateRole]");

    }

    /**
     * Function to populate party contacts type.
     *
     * @param piContactType     the pi contact type
     * @param bkHarmContactType the bk harm contact type
     */
    @Override
    protected void populateContactType(PIContactType piContactType,
                                       ContactType bkHarmContactType) {

        log.debug("[Method Entry][CSOCustomerProcessor:populateChargePartyContactType]");
        super.populateContactType(piContactType, bkHarmContactType);
        if (null != bkHarmContactType) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_CONTACT_ALTERNATE_CONTACT
                    .equals(bkHarmContactType.getType())) {
                piContactType.setType(PIContactTypeValues.ALTERNATE_CONTACT);
            }
        }
        log.debug("[Method Exit][CSOCustomerProcessor:populateChargePartyContactType]");
    }

    /**
     * Function to populate Party.
     *
     * @param piBRHdrPartiesType the pi br hdr parties type
     * @param party              the party
     * @param bookingVO          the booking vo
     */
    @Override
    protected void populateParty(PIBRHdrPartiesType piBRHdrPartiesType,
                                 List<PartyType> party, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerPartyBuilder:populateParty]");

        for (PartyType bkHarmPartyType : party) {
            if (null != bkHarmPartyType.getRole()) {
                PIBRHdrPartyType piBRHdrPartyType = new PIBRHdrPartyType();
                populatePartyRole(piBRHdrPartyType, bkHarmPartyType);
                if (null != piBRHdrPartyType.getRole()) {
                    populatePartyIdentifier(piBRHdrPartyType, bkHarmPartyType);
                    populatePartyName(piBRHdrPartyType, bkHarmPartyType);
                    populatePartyAddress(piBRHdrPartyType, bkHarmPartyType);
                    populateContacts(piBRHdrPartyType, bkHarmPartyType);
                    populateRequestedDocuments(piBRHdrPartyType, bookingVO);
                    piBRHdrPartiesType.getParty().add(piBRHdrPartyType);
                }
            }
        }
    }

    /**
     * Function to populate Party Contacts.
     *
     * @param piBRHdrPartyType the pi br hdr party type
     * @param bookingVO        the booking vo
     */
    private void populateRequestedDocuments(PIBRHdrPartyType piBRHdrPartyType,
                                            CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerProcessor:populateRequestedDocuments]");
        if (null != bookingVO.getPartyRequestedDocument()
                && null != piBRHdrPartyType.getRole()
                && null != piBRHdrPartyType.getRole().value()
                && null != piBRHdrPartyType.getRole().value().value()
                && null != bookingVO.getPartyRequestedDocument().get(
                piBRHdrPartyType.getRole().value().value())) {
            PIRequestedDocumentsType piRequestedDocumentsType = new PIRequestedDocumentsType();
            piRequestedDocumentsType.getDocument().addAll(
                    bookingVO.getPartyRequestedDocument().get(
                            piBRHdrPartyType.getRole().value().value()));
            piBRHdrPartyType.setRequestedDocuments(piRequestedDocumentsType);
        }
        log.debug("[Method Exit][CSOCustomerProcessor:populateRequestedDocuments]");
    }

}
