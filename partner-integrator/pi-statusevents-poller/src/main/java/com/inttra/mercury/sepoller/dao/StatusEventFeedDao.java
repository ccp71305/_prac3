package com.inttra.mercury.sepoller.dao;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.util.CVisibilityConstants;
import lombok.extern.slf4j.Slf4j;
import oracle.jdbc.driver.OracleCallableStatement;
import oracle.jdbc.driver.OracleConnection;
import oracle.sql.ARRAY;
import oracle.sql.ArrayDescriptor;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static java.sql.Types.NUMERIC;

@Slf4j
public class StatusEventFeedDao {
    final private DBI jdbi;

    @Inject
    public StatusEventFeedDao(DBI jdbi) {
        this.jdbi = jdbi;
    }


    /**
     * Method to get a number of Status Event transaction header id and SE Feed
     * ID mentioned in fetch size for a batch of carriers.
     *
     * @param batchNumbers the batch numbers
     * @param fetchSize    the fetch size
     * @return List<String>
     * @throws EPersistence the e persistence
     * @author sja002
     */
    public List<String> getStatusEventByBatchNumbers(final List<Integer> batchNumbers, final Integer fetchSize) throws EPersistence {
        CallableStatement selectStmt=null;
        List<String> statusEvents = new ArrayList<>();
        ResultSet resultSet = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();

        try {
            selectStmt = conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.prc_get_se_feed_byBatch(?, ?, ?)}");
            selectStmt.setString(1, getIntegerListAsCommaSeparatedString(batchNumbers));
            selectStmt.setInt(2, fetchSize);
            selectStmt.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
            selectStmt.execute();

            resultSet = (ResultSet) selectStmt.getObject(3);
            if (null != resultSet) {
                while (resultSet.next()) {
                    statusEvents.add(resultSet.getBigDecimal(CVisibilityConstants.STR_TX_HDR_NUMBER) + CVisibilityConstants.STR_DELIM_COMMA
                            + resultSet.getBigDecimal(CVisibilityConstants.STR_SE_FEED_ID));
                }
            }
            return statusEvents;
        } catch (Exception e) {
            log.error("Could not load data for batch numbers : " + batchNumbers.toString(), e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        } finally {
            close(handle, conn, selectStmt, resultSet);
        }
    }

    /**
     * Method to bulk update SE Feed status using feed id.
     *
     * @param seFeedIds the se feed ids
     * @param status    the status
     * @throws EPersistence the e persistence
     * @author sja002
     */
    public void updateSEFeedStatus(final List<BigDecimal> seFeedIds, final int status) throws EPersistence {
        OracleCallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        try {
            stmt = (OracleCallableStatement) conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.prc_update_se_feed_byfeed_id (? , ?, ?)}");
            ArrayDescriptor arraydesc = ArrayDescriptor.createDescriptor(
                    "INTTRA.NUMBERARRAY",
                    conn.unwrap(OracleConnection.class));
            ARRAY seFeedIdsArr = new ARRAY(arraydesc,
                    conn.unwrap(OracleConnection.class),
                    seFeedIds.toArray());
            stmt.setARRAY(1, seFeedIdsArr);
            stmt.setInt(2, status);
            stmt.registerOutParameter(3, NUMERIC);
            stmt.execute();

            if (seFeedIds.size() != stmt.getInt(3)) {
                throw new Exception("Error in updating SE Feed Status for Fedd Ids" + seFeedIds.toString());
            }
        } catch (Exception e) {
            log.error("Could not feed status for Feed Ids : " + seFeedIds.toString(), e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        } finally {
            close(handle, conn, stmt, null);
        }
    }

    /**
     * Method to reset SE feed status back to SUBMITTED or COMPLETED if records stay in PROCESSING status for long if timer gets stuck for some reason.
     *
     * @throws EPersistence the e persistence
     * @author sja002
     */
    public void resetSEFeedStatus() throws EPersistence {
        CallableStatement stmt=null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        try {
            stmt = conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.prc_reset_se_feed_status ()}");
            stmt.execute();
        } catch (Exception e) {
            log.error("Could not reset SE feed status for pending records..", e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        } finally {
            close(handle, conn, stmt, null);
        }
    }


    /**
     * Method to get a list of Integer as comma separated String.
     *
     * @param numbers the numbers
     * @return String
     * @author sja002
     */
    private String getIntegerListAsCommaSeparatedString(final List<Integer> numbers) {
        StringBuffer buffer = new StringBuffer(CVisibilityConstants.STR_EMPTY_STRING);

        if (null != numbers && !numbers.isEmpty()) {
            boolean isFirstItem = true;
            for (Integer number : numbers) {
                if (isFirstItem) {
                    buffer.append(number);
                    isFirstItem = false;
                } else {
                    buffer.append(CVisibilityConstants.STR_DELIM_COMMA + number);
                }
            }
        }
        return buffer.toString();
    }

    private void close(Handle handle, Connection conn, CallableStatement callStmt, ResultSet resultSet){
        try {
            if (resultSet != null)
                resultSet.close();
        } catch(Exception ex) {}
        try {
            callStmt.close();
        } catch (SQLException e) {
            log.error("Error while closing callable",e);
        }
        if (handle != null)
            try {
                conn.close();
                handle.close();
            } catch (Exception e) {
                log.error("Error while closing connection",e);
            }
    }
}