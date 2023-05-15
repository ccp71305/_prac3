package com.inttra.mercury.bl.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

@Slf4j
@Singleton
public class EblDocumentCommonService {

    private final EblProviderDocumentDao eblProviderDocumentDao;
    private final ActionStatusTranslator actionStatusTranslator;

    @Inject
    public EblDocumentCommonService(EblProviderDocumentDao eblProviderDocumentDao, ActionStatusTranslator actionStatusTranslator) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
        this.actionStatusTranslator = actionStatusTranslator;
//        amazonS3 = AmazonS3ClientBuilder.standard()
//                .withClientConfiguration(new ClientConfiguration()
//                .withMaxErrorRetry(5))
//                .build();
    }

    public List<EblDocument> getEblDocumentSummery(int inttraCompanyId, OffsetDateTime fromDate, OffsetDateTime toDate, boolean myPossessionOnly) {
        //TODO : return enrichment for details
        List<EblDocument> list;
        if (myPossessionOnly) {
            list = eblProviderDocumentDao.getDocumentsSummery(inttraCompanyId, fromDate, toDate, DocumentStatus.UNDER_POSSESSION);
        } else {
            list = eblProviderDocumentDao.getDocumentsSummery(inttraCompanyId, fromDate, toDate, null);
        }
        return list;
    }

    public List<EblDocument> getEblDocumentHistory(String eblNumber, int inttraCompanyId) {
        //TODO : return action status enrichment
        List<EblDocument> eblDocuments = eblProviderDocumentDao.findByEblNumberAndInttraCompanyId(eblNumber, inttraCompanyId);
        if (!eblDocuments.isEmpty()) {
            EblProviderCode eblProviderCode = eblDocuments.get(0).getEblProviderCode();
            actionStatusTranslator.transformActionStatus(eblDocuments, eblProviderCode);
        }
        return eblDocuments;
    }

    public EblDocument loadEblDocumentFile(int inttraCompanyId, String key) {
        EblDocument hashKey = new EblDocument();
        hashKey.setHashKey(key);
        return eblProviderDocumentDao.findOne(hashKey)
                .filter(d -> inttraCompanyId == d.getDocumentOwnerCompanyId())
                .map(d -> {
                    byte[] bytes = d.getDocument();
                    if (d.getEncodeType() != EncodeType.NONE) {
                        try {
                            bytes = Base64.getDecoder().decode(d.getDocument());
                        } catch (Exception e) {
                            log.warn("Unable to decode document when load eblDocument");
                            bytes = d.getDocument();
                        }
                    }
                    return EblDocument.builder()
                            .hashKey(d.getHashKey())
                            .eblNumber(d.getEblNumber())
                            .documentType(d.getDocumentType())
                            .thirdPartyDocumentId(d.getThirdPartyDocumentId())
                            .document(bytes)
                            .build();
                })
                .orElse(null);
    }

    public EblDocument updateDocument(EblDocument eblDocument, Audit audit) {
        eblDocument.setAudit(audit);
        return eblProviderDocumentDao.update(eblDocument);
    }

}
