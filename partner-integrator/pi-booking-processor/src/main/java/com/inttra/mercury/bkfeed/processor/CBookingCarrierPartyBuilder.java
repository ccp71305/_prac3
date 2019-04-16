package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartiesType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * This builder class is responsible for
 * populating the ExportBCKewill object (Party details)with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierPartyBuilder {
    /**
     * The log.
     */
    final String DELIMITER = " ";
    final int MAX_LENGTH = 1024;


    /**
     * Function to populate Parties
     *
     * @param keBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */

    public static void populateParties(PIBCDetailsType keBCDetailsType,
                                       DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCarrierPartyBuilder:populateParties]");

        if (null != bkHarmDetailsType.getParties()) {
            PartiesType bkHarmPartiesType = bkHarmDetailsType.getParties();
            if (null != bkHarmPartiesType.getParty()
                    && !bkHarmPartiesType.getParty().isEmpty()) {
                PIBCHdrPartiesType keBCHdrPartiesType = new PIBCHdrPartiesType();
                populateParty(keBCHdrPartiesType, bkHarmPartiesType.getParty());
                keBCDetailsType.setParties(keBCHdrPartiesType);
            }
        }
        log.debug("[Method Exit][CBookingCarrierPartyBuilder:populateParties]");
    }

    /**
     * Function to populate Party
     *
     * @param keBCHdrPartiesType
     * @param party
     */
    private static void populateParty(PIBCHdrPartiesType keBCHdrPartiesType,
                                      List<PartyType> party) {
        log.debug("[Method Entry][CBookingCarrierPartyBuilder:populateParty]");
        for (PartyType bkHarmPartyType : party) {
            if (!CBKFeedUtil.isEmpty(bkHarmPartyType.getRole())) {
                PIBCHdrPartyType keBCHdrPartyType = new PIBCHdrPartyType();
                populatePartyRole(keBCHdrPartyType, bkHarmPartyType);
                if (null != keBCHdrPartyType.getRole()) {
                    populatePartyPartyIdentifier(keBCHdrPartyType, bkHarmPartyType);
                    populatePartyName(keBCHdrPartyType, bkHarmPartyType);
                    populatePartyDUNSNumberAndPassThroughCode(keBCHdrPartyType,
                            bkHarmPartyType);
                    populatePartyAddress(keBCHdrPartyType, bkHarmPartyType);
                    populatePartyContacts(keBCHdrPartyType, bkHarmPartyType);
                    keBCHdrPartiesType.getParty().add(keBCHdrPartyType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierPartyBuilder:populateParty]");

    }

    /**
     * Function to populate Party DUNSNumber And PassThroughCode
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */

    private static void populatePartyDUNSNumberAndPassThroughCode(
            PIBCHdrPartyType keBCHdrPartyType, PartyType bkHarmPartyType) {
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyDUNSNumberAndPassThroughCode(]");

        if (null != bkHarmPartyType.getPartyIdentifier()
                && !bkHarmPartyType.getPartyIdentifier().isEmpty()
                && null != bkHarmPartyType.getPartyIdentifier().get(0)
                && null != bkHarmPartyType.getPartyIdentifier().get(0)
                .getValue()) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_DUNS_NUMBER
                    .equals(bkHarmPartyType.getPartyIdentifier().get(0)
                            .getType())) {
                keBCHdrPartyType.setDUNSNumber(bkHarmPartyType
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(bkHarmPartyType.getPartyIdentifier().get(0)
                            .getType())) {
                keBCHdrPartyType.setPassThroughCode(bkHarmPartyType
                        .getPartyIdentifier().get(0).getValue());
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyDUNSNumberAndPassThroughCode(]");
    }

    /**
     * Function to populate Party Role
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */

    private static void populatePartyRole(PIBCHdrPartyType keBCHdrPartyType,
                                          PartyType bkHarmPartyType) {

        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyRole]");

        if (!CBKFeedUtil.isEmpty(bkHarmPartyType.getRole())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_BOOKER
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.BOOKER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_BOOKING_OFFICE
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.BOOKING_OFFICE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_CARRIER
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_CONSIGNEE
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.CONSIGNEE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_CONTRACT_PARTY
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.CONTRACT_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_FIRST_ADDITIONAL_NOTIFY_PARTY
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType
                        .setRole(PIBCHdrPartyTypeValues.FIRST_ADDITIONAL_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_FORWARDER
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.FORWARDER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_FREIGHT_PAYER
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.FREIGHT_PAYER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_MAIN_NOTIFY_PARTY
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType
                        .setRole(PIBCHdrPartyTypeValues.MAIN_NOTIFY_PARTY);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_MESSAGE_RECIPIENT
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType
                        .setRole(PIBCHdrPartyTypeValues.MESSAGE_RECIPIENT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_SHIPPER
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType.setRole(PIBCHdrPartyTypeValues.SHIPPER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ROLE_SECOND_ADDITIONAL_NOTIFY_PARTY
                    .equals(bkHarmPartyType.getRole())) {
                keBCHdrPartyType
                        .setRole(PIBCHdrPartyTypeValues.SECOND_ADDITIONAL_NOTIFY_PARTY);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyRole]");

    }

    /**
     * Function to populate Party PartyIdentifier
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */
    private static void populatePartyPartyIdentifier(
            PIBCHdrPartyType keBCHdrPartyType, PartyType bkHarmPartyType) {

        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyPartyIdentifier]");

        if (null != bkHarmPartyType.getPartyIdentifier()
                && !bkHarmPartyType.getPartyIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmPartyIdentifierList = bkHarmPartyType
                    .getPartyIdentifier();
            PIPartyIdentifierType kePartyIdentifierType = CBookingCarrierHelper.populatePartyIdentifier(bkHarmPartyIdentifierList);
            if (null != kePartyIdentifierType) {
                keBCHdrPartyType.setPartyIdentifier(kePartyIdentifierType);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyPartyIdentifier]");
    }


    /**
     * Function to populate Party Name
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */
    private static void populatePartyName(PIBCHdrPartyType keBCHdrPartyType,
                                          PartyType bkHarmPartyType) {

        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyName]");

        if (null != bkHarmPartyType.getPartyName()
                && !bkHarmPartyType.getPartyName().isEmpty()) {
            List<String> bkHarmPartyNameList = bkHarmPartyType.getPartyName();
            for (String bkHarmPartyName : bkHarmPartyNameList) {
                if (!CBKFeedUtil.isEmpty(bkHarmPartyName)) {
                    //QC 20209 - Truncate characters exceeding 35
                    keBCHdrPartyType.getPartyName().add(CBKFeedUtil.subString(bkHarmPartyName, 35));
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyName]");
    }

    /**
     * Function to populate Party Address
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */

    private static void populatePartyAddress(PIBCHdrPartyType keBCHdrPartyType,
                                             PartyType bkHarmPartyType) {
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyAddress]");
        if (null != bkHarmPartyType.getAddress()) {
            PIAddressType keAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != bkHarmPartyType.getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmPartyType.getAddress()
                        .getUnstructuredAddress();
            }
            if (null != bkHarmPartyType.getAddress().getStructuredAddress()) {
                StructuredAddressType bkHarmStructuredAddressType = bkHarmPartyType
                        .getAddress().getStructuredAddress();

                PISIStructuredAddressType keStructuredAddressType = CBookingCarrierHelper.getStructuredAddress(bkHarmStructuredAddressType, bkHarmUnstructuredAddressType);
                if (null != keStructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setStructuredAddress(keStructuredAddressType);
                }
            }

            if (null != bkHarmPartyType
                    .getAddress().getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmPartyType
                        .getAddress().getUnstructuredAddress();

                PISIUnstructuredAddressType keUnstructuredAddressType = CBookingCarrierHelper.getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != keUnstructuredAddressType) {
                    keAddressType = getObject(PIAddressType.class, keAddressType);
                    keAddressType.setUnstructuredAddress(keUnstructuredAddressType);
                }

            }
            if (null != keAddressType) {
                keBCHdrPartyType.setAddress(keAddressType);
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyAddress]");
    }


    /**
     * Function to populate Party Contacts
     *
     * @param keBCHdrPartyType
     * @param bkHarmPartyType
     */

    private static void populatePartyContacts(PIBCHdrPartyType keBCHdrPartyType,
                                              PartyType bkHarmPartyType) {

        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyContacts]");

        if (null != bkHarmPartyType.getContacts()) {
            if (null != bkHarmPartyType.getContacts().getContact()
                    && !bkHarmPartyType.getContacts().getContact().isEmpty()) {
                List<ContactType> bkHarmContactTypeList = bkHarmPartyType
                        .getContacts().getContact();
                PIContactsType keContactsType = new PIContactsType();
                populatePartyContact(keContactsType, bkHarmContactTypeList);

                if (null != keContactsType) {
                    keBCHdrPartyType.setContacts(keContactsType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyContacts]");
    }

    /**
     * Function to populate Party Contact
     *
     * @param keContactsType
     * @param bkHarmContactTypeList
     */

    private static void populatePartyContact(PIContactsType keContactsType,
                                             List<ContactType> bkHarmContactTypeList) {
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyContact]");
        if (null != bkHarmContactTypeList && !bkHarmContactTypeList.isEmpty()) {

            for (ContactType bkHarmContact : bkHarmContactTypeList) {
                PIContactType keContactType = populatePartyContactType(bkHarmContact);
                if (null != keContactType) {
                    keContactsType.getContact().add(keContactType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyContact]");
    }

    private static PIContactType populatePartyContactType(ContactType bkHarmContact) {
        PIContactType keContactType = null;
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyContactType]");
        if (!CBKFeedUtil.isEmpty(bkHarmContact.getType())) {
            keContactType = getObject(PIContactType.class, keContactType);
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_CONTACT_INFORMATION_CONTACT
                    .equals(bkHarmContact.getType())) {
                keContactType.setType(PIContactTypeValues.INFORMATION_CONTACT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_CONTACT_NOTIFICATION_CONTACT
                    .equals(bkHarmContact.getType())) {
                keContactType.setType(PIContactTypeValues.NOTIFICATION_CONTACT);
            }
            populatePartyContactName(keContactType, bkHarmContact);
            populatePartyContactCommunicationDetails(keContactType,
                    bkHarmContact);
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyContactType]");
        return keContactType;
    }

    /**
     * Function to populate PartyContact CommunicationDetails
     *
     * @param keContactType
     * @param bkHarmContact
     */
    private static void populatePartyContactCommunicationDetails(
            PIContactType keContactType, ContactType bkHarmContact) {
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyContactCommunicationDetails]");
        if (null != bkHarmContact.getCommunicationDetails()) {

            CommunicationDetailsType bkHarmCommunicationDetailsType = bkHarmContact
                    .getCommunicationDetails();
            if (null != bkHarmCommunicationDetailsType.getEmail() && !bkHarmCommunicationDetailsType.getEmail().isEmpty()
                    || null != bkHarmCommunicationDetailsType.getPhone() && !bkHarmCommunicationDetailsType.getPhone().isEmpty()
                    || null != bkHarmCommunicationDetailsType.getFax() && !bkHarmCommunicationDetailsType.getFax().isEmpty()) {
                PICommunicationDetailsType keCommunicationDetailsType = new PICommunicationDetailsType();
                CBookingCarrierHelper.populateCommunicationDetails(keCommunicationDetailsType,
                        bkHarmCommunicationDetailsType);
                if (null != keCommunicationDetailsType) {
                    keContactType
                            .setCommunicationDetails(keCommunicationDetailsType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyContactCommunicationDetails]");

    }

    private static void populatePartyContactName(PIContactType keContactType,
                                                 ContactType bkHarmContact) {
        log
                .debug("[Method Entry][CBookingCarrierPartyBuilder:populatePartyContactName]");
        if (null != bkHarmContact.getName()
                && !bkHarmContact.getName().isEmpty()) {
            List<String> contactNameList = bkHarmContact.getName();
            for (String contactName : contactNameList) {
                if (!CBKFeedUtil.isEmpty(contactName)) {
                    keContactType.setName(contactName);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierPartyBuilder:populatePartyContactName]");

    }


    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public static <T> T getObject(Class<T> clazz, T obj) {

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
