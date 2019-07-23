package com.inttra.mercury.sifeed.impl;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.CFeedHandler;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.vo.SI;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.builder.CSIFeedBuilder;
import com.inttra.mercury.sifeed.service.SIFeedService;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;

/**
 * Handler class for Booking service
 */
@Slf4j
public class SIFeedHandler extends CFeedHandler {

    private static final String SI_HARM_PACKAGE = "com.inttra.mercury.common.schema.sivalidate.v1";
    private SIFeedService siFeedService;
    private CAliasService aliasService;

    @Inject
    public SIFeedHandler(SIFeedService siFeedService, CAliasService aliasService) {
        this.siFeedService = siFeedService;
        this.aliasService = aliasService;
    }

    /**
     * Implemented method for message processing
     */
    @Override
    public void processMessage(CMessageContext messageContext) throws EException {

        try {
            Long startTime = new Date().getTime();
            String siHarmPayload = messageContext.getPayload();
            ValidateSI validateSI = unmarshalPayloadToObject(siHarmPayload, ValidateSI.class, SI_HARM_PACKAGE);

            /* retrieve values from DB*/
            CSIBuilderVO csiBuilderVO = new CSIBuilderVO();
            csiBuilderVO.setSid(messageContext.getTransactionId().toString());
            siFeedService.getSIDetails(csiBuilderVO);

            /* To build the final Kewill XML using SI Harm values and DB values */
            CSIFeedBuilder builder = new CSIFeedBuilder(siFeedService, aliasService);
            ExportCoreHeaderType header = getHeader(messageContext);
            ExportSIPartInt exportSIKewill = builder.buildKewillXML(header, validateSI, csiBuilderVO);
            /* Marshall SI Kewill payload*/
            //String payload = marshalAnnotatedObject(exportSIKewill);
            //messageContext.setPartnerPayload(payload);
            Long endTime = new Date().getTime();
            log.debug("Message processing finished for transaction Id:" + messageContext.getTransactionId() + " took" + (endTime - startTime)
                    + " milli seconds");
            siFeedService.save(buildPersistObject(exportSIKewill));
        } catch (Exception e) {
            log.error("Exception :" + e.getMessage());
            EException eException = new EException();
            eException.setStackTrace(e.getStackTrace());
            throw eException;
        }

        log.debug("[Method Exit][process]");

    }

    private SI buildPersistObject(ExportSIPartInt exportSIKewill) throws EException {
        String payload = marshalAnnotatedObject(exportSIKewill);
        log.info(payload);
        //messageContext.setPartnerPayload(payload);
        SI si = new SI();
        si.setCarrierId("1");
        si.setMessage(payload);
        //si.setCarrierId(contentVO.getCarrierId());
        si.setId(UUID.randomUUID().toString());
        si.setExpiresOn(calcExpiresOn());
        return si;
    }

    private final java.util.Date calcExpiresOn() {
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        return java.util.Date.from(expiresOn.toInstant());
    }
}
