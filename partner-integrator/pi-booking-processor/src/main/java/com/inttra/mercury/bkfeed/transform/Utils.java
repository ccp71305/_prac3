package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.transform.mapping.EnumMapper;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.GoodsReference;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.OutOfGaugeDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SpecialServices;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SplitGoodsDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.StowageType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSyncTransactionType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PartyTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PaymentTermValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKSpecialServicesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIChargeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDocumentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRequestedDocumentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CJAXBContextFactory;
import lombok.extern.slf4j.Slf4j;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class Utils {

    public static final String PACKAGE_TYPE_EDI = "EDI";

    public static BookingState getBookingState(ExportBRPartInt exportBRPartInt) {

        if (exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();
                return EnumMapper.getInstance().getEnumObject(properties.getBRTransactionState());
            }
        }

        return null;
    }

    public static BookingState getBookingState(ExportBCPartInt exportBCPartInt) {
        if (exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBCPropertiesType properties = content.getProperties();
                return EnumMapper.getInstance().getEnumObject(properties.getBCTransactionState());
            }

        }

        return null;
    }

    public static BookingState getBookingState(CBookingVO bookingVO) {
        switch (bookingVO.getProceesorType()) {
            case BOOKING_CUSTOMER:
            case SO_CUSTOMER:
                ExportBRPartInt exportBRPartInt = (ExportBRPartInt) bookingVO.getPartnerObj();
                return getBookingState(exportBRPartInt);

            case BOOKING_CARRIER:
                ExportBCPartInt exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
                return getBookingState(exportBCPartInt);

            default:
                return null;

        }
    }

    public static String getInttraReferenceNumber(List<PITransactionIdentifiersType> transactionIdentifiers) {
        if (transactionIdentifiers != null && !transactionIdentifiers.isEmpty()) {
            return transactionIdentifiers.stream().filter(identifier -> PITransactionIdentifierTypeValues.INTTRA_REFERENCE.equals(identifier.getType()))
                    .filter(Objects::nonNull).map(PITransactionIdentifiersType::getValue).findFirst().orElse("");
        }

        return null;
    }

    public static String getCurrentVersionIdentifier(List<PITransactionIdentifiersType> transactionIdentifiers) {
        if (transactionIdentifiers != null && !transactionIdentifiers.isEmpty()) {
            return transactionIdentifiers.stream().filter(identifier -> PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER.equals(identifier.getType()))
                    .filter(Objects::nonNull).map(PITransactionIdentifiersType::getValue).findFirst().orElse("");
        }

        return null;
    }

    public static Date getBookingDate(List<PIHdrDateDetailsType> transactionDateList, PISIHdrDateTypeValues dateType) {
        if (transactionDateList != null && !transactionDateList.isEmpty()) {
            return transactionDateList.stream().filter(date -> dateType.equals(date.getType())).filter(Objects::nonNull)
                    .map(date -> Date.builder().dateValue(date.getValue()).dateFormat(DateFormat.valueOf(date.getFormat().value())).build())
                    .findFirst().orElse(null);
        }

        return null;
    }

    public static Contact getTransactionContact(PIContactType piContact) {
        if (piContact != null) {
            return Contact.builder()
                    .name(Strings.nullToEmpty(piContact.getName()))
                    .contactType(EnumMapper.getInstance().getEnumObject(piContact.getType()))
                    .phones(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getPhone() : null)
                    .emails(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getEmail() : null)
                    .faxes(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getFax() : null)
                    .build();
        }

        return null;

    }

    public static Location getLocation(LocationType locationType, PILocationIdentifierType locationIdentifier, String city, String subDivision,
                                       String systemLiteral, Country country, List<LocationDate> locationDates) {
        return Location.builder()
                .locationType(locationType)
                .identifierValue(locationIdentifier != null ? locationIdentifier.getValue() : null)
                .identifierType(locationIdentifier != null ? EnumMapper.getInstance().getEnumObject(locationIdentifier.getType()) : null)
                .city(city)
                .subdivision(subDivision)
                .country(country)
                .locationSystemLiteral(systemLiteral)
                .locationDates(locationDates)
                .build();
    }

    public static Country getCountry(PICountryType piCountry) {
        if (piCountry != null) {
            return Country.builder()
                    .countryName(piCountry.getName())
                    .countryCodeType(CountryCodeType.ISO)
                    .countryCodeValue(piCountry.getCode() != null ? piCountry.getCode().getValue() : null)
                    .build();
        }
        return null;
    }

    public static Country getCountry(PICountryCodeType piCountryCode) {
        if (piCountryCode != null) {
            return Country.builder()
                    .countryCodeType(CountryCodeType.ISO)
                    .countryCodeValue(piCountryCode.getValue())
                    .build();
        }
        return null;
    }

    public static Volume getVolume(PIVolumeType piVolume) {
        if (piVolume != null) {
            return Volume.builder()
                    .volumeValue(piVolume.getValue() != null ? piVolume.getValue().toPlainString() : null)
                    .volumeType(piVolume.getUOM() != null ? VolumeType.valueOf(piVolume.getUOM().value()) : null) // TODO: NEEDS CONVERTION
                    .build();
        }
        return null;
    }

    public static Weight getWeight(PIWeightType piWeight) {
        if (piWeight != null) {
            return Weight.builder()
                    .weightValue(piWeight.getValue() != null ? piWeight.getValue().toPlainString() : null)
                    .weightType(piWeight.getUOM() != null ? WeightType.valueOf(piWeight.getUOM().value()) : null) // TODO: NEEDS CONVERTION
                    .build();
        }
        return null;
    }

    public static Temperature getTemperature(PITemperatureType piTemperature) {
        if (piTemperature != null) {
            return Temperature.builder()
                    .value(piTemperature.getValue() != null ? piTemperature.getValue().toPlainString() : null)
                    .type(piTemperature.getUOM() != null ? TemperatureType.valueOf(piTemperature.getUOM().value()) : null) // TODO: NEEDS CONVERTION
                    .build();
        }
        return null;
    }

    public static Boolean getBooleanFromIndicatorValues(IndicatorTypeValues indicatorTypeValues) {
        if (indicatorTypeValues != null) {
            return Boolean.valueOf(indicatorTypeValues.toString().toLowerCase());
        }
        return null;
    }

    public static ManifestFiler getManifestFiler(PIBKComplianceDetailsType pibkComplianceDetails) {
        if (pibkComplianceDetails != null && pibkComplianceDetails.getManifestFilingStatus() != null) {
            ManifestFiler manifestFiler = new ManifestFiler();
            manifestFiler.setFilerID(pibkComplianceDetails.getManifestFilingStatus().getFilerID());
            manifestFiler.setFiler(EnumMapper.getInstance().getEnumObject(pibkComplianceDetails.getManifestFilingStatus().getFiler()));
            return manifestFiler;
        }
        return null;
    }

    public static ChargeType getChargeType(PIChargeTypeValues piChargeTypeValues) {
        switch (piChargeTypeValues) {
            case ADDITIONAL:
                return ChargeType.Additional;
            case ALL_CHARGES:
                return ChargeType.AllCharges;
            case DESTINATION_HAULAGE:
                return ChargeType.DestinationHaulage;
            case DESTINATION_TERMINAL_HANDLING:
                return ChargeType.DestinationTerminalHandling;
            case OCEAN_FREIGHT:
                return ChargeType.OceanFreight;
            case ORIGIN_HAULAGE:
                return ChargeType.OriginHaulage;
            case ORIGIN_TERMINAL_HANDLING:
                return ChargeType.OriginTerminalHandling;
            default:
                return null;
        }
    }

    public static PaymentTermType getPaymentTermType(PaymentTermValues piPaymentTermValues) {
        switch (piPaymentTermValues) {
            case COLLECT:
                return PaymentTermType.Collect;
            case PREPAID:
                return PaymentTermType.Prepaid;
            case PAYABLE_ELSEWHERE:
                return PaymentTermType.PayableElsewhere;
            case THIRD_PARTY_TO_PAY:
                return PaymentTermType.ThirdPartyToPay;
            default:
                return null;
        }
    }

    public static PartyRole getPartyRole(PartyTypeValues partyRole) {
        switch (partyRole) {
            case SHIP_TO_DOOR:
                return PartyRole.ShipTo;
            case CARRIER:
                return PartyRole.Carrier;
            case CONSIGNEE:
                return PartyRole.Consignee;
            case CONTRACT_PARTY:
                return PartyRole.ContractParty;
            case FIRST_ADDITIONAL_NOTIFY_PARTY:
                return PartyRole.FirstAdditionalNotifyParty;
            case FORWARDER:
                return PartyRole.Forwarder;
            case FREIGHT_PAYER:
                return PartyRole.FreightPayer;
            case MAIN_NOTIFY_PARTY:
                return PartyRole.MainNotifyParty;
            case MESSAGE_RECIPIENT:
                return PartyRole.MessageRecipient;
            case SECOND_ADDITIONAL_NOTIFY_PARTY:
                return PartyRole.SecondAdditionalNotifyParty;
            case SHIP_FROM_DOOR:
                return PartyRole.ShipFrom;
            case SHIPPER:
                return PartyRole.Shipper;
            case ULTIMATE_CONSIGNEE:
                return PartyRole.UltimateConsignee;
            case BOOKER:
                return PartyRole.Booker;
            case EMPTY_PICK_UP:
                return PartyRole.EmptyPickUp;
            case EXPORTER:
                return PartyRole.Exporter;
            case INTERMEDIATE_STOP_OFF:
                return PartyRole.IntermediateStopOff;
            case REQUESTOR:
                return PartyRole.Requestor;
            case BOOKING_OFFICE:
                return PartyRole.BookingOffice;
            case CONSOLIDATOR:
                return null; //ToDO: needs correction Not booking
            case FULL_DROP_OFF:
                return PartyRole.FullDropOFF;
            case IMPORTER:
                return null; //Todo: needs correction  Not Booking
            case ORIGINAL_SHIPPER:
                return null; // Todo: Needs correction Not booking
            case REEFER_SUBCONTRACTOR:
                return PartyRole.ReeferSubcontractor;
            case SHIP_AGENT_PARTY:
                return PartyRole.ShipAgentParty;
            case SUPPLIER:
                return null; // Todo: Needs correction Not Booking
            case WEB_BL_RECIPIENT:
                return null; // Todo: Needs correction  Not Booking
            default:
                return null;

        }
    }

    public static String getInttraCompanyId(PIPartyIdentifierType partyIdentifier) {
        if (partyIdentifier != null && PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID.equals(partyIdentifier.getType())) {
            return partyIdentifier.getValue();
        }
        return null;
    }

    private static Address getAddress(PISIStructuredAddressType piStructuredAddress, PISIUnstructuredAddressType unstructuredAddress) {
        Address address = null;
        if (piStructuredAddress != null) {
            address = Address.builder()
                    .street01(piStructuredAddress.getStreet() != null && piStructuredAddress.getStreet().size() > 0 ? piStructuredAddress.getStreet().get(0) : null)
                    .street02(piStructuredAddress.getStreet() != null && piStructuredAddress.getStreet().size() > 1 ? piStructuredAddress.getStreet().get(1) : null)
                    .city(piStructuredAddress.getCity())
                    .postalCode(piStructuredAddress.getPostalCode())
                    .state(piStructuredAddress.getState())
                    .country(getCountry(piStructuredAddress.getCountry()))
                    .build();
        }

        if (unstructuredAddress != null && unstructuredAddress.getAddressLine() != null) {

            if (address == null) {
                address = Address.builder().build();
            }
            address.setUnstructuredAddress01(unstructuredAddress.getAddressLine().size() > 0 ? unstructuredAddress.getAddressLine().get(0) : null);
            address.setUnstructuredAddress02(unstructuredAddress.getAddressLine().size() > 1 ? unstructuredAddress.getAddressLine().get(1) : null);
            address.setUnstructuredAddress03(unstructuredAddress.getAddressLine().size() > 2 ? unstructuredAddress.getAddressLine().get(2) : null);
            address.setUnstructuredAddress04(unstructuredAddress.getAddressLine().size() > 3 ? unstructuredAddress.getAddressLine().get(3) : null);
        }

        return address;
    }


    public static DateFormat getDateFormat(PIDateFormatValues piDateFormat) {
        if (piDateFormat != null && !Strings.isNullOrEmpty(piDateFormat.name())) {
            return DateFormat.valueOf(piDateFormat.name());
        }
        return null;
    }

    public static Address getAddress(PIAddressType piAddress) {
        if (piAddress != null) {
            return getAddress(piAddress.getStructuredAddress(), piAddress.getUnstructuredAddress());
        }
        return null;
    }

    public static List<Contact> getContactList(PIContactsType piContacts) {
        if (piContacts != null && piContacts.getContact() != null) {
            return piContacts.getContact().stream().filter(Objects::nonNull).map(piContact -> getTransactionContact(piContact))
                    .filter(Objects::nonNull).collect(Collectors.toList());
        }
        return null;
    }

    public static TransactionParty getTransactionParty(PartyTypeValues piPartyRole, PIPartyIdentifierType piPartyIdentifier, List<String> partyNames,
                                                       String dunsNumber, String passThruCode, PIAddressType piAddress, PIContactsType piContacts,
                                                       PIRequestedDocumentsType piRequestedDocument) {
        PartyRole partyRole = getPartyRole(piPartyRole);
        if (partyRole != null) {
            String partyName1 = null;
            String partyName2 = null;

            if (partyNames != null) {
                partyName1 = partyNames.size() > 0 ? partyNames.get(0) : null;
                partyName2 = partyNames.size() > 1 ? partyNames.get(1) : null;
            }

            List<Document> documentList = new ArrayList<>();

            if (piRequestedDocument != null && piRequestedDocument.getDocument() != null) {
                documentList = piRequestedDocument.getDocument().stream().filter(Objects::nonNull)
                        .map(piDoc -> getDocument(piDoc)).filter(Objects::nonNull).collect(Collectors.toList());
            }

            return TransactionParty.builder()
                    .partyINTTRACompanyId(getInttraCompanyId(piPartyIdentifier))
                    .partyRole(partyRole != null ? partyRole.toString() : null)
                    .partyName1(partyName1)
                    .partyName2(partyName2)
                    .dunsNumber(dunsNumber)
                    .passThroughCode(passThruCode)
                    .address(Utils.getAddress(piAddress))
                    .contacts(Utils.getContactList(piContacts))
                    .requestedDocuments(documentList)
                    .build();
        }
        return null;
    }


    private static Document getDocument(PIDocumentType piDocument) {
        if (piDocument != null) {
            Document doc = new Document();
            doc.setBlStatusType(EnumMapper.getInstance().getEnumObject(piDocument.getBLStatus()));
            doc.setBlType(EnumMapper.getInstance().getEnumObject(piDocument.getBLType()));
            doc.setHouseBillNumber(piDocument.getHouseBillNumber());
            doc.setQuantity(piDocument.getQuantity());
            return doc;
        }
        return null;
    }

    public static LocationDate getLocationDate(LocationDateType locationDateType, String dateValue, PIDateFormatValues formatValues) {
        return new LocationDate(locationDateType, dateValue, DateFormat.valueOf(formatValues.value()));
    }

    public static Dimension getDimension(PIDimensionType piDimension) {
        if (piDimension != null && piDimension.getUOM() != null && piDimension.getValue() != null) {
            return new Dimension(EnumMapper.getInstance().getEnumObject(piDimension.getUOM()), Double.valueOf(piDimension.getValue().toPlainString()));
        }
        return null;
    }

    public static GoodsReference getGoodsReference(PIBKGoodsReferenceType pibkGoodsReference) {
        if (pibkGoodsReference != null) {
            GoodsReference goodsReference = new GoodsReference();
            goodsReference.setType(EnumMapper.getInstance().getEnumObject(pibkGoodsReference.getType()));
            goodsReference.setValue(pibkGoodsReference.getValue());
            goodsReference.setDateFormat(Utils.getDateFormat(pibkGoodsReference.getDateFormat()));
            goodsReference.setIssueDate(pibkGoodsReference.getIssueDate());
            goodsReference.setExpiryDate(pibkGoodsReference.getExpiryDate());

            return goodsReference;
        }
        return null;
    }

    public static SplitGoodsDetails getSplitGoodDetails(String equipmentIdentifier, Integer packageCount, Weight grossWeight, Volume grossVolume) {
        SplitGoodsDetails splitGoodsDetails = new SplitGoodsDetails();
        splitGoodsDetails.setEquipmentIdentifier(equipmentIdentifier);
        splitGoodsDetails.setPackageCount(packageCount);
        splitGoodsDetails.setGrossWeight(grossWeight);
        splitGoodsDetails.setGrossVolume(grossVolume);
        return splitGoodsDetails;
    }

    public static OutOfGaugeDetails getOutOfGaugeDetails(PIOutOfGaugeDetailsType piOutOfGaugeDetails) {
        if (piOutOfGaugeDetails != null) {
            OutOfGaugeDetails outOfGaugeDetails = new OutOfGaugeDetails();
            outOfGaugeDetails.setHeight(piOutOfGaugeDetails.getHeight() != null ? Utils.getDimension(piOutOfGaugeDetails.getHeight()) : null);
            outOfGaugeDetails.setWidth(piOutOfGaugeDetails.getWidth() != null ? Utils.getDimension(piOutOfGaugeDetails.getWidth()) : null);
            outOfGaugeDetails.setLength(piOutOfGaugeDetails.getLength() != null ? Utils.getDimension(piOutOfGaugeDetails.getLength()) : null);
            return outOfGaugeDetails;
        }
        return null;
    }

    static final java.util.Date calcExpiresOn() {
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        return java.util.Date.from(expiresOn.toInstant());
    }

    static final String getNewBookingId() {
        return UUID.randomUUID().toString().replaceAll("\\-", "");
    }

    public static BookingDetail getBookingDetail(String bookingId,  Contract messageContract, EnrichedAttributes enrichedAttributes, boolean isNonInttraBooking) {

        LocalDateTime createdDateTime = messageContract.getCreationDate() != null && messageContract.getCreationDate().getLocalDateTime() != null ?
                messageContract.getCreationDate().getLocalDateTime() : null;

        if (createdDateTime == null) {
           createdDateTime = LocalDateTime.now();
        }

        Audit audit = new Audit();
        audit.setCreatedDateUtc(createdDateTime.atOffset(OffsetDateTime.now().getOffset()));
        audit.setCreatedByChannel(messageContract.getChannel() != null ? messageContract.getChannel().name() : null);



        BookingDetail bookingDetail = new BookingDetail(bookingId, messageContract.getInttraReference(), messageContract, calcExpiresOn());
        bookingDetail.setUniqueVersionId(null); // Todo: Needs Validation
        bookingDetail.setSplitCopy(messageContract.isSplit());
        bookingDetail.setAudit(audit);
        bookingDetail.setPayloadType(ContractEnum.valueOf(messageContract.getClass()));
        bookingDetail.setBookerId(messageContract.getBookerId());
        bookingDetail.setShipmentId(messageContract.getShipmentId());
        bookingDetail.setCarrierId(messageContract.getCarrierId());
        bookingDetail.setCarrierReferenceNumber(messageContract.getCarrierReferenceNumber());
        bookingDetail.setState(messageContract.getBookingStateValue());
        bookingDetail.setCarrierName(getPartyName(messageContract.getCarrier()));
        bookingDetail.setBookerName(getPartyName(messageContract.getBooker()));
        bookingDetail.setShipperId(messageContract.getShipperId());
        bookingDetail.setShipperName(getPartyName(messageContract.getParty(PartyRole.Shipper)));
        bookingDetail.setForwarderId(messageContract.getForwarderId());
        bookingDetail.setForwarderName(getPartyName(messageContract.getParty(PartyRole.Forwarder)));

        Party consignee = messageContract.getParty(PartyRole.Consignee);
        bookingDetail.setConsigneeId(consignee != null ? consignee.getPartyId() : null);
        bookingDetail.setConsigneeName(consignee != null ? consignee.getPartyName() : null);


        Party contractParty = messageContract.getParty(PartyRole.ContractParty);
        bookingDetail.setContractPartyId(contractParty != null ? contractParty.getPartyId() : null);
        bookingDetail.setContractPartyName(contractParty != null ? contractParty.getPartyName() : null);

        bookingDetail.setChannel(messageContract.getChannel());

        bookingDetail.setOriginalInttraReferenceNumber(null); // Todo : Needs correction Parent bokingid

        bookingDetail.setEnrichedAttributes(enrichedAttributes);

        bookingDetail.setNonInttraBooking(isNonInttraBooking);

        bookingDetail.setCoreBooking(true);

        return bookingDetail;

    }

    private static String getPartyName(Party party) {
        if (party != null) {
            return party.getPartyName();
        }
        return null;
    }

    public static Channel getMessageChannel(ValidateAdditionalSync harmObj) {
        if (harmObj != null && harmObj.getIPayloadBody() != null && harmObj.getIPayloadBody().getTransactions() != null
                && harmObj.getIPayloadBody().getTransactions().getTransaction() != null) {
            ValidateAdditionalSyncTransactionType transaction = harmObj.getIPayloadBody().getTransactions().getTransaction().stream()
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (transaction != null) {
                return EnumMapper.getInstance().getEnumObject(transaction.getChannel());
            }
        }
        return null;
    }

    public static SpecialServices getSpecialService(PIBKSpecialServicesType pibkSpecialServices) {
        if (pibkSpecialServices != null) {
            SpecialServices splServices = new SpecialServices();
            StowageType stowageType = EnumMapper.getInstance().getEnumObject(pibkSpecialServices.getStowage());
            splServices.setStowage(stowageType != null ? stowageType.name() : null);
            splServices.setFoodGradeEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getFoodGradeEquipmentRequested()));
            splServices.setFumigationRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getFumigationRequested()));
            splServices.setGarmentOnHangersRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getGarmentOnHangersRequested()));
            splServices.setHeavyWeightTestedRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getHeavyWeightTestedRequested()));
            splServices.setSweptEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getSweptEquipmentRequested()));
            splServices.setCleanEquipmentRequested(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getCleanEquipmentRequested()));
            splServices.setEquipmentSubstituted(Utils.getBooleanFromIndicatorValues(pibkSpecialServices.getEquipmentSubstituted()));
            return splServices;
        }
        return null;
    }

    public static String marshalAnnotatedObject(Object annotatedObject) throws EException {
        log.debug("[Method Entry][marshalAnnotatedObject]");

        Boolean formatOutput = true;
        Boolean excludeXmlDeclaration = true;
        long start = 0;
        long end = 0;
        StringWriter payloadWriter = new StringWriter();
        String payload = null;
        JAXBContext context;
        Marshaller marshaller;

        start = System.currentTimeMillis();
        try {
            context = CJAXBContextFactory.getPartnerIntJAXBContext();
            end = System.currentTimeMillis();
            log.debug("JAXBContext Marshaller takes " + (end - start) + " milliseconds ");

            marshaller = context.createMarshaller();
            if (Boolean.TRUE.equals(excludeXmlDeclaration)) {
                marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            }
            if (Boolean.TRUE.equals(formatOutput)) {
                marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            }

            //QC - Encoding declaration is specified explicitly
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");

            start = System.currentTimeMillis();
            marshaller.marshal(annotatedObject, payloadWriter);
            payload = payloadWriter.toString();
            end = System.currentTimeMillis();
        } catch (JAXBException e) {
            log.error("XML Creation failed" + e.getMessage());
        }

        log.debug("Payload generated \n" + payload);
        log.debug("generating partner payload takes " + (end - start) + " milliseconds ");
        log.debug("[Method Entry][marshalAnnotatedObject]");

        return payload;
    }
}
