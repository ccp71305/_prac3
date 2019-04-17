package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Class to populate party details common to Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerPartyBuilder {

    final int MAX_LENGTH = 1024;

    /**
     * Function to populate Party
     */
    protected void populateParty(PIBRHdrPartiesType keBRHdrPartiesType,
                                 List<PartyType> party, CBookingVO bookingVO) {
        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateParty]");
        for (PartyType bkHarmPartyType : party) {
            if (!CBKFeedUtil.isEmpty(bkHarmPartyType.getRole())) {
                PIBRHdrPartyType keBRHdrPartyType = new PIBRHdrPartyType();
                populatePartyRole(keBRHdrPartyType, bkHarmPartyType);
                if (null != keBRHdrPartyType.getRole()) {
                    populatePartyIdentifier(keBRHdrPartyType, bkHarmPartyType);
                    populatePartyName(keBRHdrPartyType, bkHarmPartyType);
                    populatePartyAddress(keBRHdrPartyType, bkHarmPartyType);
                    populateContacts(keBRHdrPartyType, bkHarmPartyType);
                    keBRHdrPartiesType.getParty().add(keBRHdrPartyType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateParty]");

    }

    /**
     * Function to populate party identifier
     */
    protected void populatePartyIdentifier(PIBRHdrPartyType keBRHdrPartyType,
                                           PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateChargePartyIdentifier]");
        if (null != bkHarmPartyType.getPartyIdentifier()
                && !bkHarmPartyType.getPartyIdentifier().isEmpty()
                && null != bkHarmPartyType.getPartyIdentifier().get(0)
                && !CBKFeedUtil.isEmpty(bkHarmPartyType.getPartyIdentifier()
                .get(0).getValue())) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID
                    .equals(bkHarmPartyType.getPartyIdentifier().get(0)
                            .getType())) {
                PIPartyIdentifierType kePartyIdentifierType = new PIPartyIdentifierType();
                kePartyIdentifierType
                        .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                kePartyIdentifierType.setValue(bkHarmPartyType
                        .getPartyIdentifier().get(0).getValue());
                keBRHdrPartyType.setPartyIdentifier(kePartyIdentifierType);
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTFIER_DUNS_NUMBER
                    .equals(bkHarmPartyType.getPartyIdentifier().get(0)
                            .getType())) {
                keBRHdrPartyType.setDUNSNumber(bkHarmPartyType
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(bkHarmPartyType.getPartyIdentifier().get(0)
                            .getType())) {
                keBRHdrPartyType.setPassThroughCode(bkHarmPartyType
                        .getPartyIdentifier().get(0).getValue());
            }

        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populatePartyIdentifier]");
    }

    /**
     * Function to populate Party Name
     */
    protected void populatePartyName(PIBRHdrPartyType keBRHdrPartyType,
                                     PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateName]");
        if (null != bkHarmPartyType.getPartyName()
                && !bkHarmPartyType.getPartyName().isEmpty()) {
            for (String partyName : bkHarmPartyType.getPartyName()) {
                if (!CBKFeedUtil.isEmpty(partyName)) {
                    //QC 20209 - Truncate characters exceeding 35
                    keBRHdrPartyType.getPartyName().add(CBKFeedUtil.subString(partyName, 35));
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateName]");
    }

    /**
     * Function to populate Party Address
     */
    protected void populatePartyAddress(PIBRHdrPartyType keBRHdrPartyType,
                                        PartyType bkHarmPartyType) {
        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateAddress]");
        if (null != bkHarmPartyType.getAddress()) {
            CBKCustomerHelper cbkCustomerHelper = new CBKCustomerHelper();
            PIAddressType keAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != bkHarmPartyType.getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmPartyType.getAddress()
                        .getUnstructuredAddress();
            }
            if (null != bkHarmPartyType.getAddress().getStructuredAddress()) {
                StructuredAddressType bkHarmStructuredAddressType = bkHarmPartyType
                        .getAddress().getStructuredAddress();

                PISIStructuredAddressType keStructuredAddressType = cbkCustomerHelper
                        .getStructuredAddress(bkHarmStructuredAddressType,
                                bkHarmUnstructuredAddressType);
                if (null != keStructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class,
                            keAddressType);
                    keAddressType.setStructuredAddress(keStructuredAddressType);
                }
            }

            if (null != bkHarmUnstructuredAddressType) {
                PISIUnstructuredAddressType keUnstructuredAddressType = cbkCustomerHelper
                        .getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != keUnstructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class,
                            keAddressType);
                    keAddressType
                            .setUnstructuredAddress(keUnstructuredAddressType);
                }

            }
            if (null != keAddressType) {
                keBRHdrPartyType.setAddress(keAddressType);
            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateAddress]");
    }

    /**
     * Function to populate Party Contacts
     *
     * @param keBRHdrPartyType
     * @param bkHarmPartyType
     */
    protected void populateContacts(PIBRHdrPartyType keBRHdrPartyType,
                                    PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateContacts]");
        if (null != bkHarmPartyType.getContacts()
                && null != bkHarmPartyType.getContacts().getContact()
                && !bkHarmPartyType.getContacts().getContact().isEmpty()) {
            List<ContactType> bkHarmContactTypeList = bkHarmPartyType
                    .getContacts().getContact();
            PIContactsType keContactsType = new PIContactsType();
            for (ContactType bkHarmContactType : bkHarmContactTypeList) {
                PIContactType keContactType = new PIContactType();
                populateContactType(keContactType, bkHarmContactType);
                populateContactName(keContactType, bkHarmContactType);
                populateContactCommunicationDetails(keContactType,
                        bkHarmContactType);
                keContactsType.getContact().add(keContactType);
                keBRHdrPartyType.setContacts(keContactsType);

            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateContacts]");
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param keContactType
     * @param bkHarmContactType
     */
    protected void populateContactName(PIContactType keContactType,
                                       ContactType bkHarmContactType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateContactName]");
        if (null != bkHarmContactType.getName()
                && !bkHarmContactType.getName().isEmpty()
                && !CBKFeedUtil.isEmpty(bkHarmContactType.getName().get(0))) {
            keContactType.setName(bkHarmContactType.getName().get(0));
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateContactName]");
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param keContactsType
     * @param bkHarmContactType
     */
    protected void populateContactCommunicationDetails(
            PIContactType keContactsType, ContactType bkHarmContactType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateContactCommunicationDetails]");
        if (null != bkHarmContactType.getCommunicationDetails()) {
            PICommunicationDetailsType keCommunicationDetailsType = null;
            /* Populate Email */
            if (null != bkHarmContactType.getCommunicationDetails().getEmail()
                    && !bkHarmContactType.getCommunicationDetails().getEmail()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String email : bkHarmContactType.getCommunicationDetails().getEmail()) {
                    if (!CBKFeedUtil.isEmpty(email)) {
                        keCommunicationDetailsType.getEmail().add(email);
                    }
                }
            }
            /* Populate Phone */
            if (null != bkHarmContactType.getCommunicationDetails().getPhone()
                    && !bkHarmContactType.getCommunicationDetails().getPhone()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String phone : bkHarmContactType.getCommunicationDetails().getPhone()) {
                    if (!CBKFeedUtil.isEmpty(phone)) {
                        keCommunicationDetailsType.getPhone().add(phone);
                    }
                }
            }
            /* Populate Fax */
            if (null != bkHarmContactType.getCommunicationDetails().getFax()
                    && !bkHarmContactType.getCommunicationDetails().getFax()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String fax : bkHarmContactType.getCommunicationDetails().getFax()) {
                    if (!CBKFeedUtil.isEmpty(fax)) {
                        keCommunicationDetailsType.getFax().add(fax);
                    }
                }
            }
            if (null != keCommunicationDetailsType) {
                keContactsType
                        .setCommunicationDetails(keCommunicationDetailsType);
            }

        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateContactCommunicationDetails]");
    }

    /**
     * Function to populate party contact type
     */
    protected void populateContactType(PIContactType keContactType,
                                       ContactType bkHarmContactType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateChargePartyContactType]");
        if (null != bkHarmContactType) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT
                    .equals(bkHarmContactType.getType())) {
                keContactType.setType(PIContactTypeValues.INFORMATION_CONTACT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_CONTACT_NOTIFICATION_CONTACT
                    .equals(bkHarmContactType.getType())) {
                keContactType.setType(PIContactTypeValues.NOTIFICATION_CONTACT);
            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateChargePartyContactType]");
    }

    /**
     * Function to populate Role
     */
    protected void populatePartyRole(PIBRHdrPartyType keBRHdrPartyType,
                                     PartyType bkHarmPartyType) {

        log.debug("[Method Entry][CBKCustomerPartyBuilder:populateRole]");
        String partyRole = bkHarmPartyType.getRole();
        if (null != partyRole) {
            keBRHdrPartyType = getObject(PIBRHdrPartyType.class,
                    keBRHdrPartyType);
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_BOOKER
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.BOOKER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CARRIER
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CONSIGNEE
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CONSIGNEE);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_CONTRACT_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.CONTRACT_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.FIRST_ADDITIONAL_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FORWARDER
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.FORWARDER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_FREIGHT_PAYER
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.FREIGHT_PAYER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_MAIN_NOTIFY_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.MAIN_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_MESSAGE_RECIPIENT
                    .equals(partyRole)) {
                keBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.MESSAGE_RECIPIENT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIPPER
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIPPER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType
                        .setRole(PIBRHdrPartyTypeValues.SECOND_ADDITIONAL_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_TO_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_SHIP_TO_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.SHIP_FROM_DOOR);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_ROLE_REQUESTOR_PARTY
                    .equals(partyRole)) {
                keBRHdrPartyType.setRole(PIBRHdrPartyTypeValues.REQUESTOR);
            }
        }
        log.debug("[Method Exit][CBKCustomerPartyBuilder:populateRole]");

    }

    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }

}
