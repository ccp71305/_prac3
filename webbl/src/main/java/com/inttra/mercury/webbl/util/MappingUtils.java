package com.inttra.mercury.webbl.util;

import com.inttra.mercury.webbl.model.BLDocumentDetails;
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
import com.inttra.mercury.webbl.model.NotificationType;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.Transport;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.WebBLTransactionParty;
import com.inttra.mercury.webbl.model.geography.Geography;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CarrierBookingNumberType;
import com.inttra.mercury.webbl.model.schema.CarrierNotificationRoutingType;
import com.inttra.mercury.webbl.model.schema.CarrierType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.ConsigneeType;
import com.inttra.mercury.webbl.model.schema.ControlType;
import com.inttra.mercury.webbl.model.schema.DocumentType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.ForwarderReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ForwarderType;
import com.inttra.mercury.webbl.model.schema.INTTRAShippingInstructionIdType;
import com.inttra.mercury.webbl.model.schema.LetterOfCreditType;
import com.inttra.mercury.webbl.model.schema.NotifyType;
import com.inttra.mercury.webbl.model.schema.OtherReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ReferencesType;
import com.inttra.mercury.webbl.model.schema.RequestorNotificationRoutingType;
import com.inttra.mercury.webbl.model.schema.RequestorType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import com.inttra.mercury.webbl.model.schema.ShipperReferenceNumberType;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class MappingUtils {

    public static final String ID_TYPE_CARRIER = "CARRIER";
    public static final String ID_TYPE_INTTRA = "INTTRA";
    public static final String CARRIER = "Carrier";
    public static final String REQUESTOR = "Requestor";
    public static final String APPROVAL = "Approval";
    public static final String CHANGE_REQUEST = "ChangeRequest";
    public static final String ERROR = "Error";
    public static final String WORKFLOW = "Workflow";
    public static final String ARRIVAL = "Arrival";
    public static final SimpleDateFormat CCYYMMDDHHMMSS_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");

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
        Optional<Geography> geography = Optional.empty();
        try {
            geography = geographyService.getByLocationCode(locationCode);
        } catch (Exception e) {
            log.error("Location resolution failed for location code : {} with type : {}", locationCode, locationType, e);
        }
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
                .identifierType(LocationIdentifierType.LocationName)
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
                    .expiryDate(getDate(letterOfCreditType.getDateOfExpiration()))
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
            List<WebBLTransactionParty> parties = new ArrayList<>();
            Optional<NetworkParticipant> carrierParticipant = populateCarrier(crossReferenceType, parties, networkParticipantService);
            carrierParticipant.ifPresent(networkParticipant -> {
                if (billOfLading.getControl() != null && billOfLading.getControl().getSenderId() == null) {
                    billOfLading.getControl().setSenderId(carrierParticipant.get().getScacCode());
                }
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
                                                                List<WebBLTransactionParty> parties,
                                                                CacheNetworkParticipantService networkParticipantService) {
        CarrierType carrier = crossReferenceType.getCarrier();
        // When the XML is not present (UI use case), SCAC code is populated as companyId,
        // so a second try to load the carrier by company Id is made
        Optional<NetworkParticipant> carrierParticipant = networkParticipantService.getNetworkParticipantBySCACCode(carrier.getScac()).
                or(() -> networkParticipantService.getNetworkParticipantByCompanyId(carrier.getScac()));

        WebBLTransactionParty carrierParty;
        if (carrierParticipant.isPresent()) {
            carrierParty = new WebBLTransactionParty();
            carrierParty.setPartyRole(CompanyPartyType.Carrier);
            carrierParty.setPartyName(carrierParticipant.get().getName());
            carrierParty.setPartyScac(carrierParticipant.get().getScacCode());
            carrierParty.setPartyINTTRACompanyId(String.valueOf(carrierParticipant.get().getInttraCompanyId()));
            carrierParty.setAddressList(carrierParticipant.get().getAddress());
        } else {
            carrierParty = new WebBLTransactionParty();
            carrierParty.setPartyRole(CompanyPartyType.Carrier);
            carrierParty.setPartyScac(carrier.getScac());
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
                                          List<WebBLTransactionParty> parties,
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
            WebBLTransactionParty requestorParty;
            if (requestorParticipant.isPresent()) {
                requestorParty = new WebBLTransactionParty();
                requestorParty.setPartyRole(CompanyPartyType.Requestor);
                requestorParty.setPartyName(requestorParticipant.get().getName());
                requestorParty.setPartyINTTRACompanyId(String.valueOf(requestorParticipant.get().getInttraCompanyId()));
                requestorParty.setAddressList(requestorParticipant.get().getAddress());
            } else {
                requestorParty = new WebBLTransactionParty();
                requestorParty.setPartyRole(CompanyPartyType.Requestor);
                requestorParty.setPartyName(requestor.getCompanyId());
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
                                        List<WebBLTransactionParty> parties,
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
            WebBLTransactionParty shipperParty;
            if (shipperParticipant.isPresent()) {
                shipperParty = new WebBLTransactionParty();
                shipperParty.setPartyRole(CompanyPartyType.Shipper);
                shipperParty.setPartyName(shipper.getShipperName() != null ? shipper.getShipperName() : shipperParticipant.get().getName());
                shipperParty.setPartyINTTRACompanyId(String.valueOf(shipperParticipant.get().getInttraCompanyId()));
                shipperParty.setAddressList(shipperParticipant.get().getAddress());
            } else {
                shipperParty = new WebBLTransactionParty();
                shipperParty.setPartyRole(CompanyPartyType.Shipper);
                shipperParty.setPartyName(shipper.getShipperName() != null ? shipper.getShipperName() : shipper.getCompanyId());
            }

            parties.add(shipperParty);
        }
    }

    private static void populateConsignee(BlCrossReferenceType crossReferenceType,
                                          NetworkParticipant carrierNetworkParticipant,
                                          List<WebBLTransactionParty> parties,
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
            WebBLTransactionParty consigneeParty;
            if (consigneeParticipant.isPresent()) {
                consigneeParty = new WebBLTransactionParty();
                consigneeParty.setPartyRole(CompanyPartyType.Consignee);
                consigneeParty.setPartyName(consignee.getConsigneeName() != null ? consignee.getConsigneeName() : consigneeParticipant.get().getName());
                consigneeParty.setPartyINTTRACompanyId(String.valueOf(consigneeParticipant.get().getInttraCompanyId()));
                consigneeParty.setAddressList(consigneeParticipant.get().getAddress());
            } else {
                consigneeParty = new WebBLTransactionParty();
                consigneeParty.setPartyRole(CompanyPartyType.Consignee);
                consigneeParty.setPartyName(consignee.getConsigneeName() != null ? consignee.getConsigneeName() : consignee.getCompanyId());
            }

            parties.add(consigneeParty);
        }
    }

    private static void populateForwarder(BlCrossReferenceType crossReferenceType,
                                          NetworkParticipant carrierNetworkParticipant,
                                          List<WebBLTransactionParty> parties,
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
            WebBLTransactionParty forwarderParty;
            if (forwarderParticipant.isPresent()) {
                forwarderParty = new WebBLTransactionParty();
                forwarderParty.setPartyRole(CompanyPartyType.Forwarder);
                forwarderParty.setPartyName(forwarder.getForwarderName() != null ? forwarder.getForwarderName() : forwarderParticipant.get().getName());
                forwarderParty.setPartyINTTRACompanyId(String.valueOf(forwarderParticipant.get().getInttraCompanyId()));
                forwarderParty.setAddressList(forwarderParticipant.get().getAddress());
            } else {
                forwarderParty = new WebBLTransactionParty();
                forwarderParty.setPartyRole(CompanyPartyType.Forwarder);
                forwarderParty.setPartyName(forwarder.getForwarderName() != null ? forwarder.getForwarderName() : forwarder.getCompanyId());
            }

            parties.add(forwarderParty);
        }
    }

    private static void populateNotifyParty(BlCrossReferenceType crossReferenceType,
                                            NetworkParticipant carrierNetworkParticipant,
                                            List<WebBLTransactionParty> parties,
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
            WebBLTransactionParty notifyParty;
            if (notifyParticipant.isPresent()) {
                notifyParty = new WebBLTransactionParty();
                notifyParty.setPartyRole(CompanyPartyType.BLNotifyParty);
                notifyParty.setPartyName(notify.getNotifyName() != null ? notify.getNotifyName() : notifyParticipant.get().getName());
                notifyParty.setPartyINTTRACompanyId(String.valueOf(notifyParticipant.get().getInttraCompanyId()));
                notifyParty.setAddressList(notifyParticipant.get().getAddress());
            } else {
                notifyParty = new WebBLTransactionParty();
                notifyParty.setPartyRole(CompanyPartyType.BLNotifyParty);
                notifyParty.setPartyName(notify.getNotifyName() != null ? notify.getNotifyName() : notify.getCompanyId());
            }

            parties.add(notifyParty);
        }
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
                    .ratedIndicator(documentType.getRatedIndicator() != null ? IndicatorType.valueOf(documentType.getRatedIndicator()) : null)
                    .copyIndicator(documentType.getCopyIndicator() != null ? IndicatorType.valueOf(documentType.getCopyIndicator()) : null)
                    .stockRequiredIndicator(documentType.getStockRequired() != null ? IndicatorType.valueOf(documentType.getStockRequired()) : null)
                    .build();
            billOfLading.setDocument(document);
        } else {
            throw new Exception("Document is null");
        }
    }

    public static void populateComments(BlCrossReferenceType crossReferenceType, BillOfLading billOfLading) {
        if (crossReferenceType.getComments() != null) {
            CommentsType commentsType = crossReferenceType.getComments();
            String comments = !StringUtils.isEmpty(commentsType.getValue()) ? commentsType.getValue() : commentsType.getComments();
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
        } else if (dateString != null && dateString.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}")) {
            String datePart = dateString.substring(0, 10).replace("-", "");
            String timePart = dateString.substring(11, 23).replace(":", "").replace(".", "");
            if (timePart.equals("000000000")) {
                date = Date.builder().dateValue(datePart).dateFormat(DateFormat.CCYYMMDD).build();
            } else {
                date = Date.builder().dateValue(datePart + timePart.substring(0, 6)).dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
            }
        }
        else if (dateString != null && dateString.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            String datePart = dateString.substring(0, 10).replace("-", "");
            String timePart = dateString.substring(11).replace(":", "").replace(".", "");
            if (timePart.equals("000000")) {
                date = Date.builder().dateValue(datePart).dateFormat(DateFormat.CCYYMMDD).build();
            } else {
                date = Date.builder().dateValue(datePart + timePart).dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
            }
        }
        return date;
    }

    public static ControlType getControlType(BLDocumentDetails documentDetails) {
        ControlType controlType = new ControlType();
        controlType.setDocumentSequenceNumber(documentDetails.getSequenceNumber());
        controlType.setDocumentStatus(documentDetails.getBlStatus());
        if (!StringUtils.isBlank(documentDetails.getUrl())) {
            controlType.setHyperlinkAddress(documentDetails.getUrl());
            controlType.setPdfFileName("");
        } else {
            controlType.setPdfFileName(documentDetails.getBlNumber() + ".pdf");
            controlType.setHyperlinkAddress("");
        }

        return controlType;
    }

    public static DocumentType getDocumentType(BLDocumentDetails documentDetails) {
        DocumentType documentType = new DocumentType();
        documentType.setDocumentNumber(documentDetails.getBlNumber());
        if (documentDetails.getBlCreationDate() != null) {
            documentType.setCreateDateTime(CCYYMMDDHHMMSS_FORMAT.format(documentDetails.getBlCreationDate()));
        } else {
            documentType.setCreateDateTime(CCYYMMDDHHMMSS_FORMAT.format(new java.util.Date()));
        }
        documentType.setDocumentType(documentDetails.getBlDocumentStatus());
        documentType.setRatedIndicator(documentDetails.getRatedStatus());
        documentType.setCopyIndicator(documentDetails.getCopyStatus());
        documentType.setStockRequired(documentDetails.getStockRequired());

        return documentType;
    }

    public static ReferencesType getReferencesType(List<Reference> references) {
        ReferencesType referencesType = null;
        if (references != null && !references.isEmpty()) {
            Map<ReferenceType, List<Reference>> referenceTypeListMap = references.stream().collect(Collectors.groupingBy(Reference::getReferenceType));
            if (referenceTypeListMap.isEmpty()) {
                return referencesType;
            }

            referencesType = new ReferencesType();
            for (ReferenceType key : referenceTypeListMap.keySet()) {
                List<Reference> referenceList = referenceTypeListMap.get(key);
                if (referenceList != null && !referenceList.isEmpty()) {
                    switch (key) {
                        case BookingNumber:
                            CarrierBookingNumberType carrierBookingNumberType = new CarrierBookingNumberType();
                            carrierBookingNumberType.setCbn(referenceList.stream().map(Reference::getReferenceValue).toList());
                            referencesType.setCarrierBookingNumber(carrierBookingNumberType);
                            break;
                        case ShipperReferenceNumber:
                            ShipperReferenceNumberType shipperReferenceNumberType = new ShipperReferenceNumberType();
                            shipperReferenceNumberType.setSrn(referenceList.stream().map(Reference::getReferenceValue).toList());
                            referencesType.setShipperReferenceNumber(shipperReferenceNumberType);
                            break;
                        case FreightForwarderRefNumber:
                            ForwarderReferenceNumberType forwarderReferenceNumberType = new ForwarderReferenceNumberType();
                            forwarderReferenceNumberType.setFrn(referenceList.stream().map(Reference::getReferenceValue).toList());
                            referencesType.setForwarderReferenceNumber(forwarderReferenceNumberType);
                            break;
                        case INTTRASINumber:
                            INTTRAShippingInstructionIdType inttraShippingInstructionIdType = new INTTRAShippingInstructionIdType();
                            inttraShippingInstructionIdType.setSiId(referenceList.stream().map(Reference::getReferenceValue).toList());
                            referencesType.setINTTRAShippingInstructionId(inttraShippingInstructionIdType);
                            break;
                        case OtherReferenceNumber: {
                            OtherReferenceNumberType otherReferenceNumberType = new OtherReferenceNumberType();
                            otherReferenceNumberType.setOrn(referenceList.stream().map(Reference::getReferenceValue).toList());
                            referencesType.setOtherReferenceNumber(otherReferenceNumberType);
                            break;
                        }
                        default: {
                            break;
                        }
                    }
                }
            }
        }
        return referencesType;
    }

    public static void populateParties(final List<WebBLTransactionParty> parties, final List<NotificationType> emailNotifications, final BlCrossReferenceType crossReferenceType) {
        if (crossReferenceType != null && parties != null && !parties.isEmpty()) {
            Map<String, List<NotificationType>> groupedNotifications;
            if (emailNotifications != null) {
                groupedNotifications = emailNotifications.stream()
                        .filter(n -> n.getNotificationType() != null)
                        .collect(Collectors.groupingBy(n -> {
                            if (n.getNotificationType().startsWith(CARRIER)) {
                                return CARRIER;
                            } else {
                                return REQUESTOR;
                            }
                        }));
            } else {
                groupedNotifications = Collections.emptyMap();
            }

            parties.forEach(party -> {
                if (party.getPartyRole() == CompanyPartyType.Requestor) {
                    populateRequestor(crossReferenceType, party, groupedNotifications);
                } else if (party.getPartyRole() == CompanyPartyType.Shipper) {
                    populateShipper(crossReferenceType, party);
                } else if (party.getPartyRole() == CompanyPartyType.BLNotifyParty) {
                    populateNotifyParty(crossReferenceType, party);
                } else if (party.getPartyRole() == CompanyPartyType.Forwarder) {
                    populateForwarder(crossReferenceType, party);
                } else if (party.getPartyRole() == CompanyPartyType.Consignee) {
                    populateConsignee(crossReferenceType, party);
                } else if (party.getPartyRole() == CompanyPartyType.Carrier) {
                    populateCarrier(crossReferenceType, party, groupedNotifications);
                }
            });
        }
    }

    private static void populateCarrier(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party, final Map<String, List<NotificationType>> groupedNotifications) {
        CarrierType carrierType = new CarrierType();
        if (party.getPartyINTTRACompanyId() != null) {
            carrierType.setScac(party.getPartyINTTRACompanyId());
        }

        List<NotificationType> carrierNotifications = groupedNotifications.getOrDefault(CARRIER, new ArrayList<>());
        if (carrierNotifications != null && !carrierNotifications.isEmpty()) {
            carrierType.setCarrierNotificationRouting(new ArrayList<>());
            carrierNotifications.forEach(notification -> {
                CarrierNotificationRoutingType notificationRoutingType = new CarrierNotificationRoutingType();
                if (notification.getNotificationType().contains(APPROVAL)) {
                    notificationRoutingType.setType(APPROVAL.toUpperCase());
                } else if (notification.getNotificationType().contains(CHANGE_REQUEST)) {
                    notificationRoutingType.setType(CHANGE_REQUEST.toUpperCase());
                } else if (notification.getNotificationType().contains(ERROR)) {
                    notificationRoutingType.setType(ERROR.toUpperCase());
                } else if (notification.getNotificationType().contains(WORKFLOW)) {
                    notificationRoutingType.setType(WORKFLOW.toUpperCase());
                }
                notificationRoutingType.setCarrierEmail(notification.getEmailAddress());
                carrierType.getCarrierNotificationRouting().add(notificationRoutingType);
            });
        }
        crossReferenceType.setCarrier(carrierType);
    }

    private static void populateConsignee(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party) {
        ConsigneeType consigneeType = new ConsigneeType();
        if (party.getPartyINTTRACompanyId() != null) {
            consigneeType.setIdType(ID_TYPE_INTTRA);
            consigneeType.setCompanyId(party.getPartyINTTRACompanyId());
        } else {
            consigneeType.setIdType(ID_TYPE_CARRIER);
            consigneeType.setCompanyId(party.getPartyName());
        }
        crossReferenceType.setConsignee(consigneeType);
    }

    private static void populateForwarder(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party) {
        ForwarderType forwarderType = new ForwarderType();
        if (party.getPartyINTTRACompanyId() != null) {
            forwarderType.setIdType(ID_TYPE_INTTRA);
            forwarderType.setCompanyId(party.getPartyINTTRACompanyId());
        } else {
            forwarderType.setIdType(ID_TYPE_CARRIER);
            forwarderType.setCompanyId(party.getPartyName());
        }
        crossReferenceType.setForwarder(forwarderType);
    }

    private static void populateNotifyParty(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party) {
        NotifyType notifyType = new NotifyType();
        if (party.getPartyINTTRACompanyId() != null) {
            notifyType.setIdType(ID_TYPE_INTTRA);
            notifyType.setCompanyId(party.getPartyINTTRACompanyId());
        } else {
            notifyType.setIdType(ID_TYPE_CARRIER);
            notifyType.setCompanyId(party.getPartyName());
        }
        crossReferenceType.setNotify(notifyType);
    }

    private static void populateShipper(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party) {
        ShipperType shipperType = new ShipperType();
        if (party.getPartyINTTRACompanyId() != null) {
            shipperType.setIdType(ID_TYPE_INTTRA);
            shipperType.setCompanyId(party.getPartyINTTRACompanyId());
        } else {
            shipperType.setIdType(ID_TYPE_CARRIER);
            shipperType.setCompanyId(party.getPartyName());
        }
        crossReferenceType.setShipper(shipperType);
    }

    private static void populateRequestor(final BlCrossReferenceType crossReferenceType, final WebBLTransactionParty party, final Map<String, List<NotificationType>> groupedNotifications) {
        RequestorType requestorType = new RequestorType();
        if (party.getPartyINTTRACompanyId() != null) {
            requestorType.setIdType(ID_TYPE_INTTRA);
            requestorType.setCompanyId(party.getPartyINTTRACompanyId());
        } else {
            requestorType.setIdType(ID_TYPE_CARRIER);
            requestorType.setCompanyId(party.getPartyName());
        }
        List<NotificationType> requestorNotifications = groupedNotifications.getOrDefault(REQUESTOR, new ArrayList<>());
        if (requestorNotifications != null && !requestorNotifications.isEmpty()) {
            requestorType.setRequestorNotificationRouting(new ArrayList<>());
            requestorNotifications.forEach(notification -> {
                RequestorNotificationRoutingType notificationRoutingType = new RequestorNotificationRoutingType();
                if (notification.getNotificationType().contains(ARRIVAL)) {
                    notificationRoutingType.setType(ARRIVAL.toUpperCase());
                } else if (notification.getNotificationType().contains(WORKFLOW)) {
                    notificationRoutingType.setType(WORKFLOW.toUpperCase());
                }
                notificationRoutingType.setRequestorEmail(notification.getEmailAddress());
                requestorType.getRequestorNotificationRouting().add(notificationRoutingType);
            });
        }
        crossReferenceType.setRequestor(requestorType);
    }
}
