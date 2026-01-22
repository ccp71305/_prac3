package com.inttra.mercury.sifeed.dao;

import com.inttra.mercury.common.exception.EDataSupplementationException;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIFeedHelper;
import com.inttra.mercury.sifeed.util.CSIPackageDescVO;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CIntegratorDaoTest {

    private static final String TRANSACTION_ID = "12345";
    private static final String PACKAGE_CODE = "PKG001";
    private static final String STORED_PROC_SI_DETAILS = 
        "{call IKVF.PKG_GET_SI_DETAILS.PRC_GET_SI_DATA_FEED_DETAILS (:p_si_id, :p_si_acceskey, :p_si_reefer_ind, :p_si_details, :p_si_location, :p_si_payterm_dtls, :p_si_es_comp_id, :p_si_packag_dtls, :p_si_container_location, :p_si_vessel_details, :p_si_clause, :p_si_report_details ) }";
    private static final String STORED_PROC_PKG_TYPE = 
        "{call IKVF.PKG_GET_SI_DETAILS.PRC_GET_SI_PKG_TYP_DETAILS (:p_si_id, :p_edi_ansi, :p_cur_si_pkg_typ_dtls) }";

    @Mock
    private Jdbi jdbi;

    @Mock
    private Handle handle;

    @Mock
    private Connection connection;

    @Mock
    private CallableStatement callableStatement;

    @Mock
    private CSIBuilderVO csiBuilderVO;

    @Mock
    private CSIFeedHelper csiFeedHelper;

    @Mock
    private CSIPackageDescVO csiPackageDescVO;

    private CIntegratorDao integratorDao;

    @Before
    public void setUp() {
        integratorDao = new CIntegratorDao(jdbi);
    }

    @Test
    public void testGetSIDetails_Success() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);
        when(callableStatement.execute()).thenReturn(true);

        try (MockedStatic<CSIFeedHelper> mockedStatic = mockStatic(CSIFeedHelper.class)) {
            mockedStatic.when(CSIFeedHelper::getInstance).thenReturn(csiFeedHelper);
            doNothing().when(csiFeedHelper).setCSIBuilderObject(any(CallableStatement.class), any(CSIBuilderVO.class));

            // When
            integratorDao.getSIDetails(csiBuilderVO);

            // Then
            verify(callableStatement).setLong(eq(1), eq(12345L));
            verifySIParametersRegistered();
            verify(callableStatement).execute();
            verify(csiFeedHelper).setCSIBuilderObject(callableStatement, csiBuilderVO);
            verifyResourcesClosed();
        }
    }

    @Test
    public void testGetSIDetails_ConnectionException() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenThrow(new RuntimeException("Connection failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fecthing failed for transaction Id: " + TRANSACTION_ID);

        verify(handle).close();
    }

    @Test
    public void testGetSIDetails_PrepareCallException() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(STORED_PROC_SI_DETAILS))
            .thenThrow(new SQLException("PrepareCall failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fecthing failed for transaction Id: " + TRANSACTION_ID);

        verify(connection).close();
        verify(handle).close();
    }

    @Test
    public void testGetSIDetails_SetParametersException() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);
        doThrow(new SQLException("Parameter setting failed"))
            .when(callableStatement).setLong(eq(1), eq(12345L));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fecthing failed for transaction Id: " + TRANSACTION_ID);

        verifyResourcesClosed();
    }

    @Test
    public void testGetSIDetails_ExecuteException() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);
        when(callableStatement.execute()).thenThrow(new SQLException("Execute failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fecthing failed for transaction Id: " + TRANSACTION_ID);

        verifyResourcesClosed();
    }

    @Test
    public void testGetSIDetails_HelperException() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);
        when(callableStatement.execute()).thenReturn(true);

        try (MockedStatic<CSIFeedHelper> mockedStatic = mockStatic(CSIFeedHelper.class)) {
            mockedStatic.when(CSIFeedHelper::getInstance).thenReturn(csiFeedHelper);
            doThrow(new RuntimeException("Helper processing failed"))
                .when(csiFeedHelper).setCSIBuilderObject(any(CallableStatement.class), any(CSIBuilderVO.class));

            // When/Then
            assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
                .isInstanceOf(EDataSupplementationException.class)
                .hasMessageContaining("data fecthing failed for transaction Id: " + TRANSACTION_ID);

            verifyResourcesClosed();
        }
    }

    @Test
    public void testGetSIDetails_ResourceCleanupWithExceptions() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn(TRANSACTION_ID);
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);
        when(callableStatement.execute()).thenThrow(new SQLException("Execute failed"));
        
        // Make resource cleanup throw exceptions (should be suppressed)
        doThrow(new SQLException("Close failed")).when(callableStatement).close();
        doThrow(new SQLException("Close failed")).when(connection).close();
        doThrow(new RuntimeException("Close failed")).when(handle).close();

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class);

        // Verify all resources attempted to close despite exceptions
        verifyResourcesClosed();
    }

    @Test
    public void testGetPackageTypeDescription_Success() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        when(callableStatement.execute()).thenReturn(true);

        try (MockedStatic<CSIFeedHelper> mockedStatic = mockStatic(CSIFeedHelper.class)) {
            mockedStatic.when(CSIFeedHelper::getInstance).thenReturn(csiFeedHelper);
            when(csiFeedHelper.getPackageDescription(any(CallableStatement.class)))
                .thenReturn(csiPackageDescVO);

            // When
            CSIPackageDescVO result = integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(csiPackageDescVO);
            verify(callableStatement).setLong(eq(1), eq(12345L));
            verify(callableStatement).setString(eq(2), eq(PACKAGE_CODE));
            verify(callableStatement).registerOutParameter(eq(3), eq(oracle.jdbc.OracleTypes.CURSOR));
            verify(callableStatement).execute();
            verify(csiFeedHelper).getPackageDescription(callableStatement);
            verifyResourcesClosed();
        }
    }

    @Test
    public void testGetPackageTypeDescription_ConnectionException() throws Exception {
        // Given
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenThrow(new RuntimeException("Connection failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fetching failed for transaction Id: " + TRANSACTION_ID);

        verify(handle).close();
    }

    @Test
    public void testGetPackageTypeDescription_PrepareCallException() throws Exception {
        // Given
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(STORED_PROC_PKG_TYPE))
            .thenThrow(new SQLException("PrepareCall failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fetching failed for transaction Id: " + TRANSACTION_ID);

        verify(connection).close();
        verify(handle).close();
    }

    @Test
    public void testGetPackageTypeDescription_SetParametersException() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        doThrow(new SQLException("Parameter setting failed"))
            .when(callableStatement).setLong(eq(1), eq(12345L));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fetching failed for transaction Id: " + TRANSACTION_ID);

        verifyResourcesClosed();
    }

    @Test
    public void testGetPackageTypeDescription_ExecuteException() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        when(callableStatement.execute()).thenThrow(new SQLException("Execute failed"));

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fetching failed for transaction Id: " + TRANSACTION_ID);

        verifyResourcesClosed();
    }

    @Test
    public void testGetPackageTypeDescription_HelperException() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        when(callableStatement.execute()).thenReturn(true);

        try (MockedStatic<CSIFeedHelper> mockedStatic = mockStatic(CSIFeedHelper.class)) {
            mockedStatic.when(CSIFeedHelper::getInstance).thenReturn(csiFeedHelper);
            when(csiFeedHelper.getPackageDescription(any(CallableStatement.class)))
                .thenThrow(new RuntimeException("Helper processing failed"));

            // When/Then
            assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
                .isInstanceOf(EDataSupplementationException.class)
                .hasMessageContaining("data fetching failed for transaction Id: " + TRANSACTION_ID);

            verifyResourcesClosed();
        }
    }

    @Test
    public void testGetPackageTypeDescription_ResourceCleanupWithExceptions() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        when(callableStatement.execute()).thenThrow(new SQLException("Execute failed"));
        
        // Make resource cleanup throw exceptions (should be suppressed)
        doThrow(new SQLException("Close failed")).when(callableStatement).close();
        doThrow(new SQLException("Close failed")).when(connection).close();
        doThrow(new RuntimeException("Close failed")).when(handle).close();

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class);

        // Verify all resources attempted to close despite exceptions
        verifyResourcesClosed();
    }

    @Test
    public void testGetPackageTypeDescription_ReturnsNullWhenHelperReturnsNull() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);
        when(callableStatement.execute()).thenReturn(true);

        try (MockedStatic<CSIFeedHelper> mockedStatic = mockStatic(CSIFeedHelper.class)) {
            mockedStatic.when(CSIFeedHelper::getInstance).thenReturn(csiFeedHelper);
            when(csiFeedHelper.getPackageDescription(any(CallableStatement.class))).thenReturn(null);

            // When
            CSIPackageDescVO result = integratorDao.getPackageTypeDescription(TRANSACTION_ID, PACKAGE_CODE);

            // Then
            assertThat(result).isNull();
            verifyResourcesClosed();
        }
    }

    @Test
    public void testGetSIDetails_InvalidTransactionId() throws Exception {
        // Given
        when(csiBuilderVO.getSid()).thenReturn("invalid");
        setupSuccessfulDatabaseConnection(STORED_PROC_SI_DETAILS);

        // When/Then
        assertThatThrownBy(() -> integratorDao.getSIDetails(csiBuilderVO))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fecthing failed for transaction Id: invalid");

        verifyResourcesClosed();
    }

    @Test
    public void testGetPackageTypeDescription_InvalidTransactionId() throws Exception {
        // Given
        setupSuccessfulDatabaseConnection(STORED_PROC_PKG_TYPE);

        // When/Then
        assertThatThrownBy(() -> integratorDao.getPackageTypeDescription("invalid", PACKAGE_CODE))
            .isInstanceOf(EDataSupplementationException.class)
            .hasMessageContaining("data fetching failed for transaction Id: invalid");

        verifyResourcesClosed();
    }

    // Helper methods to reduce code duplication and improve maintainability
    private void setupSuccessfulDatabaseConnection(String storedProcedure) throws SQLException {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(storedProcedure)).thenReturn(callableStatement);
    }

    private void verifySIParametersRegistered() throws SQLException {
        verify(callableStatement).registerOutParameter(eq(2), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(3), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(4), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(5), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(6), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(7), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(8), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(9), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(10), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(11), eq(oracle.jdbc.OracleTypes.CURSOR));
        verify(callableStatement).registerOutParameter(eq(12), eq(oracle.jdbc.OracleTypes.CURSOR));
    }

    private void verifyResourcesClosed() throws SQLException {
        verify(callableStatement).close();
        verify(connection).close();
        verify(handle).close();
    }
}
