package com.inttra.mercury.sefeed.dao;

import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.util.CVisibilityConstants;
import com.inttra.mercury.sefeed.util.CCompRelationVO;
import com.inttra.mercury.sefeed.util.CGeographyEventVO;
import com.inttra.mercury.sefeed.util.CSIBuilderVO;
import com.inttra.mercury.sefeed.util.CSIFeedConstants;
import com.inttra.mercury.sefeed.util.CSIFeedHelper;
import com.inttra.mercury.sefeed.util.CSIPackageDescVO;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * The Class CIntegratorDao.
 */
@Slf4j
public class CIntegratorDao {

    final DBI jdbi;

    public CIntegratorDao(DBI jdbi) {
        this.jdbi = jdbi;
    }

    /**
     * Gets the event detailsby typeby status.
     *
     * @param eventType the event type
     * @param status    the status
     * @return the event detailsby typeby status
     */
    public ArrayList<Integer> getEventDetailsbyTypebyStatus(String eventType, String status) {
        ArrayList<Integer> entityIdList = new ArrayList<Integer>();
        PreparedStatement stmt = null;
        Handle handle = jdbi.open();
        Connection con = handle.getConnection();

        try {
            //stmt = getStatement("get_eventdetails_byType_byStatus");
            stmt = con.prepareStatement("SELECT ID FROM DATAFEED_EVENT WHERE STATUS = ? AND TYPE = ?");

            stmt.setString(1, status);
            stmt.setString(2, eventType);
            ResultSet resultSet = stmt.executeQuery();
            if (resultSet != null) {
                while (resultSet.next()) {
                    entityIdList.add(resultSet.getInt("ID"));
                }
            }
            return entityIdList;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (stmt != null)
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
        }
    }

    /**
     * Update entity statusby entity ids.
     *
     * @param entityIdList the entity id list
     * @param status       the status
     * @throws EPersistence the e persistence
     */
    public void updateEntityStatusbyEntityIds(ArrayList<Integer> entityIdList, String status) throws Exception {
        PreparedStatement stmt = null;
        Handle handle = jdbi.open();
        Connection con = handle.getConnection();

        try {
            StringBuffer buffer = new StringBuffer();
            for (int i = 0, size = entityIdList.size(); i < size; i++) {
                if (i > 0) {
                    buffer.append(",");
                }
                buffer.append("'").append(entityIdList.get(i)).append("'");
            }

            String query = "UPDATE DATAFEED_EVENT SET STATUS =? WHERE ID IN ({{ENTITY_IDS}})";
            query.replaceAll("ENTITY_IDS", buffer.toString());
            stmt = con.prepareStatement(query);
            stmt.setString(1, status);

            int i = stmt.executeUpdate();
            if (i != 1) {
                throw new EPersistence("Status update attempt failed! for Entity Ids :" + buffer.toString());
            }
        } catch (Exception e) {
            throw e;
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    /**
     * Method to get SI details by passing transaction id.
     *
     * @param csiBuilderVO the csi builder vo
     * @return the sI details
     */
    public void getSIDetails(CSIBuilderVO csiBuilderVO) throws EDataSupplementationException {
        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        try {
            stmt = conn.prepareCall(CSIFeedConstants.CALL_GET_SI_DETAILS);
            setSIParameters(csiBuilderVO.getSid(), stmt);
            stmt.execute();
            CSIFeedHelper.getInstance().setCSIBuilderObject(stmt, csiBuilderVO);
        } catch (Exception e) {
            log.debug(e.getMessage());
            throw new EDataSupplementationException("data fecthing failed for transaction Id: " + csiBuilderVO.getSid());
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }

    }

    /**
     * Method to set parameters to Callable statement.
     *
     * @param transactionId the transaction id
     * @param stmt          the stmt
     */
    private void setSIParameters(String transactionId, CallableStatement stmt) throws Exception {
        stmt.setLong(CSIFeedConstants.P_SI_ID, Long.parseLong(transactionId));
        stmt.registerOutParameter(CSIFeedConstants.P_SI_ACCESSKEY, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_REEFER_IND, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_DETAILS, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_LOCATION, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_PAYTERM_DTLS, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_ES_COMP_ID, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_PACKAG_DTLS, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_CONTAINER_LOCATION, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_VESSEL_DETAILS, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(CSIFeedConstants.P_SI_CLAUSE, oracle.jdbc.driver.OracleTypes.CURSOR);
    }

    /**
     * method to fetch package description by passing transaction Id
     */
    public CSIPackageDescVO getPackageTypeDescription(String sid, String code) throws EDataSupplementationException {

        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        CSIPackageDescVO csiPackageDescVO = null;
        try {
            CallableStatement call = conn.prepareCall(
                    "{call IKVF.PKG_GET_SI_DETAILS.PRC_GET_SI_PKG_TYP_DETAILS (:p_si_id, :p_edi_ansi, :p_cur_si_pkg_typ_dtls) }");

            stmt.setLong(CSIFeedConstants.P_SI_ID, Long.parseLong(sid));
            stmt.setString(CSIFeedConstants.P_EDI_ANSI, code);
            stmt.registerOutParameter(CSIFeedConstants.P_CUR_SI_PKG_TYP_DTLS, oracle.jdbc.driver.OracleTypes.CURSOR);
            stmt.execute();
            csiPackageDescVO = CSIFeedHelper.getInstance().getPackageDescription(stmt);
        } catch (Exception e) {
            log.debug(e.getMessage());
            throw new EDataSupplementationException("data fecthing failed for transaction Id: " + sid);
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }
        return csiPackageDescVO;
    }

    public void updateBPEventDetailsByEntityIds(ArrayList<BigDecimal> entityIdList, int eventStatusId)
            throws EPersistence {

        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        try {
            stmt = conn.prepareCall(CVisibilityConstants.CALL_UPDATE_FEED_DETAILS);
            setUpdateMDFParameters(entityIdList, eventStatusId, stmt);
            stmt.execute();

        } catch (EPersistence e) {
            log.info(e.getMessage());
            throw new EPersistence("Exception Occurres Data Feed ");
        } catch (Exception e) {
            log.info(e.getMessage());
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }
    }

    public ArrayList<CCompRelationVO> getBPEventDetailsBySubTypeAndStatus(int eventStatusId,
                                                                          int masterFeedSubTypeId, int batchSize) throws EPersistence {
        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        ArrayList<CCompRelationVO> bpEventList = new ArrayList<CCompRelationVO>();
        try {
            stmt = conn.prepareCall("{call IKVF.PKG_PARTNER_MASTER_DATA.prc_getmaster_datafeed_details(:p_feed_status_type_id, :p_data_feed_sub_type_id, :p_batch_size, :p_master_feed_cur)}");
            stmt.setInt(CVisibilityConstants.IN_FEED_STATUS_TYPE_ID, eventStatusId);
            stmt.setInt(CVisibilityConstants.IN_DATA_FEED_SUB_TYPE_ID, masterFeedSubTypeId);
            stmt.setInt(CVisibilityConstants.IN_BATCH_SIZE, batchSize);
            stmt.registerOutParameter(CVisibilityConstants.OUT_MASTER_FEED_CUR, oracle.jdbc.driver.OracleTypes.CURSOR);

            stmt.execute();
            ResultSet bpEventData = (ResultSet) stmt.getObject(CVisibilityConstants.OUT_MASTER_FEED_CUR);
            if (null != bpEventData) {
                while (bpEventData.next()) {
                    CCompRelationVO bpEvent = new CCompRelationVO();
                    if (null != bpEventData.getBigDecimal(CVisibilityConstants.MASTER_RECORD_ID)) {
                        bpEvent.setPartnershipRecordId(bpEventData
                                .getBigDecimal(CVisibilityConstants.MASTER_RECORD_ID));
                    }
                    if (null != bpEventData.getBigDecimal(CVisibilityConstants.MASTER_FEED_EVENT_ID)) {
                        bpEvent.setMasterDataFeedId(bpEventData
                                .getBigDecimal(CVisibilityConstants.MASTER_FEED_EVENT_ID));
                    }
                    bpEventList.add(bpEvent);
                }
            }

        } catch (EPersistence e) {
            log.info(e.getMessage());
            throw new EPersistence("Exception Occurres Data Feed ");
        } catch (Exception e) {
            log.info(e.getMessage());
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }
        return bpEventList;
    }

    /**
     * Gets the geography event details by sub type and status.
     *
     * @param eventStatusId       the event status id
     * @param masterFeedSubTypeId the master feed sub type id
     * @param batchSize           the batch size
     * @return the geography event details by sub type and status
     * @throws EPersistence the e persistence
     */
    public ArrayList<CGeographyEventVO> getGeographyEventDetailsBySubTypeAndStatus(int eventStatusId,
                                                                                   int masterFeedSubTypeId, int batchSize) throws EPersistence {

        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();

        ArrayList<CGeographyEventVO> geographyEventList = new ArrayList<CGeographyEventVO>();
        try {
            stmt = conn.prepareCall(CVisibilityConstants.CALL_GET_FEED_DETAILS);
            stmt.setInt(CVisibilityConstants.IN_FEED_STATUS_TYPE_ID, eventStatusId);
            stmt.setInt(CVisibilityConstants.IN_DATA_FEED_SUB_TYPE_ID, masterFeedSubTypeId);
            stmt.setInt(CVisibilityConstants.IN_BATCH_SIZE, batchSize);
            stmt.registerOutParameter(CVisibilityConstants.OUT_MASTER_FEED_CUR, oracle.jdbc.driver.OracleTypes.CURSOR);

            stmt.execute();
            ResultSet geoGraphyEventData = (ResultSet) stmt.getObject(CVisibilityConstants.OUT_MASTER_FEED_CUR);
            if (null != geoGraphyEventData) {
                while (geoGraphyEventData.next()) {
                    CGeographyEventVO geographyEvent = new CGeographyEventVO();
                    if (null != geoGraphyEventData.getBigDecimal(CVisibilityConstants.MASTER_RECORD_ID)) {
                        geographyEvent.setGeographyRecordId(geoGraphyEventData
                                .getBigDecimal(CVisibilityConstants.MASTER_RECORD_ID));
                    }
                    if (null != geoGraphyEventData.getBigDecimal(CVisibilityConstants.MASTER_FEED_EVENT_ID)) {
                        geographyEvent.setMasterDataFeedId(geoGraphyEventData
                                .getBigDecimal(CVisibilityConstants.MASTER_FEED_EVENT_ID));
                    }
                    geographyEventList.add(geographyEvent);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage());
            EPersistence expnPersistence = new EPersistence();
            expnPersistence.setStackTrace(e.getStackTrace());
            throw expnPersistence;
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }
        return geographyEventList;
    }

    /**
     * Update geography event details by entity ids.
     *
     * @param entityIdList  the entity id list
     * @param eventStatusId the event status id
     * @return the array list
     * @throws EPersistence the EPersistence exception
     */
    public void updateGeographyEventDetailsByEntityIds(ArrayList<BigDecimal> entityIdList, int eventStatusId)
            throws EPersistence {
        CallableStatement stmt = null;
        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();
        try {
            stmt = conn.prepareCall(CVisibilityConstants.CALL_UPDATE_FEED_DETAILS);
            setUpdateMDFParameters(entityIdList, eventStatusId, stmt);
            stmt.execute();

        } catch (Exception e) {
            log.error(e.getMessage());
            EPersistence expnPersistence = new EPersistence();
            expnPersistence.setStackTrace(e.getStackTrace());
            throw expnPersistence;
        } finally {
            if (null != stmt) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                stmt = null;
            }
        }
    }

    /**
     * Sets the update mdf parameters.
     *
     * @param entityIdList  the entity id list
     * @param eventStatusId the event status id
     * @param stmt          the stmt
     */
    private void setUpdateMDFParameters(ArrayList<BigDecimal> entityIdList, int eventStatusId, CallableStatement stmt) throws Exception {

        stmt.setObject(CVisibilityConstants.IN_MASTER_FEED_ID_LIST,
                entityIdList.toArray());//jpv
        stmt.setInt(CVisibilityConstants.IN_MASTER_FEED_STATUS_TYPE_ID, eventStatusId);
    }

}