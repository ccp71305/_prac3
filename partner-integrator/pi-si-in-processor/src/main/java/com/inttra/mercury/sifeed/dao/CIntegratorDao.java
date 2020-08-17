package com.inttra.mercury.sifeed.dao;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIFeedHelper;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.sql.CallableStatement;
import java.sql.Connection;

/**
 * The Class CIntegratorDao.
 */
@Slf4j
public class CIntegratorDao {
    private final DBI jdbi;

    @Inject
    public CIntegratorDao(DBI jdbi) {
        this.jdbi = jdbi;
    }

    /**
     * Method to get SI details by passing transaction id.
     *
     * @param csiBuilderVO the csi builder vo
     * @return the sI details
     */
    public void getSIDetails(CSIBuilderVO csiBuilderVO) throws EDataSupplementationException {
        Handle handle = jdbi.open();
        CallableStatement call=null;
        Connection conn=null;

        try{
            conn = handle.getConnection();
            call = conn.prepareCall("{call IKVF.PKG_GET_SI_DETAILS.PRC_GET_SI_DATA_FEED_DETAILS (:p_si_id, :p_si_acceskey, :p_si_reefer_ind, :p_si_details, :p_si_location, :p_si_payterm_dtls, :p_si_es_comp_id, :p_si_packag_dtls, :p_si_container_location, :p_si_vessel_details, :p_si_clause, :p_si_report_details ) }");
            setSIParameters(csiBuilderVO.getSid(), call);
            call.execute();
            CSIFeedHelper.getInstance().setCSIBuilderObject(call, csiBuilderVO);
        } catch (Exception e) {
            log.error("Error in getSIDetails -", e);
            throw new EDataSupplementationException("data fecthing failed for transaction Id: " + csiBuilderVO.getSid());
        } finally {
            close(handle, conn, call);
        }
    }

    /**
     * Method to set parameters to Callable statement.
     *
     * @param transactionId the transaction id
     * @param stmt          the stmt
     */
    private void setSIParameters(String transactionId, CallableStatement stmt) throws Exception {

        stmt.setLong(1, Long.parseLong(transactionId));
        stmt.registerOutParameter(2, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(4, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(5, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(6, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(7, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(8, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(9, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(10, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(11, oracle.jdbc.driver.OracleTypes.CURSOR);
        stmt.registerOutParameter(12, oracle.jdbc.driver.OracleTypes.CURSOR);
    }

    /**
     * method to fetch package description by passing transaction Id
     */
    public CSIPackageDescVO getPackageTypeDescription(String sid, String code) throws EDataSupplementationException {
        CSIPackageDescVO csiPackageDescVO = null;
        Handle handle = jdbi.open();
        CallableStatement call=null;
        Connection conn=null;

        try {
            conn = handle.getConnection();
            call = conn.prepareCall("{call IKVF.PKG_GET_SI_DETAILS.PRC_GET_SI_PKG_TYP_DETAILS (:p_si_id, :p_edi_ansi, :p_cur_si_pkg_typ_dtls) }");
            setPkgParameters(sid, code, call);
            call.execute();
            csiPackageDescVO = CSIFeedHelper.getInstance().getPackageDescription(call);
        } catch (Exception e) {
            log.error("Error in getPackageTypeDescription -",e);
            throw new EDataSupplementationException("data fetching failed for transaction Id: " + sid);
        } finally {
            close(handle, conn, call);
        }

        return csiPackageDescVO;
    }

    private void setPkgParameters(String sid, String code, CallableStatement stmt) throws Exception {
        stmt.setLong(1, Long.parseLong(sid));
        stmt.setString(2, code);
        stmt.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
    }

    private void close(Handle handle, Connection conn, CallableStatement stmt){
        try {
            if (stmt != null)
                stmt.close();
        } catch(Exception ex) {}

        try {
            if (conn != null)
                conn.close();
        } catch(Exception ex) {}

        try {
            if (handle != null)
                handle.close();
        } catch(Exception ex) {}
    }
}