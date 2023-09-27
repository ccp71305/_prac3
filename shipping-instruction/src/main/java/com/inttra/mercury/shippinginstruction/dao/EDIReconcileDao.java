package com.inttra.mercury.shippinginstruction.dao;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import lombok.extern.slf4j.Slf4j;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


@Slf4j
public class EDIReconcileDao {
    private final Jdbi jdbi;

    @Inject
    public EDIReconcileDao(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    private static String EDI_RECONCILE_SQL = "select in_ack_status AS carrier_acknowledgement_status, " +
            "   in_ack_date_time AS carrier_acknowledgement_date, " +
            "   internal_reference " +
            "   from inttra.EDI_RECONCILE  " +
            "   where edi_reconcile_id in " +
            "   (select MAX(edi_reconcile_id) FROM inttra.EDI_RECONCILE where " +
            "   internal_reference in (#INTTRA_REF_IDS)" +
            "   group by internal_reference )";

    private static String UPDATE_RECONCILE_SQL = "UPDATE inttra.edi_reconcile " +
            "   SET in_ack_status = ? , " +
            "   OUT_ACK_FLAG = 'X', " +
            "   modified_date_time = SYSDATE, " +
            "   in_ack_date_time = SYSDATE, " +
            "   in_ack_message = 'Carrier confirmed thru INTTRA' " +
            "   WHERE in_ack_status in ('ACCEPTED', 'REJECTED', 'PENDING') " +
            "   AND in_ack_status != ? " +
            "   AND internal_reference = ? ";

    private static String INSERT_EVENT = "INSERT INTO INTTRA.EVENT " +
            "(EVENT_ID, EVENT_TYPE_ID, EVENT_STATUS_ID, CREATION_DATE, PROCESSED_DATE, RESOURCE_ENTITY_ID, PROCESSED_BY_HOST) " +
            "VALUES(INTTRA.EVENT_SEQ.NEXTVAL, 114, 1, SYSDATE, NULL, ?, NULL)";

    public List<EDIReconcile> getEDIReconcile(List<String> siIdList) {
        List<EDIReconcile> siRecords = new ArrayList<>();
        try (Handle handle = jdbi.open();
             Connection conn = handle.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(EDI_RECONCILE_SQL.replace("#INTTRA_REF_IDS", String.join(",", siIdList)))) {

            while (rs.next()) {
                String carrier_acknowledgement_status = rs.getString("carrier_acknowledgement_status");
                String carrier_acknowledgement_date = rs.getString("carrier_acknowledgement_date");
                String internal_reference = rs.getString("internal_reference");
                EDIReconcile ediReconcile = new EDIReconcile(internal_reference, carrier_acknowledgement_status, carrier_acknowledgement_date);
                siRecords.add(ediReconcile);
            }
        } catch (Exception ex) {
            log.error("Error in EDIReconcileDao", ex);
            throw new RuntimeException(ex);
        }
        return siRecords;
    }

    public boolean acceptOrRejectSI(String siInttraRef, SIAcknowledgementStatus status) {
        if (status == SIAcknowledgementStatus.NOACK || status == SIAcknowledgementStatus.PENDING) {
            return false;
        }

        int updatedRowcount;
        try (Handle handle = jdbi.open();
             Connection conn = handle.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_RECONCILE_SQL)){

            stmt.setString(1, status.name());
            stmt.setString(2, status.name());
            stmt.setString(3, siInttraRef);
            updatedRowcount = stmt.executeUpdate();
            log.info("updateReconcile : count -" + updatedRowcount);
        } catch (Exception ex) {
            log.error("Error in EDIReconcileDao", ex);
            throw new RuntimeException(ex);
        }
        return updatedRowcount > 0;
    }

    public boolean insertRejectEvent(String siInttraRef, SIAcknowledgementStatus status) {
        if (status != SIAcknowledgementStatus.REJECTED) {
            return false;
        }

        try (Handle handle = jdbi.open();
              Connection conn = handle.getConnection();
              PreparedStatement stmt = conn.prepareStatement(INSERT_EVENT)) {

            stmt.setInt(1, Integer.parseInt(siInttraRef));
            stmt.executeUpdate();
            log.info("insert reject event : " + siInttraRef);
        } catch (Exception ex) {
            log.error("Error in EDIReconcileDao", ex);
        }
        return true;
    }
}
