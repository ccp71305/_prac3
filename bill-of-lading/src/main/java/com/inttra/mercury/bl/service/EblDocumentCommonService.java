package com.inttra.mercury.bl.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.bl.model.Audit;
import com.inttra.mercury.bl.model.DatastoreType;
import com.inttra.mercury.bl.model.DocumentStatus;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.bl.model.EblProviderCode;
import com.inttra.mercury.bl.model.EncodeType;
import com.inttra.mercury.bl.persistence.EblProviderDocumentDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

@Slf4j
@Singleton
public class EblDocumentCommonService {

    private final EblProviderDocumentDao eblProviderDocumentDao;
    private final ActionStatusTranslator actionStatusTranslator;
    private final S3BucketManager filePersistenceManager;

    @Inject
    public EblDocumentCommonService(EblProviderDocumentDao eblProviderDocumentDao, ActionStatusTranslator actionStatusTranslator, S3BucketManager s3BucketManager) {
        this.eblProviderDocumentDao = eblProviderDocumentDao;
        this.actionStatusTranslator = actionStatusTranslator;
        this.filePersistenceManager = s3BucketManager;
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
                    byte[] bytes = downloadAndDecode(d);
                    return EblDocument.builder()
                            .hashKey(d.getHashKey())
                            .eblNumber(d.getEblNumber())
                            .documentType(d.getDocumentType())
                            .thirdPartyDocumentId(d.getThirdPartyDocumentId())
                            .document(bytes)
                            .s3Location(d.getS3Location())
                            .build();
                })
                .orElse(null);
    }

    public EblDocument getEblDocumentFileLocation(int inttraCompanyId, String key) {
        EblDocument hashKey = new EblDocument();
        hashKey.setHashKey(key);
        return eblProviderDocumentDao.findOne(hashKey)
                .filter(d -> inttraCompanyId == d.getDocumentOwnerCompanyId())
                .map(d -> {
                    if (Strings.isNullOrEmpty(d.getS3Location())) {
                        throw new NotFoundException("s3 location not found");
                    }
                    String fileLocation = filePersistenceManager.getS3Location(d.getS3Location());
                    return EblDocument.builder()
                            .hashKey(d.getHashKey())
                            .eblNumber(d.getEblNumber())
                            .documentType(d.getDocumentType())
                            .thirdPartyDocumentId(d.getThirdPartyDocumentId())
                            .s3Location(fileLocation)
                            .build();
                })
                .orElse(null);
    }

    private byte[] downloadAndDecode(EblDocument d) {
        byte[] bytes = new byte[]{};
        if (d.getDatastoreType() == DatastoreType.DYNAMODB) {
            bytes = d.getDocument();
        } else if (d.getDatastoreType() == DatastoreType.S3){
            try {
                bytes = filePersistenceManager.getEblDocumentFromS3(d.getS3Location()).getBytes();
            } catch (IOException e) {
                log.error("Error when load file", e);
            }
        }
        if (d.getEncodeType() != EncodeType.NONE) {
            try {
                bytes = Base64.getDecoder().decode(bytes);
            } catch (Exception e) {
                log.warn("Unable to decode document when load eblDocument");
                bytes = d.getDocument();
            }
        }
        return bytes;
    }

    public EblDocument updateDocument(EblDocument eblDocument, Audit audit) {
        eblDocument.setAudit(audit);
        return eblProviderDocumentDao.update(eblDocument);
    }

}
