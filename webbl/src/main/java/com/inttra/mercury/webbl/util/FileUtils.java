package com.inttra.mercury.webbl.util;

import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.webbl.model.BLContract;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.Date;
import com.inttra.mercury.webbl.model.Location;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.TransactionParty;
import com.inttra.mercury.webbl.model.Transport;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CarrierBookingNumberType;
import com.inttra.mercury.webbl.model.schema.CarrierType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.ConsigneeType;
import com.inttra.mercury.webbl.model.schema.ControlType;
import com.inttra.mercury.webbl.model.schema.DocumentType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.ForwarderReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ForwarderType;
import com.inttra.mercury.webbl.model.schema.INTTRAShippingInstructionIdType;
import com.inttra.mercury.webbl.model.schema.NotifyType;
import com.inttra.mercury.webbl.model.schema.OtherReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ReferencesType;
import com.inttra.mercury.webbl.model.schema.RequestorType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import com.inttra.mercury.webbl.model.schema.ShipperReferenceNumberType;
import com.inttra.mercury.webbl.model.schema.ShipperType;
import com.inttra.mercury.webbl.model.types.CompanyPartyType;
import com.inttra.mercury.webbl.model.types.DateFormat;
import com.inttra.mercury.webbl.model.types.ReferenceType;
import com.inttra.mercury.webbl.model.types.State;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.inttra.mercury.webbl.model.types.DocumentType.BillOfLading;
import static com.inttra.mercury.webbl.model.types.DocumentType.MemoBill;
import static com.inttra.mercury.webbl.model.types.DocumentType.SeaWayBill;
import static com.inttra.mercury.webbl.model.types.LocationType.PlaceOfDelivery;
import static com.inttra.mercury.webbl.model.types.LocationType.PlaceOfReceipt;
import static com.inttra.mercury.webbl.model.types.LocationType.PortOfDischarge;
import static com.inttra.mercury.webbl.model.types.LocationType.PortOfLoading;
import static com.inttra.mercury.webbl.model.types.TransportStageType.MainCarriage;

@Slf4j
public class FileUtils {
    public static final String ZIP = ".zip";
    public static final String INTTRA = "INTTRA";
    public static final String TYPE_CARRIER = "CARRIER";
    public static final String SEAWAY_BILL = "SEAWAY_BILL";
    public static final String NEGOTIABLE = "NEGOTIABLE";
    public static final String EXPRESS = "EXPRESS";
    public static final String COSCO_SCAC = "COSU";

    public static File createZipFile(File xmlFile, File pdfFile) throws IOException {
        String filepath = "./" + FilenameUtils.removeExtension(pdfFile.getName()) + ZIP;
        File zipFile = new File(filepath);
        ZipOutputStream zipOut;
        try (FileOutputStream fileOut = new FileOutputStream(zipFile)) {
            zipOut = new ZipOutputStream(fileOut);
            addToZipFile(pdfFile, zipOut);
            addToZipFile(xmlFile, zipOut);
            zipOut.finish();
            zipOut.flush();
            zipOut.close();
            return zipFile;
        } catch (Exception e) {
            log.error("Zip File creation failed", e);
            throw e;
        }
    }

    private static void addToZipFile(File file, ZipOutputStream zipOut) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            ZipEntry zipEntry = new ZipEntry(file.getName());
            zipOut.putNextEntry(zipEntry);
            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zipOut.write(bytes, 0, length);
            }
        } finally {
            if (zipOut != null) {
                zipOut.closeEntry();
                zipOut.flush();
            }
        }
    }

    public static File createFileFromBytes(byte[] bytes, String name) throws IOException {
        File file = null;
        if (name != null && bytes != null && bytes.length > 0) {
            file = new File(name);
            file.createNewFile();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(bytes);
                fos.flush();
            }
        }
        return file;
    }

    public static File getXMLFile(MetaData metaData, BlCrossReferenceType blCrossReferenceType) throws IOException {

        String originalFileName = metaData.getProjections().get("originalFileName");
        File file = new File("./" + trimFileExtension(originalFileName) + ".xml");
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(marshalAnnotatedObject(blCrossReferenceType));
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }

        return file;
    }

    public static BlCrossReferenceType getBlCrossReferenceType(BLVersion blVersion, MetaData metaData, CacheNetworkParticipantService networkParticipantService) {
        BLContract contract = Json.fromJsonString(blVersion.getMessage(), BLContract.class);
        BlCrossReferenceType blCrossReferenceType = new BlCrossReferenceType();
        blCrossReferenceType.setMessageNo(UUID.randomUUID().toString());
        populateControlType(metaData, contract, blCrossReferenceType, networkParticipantService);
        populateDocumentType(blVersion, contract, blCrossReferenceType);
        populateSailingType(contract, blCrossReferenceType);
        populateComments(contract, blCrossReferenceType);
        populateReferences(contract, blCrossReferenceType);
        populateEquipments(contract, blCrossReferenceType);
        populateParties(contract, blCrossReferenceType, networkParticipantService);
        return blCrossReferenceType;
    }

    private static void populateParties(BLContract contract, BlCrossReferenceType blCrossReferenceType, CacheNetworkParticipantService networkParticipantService) {
        populateCarrier(contract, blCrossReferenceType, networkParticipantService);
        populateShipper(contract, blCrossReferenceType);
        populateConsignee(contract, blCrossReferenceType);
        populateRequester(contract, blCrossReferenceType);
        populateNotifyParty(contract, blCrossReferenceType);
        populateForwarder(contract, blCrossReferenceType);
    }

    private static void populateForwarder(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        Optional<TransactionParty> forwarder = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Forwarder).findFirst();
        if (forwarder.isPresent()) {
            ForwarderType forwarderType = new ForwarderType();
            forwarderType.setForwarderName(forwarder.get().getPartyName());
            if (forwarder.get().getPartyINTTRACompanyId() != null) {
                forwarderType.setIdType(INTTRA);
                forwarderType.setCompanyId(forwarder.get().getPartyINTTRACompanyId());
            } else if (forwarder.get().getPartyAlias() != null) {
                forwarderType.setIdType(TYPE_CARRIER);
                forwarderType.setCompanyId(forwarder.get().getPartyAlias());
            }
            blCrossReferenceType.setForwarder(forwarderType);
        }
    }

    private static void populateNotifyParty(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        Optional<TransactionParty> notifyParty = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.MainNotifyParty).findFirst();
        if (notifyParty.isPresent()) {
            NotifyType notifyType = new NotifyType();
            notifyType.setNotifyName(notifyParty.get().getPartyName());
            if (notifyParty.get().getPartyINTTRACompanyId() != null) {
                notifyType.setIdType(INTTRA);
                notifyType.setCompanyId(notifyParty.get().getPartyINTTRACompanyId());
            } else if (notifyParty.get().getPartyAlias() != null) {
                notifyType.setIdType(TYPE_CARRIER);
                notifyType.setCompanyId(notifyParty.get().getPartyAlias());
            }
            blCrossReferenceType.setNotify(notifyType);
        }
    }

    private static void populateRequester(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        Optional<TransactionParty> requester = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Requestor).findFirst();
        if (requester.isPresent()) {
            RequestorType requestorType = new RequestorType();
            if (requester.get().getPartyINTTRACompanyId() != null) {
                requestorType.setIdType(INTTRA);
                requestorType.setCompanyId(requester.get().getPartyINTTRACompanyId());
            } else if (requester.get().getPartyAlias() != null) {
                requestorType.setIdType(TYPE_CARRIER);
                requestorType.setCompanyId(requester.get().getPartyAlias());
            }
            blCrossReferenceType.setRequestor(requestorType);
        }
    }

    private static void populateConsignee(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        Optional<TransactionParty> consignee = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Consignee).findFirst();
        if (consignee.isPresent()) {
            ConsigneeType consigneeType = new ConsigneeType();
            consigneeType.setConsigneeName(consignee.get().getPartyName());
            if (consignee.get().getPartyINTTRACompanyId() != null) {
                consigneeType.setIdType(INTTRA);
                consigneeType.setCompanyId(consignee.get().getPartyINTTRACompanyId());
            } else if (consignee.get().getPartyAlias() != null) {
                consigneeType.setIdType(TYPE_CARRIER);
                consigneeType.setCompanyId(consignee.get().getPartyAlias());
            }
            blCrossReferenceType.setConsignee(consigneeType);
        }
    }

    private static void populateShipper(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        Optional<TransactionParty> shipper = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Shipper).findFirst();
        if (shipper.isPresent()) {
            ShipperType shipperType = new ShipperType();
            shipperType.setShipperName(shipper.get().getPartyName());
            if (shipper.get().getPartyINTTRACompanyId() != null) {
                shipperType.setIdType(INTTRA);
                shipperType.setCompanyId(shipper.get().getPartyINTTRACompanyId());
            } else if (shipper.get().getPartyAlias() != null) {
                shipperType.setIdType(TYPE_CARRIER);
                shipperType.setCompanyId(shipper.get().getPartyAlias());
            }
            blCrossReferenceType.setShipper(shipperType);
        }
    }

    private static void populateCarrier(BLContract contract, BlCrossReferenceType blCrossReferenceType, CacheNetworkParticipantService networkParticipantService) {
        Optional<TransactionParty> carrier = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Carrier).findFirst();
        if (carrier.isPresent()) {
            CarrierType carrierType = new CarrierType();
            if (StringUtils.isNotEmpty(carrier.get().getPartyScac())) {
                carrierType.setScac(carrier.get().getPartyScac());
            } else if (StringUtils.isNotEmpty(carrier.get().getPartyINTTRACompanyId())) {
                Optional<NetworkParticipant> participant = networkParticipantService.getNetworkParticipantByCompanyId(carrier.get().getPartyINTTRACompanyId());
                participant.ifPresent(networkParticipant -> carrierType.setScac(networkParticipant.getScacCode()));
            }
            blCrossReferenceType.setCarrier(carrierType);
        }
    }

    private static void populateEquipments(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        if (contract.getEquipments() != null) {
            blCrossReferenceType.getEquipment().addAll(
                    contract.getEquipments().stream().map(equipment -> {
                        EquipmentType equipmentType = new EquipmentType();
                        equipmentType.setEquipmentType(equipment.getContainerProfileCode());
                        equipmentType.setContainerNumber(equipment.getContainerNumber());
                        return equipmentType;
                    }).toList());
        }
    }

    private static void populateReferences(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        if (contract.getReferences() != null && !contract.getReferences().isEmpty()) {
            ReferencesType referenceType = new ReferencesType();

            List<ReferenceType> referencesTypes = new ArrayList<>();
            referencesTypes.add(ReferenceType.BookingNumber);
            List<Reference> bookingNumbers = contract.getReferences().stream().filter(reference -> reference.getReferenceType() == ReferenceType.BookingNumber).toList();
            if (!bookingNumbers.isEmpty()) {
                CarrierBookingNumberType carrierBookingNumberType = new CarrierBookingNumberType();
                bookingNumbers.forEach(ocbn -> carrierBookingNumberType.getCbn().add(ocbn.getReferenceValue()));
                referenceType.setCarrierBookingNumber(carrierBookingNumberType);
            }

            referencesTypes.add(ReferenceType.ShipperReferenceNumber);
            List<Reference> shippingReferenceNumbers = contract.getReferences().stream().filter(reference -> reference.getReferenceType() == ReferenceType.ShipperReferenceNumber).toList();
            if (!shippingReferenceNumbers.isEmpty()) {
                ShipperReferenceNumberType shipperReferenceNumberType = new ShipperReferenceNumberType();
                shippingReferenceNumbers.forEach(shippingReferenceNumber -> shipperReferenceNumberType.getSrn().add(shippingReferenceNumber.getReferenceValue()));
                referenceType.setShipperReferenceNumber(shipperReferenceNumberType);
            }

            referencesTypes.add(ReferenceType.INTTRASINumber);
            List<Reference> siIds = contract.getReferences().stream().filter(reference -> reference.getReferenceType() == ReferenceType.INTTRASINumber).toList();
            if (!siIds.isEmpty()) {
                INTTRAShippingInstructionIdType inttraShippingInstructionIdType = new INTTRAShippingInstructionIdType();
                siIds.forEach(siId -> inttraShippingInstructionIdType.getSiId().add(siId.getReferenceValue()));
                referenceType.setINTTRAShippingInstructionId(inttraShippingInstructionIdType);
            }

            referencesTypes.add(ReferenceType.FreightForwarderRefNumber);
            List<Reference> forwarderReferenceNumbers = contract.getReferences().stream().filter(reference -> reference.getReferenceType() == ReferenceType.FreightForwarderRefNumber).toList();
            if (!forwarderReferenceNumbers.isEmpty()) {
                ForwarderReferenceNumberType forwarderReferenceNumberType = new ForwarderReferenceNumberType();
                forwarderReferenceNumbers.forEach(forwrderReferenceNumber -> forwarderReferenceNumberType.getFrn().add(forwrderReferenceNumber.getReferenceValue()));
                referenceType.setForwarderReferenceNumber(forwarderReferenceNumberType);
            }

            List<Reference> references = contract.getReferences().stream().filter(reference -> !referencesTypes.contains(reference.getReferenceType())).toList();
            if (!references.isEmpty()) {
                OtherReferenceNumberType otherReferenceNumberType = new OtherReferenceNumberType();
                references.forEach(reference -> otherReferenceNumberType.getOrn().add(reference.getReferenceValue()));
                referenceType.setOtherReferenceNumber(otherReferenceNumberType);
            }

            blCrossReferenceType.setReferences(referenceType);
        }
    }

    private static void populateComments(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        CommentsType commentsType = new CommentsType();
        if (contract.getGeneralComments() != null) {
            String comments = String.join(" ", contract.getGeneralComments());
            if (comments.trim().length() > 1) {
                commentsType.setComments(comments.trim());
                blCrossReferenceType.setComments(commentsType);
            }
        }
    }

    private static void populateSailingType(BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        SailingType sailingType = new SailingType();
        Optional<Transport> mainCarriage = contract.getTransports().stream().filter(transport -> transport.getStage() == MainCarriage).findFirst();
        if (mainCarriage.isPresent()) {
            Transport transport = mainCarriage.get();
            sailingType.setMainVessel(transport.getVesselName());
            sailingType.setMainVoyage(transport.getConveyanceNumber());

        }

        List<Location> locations = contract.getTransactionLocations();
        contract.getTransports().stream()
                .filter(transport -> MainCarriage == transport.getStage())
                .findFirst()
                .map(Transport::getLocations)
                .ifPresent(locations::addAll);

        Optional<Location> portOfLoad = locations.stream().filter(location -> PortOfLoading == location.getLocationType()).findFirst();
        portOfLoad.ifPresent(location -> sailingType.setPortOfLoad(location.getIdentifierValue()));

        Optional<Location> portOfDischarge = locations.stream().filter(location -> PortOfDischarge == location.getLocationType()).findFirst();
        portOfDischarge.ifPresent(location -> sailingType.setPortOfDischarge(location.getIdentifierValue()));

        Optional<Location> placeOfReceipt = locations.stream().filter(location -> PlaceOfReceipt == location.getLocationType()).findFirst();
        placeOfReceipt.ifPresent(location -> sailingType.setPlaceOfReciept(location.getIdentifierValue()));

        Optional<Location> placeOfDelivery = locations.stream().filter(location -> PlaceOfDelivery == location.getLocationType()).findFirst();
        placeOfDelivery.ifPresent(location -> sailingType.setPlaceOfDelivery(location.getIdentifierValue()));

        blCrossReferenceType.setSailing(sailingType);
    }

    private static void populateDocumentType(BLVersion blVersion, BLContract contract, BlCrossReferenceType blCrossReferenceType) {
        DocumentType documentType = new DocumentType();
        documentType.setDocumentNumber(blVersion.getBlNumber());
        LocalDateTime dateTime = getDateInLocalDateTime(contract.getCreationDate());
        documentType.setCreateDateTime(DateFormat.CCYYMMDDHHMMSS.toString(dateTime));
        if (contract.getDocumentType() == SeaWayBill)
            documentType.setDocumentType(SEAWAY_BILL);
        else if (contract.getDocumentType() == BillOfLading) {
            documentType.setDocumentType(NEGOTIABLE);
        } else if (contract.getDocumentType() == MemoBill) {
            documentType.setDocumentType(EXPRESS);
        }
        documentType.setRatedIndicator(getRatedIndicator(contract));

        documentType.setCopyIndicator("U");

        if (contract.getDocumentType() == SeaWayBill) {
            documentType.setStockRequired("N");
        } else if (contract.getDocumentType() == BillOfLading) {
            documentType.setStockRequired("Y");
        }

        blCrossReferenceType.setDocument(documentType);
    }

    private static LocalDateTime getDateInLocalDateTime(Date date) {
        DateTimeFormatter inputFormatter;
        LocalDateTime dateTime;
        try {
            inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
            dateTime = LocalDateTime.parse(date.getDateValue(), inputFormatter);
        } catch (DateTimeParseException exception) {
            try {
                inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");
                dateTime = LocalDateTime.parse(date.getDateValue(), inputFormatter);
            } catch (DateTimeParseException e) {
                inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                dateTime = LocalDateTime.parse(date.getDateValue(), inputFormatter);
            }
        }
        return dateTime;
    }

    private static void populateControlType(MetaData metaData, BLContract contract, BlCrossReferenceType blCrossReferenceType, CacheNetworkParticipantService networkParticipantService) {
        ControlType controlType = new ControlType();
        controlType.setDocumentStatus(contract.getState() == State.FinalTransmission ? "FINAL" : "DRAFT");
        controlType.setPdfFileName(metaData.getProjections().get("originalFileName"));
        Optional<TransactionParty> carrier = contract.getParties().stream().filter(transactionParty -> transactionParty.getPartyRole() == CompanyPartyType.Carrier).findFirst();

        if (carrier.isPresent()) {
            if (StringUtils.isNotEmpty(carrier.get().getPartyScac())) {
                controlType.setSenderId(carrier.get().getPartyScac());
            } else if (StringUtils.isNotEmpty(carrier.get().getPartyINTTRACompanyId())) {
                Optional<NetworkParticipant> participant = networkParticipantService.getNetworkParticipantByCompanyId(carrier.get().getPartyINTTRACompanyId());
                participant.ifPresent(networkParticipant -> controlType.setSenderId(networkParticipant.getScacCode()));
            }

            if (COSCO_SCAC.equalsIgnoreCase(controlType.getSenderId()) && contract.getState() == State.Replace) {
                controlType.setDocumentStatus("FINAL");
            }
        }
        blCrossReferenceType.setControl(controlType);
    }

    private static String getRatedIndicator(BLContract contract) {
        String ratedIndicator = "N";
        if (contract.getParties() != null) {
            boolean anyPartiesHaveCharges = contract.getParties().stream().anyMatch(transactionParty -> transactionParty.getCharges() != null && !transactionParty.getCharges().isEmpty());
            if (anyPartiesHaveCharges) {
                ratedIndicator = "Y";
            }
        }

        return ratedIndicator;
    }

    public static String trimFileExtension(String fileName) {
        String trimmedFileName;
        int pos = fileName.lastIndexOf('.');
        if (pos > 0 && pos < (fileName.length() - 1)) {
            trimmedFileName = fileName.substring(0, pos);
        } else {
            trimmedFileName = fileName;
        }

        return trimmedFileName;
    }

    public static String marshalAnnotatedObject(Object annotatedObject) throws JAXBException {
        long start;
        long end;
        String payload;
        start = System.currentTimeMillis();
        try {
            JAXBContext context = JAXBContext.newInstance(annotatedObject.getClass());
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FRAGMENT, false);
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "ISO-8859-1");

            StringWriter sw = new StringWriter();
            marshaller.marshal(annotatedObject, sw);
            end = System.currentTimeMillis();
            log.debug("JAXBContext Marshaller takes {} milliseconds ", end - start);
            payload = sw.toString();
        } catch (JAXBException e) {
            log.error("XML Creation failed {}", e.getMessage());
            throw e;
        }

        log.info("Payload generated \n{}", payload);
        log.debug("generating BL payload takes {} milliseconds ", end - start);

        return payload;
    }

    public static BlCrossReferenceType unmarshalBlCrossReferenceType(String xml) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(BlCrossReferenceType.class);
        return (BlCrossReferenceType) context.createUnmarshaller()
                .unmarshal(new java.io.StringReader(ensureNamespace(xml)));
    }


    private static String ensureNamespace(String xml) {
        String nameSpace = "http://tempuri.org/BLData.xsd";
        if (!xml.contains("xmlns=")) {
            return xml.replaceFirst("<bl_cross_reference", "<bl_cross_reference xmlns=\"" + nameSpace + "\"");
        } else {
            return xml.replaceFirst("xmlns\\s*=\\s*\"[^\"]*\"", "xmlns=\"" + nameSpace + "\"");
        }
    }

    public static String calcKey(OffsetDateTime instant, String blId, String sequenceNumber) {
        return String.format("%d/%02d/%02d/%02d/%s_%s",
                instant.getYear(),
                instant.getMonthValue(),
                instant.getDayOfMonth(),
                instant.getHour(),
                blId,
                sequenceNumber);
    }
}