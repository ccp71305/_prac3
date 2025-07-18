package com.inttra.mercury.webbl.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.BLDocumentDetails;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.WebBLTransactionParty;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static com.inttra.mercury.webbl.util.MappingUtils.getControlType;
import static com.inttra.mercury.webbl.util.MappingUtils.getDocumentType;
import static com.inttra.mercury.webbl.util.MappingUtils.getReferencesType;
import static com.inttra.mercury.webbl.util.MappingUtils.populateParties;

@Slf4j
public class WebBLDao {

    @Inject
    WebBLMapper mapper;

    public List<WebBLProcessRequest> loadRetryRequests() {
        return mapper.getWebBLProcessRequests();
    }

    public void updateWebBLProcessRequests(List<WebBLProcessRequest> processRequests, String status) {
        mapper.updateWebBLProcessRequests(processRequests, status);
    }

    public Integer purgeWebBLProcessRequests() {
        return mapper.purgeWebBLProcessRequests();
    }

    public BlCrossReferenceType getBlCrossReferenceType(Integer blNumber) {
        BlCrossReferenceType crossReferenceType = null;
        if (blNumber != null) {
            BLDocumentDetails documentDetails = mapper.getBLDocumentDetails(blNumber);
            List<WebBLTransactionParty> parties = mapper.getWebBLTransactionParties(blNumber);
            if (documentDetails != null && parties != null) {
                crossReferenceType = getBLCrossReferenceType(blNumber, documentDetails, parties);
            }
        }
        return crossReferenceType;
    }

    private BlCrossReferenceType getBLCrossReferenceType(Integer blNumber, BLDocumentDetails documentDetails, List<WebBLTransactionParty> parties) {
        BlCrossReferenceType crossReferenceType = new BlCrossReferenceType();
        crossReferenceType.setControl(getControlType(documentDetails));
        crossReferenceType.setDocument(getDocumentType(documentDetails));
        crossReferenceType.setSailing(mapper.getBlSailing(blNumber));
        crossReferenceType.setLetterOfCredit(mapper.getLetterOfCredit(blNumber));
        List<EquipmentType> equipmentTypes = mapper.getEquipments(blNumber);
        if (equipmentTypes != null) {
            crossReferenceType.getEquipment().addAll(equipmentTypes);
        }
        List<Reference> references = mapper.getWebBLReferences(blNumber);
        if (references != null) {
            crossReferenceType.setReferences(getReferencesType(references));
        }
        CommentsType comment = mapper.getBLComments(blNumber);
        if (comment != null && comment.getValue() != null) {
            crossReferenceType.setComments(comment);
        }
        populateParties(parties, mapper.getEmailNotifications(blNumber), crossReferenceType);
        return crossReferenceType;
    }
}
