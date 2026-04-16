package com.inttra.mercury.webbl.persistence;

import com.google.common.collect.Lists;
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

    /**
     * Oracle limits the number of expressions in an {@code IN (...)} clause to 1000 (ORA-01795).
     * Any list larger than this must be partitioned into batches before being passed to a mapper
     * method that builds an {@code IN} clause via MyBatis {@code <foreach>}.
     */
    static final int ORACLE_IN_CLAUSE_LIMIT = 1000;

    @Inject
    WebBLMapper mapper;

    public List<WebBLProcessRequest> loadRetryRequests() {
        return mapper.getWebBLProcessRequests();
    }

    /**
     * Atomically claims up to 5000 SUBMITTED rows and returns them.
     * <p>
     * Runs inside a single transaction so that both operations share the same DB session:
     * <ol>
     *   <li>{@code SELECT ... FOR UPDATE SKIP LOCKED} acquires row-level locks on up to 5000
     *       SUBMITTED rows, silently skipping any rows already locked by a concurrent instance</li>
     *   <li>{@code UPDATE ... SET PROCESSING_STATUS = 'IN_PROCESSING'} marks the locked rows,
     *       still within the same transaction</li>
     *   <li>On commit the locks are released — other instances can now see the new status</li>
     * </ol>
     * <p>
     * <b>Note:</b> The underlying query does not use {@code ORDER BY} because Oracle
     * forbids {@code FOR UPDATE} on any query containing {@code ORDER BY}, {@code FETCH FIRST},
     * inline views with those clauses, or analytic functions (ORA-02014).  Row selection order
     * is therefore non-deterministic, but with {@code SKIP LOCKED} in a concurrent environment
     * strict FIFO was already approximate.  All SUBMITTED rows are eventually claimed.
     *
     * @return the list of claimed process requests, or empty list if none available
     */
    @Transactional
    public List<WebBLProcessRequest> claimAndLoadRequests() {
        List<WebBLProcessRequest> requests = mapper.selectForClaimWebBLProcessRequests();
        if (requests != null && !requests.isEmpty()) {
            Lists.partition(requests, ORACLE_IN_CLAUSE_LIMIT)
                    .forEach(batch -> mapper.updateWebBLProcessRequests(batch, ProcessRequest.IN_PROCESSING.name()));
            log.info("Claimed {} WebBL rows for processing", requests.size());
            return requests;
        }
        log.info("No SUBMITTED WebBL rows available to claim");
        return Collections.emptyList();
    }

    public void updateWebBLProcessRequests(List<WebBLProcessRequest> processRequests, String status) {
        Lists.partition(processRequests, ORACLE_IN_CLAUSE_LIMIT)
                .forEach(batch -> mapper.updateWebBLProcessRequests(batch, status));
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
