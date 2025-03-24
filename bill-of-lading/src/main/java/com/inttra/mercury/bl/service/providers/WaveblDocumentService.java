package com.inttra.mercury.bl.service.providers;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.bl.elasticsearch.Searcher;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.CompressorType;
import com.inttra.mercury.bl.model.DatastoreType;
import com.inttra.mercury.bl.model.DocumentDirection;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.DocumentType;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.model.IndexedBooking;
import com.inttra.mercury.bl.model.Location;
import com.inttra.mercury.bl.model.TitleSignature;
import com.inttra.mercury.bl.model.TransactionType;
import com.inttra.mercury.bl.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.bl.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.bl.networkservices.providers.ProvidersServiceImpl;
import com.inttra.mercury.bl.networkservices.providers.model.ProviderInvocation;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import com.inttra.mercury.bl.persistence.S3BucketManager;
import com.inttra.mercury.bl.resources.dto.wavebl.IdentifyingCodeDto;
import com.inttra.mercury.bl.resources.dto.wavebl.LightWavePayload;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleDocumentSummaryADto;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleSignatureDto;
import com.inttra.mercury.bl.resources.dto.wavebl.TitleStatus;
import com.inttra.mercury.bl.service.RSA;
import com.inttra.mercury.bl.service.booking.model.BookingForBillOfLading;
import com.inttra.mercury.bl.service.shippinginstruction.ShippingInstructionService;
import com.inttra.mercury.bl.service.shippinginstruction.model.SIDetailForBillOfLading;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.core.SearchResult;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;

import java.security.interfaces.RSAPrivateKey;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class WaveblDocumentService implements EblProviderDocumentService {

    private final EblProviderDocumentDao eblProviderDocumentDao;
    private final S3BucketManager s3BucketManager;
    private static final RSA rsa = new RSA();
    private final ServiceDefinition waveblServiceDefinition;
    private final ProvidersServiceImpl providersService;
    private final NetworkParticipantService networkParticipantService;
    private final Searcher searcher;
    private final ShippingInstructionService shippingInstructionService;

    @Inject
    public WaveblDocumentService(EblProviderDocumentDao eblProviderDocumentDao,
                                 @Named("wavebl-action-page") ServiceDefinition waveblServiceDefinition,
                                 S3BucketManager s3BucketManager,
                                 ProvidersServiceImpl providersService,
                                 NetworkParticipantService networkParticipantService,
                                 Searcher searcher,
                                 ShippingInstructionService shippingInstructionService) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
        this.waveblServiceDefinition = waveblServiceDefinition;
        this.s3BucketManager = s3BucketManager;
        this.providersService = providersService;
        this.networkParticipantService = networkParticipantService;
        this.searcher = searcher;
        this.shippingInstructionService = shippingInstructionService;
    }

    @Override
    public EblDocument saveIncomingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving incoming document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = newEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.INCOMING);

        // Persist files
        populateDynamodbFileFields(titleDocumentSummaryADto, eblDocument);
        saveAsJsonFileIntoS3(eblDocument);
        eblDocument =  eblProviderDocumentDao.save(eblDocument);
        try {
            s3BucketManager.saveEblJsonForEtlJob(eblDocument);
        } catch (Exception e) {
            log.warn("ETL Json s3 saving failed", e);
        }
        return eblDocument;
    }

    @Override
    public EblDocument saveOutgoingDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit) {
        log.info("Saving outgoing document for {}", titleDocumentSummaryADto.getThirdPartyId());
        EblDocument eblDocument = newEblDocument(titleDocumentSummaryADto, audit, DocumentDirection.OUTGOING);

        // Persist files
        populateDynamodbFileFields(titleDocumentSummaryADto, eblDocument);
        saveAsJsonFileIntoS3(eblDocument);
        eblDocument = eblProviderDocumentDao.save(eblDocument);
        inactivateDocumentStatus(eblDocument.getEblNumber(), eblDocument.getDocumentOwnerCompanyId());
        try {
            s3BucketManager.saveEblJsonForEtlJob(eblDocument);
        } catch (Exception e) {
            log.warn("ETL Json s3 saving failed", e);
        }
        return eblDocument;
    }

    @Override
    public String generateActionPageUrl(int inttraCompanyId, String inttraUserId, String key) {
        return eblProviderDocumentDao.findOne(EblDocument.builder().hashKey(key).build())
                .filter(d -> inttraCompanyId == d.getDocumentOwnerCompanyId())
                .map(d -> LightWavePayload.builder()
                        .thirdParty("INTTRA")
                        .accessToken(d.getAccessToken())
                        .thirdPartyId(String.valueOf(d.getDocumentOwnerCompanyId()))
                        .externalUserId(inttraUserId)
                        .documentId(d.getThirdPartyDocumentId())
                        .timestamp(getCurrentMilliTimestamp())
                        .build())
                .map(this::generateLightWaveToken)
                .map(t -> waveblServiceDefinition.getUri() + t)
                .map(uri -> uri.replace("DOMAIN", getOrganizationDomain(inttraCompanyId)))
                .orElseThrow(() -> new NotFoundException("Not matching record found for company " + inttraCompanyId + " and key " + key));
    }

    private EblDocument newEblDocument(TitleDocumentSummaryADto titleDocumentSummaryADto, Audit audit, DocumentDirection documentDirection) {
        EblDocument eblDocument = new EblDocument();
        int inttraCompanyId = titleDocumentSummaryADto.getThirdPartyId();
        eblDocument.setHashKey(getNewHashKeyId());

        // User Data
        eblDocument.setFromCompany(titleDocumentSummaryADto.getFrom());
        eblDocument.setToCompany(titleDocumentSummaryADto.getTo());
        eblDocument.setActionUserId(titleDocumentSummaryADto.getExternalUserId());
        eblDocument.setRegisteredUserId(titleDocumentSummaryADto.getThirdPartyReferenceId());
        eblDocument.setDocumentOwnerCompanyId(inttraCompanyId);
        if (documentDirection == DocumentDirection.INCOMING) {
            eblDocument.setDocumentOwnerCompanyName(titleDocumentSummaryADto.getTo());
        } else {
            eblDocument.setDocumentOwnerCompanyName(titleDocumentSummaryADto.getFrom());
        }

        eblDocument.setActionDateTime(audit.getCreatedDateUtc());
        eblDocument.setAudit(audit);

        Instant eblProviderActionDateTimeInstant = Instant.ofEpochMilli(titleDocumentSummaryADto.getTimestamp());
        OffsetDateTime eblProviderActionDateTime = OffsetDateTime.ofInstant(eblProviderActionDateTimeInstant, TimeZone.getTimeZone("UTC").toZoneId());
        eblDocument.setEblProviderActionDateTime(eblProviderActionDateTime);

        // Transaction Meta Data
        eblDocument.setEblProviderCode(EblProviderCode.WaveBL);
        eblDocument.setEblNumber(titleDocumentSummaryADto.getEblNumber());
        String shipperName = titleDocumentSummaryADto.getShipperName();
        eblDocument.setShipperName(shipperName);
        String consigneeName = titleDocumentSummaryADto.getConsigneeName();
        eblDocument.setConsigneeName(consigneeName);
        String issuerName = titleDocumentSummaryADto.getIssuerName();
        eblDocument.setIssuerName(issuerName);
        IdentifyingCodeDto[] identifyingCodes = titleDocumentSummaryADto.getIdentifyingCodes();

        if (identifyingCodes != null) {
            for (IdentifyingCodeDto code : identifyingCodes) {
                if ("SCAC".equals(code.getDCSAResponsibleAgencyCode()) && code.getPartyCode() != null) {
                    eblDocument.setCarrierScac(code.getPartyCode());
                }
            }
        }

        populateEBLTransactionDetails(eblDocument);

        if (!Strings.isNullOrEmpty(issuerName) && !issuerName.equals(shipperName) && !issuerName.equals(consigneeName)) {
            eblDocument.setCarrierName(titleDocumentSummaryADto.getIssuerName());
        }
        eblDocument.setTitleHolderName(titleDocumentSummaryADto.getTitleHolderName());
        eblDocument.setAccessToken(titleDocumentSummaryADto.getAccessToken());

        // References data
        eblDocument.setShipmentReference(titleDocumentSummaryADto.getShipmentReference());

        if (titleDocumentSummaryADto.getTitleSignatures() != null) {
            List<TitleSignature> titleSignatureList = new ArrayList<>();
            for (TitleSignatureDto titleSignatureDto : titleDocumentSummaryADto.getTitleSignatures()) {
                TitleSignature titleSignature = new TitleSignature();
                titleSignature.setSignatureType(titleSignatureDto.getSignatureType());
                titleSignature.setSignatoryName(titleSignatureDto.getSignatoryName());
                titleSignature.setSignatureTime(new Date(titleSignatureDto.getSignatureTime()));
                titleSignatureList.add(titleSignature);
            }
            eblDocument.setTitleSignatures(titleSignatureList);
        }

        // Status fields
        eblDocument.setDocumentDirection(documentDirection);
        if (documentDirection == DocumentDirection.OUTGOING || "ACCEPTED_IN".equalsIgnoreCase(titleDocumentSummaryADto.getStatus())) {
            eblDocument.setCurrentStatus(DocumentStatus.OUT_OF_POSSESSION);
        } else {
            eblDocument.setCurrentStatus(DocumentStatus.UNDER_POSSESSION);
        }
        eblDocument.setThirdPartyStatus(titleDocumentSummaryADto.getStatus());
        eblDocument.setTitleStatus(titleDocumentSummaryADto.getTitleStatus());
        if (titleDocumentSummaryADto.getTitleStatus() != null) {
            try {
                TitleStatus titleStatus = TitleStatus.valueOf(titleDocumentSummaryADto.getTitleStatus());
                eblDocument.setDisplayStatus(titleStatus.getDescription());
            } catch (IllegalArgumentException e) {
                log.warn("Value is not resolvable " + titleDocumentSummaryADto.getTitleStatus());
                eblDocument.setDisplayStatus(titleDocumentSummaryADto.getTitleStatus());
            }
        }
        return eblDocument;
    }

    private Location getOriginLocation(BookingForBillOfLading bookingForBillOfLading) {
        Location searchedOriginLocation = Optional.ofNullable(indexedBooking.getPlaceOfCarrierReceipt()).orElse(indexedBooking.getPortOfLoad());
        return searchedOriginLocation.clone();
    }

    private Location getDestinationLocation(IndexedBooking indexedBooking) {
        Location searchedOriginLocation = Optional.ofNullable(indexedBooking.getPlaceOfCarrierDelivery()).orElse(indexedBooking.getPortOfDischarge());
        return searchedOriginLocation.clone();
    }

    private List<String> distinct(List<String> lists) {
        return Optional.ofNullable(lists).stream()
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private void populateEBLTransactionDetails(EblDocument eblDocument) {
        if (eblDocument.getCarrierScac() != null) {
            NetworkParticipant carrierNetworkParticipant = networkParticipantService.getByScacCode(eblDocument.getCarrierScac()).orElse(null);
            if(carrierNetworkParticipant != null) {
                eblDocument.setCarrierCompanyId(Integer.valueOf(carrierNetworkParticipant.getInttraCompanyId()));

            }

            SIDetailForBillOfLading siDetailForBillOfLading = shippingInstructionService.getSIInfoByBL(eblDocument.getCarrierCompanyId(), eblDocument.getEblNumber());
            if (siDetailForBillOfLading != null) {
                log.info("Found record from SI service: {}", JsonSupport.toJsonString(siDetailForBillOfLading));
                populateEBLFromShippingInstruction(eblDocument, siDetailForBillOfLading);
            }else {
                SearchResult searchResult = searcher.findBooking(eblDocument.getEblNumber(), eblDocument.getCarrierScac());
                if (searchResult.getTotal() != null &&  searchResult.getTotal() > 0) {
                    log.info("Found record from elastic search: {}", searchResult.getSourceAsString());
                    IndexedBooking indexedBooking = JsonSupport.fromJson(searchResult.getSourceAsString(), IndexedBooking.class);
                    populateEBLFromBooking(eblDocument, indexedBooking);
                }
            }
        }
    }


    private void populateEBLFromBooking(EblDocument eblDocument, IndexedBooking indexedBooking) {
        eblDocument.setShipperReferenceNumbers(distinct(indexedBooking.getShipperReferenceNumbers()));
        eblDocument.setForwarderReferenceNumbers(distinct(indexedBooking.getForwarderReferenceNumbers()));
        eblDocument.setInttraReferenceNumber(indexedBooking.getInttraReferenceNumber());
        eblDocument.setCarrierBookingNumber(indexedBooking.getCarrierReferenceNumber());
        eblDocument.setCustomerShipmentId(indexedBooking.getShipmentId());

        eblDocument.setOriginLocation(getOriginLocation(indexedBooking));
        eblDocument.setDestinationLocation(getDestinationLocation(indexedBooking));
        eblDocument.setTransactionType(TransactionType.Booking.name());
        eblDocument.setLegacyTransaction(indexedBooking.isCoreBooking());
    }

    private void populateEBLFromShippingInstruction(EblDocument eblDocument,  SIDetailForBillOfLading siDetailForBillOfLading) {
        eblDocument.setShipperReferenceNumbers(distinct(siDetailForBillOfLading.getShipperReferenceNumbers()));
        eblDocument.setForwarderReferenceNumbers(distinct(siDetailForBillOfLading.getFreightForwarderRefNumbers()));
        eblDocument.setInttraReferenceNumber(String.valueOf(siDetailForBillOfLading.getOriginalSiId()));
        eblDocument.setCarrierBookingNumber(String.join(", ", siDetailForBillOfLading.getCarrierBookingRefNumbers()));
        eblDocument.setCustomerShipmentId(siDetailForBillOfLading.getShipmentId());

        eblDocument.setOriginLocation(getLocation(siDetailForBillOfLading.getOrigin()));
        eblDocument.setDestinationLocation(getLocation(siDetailForBillOfLading.getDestination()));
        eblDocument.setTransactionType(TransactionType.ShippingInstruction.name());
        eblDocument.setLegacyTransaction(true);
    }

    private Location getLocation(com.inttra.mercury.bl.service.shippinginstruction.model.Location location) {
        if(location != null) {
            return Location.builder()
                    .city(location.getCity())
                    .identifierType(location.getIdentifierType())
                    .identifierValue(location.getIdentifierValue())
                    .subdivision(location.getSubdivision())
                    .countryCodeType(location.getCountryCodeType())
                    .countryCodeValue(location.getCountryCodeValue())
                    .countryName(location.getCountryName())
                    .build();
        }
        return null;
    }

    private void populateDynamodbFileFields(TitleDocumentSummaryADto titleDocumentSummaryADto, EblDocument eblDocument) {
        eblDocument.setThirdPartyDocumentId(titleDocumentSummaryADto.getDocumentId());
        eblDocument.setCompressorType(CompressorType.NONE);
        eblDocument.setEncodeType(EncodeType.BASE_64);

        eblDocument.setDatastoreType(DatastoreType.DYNAMODB);
        // Wavebl DCSA Json data
        if (ArrayUtils.isEmpty(titleDocumentSummaryADto.getDocument())) {
            eblDocument.setDocument(titleDocumentSummaryADto.getDocumentMachineData());
            eblDocument.setDocumentSize(titleDocumentSummaryADto.getDocumentMachineData().length);
            eblDocument.setDocumentType(DocumentType.JSON);

        // PDF file document data
        } else {
            eblDocument.setDocument(titleDocumentSummaryADto.getDocument());
            eblDocument.setDocumentSize(titleDocumentSummaryADto.getDocument().length);
            eblDocument.setDocumentType(DocumentType.PDF);
        }
    }

    /**
     * public for mockup
     */
    public String getCurrentMilliTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * public for mockup
     */
    public String getNewHashKeyId() {
        return UUID.randomUUID().toString();
    }

    private void inactivateDocumentStatus(String eblNumber, int documentOwnerCompanyId) {
        eblProviderDocumentDao.findUnderPossessionByEblNumberAndInttraCompanyId(eblNumber, documentOwnerCompanyId)
            .forEach(d -> {
                if (d.getCurrentStatus() == DocumentStatus.UNDER_POSSESSION) {
                    eblProviderDocumentDao.update(EblDocument.builder()
                        .hashKey(d.getHashKey())
                        .currentStatus(DocumentStatus.OUT_OF_POSSESSION)
                        .build());
                }
            });
    }

    private String generateLightWaveToken(LightWavePayload payload) {
        Map<String, Object> jwtHeader = new HashMap<>();
        jwtHeader.put("alg", "RS512");
        jwtHeader.put("typ", "JWT");
        String json = JsonSupport.toJsonString(payload);
        log.debug("JSON: {}", json);

        try {
            RSAPrivateKey rsaPrivateKey = rsa.getPrivateKeyFromString(waveblServiceDefinition.getClientSecret());
            JWTCreator.Builder jwtBuilder = JWT.create();
            String jwtToken = jwtBuilder
                    .withHeader(jwtHeader)
                    .withPayload(JsonSupport.fromJson(json, HashMap.class))
                    .sign(Algorithm.RSA512(rsaPrivateKey));
            log.debug("JWT Token : {}", jwtToken);
            return jwtToken;
        } catch (Exception e) {
            throw new RuntimeException("Error when generate token", e);
        }
    }

    private void saveAsJsonFileIntoS3(EblDocument eblDocument) {
        String s3Uri = s3BucketManager.saveEblDocument(eblDocument);
        eblDocument.setDatastoreType(DatastoreType.S3);
        // remove document before saving into DB to avoid large data
        eblDocument.setDocument(null);
        eblDocument.setS3Location(s3Uri);
    }

    private String getOrganizationDomain(int inttraCompanyId) {
        List<ProviderInvocation> providerInvocations = providersService.getProviderInvocations(inttraCompanyId);
        if (providerInvocations != null && !providerInvocations.isEmpty()) {
            ProviderInvocation providerInvocation = providerInvocations.get(0);
            String status = providerInvocation.getStatus();
            if ("CONNECTED".equals(status)) {
                Map<String, String> dynamicAttributes = providerInvocation.getDynamicAttributes();
                if (dynamicAttributes != null && !dynamicAttributes.isEmpty() && dynamicAttributes.containsKey("organizationDomain")) {
                    return dynamicAttributes.get("organizationDomain");
                }
            }
        }
        return "domain_empty";
    }

}
