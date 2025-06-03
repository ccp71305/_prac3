package com.inttra.mercury.webbl.util;

import com.inttra.mercury.webbl.model.BillOfLading;
import com.inttra.mercury.webbl.model.Contact;
import com.inttra.mercury.webbl.model.Control;
import com.inttra.mercury.webbl.model.Country;
import com.inttra.mercury.webbl.model.Date;
import com.inttra.mercury.webbl.model.Document;
import com.inttra.mercury.webbl.model.DocumentStatus;
import com.inttra.mercury.webbl.model.Equipment;
import com.inttra.mercury.webbl.model.IndicatorType;
import com.inttra.mercury.webbl.model.LetterOfCredit;
import com.inttra.mercury.webbl.model.Location;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.NotificationEventType;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.Transport;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CarrierType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.ConsigneeType;
import com.inttra.mercury.webbl.model.schema.ControlType;
import com.inttra.mercury.webbl.model.schema.DocumentType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.ForwarderType;
import com.inttra.mercury.webbl.model.schema.LetterOfCreditType;
import com.inttra.mercury.webbl.model.schema.NotifyType;
import com.inttra.mercury.webbl.model.schema.ReferencesType;
import com.inttra.mercury.webbl.model.schema.RequestorType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import com.inttra.mercury.webbl.model.schema.ShipperType;
import com.inttra.mercury.webbl.model.types.CompanyPartyType;
import com.inttra.mercury.webbl.model.types.CountryCodeType;
import com.inttra.mercury.webbl.model.types.DateFormat;
import com.inttra.mercury.webbl.model.types.LocationIdentifierType;
import com.inttra.mercury.webbl.model.types.LocationType;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.networkservices.geography.CacheGeographyService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.AliasCacheKey;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class MappingUtils {

    public static final String ID_TYPE_CARRIER = "CARRIER";
    public static final String ID_TYPE_INTTRA = "INTTRA";

    public static void populateSailing(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading, CacheGeographyService geographyService) {
        if (crossReferenceType.getSailing() == null) {
            billOfLading.setTransport(null);
            return;
        }

        SailingType sailingType = crossReferenceType.getSailing();
        List<Location> locationList = new ArrayList<>();

        addLocation(locationList, sailingType.getPortOfLoad(), LocationType.PortOfLoading, geographyService);
        addLocation(locationList, sailingType.getPortOfDischarge(), LocationType.PortOfDischarge, geographyService);
        addLocation(locationList, sailingType.getPlaceOfReciept(), LocationType.PlaceOfReceipt, geographyService);
        addLocation(locationList, sailingType.getPlaceOfDelivery(), LocationType.PlaceOfDelivery, geographyService);
        addLocation(locationList, sailingType.getIssuingOffice(), LocationType.BLReleaseOffice, geographyService);

        billOfLading.setTransport(buildTransport(sailingType, locationList));
    }

    private static void addLocation(List<Location> locationList, String locationCode, LocationType locationType, CacheGeographyService geographyService) {
        if (locationCode == null) return;

        Optional<Geography> geography = geographyService.getByLocationCode(locationCode);
        Location location = geography.isPresent() ? buildLocation(locationCode, locationType, geography.get())
                : buildFallbackLocation(locationCode, locationType);

        locationList.add(location);
    }

    private static Location buildLocation(String locationCode, LocationType locationType, Geography geography) {
        Country country = Country.builder()
                .countryCodeValue(geography.getCountryCode())
                .countryName(geography.getCountryName())
                .countryCodeType(CountryCodeType.ISO)
                .build();

        return Location.builder()
                .locationType(locationType)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationCode)
                .subdivision(geography.getSubdivisionName())
                .city(geography.getLocationName())
                .country(country)
                .build();
    }

    private static Location buildFallbackLocation(String locationCode, LocationType locationType) {
        return Location.builder()
                .locationType(locationType)
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue(locationCode)
                .build();
    }

    private static Transport buildTransport(SailingType sailingType, List<Location> locationList) {
        return Transport.builder()
                .vesselName(sailingType.getMainVessel())
                .conveyanceNumber(sailingType.getMainVoyage())
                .sailDate(getDate(sailingType.getMainTransportSailDate()))
                .locations(locationList)
                .build();
    }

    public static void populateLetterOfCredit(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) {
        if (crossReferenceType.getLetterOfCredit() != null) {
            LetterOfCreditType letterOfCreditType = crossReferenceType.getLetterOfCredit();
            LetterOfCredit letterOfCredit = LetterOfCredit.builder()
                    .number(letterOfCreditType.getNumber())
                    .issueDate(getDate(letterOfCreditType.getDateOfIssue()))
                    .expiryDate(getDate(letterOfCreditType.getDateOfIssue()))
                    .build();
            billOfLading.setLetterOfCredit(letterOfCredit);
        } else {
            billOfLading.setLetterOfCredit(null);
        }
    }

    public static void populateEquipments(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) {
        if (crossReferenceType.getEquipment() != null) {
            List<EquipmentType> equipmentType = crossReferenceType.getEquipment();
            List<Equipment> equipmentList = new ArrayList<>();
            equipmentType.forEach(equipment -> {
                Equipment equipmentItem = Equipment.builder()
                        .containerNumber(equipment.getContainerNumber())
                        .containerProfileCode(equipment.getEquipmentType())
                        .build();
                equipmentList.add(equipmentItem);
            });
            billOfLading.setEquipments(equipmentList);
        } else {
            billOfLading.setEquipments(null);
        }
    }

    public static void populateParties(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading, CacheNetworkParticipantService networkParticipantService) {
        if (crossReferenceType.getCarrier() != null) {
            List<TransactionParty> parties = new ArrayList<>();
            Optional<NetworkParticipant> carrierParticipant = populateCarrier(crossReferenceType, parties, networkParticipantService);
            carrierParticipant.ifPresent(networkParticipant -> {
                populateRequestor(crossReferenceType, networkParticipant, parties, networkParticipantService);
                populateShipper(crossReferenceType, networkParticipant, parties, networkParticipantService);
                populateConsignee(crossReferenceType, networkParticipant, parties, networkParticipantService);
                populateForwarder(crossReferenceType, networkParticipant, parties, networkParticipantService);
                populateNotifyParty(crossReferenceType, networkParticipant, parties, networkParticipantService);
            });
            billOfLading.setParties(parties);
        } else {
            billOfLading.setParties(null);
        }
    }

    private static Optional<NetworkParticipant> populateCarrier(BlCrossReferenceType crossReferenceType,
                                                                List<TransactionParty> parties,
                                                                CacheNetworkParticipantService networkParticipantService) {
        CarrierType carrier = crossReferenceType.getCarrier();
        Optional<NetworkParticipant> carrierParticipant = networkParticipantService.getNetworkParticipantBySCACCode(carrier.getScac());
        TransactionParty carrierParty;
        if (carrierParticipant.isPresent()) {
            carrierParty = TransactionParty.builder()
                    .partyRole(CompanyPartyType.Carrier)
                    .partyName(carrierParticipant.get().getName())
                    .partyScac(carrierParticipant.get().getScacCode())
                    .partyINTTRACompanyId(String.valueOf(carrierParticipant.get().getInttraCompanyId()))
                    .address(getAddress(carrierParticipant.get()))
                    .build();
        } else {
            carrierParty = TransactionParty.builder()
                    .partyRole(CompanyPartyType.Carrier)
                    .partyScac(carrier.getScac())
                    .build();
        }
        if (carrier.getCarrierNotificationRouting() != null) {
            List<Contact> contacts = new ArrayList<>();
            carrier.getCarrierNotificationRouting().forEach(notification -> {
                if (notification.getCarrierEmail() != null) {
                    contacts.add(Contact.builder()
                            .notificationEventType(NotificationEventType.valueOf(notification.getType()))
                            .emails(List.of(notification.getCarrierEmail()))
                            .build());
                }
            });
            carrierParty.setContacts(contacts);
        }
        parties.add(carrierParty);

        return carrierParticipant;
    }

    private static void populateRequestor(BlCrossReferenceType crossReferenceType,
                                          NetworkParticipant carrierNetworkParticipant,
                                          List<TransactionParty> parties,
                                          CacheNetworkParticipantService networkParticipantService) {
        RequestorType requestor = crossReferenceType.getRequestor();
        if (requestor != null) {
            Optional<NetworkParticipant> requestorParticipant = Optional.empty();
            if (ID_TYPE_CARRIER.equals(requestor.getIdType())) {
                requestorParticipant = networkParticipantService.
                        getNetworkParticipantByAlias(
                                AliasCacheKey.builder()
                                        .alias(requestor.getCompanyId())
                                        .ownerId(String.valueOf(carrierNetworkParticipant.getId())).build());
            } else if (ID_TYPE_INTTRA.equals(requestor.getIdType())) {
                requestorParticipant = networkParticipantService.getNetworkParticipantByCompanyId(requestor.getCompanyId());

            }
            TransactionParty requestorParty;
            if (requestorParticipant.isPresent()) {
                requestorParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Requestor)
                        .partyName(requestorParticipant.get().getName())
                        .partyINTTRACompanyId(String.valueOf(requestorParticipant.get().getInttraCompanyId()))
                        .address(getAddress(requestorParticipant.get()))
                        .build();
            } else {
                requestorParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Requestor)
                        .partyName(requestor.getCompanyId())
                        .build();
            }
            if (requestor.getRequestorNotificationRouting() != null) {
                List<Contact> contacts = new ArrayList<>();
                requestor.getRequestorNotificationRouting().forEach(notification -> {
                    if (notification.getRequestorEmail() != null) {
                        contacts.add(Contact.builder()
                                .notificationEventType(NotificationEventType.valueOf(notification.getType()))
                                .emails(List.of(notification.getRequestorEmail()))
                                .build());
                    }
                });
                requestorParty.setContacts(contacts);
            }
            parties.add(requestorParty);
        }
    }

    private static void populateShipper(BlCrossReferenceType crossReferenceType,
                                        NetworkParticipant carrierNetworkParticipant,
                                        List<TransactionParty> parties,
                                        CacheNetworkParticipantService networkParticipantService) {
        ShipperType shipper = crossReferenceType.getShipper();
        if (shipper != null) {
            Optional<NetworkParticipant> shipperParticipant = Optional.empty();
            if (ID_TYPE_CARRIER.equals(shipper.getIdType())) {
                shipperParticipant = networkParticipantService.
                        getNetworkParticipantByAlias(
                                AliasCacheKey.builder()
                                        .alias(shipper.getCompanyId())
                                        .ownerId(String.valueOf(carrierNetworkParticipant.getId())).build());
            } else if (ID_TYPE_INTTRA.equals(shipper.getIdType())) {
                shipperParticipant = networkParticipantService.getNetworkParticipantByCompanyId(shipper.getCompanyId());

            }
            TransactionParty shipperParty;
            if (shipperParticipant.isPresent()) {
                shipperParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Shipper)
                        .partyName(shipper.getShipperName() != null ? shipper.getShipperName() : shipperParticipant.get().getName())
                        .partyINTTRACompanyId(String.valueOf(shipperParticipant.get().getInttraCompanyId()))
                        .address(getAddress(shipperParticipant.get()))
                        .build();
            } else {
                shipperParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Shipper)
                        .partyName(shipper.getShipperName())
                        .partyAlias(shipper.getCompanyId())
                        .build();
            }

            parties.add(shipperParty);
        }
    }

    private static void populateConsignee(BlCrossReferenceType crossReferenceType,
                                          NetworkParticipant carrierNetworkParticipant,
                                          List<TransactionParty> parties,
                                          CacheNetworkParticipantService networkParticipantService) {
        ConsigneeType consignee = crossReferenceType.getConsignee();
        if (consignee != null) {
            Optional<NetworkParticipant> consigneeParticipant = Optional.empty();
            if (ID_TYPE_CARRIER.equals(consignee.getIdType())) {
                consigneeParticipant = networkParticipantService.
                        getNetworkParticipantByAlias(
                                AliasCacheKey.builder()
                                        .alias(consignee.getCompanyId())
                                        .ownerId(String.valueOf(carrierNetworkParticipant.getId())).build());
            } else if (ID_TYPE_INTTRA.equals(consignee.getIdType())) {
                consigneeParticipant = networkParticipantService.getNetworkParticipantByCompanyId(consignee.getCompanyId());

            }
            TransactionParty consigneeParty;
            if (consigneeParticipant.isPresent()) {
                consigneeParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Consignee)
                        .partyName(consignee.getConsigneeName() != null ? consignee.getConsigneeName() : consigneeParticipant.get().getName())
                        .partyINTTRACompanyId(String.valueOf(consigneeParticipant.get().getInttraCompanyId()))
                        .address(getAddress(consigneeParticipant.get()))
                        .build();
            } else {
                consigneeParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Consignee)
                        .partyName(consignee.getConsigneeName())
                        .partyAlias(consignee.getCompanyId())
                        .build();
            }

            parties.add(consigneeParty);
        }
    }

    private static void populateForwarder(BlCrossReferenceType crossReferenceType,
                                          NetworkParticipant carrierNetworkParticipant,
                                          List<TransactionParty> parties,
                                          CacheNetworkParticipantService networkParticipantService) {
        ForwarderType forwarder = crossReferenceType.getForwarder();
        if (forwarder != null) {
            Optional<NetworkParticipant> forwarderParticipant = Optional.empty();
            if (ID_TYPE_CARRIER.equals(forwarder.getIdType())) {
                forwarderParticipant = networkParticipantService.
                        getNetworkParticipantByAlias(
                                AliasCacheKey.builder()
                                        .alias(forwarder.getCompanyId())
                                        .ownerId(String.valueOf(carrierNetworkParticipant.getId())).build());
            } else if (ID_TYPE_INTTRA.equals(forwarder.getIdType())) {
                forwarderParticipant = networkParticipantService.getNetworkParticipantByCompanyId(forwarder.getCompanyId());

            }
            TransactionParty forwarderParty;
            if (forwarderParticipant.isPresent()) {
                forwarderParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Forwarder)
                        .partyName(forwarder.getForwarderName() != null ? forwarder.getForwarderName() : forwarderParticipant.get().getName())
                        .partyINTTRACompanyId(String.valueOf(forwarderParticipant.get().getInttraCompanyId()))
                        .address(getAddress(forwarderParticipant.get()))
                        .build();
            } else {
                forwarderParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.Forwarder)
                        .partyName(forwarder.getForwarderName())
                        .partyAlias(forwarder.getCompanyId())
                        .build();
            }

            parties.add(forwarderParty);
        }
    }

    private static void populateNotifyParty(BlCrossReferenceType crossReferenceType,
                                            NetworkParticipant carrierNetworkParticipant,
                                            List<TransactionParty> parties,
                                            CacheNetworkParticipantService networkParticipantService) {
        NotifyType notify = crossReferenceType.getNotify();
        if (notify != null) {
            Optional<NetworkParticipant> notifyParticipant = Optional.empty();
            if (ID_TYPE_CARRIER.equals(notify.getIdType())) {
                notifyParticipant = networkParticipantService.
                        getNetworkParticipantByAlias(
                                AliasCacheKey.builder()
                                        .alias(notify.getCompanyId())
                                        .ownerId(String.valueOf(carrierNetworkParticipant.getId())).build());
            } else if (ID_TYPE_INTTRA.equals(notify.getIdType())) {
                notifyParticipant = networkParticipantService.getNetworkParticipantByCompanyId(notify.getCompanyId());

            }
            TransactionParty notifyParty;
            if (notifyParticipant.isPresent()) {
                notifyParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.BLNotifyParty)
                        .partyName(notify.getNotifyName() != null ? notify.getNotifyName() : notifyParticipant.get().getName())
                        .partyINTTRACompanyId(String.valueOf(notifyParticipant.get().getInttraCompanyId()))
                        .address(getAddress(notifyParticipant.get()))
                        .build();
            } else {
                notifyParty = TransactionParty.builder()
                        .partyRole(CompanyPartyType.BLNotifyParty)
                        .partyName(notify.getNotifyName())
                        .partyAlias(notify.getCompanyId())
                        .build();
            }

            parties.add(notifyParty);
        }
    }

    private static String getAddress(NetworkParticipant participant) {
        StringBuffer stringBuffer = new StringBuffer();
        if (participant != null && participant.getAddress() != null) {
            participant.getAddress().forEach(address -> {
                if (address.getStreet1() != null) {
                    stringBuffer.append(address.getStreet1()).append(", ");
                }
                if (address.getStreet2() != null) {
                    stringBuffer.append(address.getStreet1()).append(", ");
                }
                if (address.getStreet2() != null) {
                    stringBuffer.append(address.getStreet1()).append(", ");
                }
                if (address.getCity() != null) {
                    stringBuffer.append(address.getCity()).append(", ");
                }
                if (address.getState() != null) {
                    stringBuffer.append(address.getState()).append(", ");
                }
                if (address.getCountry() != null) {
                    stringBuffer.append(address.getCountry()).append(", ");
                }
                if (address.getZip() != null) {
                    stringBuffer.append(address.getZip()).append(", ");
                }
            });
        }
        return stringBuffer.toString();
    }

    public static void populateReferences(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) {
        if (crossReferenceType.getReferences() != null) {
            ReferencesType referencesType = crossReferenceType.getReferences();
            List<Reference> referenceList = new ArrayList<>();

            if (referencesType.getForwarderReferenceNumber() != null &&
                    referencesType.getForwarderReferenceNumber().getFrn() != null) {
                for (String frn : referencesType.getForwarderReferenceNumber().getFrn()) {
                    Reference forwarderReference = new Reference();
                    forwarderReference.setReferenceType(ReferenceType.FreightForwarderRefNumber);
                    forwarderReference.setReferenceValue(frn);
                    referenceList.add(forwarderReference);
                }
            }
            if (referencesType.getINTTRAShippingInstructionId() != null &&
                    referencesType.getINTTRAShippingInstructionId().getSiId() != null) {
                for (String siId : referencesType.getINTTRAShippingInstructionId().getSiId()) {
                    Reference reference = new Reference();
                    reference.setReferenceType(ReferenceType.INTTRASINumber);
                    reference.setReferenceValue(siId);
                    referenceList.add(reference);
                }
            }
            if (referencesType.getShipperReferenceNumber() != null &&
                    referencesType.getShipperReferenceNumber().getSrn() != null) {
                for (String shipperRef : referencesType.getShipperReferenceNumber().getSrn()) {
                    Reference shipperReference = new Reference();
                    shipperReference.setReferenceType(ReferenceType.ShipperReferenceNumber);
                    shipperReference.setReferenceValue(shipperRef);
                    referenceList.add(shipperReference);
                }
            }
            if (referencesType.getOtherReferenceNumber() != null && referencesType.getOtherReferenceNumber().getOrn() != null) {
                for (String otherRef : referencesType.getOtherReferenceNumber().getOrn()) {
                    Reference otherReference = new Reference();
                    otherReference.setReferenceType(ReferenceType.OtherReferenceNumber);
                    otherReference.setReferenceValue(otherRef);
                    referenceList.add(otherReference);
                }
            }
            if (referencesType.getCarrierBookingNumber() != null &&
                    referencesType.getCarrierBookingNumber().getCbn() != null) {
                for (String bookingRef : referencesType.getCarrierBookingNumber().getCbn()) {
                    Reference carrierReference = new Reference();
                    carrierReference.setReferenceType(ReferenceType.BookingNumber);
                    carrierReference.setReferenceValue(bookingRef);
                    referenceList.add(carrierReference);
                }
            }

            billOfLading.setReferences(referenceList);
        } else {
            billOfLading.setReferences(null);
        }
    }

    public static void populateDocument(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) throws Exception {
        if (crossReferenceType.getDocument() != null) {
            DocumentType documentType = crossReferenceType.getDocument();
            Document document = Document.builder()
                    .documentNumber(documentType.getDocumentNumber())
                    .createdDateTime(getDate(documentType.getCreateDateTime()))
                    .documentType(com.inttra.mercury.webbl.model.DocumentType.valueOf(documentType.getDocumentType()))
                    .ratedIndicator(IndicatorType.valueOf(documentType.getRatedIndicator()))
                    .copyIndicator(IndicatorType.valueOf(documentType.getCopyIndicator()))
                    .stockRequiredIndicator(IndicatorType.valueOf(documentType.getStockRequired()))
                    .build();
            billOfLading.setDocument(document);
        } else {
            throw new Exception("Document is null");
        }
    }

    public static void populateComments(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) {
        if (crossReferenceType.getComments() != null) {
            CommentsType commentsType = crossReferenceType.getComments();
            String comments = commentsType.getComments();
            billOfLading.setComments(Collections.singletonList(comments));
        } else {
            billOfLading.setComments(null);
        }
    }

    public static void populateControl(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) throws Exception {
        if (crossReferenceType.getControl() != null) {
            ControlType controlType = crossReferenceType.getControl();
            Control control = Control.builder()
                    .senderId(controlType.getSenderId())
                    .sequenceNumber(controlType.getDocumentSequenceNumber())
                    .pdfFileName(controlType.getPdfFileName())
                    .hyperlinkAddress(controlType.getHyperlinkAddress())
                    .status(DocumentStatus.getByDocumentStatusType(controlType.getDocumentStatus()))
                    .build();
            billOfLading.setControl(control);
        } else {
            throw new Exception("Control is null");
        }
    }

    public static List<WebBLProcessRequest> transformToWebBLProcessRequests(List<BillOfLading> archivedBillsOfLadings) {
        return archivedBillsOfLadings.stream()
                .map(item -> WebBLProcessRequest.builder().webBLFeedId(Integer.valueOf(item.getBlFeedId())).build()).toList();
    }

    private static Date getDate(String dateString) {
        Date date = null;
        if (dateString != null && dateString.length() == 14) {
            date = Date.builder().dateValue(dateString).dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
        } else if (dateString != null && dateString.length() == 8) {
            date = Date.builder().dateValue(dateString).dateFormat(DateFormat.CCYYMMDD).build();
        }
        return date;
    }
}
