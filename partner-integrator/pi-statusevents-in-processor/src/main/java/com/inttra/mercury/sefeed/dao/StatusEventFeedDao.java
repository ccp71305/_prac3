package com.inttra.mercury.sefeed.dao;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.util.CVisibilityConstants;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CSEFeedHelper;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Class StatusEventFeedDao.
 *
 * @author sja002
 */
@Slf4j
public class StatusEventFeedDao {
    final public static int STR_TX_ID = 1;
    final public static int STR_BK2_MATCH_DATA = 2;
    final public static int STR_SI_MATCH_DATA = 3;
    final public static int STR_PARTY_MATCH_DATA = 4;
    final public static int STR_SE_CARRIAGE_DATA = 5;
    final public static int STR_SE_LOC = 6;
    final public static int STR_SE_EVENT_LOCATION = 7;
    final public static int STR_SE_EVENT_DATE = 8;
    final public static int STR_SE_EVENT_REFERENCES = 9;
    final public static int STR_SE_EQUIP_SIZE_TYPE = 10;
    final public static int STR_SE_EVENT_TYPE = 11;
    final public static int STR_SE_REPORTING_ENTITY = 12;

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
        CallableStatement selectStmt;

        List<String> statusEvents = new ArrayList<>();
        Handle handle = jdbi.open();

        try (Connection conn = handle.getConnection()) {
            selectStmt = conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.prc_get_se_feed_byBatch(?, ?, ?)}");
            selectStmt.setString(1, getIntegerListAsCommaSeparatedString(batchNumbers));
            selectStmt.setInt(2, fetchSize);
            selectStmt.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
            selectStmt.execute();

            final ResultSet resultSet = (ResultSet) selectStmt.getObject(3);
            if (null != resultSet) {
                while (resultSet.next()) {
                    statusEvents.add(resultSet.getBigDecimal(CVisibilityConstants.STR_TX_HDR_NUMBER) + CVisibilityConstants.STR_DELIM_COMMA
                            + resultSet.getBigDecimal(CVisibilityConstants.STR_SE_FEED_ID));
                }
                resultSet.close();
            }
            return statusEvents;
        } catch (Exception e) {
            log.error("Could not load data for batch numbers : " + batchNumbers.toString(), e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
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
        OracleCallableStatement stmt;
        Handle handle = jdbi.open();
        try (Connection conn = handle.getConnection()) {
            stmt = (OracleCallableStatement) conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.prc_update_se_feed_byfeed_id (? , ?, ?)}");
            ArrayDescriptor arraydesc = ArrayDescriptor.createDescriptor(
                    "INTTRA.NUMBERARRAY",
                    conn.unwrap(OracleConnection.class));
            ARRAY seFeedIdsArr = new ARRAY(arraydesc,
                    conn.unwrap(OracleConnection.class),
                    seFeedIds.toArray());
            stmt.setARRAY(1, seFeedIdsArr);
            stmt.setInt(2, status);
            stmt.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.execute();

            if (seFeedIds.size() != stmt.getInt(3)) {
                throw new Exception("Error in updating SE Feed Status for Fedd Ids" + seFeedIds.toString());
            }
        } catch (Exception e) {
            log.error("Could not feed status for Feed Ids : " + seFeedIds.toString(), e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        }
    }

    /**
     * Method to reset SE feed status back to SUBMITTED or COMPLETED if records stay in PROCESSING status for long if timer gets stuck for some reason.
     *
     * @throws EPersistence the e persistence
     * @author sja002
     */
    public void resetSEFeedStatus() throws EPersistence {
        CallableStatement stmt;
        Handle handle = jdbi.open();

        try (Connection conn = handle.getConnection()) {
            stmt = conn.prepareCall(CVisibilityConstants.CALL_RESET_SE_FEED_STATUS);
            stmt.execute();
        } catch (Exception e) {
            log.error("Could not reset SE feed status for pending records..", e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        }
    }

    /**
     * Method to get SE Feed export data by passing transaction Id.
     *
     * @param transactionId the transaction id
     * @return CContentVO
     * @throws EPersistence the e persistence
     * @author sja002
     */
    public CContentVO getSEDetails(final String transactionId) throws EPersistence {
        CallableStatement stmt=null;
        CContentVO contentVO;
        Handle handle = jdbi.open();
        HashMap<Integer, ResultSet> resultSetMap = null;

        try (Connection conn = handle.getConnection()) {
            stmt = conn.prepareCall("{call IKVF.PKG_GET_SE_DETAILS.PRC_GET_SE_DETAILS (?, ?, ?, " +
                    "?, ?, ?, " +
                    "?, ?, ?, " +
                    "?, ?,? ) }");


            stmt.setLong(STR_TX_ID, Long.parseLong(transactionId));
            stmt.registerOutParameter(STR_BK2_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SI_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_PARTY_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_CARRIAGE_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_LOC, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_EVENT_LOCATION, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_EVENT_DATE, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_EVENT_REFERENCES, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_EQUIP_SIZE_TYPE, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_EVENT_TYPE, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.registerOutParameter(STR_SE_REPORTING_ENTITY, oracle.jdbc.driver.OracleTypes.CURSOR);
            setParameters(transactionId, stmt);
            stmt.execute();

            resultSetMap = new HashMap<>();
            resultSetMap.put(StatusEventFeedDao.STR_BK2_MATCH_DATA, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_BK2_MATCH_DATA));
            resultSetMap.put(StatusEventFeedDao.STR_SI_MATCH_DATA, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SI_MATCH_DATA));
            resultSetMap.put(StatusEventFeedDao.STR_PARTY_MATCH_DATA, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_PARTY_MATCH_DATA));
            resultSetMap.put(StatusEventFeedDao.STR_SE_CARRIAGE_DATA, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_CARRIAGE_DATA));
            resultSetMap.put(StatusEventFeedDao.STR_SE_LOC, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_LOC));
            resultSetMap.put(StatusEventFeedDao.STR_SE_EVENT_LOCATION, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_EVENT_LOCATION));
            resultSetMap.put(StatusEventFeedDao.STR_SE_EVENT_DATE, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_EVENT_DATE));
            resultSetMap.put(StatusEventFeedDao.STR_SE_EVENT_REFERENCES, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_EVENT_REFERENCES));
            resultSetMap.put(StatusEventFeedDao.STR_SE_EQUIP_SIZE_TYPE, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_EQUIP_SIZE_TYPE));
            resultSetMap.put(StatusEventFeedDao.STR_SE_EVENT_TYPE, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_EVENT_TYPE));
            resultSetMap.put(StatusEventFeedDao.STR_SE_REPORTING_ENTITY, (ResultSet) stmt.getObject(StatusEventFeedDao.STR_SE_REPORTING_ENTITY));

            contentVO = CSEFeedHelper.getInstance().getContent(resultSetMap);
        } catch (Exception e) {
            log.error("Could not load data for transaction : " + transactionId, e);
            EPersistence exception = new EPersistence();
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        } finally {
            if(resultSetMap!=null) {
                for (Map.Entry<Integer, ResultSet> entry : resultSetMap.entrySet()) {
                    if (entry.getValue() != null) {
                        try {
                            entry.getValue().close();
                        } catch (Exception ex) {
                        }
                    }
                }
            }

            try {
                if(stmt != null && !stmt.isClosed()){
                    stmt.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return contentVO;
    }

    /**
     * Method to set parameters to Callable statement.
     *
     * @param transactionId the transaction id
     * @param stmt          the stmt
     * @author sja002
     */

    private void setParameters(final String transactionId, final CallableStatement stmt) throws Exception {
        stmt.setLong(STR_TX_ID, Long.parseLong(transactionId));
        stmt.registerOutParameter(STR_BK2_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SI_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_PARTY_MATCH_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_CARRIAGE_DATA, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_LOC, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_EVENT_LOCATION, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_EVENT_DATE, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_EVENT_REFERENCES, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_EQUIP_SIZE_TYPE, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_EVENT_TYPE, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(STR_SE_REPORTING_ENTITY, oracle.jdbc.driver.OracleTypes.CURSOR);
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
}