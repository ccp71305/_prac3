package com.inttra.mercury.webbl.persistence;

import com.inttra.mercury.webbl.model.BLDocumentDetails;
import com.inttra.mercury.webbl.model.NotificationType;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.WebBLTransactionParty;
import com.inttra.mercury.webbl.model.schema.CommentsType;
import com.inttra.mercury.webbl.model.schema.EquipmentType;
import com.inttra.mercury.webbl.model.schema.LetterOfCreditType;
import com.inttra.mercury.webbl.model.schema.SailingType;
import jakarta.validation.constraints.NotNull;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface WebBLMapper {

    @Select("SELECT WEBBL_FEED_ID as webBLFeedId, BL_ID as blId " +
            "FROM inttra.WEBBL_FEED WHERE CREATED_DATE < SYSDATE AND PROCESSING_STATUS = 'SUBMITTED' " +
            "ORDER BY CREATED_DATE ASC " +
            "FETCH FIRST 5000 ROWS ONLY")
    List<WebBLProcessRequest> getWebBLProcessRequests();

    /**
     * Selects and row-locks up to 5000 SUBMITTED rows for claiming.
     * <p>
     * Must be called within a {@code @Transactional} method so the row locks are held
     * until the subsequent UPDATE (to IN_PROCESSING) completes and the transaction commits.
     * <p>
     * {@code FOR UPDATE SKIP LOCKED} ensures concurrent application instances each claim
     * a distinct batch — any rows already locked by another instance are silently skipped.
     * <p>
     * <b>Oracle constraint (ORA-02014):</b> {@code FOR UPDATE} cannot be combined with
     * {@code ORDER BY}, {@code FETCH FIRST}, {@code DISTINCT}, {@code GROUP BY}, analytic
     * functions, or inline views that contain any of these.  Therefore this query is a flat
     * {@code SELECT} with {@code ROWNUM} directly in the {@code WHERE} clause — no subquery,
     * no {@code ORDER BY}.  Strict FIFO ordering is not guaranteed, but with
     * {@code SKIP LOCKED} in a concurrent environment it was already approximate.
     *
     * @return the locked rows ready to be claimed
     */
    @Select("SELECT WEBBL_FEED_ID as webBLFeedId, BL_ID as blId " +
            "FROM inttra.WEBBL_FEED " +
            "WHERE CREATED_DATE < SYSDATE AND PROCESSING_STATUS = 'SUBMITTED' " +
            "AND ROWNUM <= 5000 " +
            "FOR UPDATE SKIP LOCKED")
    List<WebBLProcessRequest> selectForClaimWebBLProcessRequests();

    @Update({
            "<script>",
            "UPDATE inttra.WEBBL_FEED",
            "SET PROCESSING_STATUS = #{status}",
            "WHERE WEBBL_FEED_ID IN",
            "<foreach item='request' collection='webBLProcessRequests' open='(' separator=',' close=')'>",
            "  #{request.webBLFeedId}",
            "</foreach>",
            "</script>"
    })
    void updateWebBLProcessRequests(@NotNull @Param("webBLProcessRequests") List<WebBLProcessRequest> webBLProcessRequests, @NotNull @Param("status") String status);

    @Delete("DELETE FROM inttra.WEBBL_FEED WHERE PROCESSING_STATUS = 'COMPLETED' AND UPDATED_DATE < SYSDATE - 30")
    Integer purgeWebBLProcessRequests();

    @Select({
            "SELECT",
            "    CASE WHEN bat.DESCRIPTION = 'Notify Party' THEN 'BLNotifyParty' ELSE bat.DESCRIPTION END AS partyRole,",
            "    bc.COMPANY_ID AS partyINTTRACompanyId,",
            "    bc.COMPANY_NAME AS partyName",
            "FROM inttra.BL b",
            "JOIN inttra.BL_COMPANY bc ON b.BL_ID = bc.BL_ID",
            "JOIN inttra.BL_ACTIVITY_TYPE bat ON bc.ACTIVITY_TYPE_ID = bat.ACTIVITY_TYPE_ID",
            "WHERE b.BL_ID = #{blId}",
            "UNION",
            "SELECT",
            "    'Carrier' AS partyRole,",
            "    ces.COMPANY_ID AS partyINTTRACompanyId,",
            "    ces.COMPANY_NAME AS partyName",
            "FROM inttra.BL b",
            "JOIN inttra.ES_COMPANY ces ON b.CARRIER_COMPANY_ID = ces.COMPANY_ID",
            "WHERE b.BL_ID = #{blId}",
            "UNION",
            "SELECT",
            "    'Requestor' AS partyRole,",
            "    req.COMPANY_ID AS partyINTTRACompanyId,",
            "    req.COMPANY_NAME AS partyName",
            "FROM inttra.BL b",
            "JOIN inttra.ES_COMPANY req ON b.REQUESTOR_COMPANY_ID = req.COMPANY_ID",
            "WHERE b.BL_ID = #{blId}"
    })
    List<WebBLTransactionParty> getWebBLTransactionParties(@NotNull @Param("blId") Integer blId);

    @Select({
            "SELECT CASE br.BL_REFERENCE_TYPE_ID ",
            "           WHEN 1 THEN 'BookingNumber' ",
            "           WHEN 2 THEN 'ShipperReferenceNumber' ",
            "           WHEN 3 THEN 'FreightForwarderRefNumber' ",
            "           WHEN 4 THEN 'INTTRASINumber' ",
            "           ELSE 'OtherReferenceNumber' END AS referenceType, ",
            "       br.REFERENCE_NUMBER AS referenceValue ",
            "FROM inttra.BL_REFERENCE br ",
            "WHERE br.BL_ID = #{blId}"
    })
    List<Reference> getWebBLReferences(@NotNull @Param("blId") Integer blId);

    @Select({
            "SELECT blc.VALUE as letterOfCreditNumber, blc.ISSUE_DATE as dateOfIssue, blc.EXPIRATION_DATE as dateOfExpiration ",
            "FROM inttra.bl_letter_of_credit blc ",
            "WHERE blc.BL_ID = #{blId}"
    })
    @Results(id = "LetterOfCreditType", value = {
            @Result(property = "number", column = "letterOfCreditNumber"),
            @Result(property = "dateOfIssue", column = "dateOfIssue"),
            @Result(property = "dateOfExpiration", column = "dateOfExpiration")
    })
    LetterOfCreditType getLetterOfCredit(@NotNull @Param("blId") Integer blId);

    @Select({
            "SELECT bc.CONTAINER_NUMBER AS containerNumber, ",
            "       bc.CONTAINER_TYPE AS equipmentType ",
            "FROM inttra.BL_CONTAINER bc ",
            "WHERE bc.BL_ID = #{blId}"
    })
    List<EquipmentType> getEquipments(@NotNull @Param("blId") Integer blId);

    @Select({
            "SELECT",
            "    bl.MAIN_VESSEL AS mainVessel,",
            "    bl.MAIN_VOYAGE AS mainVoyage,",
            "    bl.SAIL_DATE AS mainTransportSailDate,",
            "    bl.LOAD_PORT AS portOfLoad,",
            "    bl.DISCHARGE_PORT AS portOfDischarge,",
            "    bl.PLACE_OF_RECEIPT AS placeOfReciept,",
            "    bl.PLACE_OF_DELIVERY AS placeOfDelivery,",
            "    bl.ISSUING_OFFICE AS issuingOffice",
            "FROM",
            "    inttra.bl bl",
            "WHERE",
            "    bl.BL_ID = #{blId}"
    })
    SailingType getBlSailing(@NotNull @Param("blId") Integer blId);

    @Select({
            "SELECT",
            "    CASE",
            "        WHEN b.bl_status_id IN (1, 2, 3, 4) THEN 'DRAFT'",
            "        WHEN b.bl_status_id IN (5, 6) THEN 'FINAL'",
            "        WHEN b.bl_status_id IN (7, 8) THEN 'NA'",
            "    END AS blStatus,",
            "    CASE",
            "        WHEN b.bl_type_id = 1 THEN 'NEGOTIABLE'",
            "        WHEN b.bl_type_id = 2 THEN 'SEAWAY_BILL'",
            "        WHEN b.bl_type_id = 3 THEN 'EXPRESS'",
            "    END AS blDocumentStatus,",
            "    b.bl_number AS blNumber,",
            "    bd.carrier_sequence_number AS sequenceNumber,",
            "    CASE",
            "        WHEN bd.bl_rated_status_id = 1 THEN 'U'",
            "        WHEN bd.bl_rated_status_id = 2 THEN 'Y'",
            "        WHEN bd.bl_rated_status_id = 3 THEN 'N'",
            "    END AS ratedStatus,",
            "    CASE",
            "        WHEN bd.bl_copy_status_id = 1 THEN 'U'",
            "        WHEN bd.bl_copy_status_id = 2 THEN 'N'",
            "        WHEN bd.bl_copy_status_id = 3 THEN 'Y'",
            "    END AS copyStatus,",
            "    CASE",
            "        WHEN bd.stock_required = 1 THEN 'Y'",
            "        ELSE 'N'",
            "    END AS stockRequired,",
            "    bd.document_creation_date AS blCreationDate,",
            "    bd.url AS url",
            "FROM",
            "    inttra.BL b",
            "LEFT JOIN (",
            "    SELECT *",
            "    FROM inttra.BL_DOCUMENT bd1",
            "    WHERE bd1.bl_document_id = (",
            "        SELECT MAX(bd2.bl_document_id)",
            "        FROM inttra.BL_DOCUMENT bd2",
            "        WHERE bd2.bl_id = #{blId}",
            "    )",
            ") bd ON b.bl_id = bd.bl_id",
            "WHERE",
            "    b.bl_id = #{blId}"
    })
    BLDocumentDetails getBLDocumentDetails(@NotNull @Param("blId") Integer blId);

    @Select({
            "WITH FilteredSubscriptions AS (",
            "    SELECT",
            "        A.SUBSCRIPTION_ID,",
            "        A.DETAIL AS emailAddress,",
            "        B.SUBSCRIPTION_FORMAT_ID,",
            "        C.EVENT_TYPE_ID,",
            "        C.SERVICE_ROLE_ID",
            "    FROM inttra.SUBSCRIPTION A",
            "    JOIN inttra.SUBSCRIPTION_FORMAT B",
            "        ON A.SUBSCRIPTION_FORMAT_ID = B.SUBSCRIPTION_FORMAT_ID",
            "    JOIN inttra.SUBSCRIPTION_DEFINITION C",
            "        ON B.SUBSCRIPTION_DEFINITION_ID = C.SUBSCRIPTION_DEFINITION_ID",
            "    WHERE A.RESOURCE_ENTITY_ID = #{blId}",
            "      AND A.RESOURCE_ENTITY_TYPE_ID = '9'",
            "      AND C.EVENT_TYPE_ID IN ('8', '10', '11', '13', '16')",
            "      AND C.SERVICE_ROLE_ID IN ('1', '2')",
            "      AND C.SUBSCRIPTION_TYPE_ID = '2'",
            "      AND B.INTERFACE_ID = '3'",
            "      AND B.MESSAGE_FORMAT_ID = '1'",
            ")",
            "SELECT",
            "    emailAddress,",
            "    CASE",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 100 THEN 'Carrier Approval'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 101 THEN 'Carrier ChangeRequest'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 102 THEN 'Carrier Error'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 98 THEN 'Carrier Workflow'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 97 THEN 'Requestor Arrival'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 99 THEN 'Requestor Workflow'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 73 THEN 'Carrier Approval'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 74 THEN 'Carrier ChangeRequest'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 75 THEN 'Carrier Error'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 71 THEN 'Carrier Workflow'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 70 THEN 'Requestor Arrival'",
            "        WHEN SUBSCRIPTION_FORMAT_ID = 72 THEN 'Requestor Workflow'",
            "        ELSE CAST(SUBSCRIPTION_FORMAT_ID AS VARCHAR2(50))",
            "    END AS notificationType",
            "FROM FilteredSubscriptions",
            "ORDER BY SUBSCRIPTION_ID, EVENT_TYPE_ID ASC"
    })
    List<NotificationType> getEmailNotifications(@NotNull @Param("blId") Integer blId);

   @Select({
                "SELECT",
                "    bl_comment AS value",
                "FROM",
                "    inttra.BL_COMMENT bc",
                "WHERE",
                "    bc.bl_comment_id = (",
                "        SELECT",
                "            MAX(b.bl_comment_id)",
                "        FROM",
                "            inttra.BL_COMMENT b",
                "        WHERE",
                "            b.bl_id = #{blId}",
                "    )"
            })
    CommentsType getBLComments(@NotNull @Param("blId") Integer blId);
}
