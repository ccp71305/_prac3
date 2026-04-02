package com.inttra.mercury.webbl.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.BLDocumentDetails;
import com.inttra.mercury.webbl.model.ProcessRequest;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.WebBLTransactionParty;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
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

    /**
     * Atomically claims the oldest 5000 SUBMITTED rows and returns them.
     * <p>
     * Runs inside a single transaction so that both operations share the same DB session:
     * <ol>
     *   <li>{@code SELECT ... FOR UPDATE SKIP LOCKED} acquires row-level locks on up to 5000
     *       oldest SUBMITTED rows, silently skipping any rows already locked by a concurrent instance</li>
     *   <li>{@code UPDATE ... SET PROCESSING_STATUS = 'IN_PROCESSING'} marks the locked rows,
     *       still within the same transaction</li>
     *   <li>On commit the locks are released — other instances can now see the new status</li>
     * </ol>
     * This guarantees zero overlap between concurrent application instances.
     *
     * @return the list of claimed process requests, or empty list if none available
     */
    @Transactional
    public List<WebBLProcessRequest> claimAndLoadRequests() {
        List<WebBLProcessRequest> requests = mapper.selectForClaimWebBLProcessRequests();
        if (requests != null && !requests.isEmpty()) {
            mapper.updateWebBLProcessRequests(requests, ProcessRequest.IN_PROCESSING.name());
            log.info("Claimed {} WebBL rows for processing", requests.size());
            return requests;
        }
        log.info("No SUBMITTED WebBL rows available to claim");
        return Collections.emptyList();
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
