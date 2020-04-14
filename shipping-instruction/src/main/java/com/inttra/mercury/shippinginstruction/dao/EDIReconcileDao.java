package com.inttra.mercury.shippinginstruction.dao;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


@Slf4j
public class EDIReconcileDao {
    private final DBI jdbi;

    @Inject
    public EDIReconcileDao(DBI jdbi) {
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
            "   WHERE in_ack_status = 'PENDING' " +
            "   AND internal_reference = ? ";

    public List<EDIReconcile> getEDIReconcile(List<String> siIdList) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        Statement stmt = null;
        List<EDIReconcile> siRecords = new ArrayList<>();
        ResultSet rs = null;
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(EDI_RECONCILE_SQL.replace("#INTTRA_REF_IDS", String.join(",", siIdList)));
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
        } finally {
            try {
                if (rs != null)
                    rs.close();
            } catch (Exception ex) {
            }
            try {
                conn.close();
            } catch (SQLException e) {
                log.error("Error while closing callable", e);
            }
            if (handle != null)
                try {
                    conn.close();
                    handle.close();
                } catch (Exception e) {
                    log.error("Error while closing callable", e);
                }
        }
        return siRecords;
    }

    public boolean updateReconcile(String siInttraRef, SIAcknowledgementStatus status) {
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        PreparedStatement stmt = null;
        int updatedRowcount;
        try {
            stmt = conn.prepareStatement(UPDATE_RECONCILE_SQL);
            stmt.setString(1, status.toString());
            stmt.setString(2, siInttraRef);
            updatedRowcount = stmt.executeUpdate();
            log.info("updateReconcile : count -" + updatedRowcount);
        } catch (Exception ex) {
            log.error("Error in EDIReconcileDao", ex);
            throw new RuntimeException(ex);
        } finally {
            try {
                if (stmt != null)
                    stmt.close();
            } catch (Exception ex) {
            }
            try {
                conn.close();
            } catch (SQLException e) {
                log.error("Error while closing callable", e);
            }
            if (handle != null)
                try {
                    handle.close();
                } catch (Exception e) {
                    log.error("Error while closing callable", e);
                }
        }
        if (updatedRowcount > 0)
            return true;
        return false;
    }
}
