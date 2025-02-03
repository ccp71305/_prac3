package com.inttra.mercury.sifeed.impl;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.visibility.core.v1.CoreTransactionStateValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.shippinginstruction.model.EnrichedAttributes;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.alias.EAliasNoDataFound;
import com.inttra.mercury.sifeed.builder.CSIFeedBuilder;
import com.inttra.mercury.sifeed.service.SIFeedService;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

/**
 * Handler class for Booking service
 */
@Slf4j
public class SIFeedHandler extends CFeedHandler {

    private static final String SI_HARM_PACKAGE = "com.inttra.mercury.common.schema.sivalidate.v1";
    private SIFeedService siFeedService;
    private CAliasService aliasService;
    private CanonicalBuilder canonicalBuilder;

    @Inject
    public SIFeedHandler(SIFeedService siFeedService, CAliasService aliasService, CanonicalBuilder canonicalBuilder) {
        this.siFeedService = siFeedService;
        this.aliasService = aliasService;
        this.canonicalBuilder = canonicalBuilder;
    }

    @Override
    public void processMessage(CMessageContext messageContext) throws EException {
        try {
            log.info("Processing SI inbound message with transaction id : " + messageContext.getTransactionId());
            log.debug("Processing message: {}", Strings.nullToEmpty(messageContext.getPayload()));
            Long startTime = new Date().getTime();
            ValidateSI validateSI = getValidateSI(messageContext);
            CSIBuilderVO csiBuilderVO = getCSIBuilderVO(messageContext);

            ExportSIPartInt exportSIPartInt = buildCoreXMLFormat(messageContext, validateSI, csiBuilderVO);
            SIVersion siVersion = buildSIWrapper(exportSIPartInt);
            siVersion.setContract(canonicalBuilder.buildContractAsString(exportSIPartInt, validateSI, csiBuilderVO));
            siFeedService.save(siVersion);

            Long endTime = new Date().getTime();
            log.info("Successfully Processed SI message with transaction id :" + messageContext.getTransactionId() + " took" + (endTime - startTime)
                    + " ms");
        } catch (EAliasNoDataFound ex) {
            log.error("Error Processing SI message Alias Error - " + messageContext.getTransactionId(), ex);
        } catch (Exception e) {
            log.error("Error Processing SI message - " + messageContext.getTransactionId(), e);
            EException eException = new EException();
            eException.setStackTrace(e.getStackTrace());
            throw eException;
        }
    }

    private ValidateSI getValidateSI(CMessageContext messageContext) throws Exception {
        String siHarmPayload = messageContext.getPayload();
        return unmarshalPayloadToObject(siHarmPayload, ValidateSI.class, SI_HARM_PACKAGE);
    }

    private CSIBuilderVO getCSIBuilderVO(CMessageContext messageContext) throws Exception {
        CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setSid(messageContext.getTransactionId().toString());
        siFeedService.getSIDetails(csiBuilderVO);
        return csiBuilderVO;
    }

    private ExportSIPartInt buildCoreXMLFormat(CMessageContext messageContext, ValidateSI validateSI, CSIBuilderVO csiBuilderVO) throws Exception {
        CSIFeedBuilder builder = new CSIFeedBuilder(siFeedService, aliasService);
        ExportCoreHeaderType header = getHeader(messageContext);
        return builder.buildKewillXML(header, validateSI, csiBuilderVO);
    }

    private SIVersion buildSIWrapper(ExportSIPartInt exportSIPartInt) throws Exception {
        CoreTransactionStateValues state = getSITransactionState(exportSIPartInt);
        String SIIntraRef = getSIInttraRef(exportSIPartInt);
        String id = getId(state, SIIntraRef);
        return buildPersistObject(exportSIPartInt, state, SIIntraRef, id);
    }

    private String getId(CoreTransactionStateValues state, String SIIntraRef) {
        if (state == CoreTransactionStateValues.SI_REPLACE) {
            List<SIVersion> siVersions = siFeedService.findByInttraReferenceNumber(SIIntraRef);
            if (siVersions.stream().findFirst().isPresent())
                return siVersions.stream().findFirst().get().getId();
        }
        return UUID.randomUUID().toString();
    }

    private CoreTransactionStateValues getSITransactionState(ExportSIPartInt exportSIKewill) {
        return exportSIKewill.getTransactions().getTransaction().getContent().getProperties().getSITransactionState().value();
    }

    private String getSIInttraRef(ExportSIPartInt exportSIKewill) {
        for (PITransactionIdentifiersType identifier : exportSIKewill.getTransactions().getTransaction().getContent().getProperties().getSITransactionIdentifiers()) {
            if (identifier.getType() != null && identifier.getType().equals(PITransactionIdentifierTypeValues.INTTRA_REFERENCE)) {
                return identifier.getValue();
            }
        }
        return null;
    }

    private SIVersion buildPersistObject(ExportSIPartInt exportSIKewill, CoreTransactionStateValues state, String SIIntraRef, String id) throws EException {
        String payload = marshalAnnotatedObject(exportSIKewill);
        SIVersion siVersion = new SIVersion(id, state.value(), calcExpiresOn());
        siVersion.setMessage(payload);

        if (SIIntraRef != null) {
            siVersion.setSiInttraReferenceNumber(SIIntraRef);
        }

        PISIHdrPartiesType parties = exportSIKewill.getTransactions().getTransaction().getContent().getDetails().getParties();
        for (PISIHdrPartyType party : parties.getParty()) {
            if (party.getRole() != null && party.getPartyIdentifier() != null) {
                if (party.getRole().equals(PISIHdrPartyTypeValues.CARRIER)) {
                    siVersion.setCarrierId(party.getPartyIdentifier().getValue());
                }
                if (party.getRole().equals(PISIHdrPartyTypeValues.REQUESTOR)) {
                    siVersion.setRequestorId(party.getPartyIdentifier().getValue());
                }
                if (party.getRole().equals(PISIHdrPartyTypeValues.SHIPPER)) {
                    siVersion.setShipperId(party.getPartyIdentifier().getValue());
                }
            }
        }

        PISIHdrReferencesType references = exportSIKewill.getTransactions().getTransaction().getContent().getDetails().getReferences();
        for (PISIHdrReferenceType reference : references.getReference()) {
            if (reference.getType() != null && reference.getType().equals(PISIHdrReferenceTypeValues.BOOKING_NUMBER)) {
                siVersion.setBookingNumber(reference.getValue());
            }
            if (reference.getType() != null && reference.getType().equals(PISIHdrReferenceTypeValues.BILL_OF_LADING_NUMBER)) {
                siVersion.setBlNumber(reference.getValue());
            }
        }
        setEnrichedAttributes(exportSIKewill, siVersion);
        return siVersion;
    }

    private void setEnrichedAttributes(ExportSIPartInt exportSIKewill, SIVersion si) {
        List<String> companies = exportSIKewill.getTransactions()
                .getTransaction()
                .getPartiesWithAccess()
                .getPartyIdentifier().stream()
                .filter(x -> x.getType() == PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID)
                .map(PIPartyIdentifierType::getValue)
                .collect(toList());

        EnrichedAttributes enrichedAttributes = new EnrichedAttributes(companies);
        si.setEnrichedAttributes(enrichedAttributes);
    }

    private java.util.Date calcExpiresOn() {
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        return java.util.Date.from(expiresOn.toInstant());
    }
}
