package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.PartiesType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyTypeValues;
import lombok.extern.slf4j.Slf4j;

/**
 * Class to populate party details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerPartyBuilder extends CBKCustomerPartyBuilder {

    /**
     * Function to populate Parties
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateParties(PIBRDetailsType piBRDetailsType,
                                   DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCustomerPartyBuilder:populateParties]");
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
        log.debug("[Method Exit][CBookingCustomerPartyBuilder:populateParties]");
    }

    /**
     * Function to populate Role
     */
    protected void populatePartyRole(PIBRHdrPartyType piBRHdrPartyType,
                                     PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CBookingCustomerPartyBuilder:populateRole]");
        String partyRole = bkHarmPartyType.getRole();
        if (null != partyRole) {
            piBRHdrPartyType = getObject(PIBRHdrPartyType.class,
                    piBRHdrPartyType);
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_BOOKER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.BOOKER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CARRIER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CONSIGNEE
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CONSIGNEE);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CONTRACT_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CONTRACT_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.FIRST_ADDITIONAL_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FORWARDER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.FORWARDER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FREIGHT_PAYER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.FREIGHT_PAYER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_MAIN_NOTIFY_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.MAIN_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_MESSAGE_RECIPIENT
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.MESSAGE_RECIPIENT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIPPER
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIPPER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.SECOND_ADDITIONAL_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_REQUESTOR_PARTY
                    .equals(partyRole)) {
                piBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.REQUESTOR);
            }
        }
        log.debug("[Method Exit][CBookingCustomerPartyBuilder:populateRole]");

    }

}
