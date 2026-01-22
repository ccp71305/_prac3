package com.inttra.mercury.sifeed.alias;

import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CAliasDaoTest {

    private static final String TEST_ALIAS = "testAlias";
    private static final int OWNER_ENTITY_ID = 123;
    private static final int EXPECTED_ENTITY_ID = 456;
    private static final int DELETED_FLAG = 0;

    @Mock
    private Jdbi jdbi;

    @Mock
    private Handle handle;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private CAliasDao aliasDao;

    @Before
    public void setUp() {
        aliasDao = new CAliasDao(jdbi);
    }

    @Test
    public void testGetEntityIdByAlias_Success() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Arrays.asList(NAliasType.Company, NAliasType.Geography);
        NEntityType entityType = NEntityType.Organization;

        setupSuccessfulQueryExecution(EXPECTED_ENTITY_ID);

        // When
        int result = aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType);

        // Then
        assertThat(result).isEqualTo(EXPECTED_ENTITY_ID);
        verify(preparedStatement).setString(eq(1), eq("TESTALIAS"));
        verify(preparedStatement).setInt(eq(2), eq(OWNER_ENTITY_ID));
        verify(preparedStatement).setInt(eq(3), eq(entityType.getCode()));
        verify(preparedStatement).setInt(eq(4), eq(DELETED_FLAG));
        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_WithNullAlias() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;
        int expectedEntityId = 789;

        setupSuccessfulQueryExecution(expectedEntityId);

        // When
        int result = aliasDao.getEntityIdByAlias(null, aliasTypes, OWNER_ENTITY_ID, entityType);

        // Then
        assertThat(result).isEqualTo(expectedEntityId);
        verify(preparedStatement).setString(eq(1), eq(null));
        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_MultipleAliasTypes() throws Exception {
        // Given
        String alias = "multiAlias";
        List<NAliasType> aliasTypes = Arrays.asList(
                NAliasType.Company, 
                NAliasType.Geography, 
                NAliasType.CompanyUIAlias
        );
        int ownerEntityId = 999;
        NEntityType entityType = NEntityType.Carrier;
        int expectedEntityId = 111;

        setupSuccessfulQueryExecution(expectedEntityId);

        // When
        int result = aliasDao.getEntityIdByAlias(alias, aliasTypes, ownerEntityId, entityType);

        // Then
        assertThat(result).isEqualTo(expectedEntityId);
        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_NoDataFound() throws Exception {
        // Given
        String alias = "nonExistent";
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(alias, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(EAliasNoDataFound.class)
            .hasMessageContaining("Entity Id not found")
            .hasMessageContaining("alias:" + alias)
            .hasMessageContaining("ownerEntityId:" + OWNER_ENTITY_ID);

        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_NullResultSet() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenReturn(null);

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(EAliasNoDataFound.class)
            .hasMessageContaining("Entity Id not found");

        verify(preparedStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    public void testGetEntityIdByAlias_SqlException() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(RuntimeException.class)
            .hasCauseInstanceOf(SQLException.class);

        verify(connection).close();
        verify(handle).close();
    }

    @Test
    public void testGetEntityIdByAlias_QueryExecutionException() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenThrow(new SQLException("Query execution failed"));

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(RuntimeException.class)
            .hasCauseInstanceOf(SQLException.class);

        verify(preparedStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    public void testGetEntityIdByAlias_ResultSetExceptionOnNext() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenThrow(new SQLException("ResultSet error"));

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(RuntimeException.class)
            .hasCauseInstanceOf(SQLException.class);

        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_ResourceCleanupWithExceptions() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenThrow(new SQLException("Query failed"));
        
        // Make resource cleanup throw exceptions (should be suppressed by finally block)
        doThrow(new SQLException("Close failed")).when(resultSet).close();
        doThrow(new SQLException("Close failed")).when(preparedStatement).close();
        doThrow(new SQLException("Close failed")).when(connection).close();
        doThrow(new RuntimeException("Close failed")).when(handle).close();

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(RuntimeException.class);

        // Verify all resources attempted to close despite exceptions
        verifyResourcesClosed();
    }

    @Test
    public void testGetEntityIdByAlias_LowercaseAlias() throws Exception {
        // Given
        String alias = "lowercasealias";
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Geography);
        int ownerEntityId = 555;
        NEntityType entityType = NEntityType.User;
        int expectedEntityId = 777;

        setupSuccessfulQueryExecution(expectedEntityId);

        // When
        int result = aliasDao.getEntityIdByAlias(alias, aliasTypes, ownerEntityId, entityType);

        // Then
        assertThat(result).isEqualTo(expectedEntityId);
        verify(preparedStatement).setString(eq(1), eq("LOWERCASEALIAS"));
    }

    @Test
    public void testGetEntityIdByAlias_MixedCaseAlias() throws Exception {
        // Given
        String alias = "MiXeDcAsE";
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        int ownerEntityId = 888;
        NEntityType entityType = NEntityType.Geography;
        int expectedEntityId = 999;

        setupSuccessfulQueryExecution(expectedEntityId);

        // When
        int result = aliasDao.getEntityIdByAlias(alias, aliasTypes, ownerEntityId, entityType);

        // Then
        assertThat(result).isEqualTo(expectedEntityId);
        verify(preparedStatement).setString(eq(1), eq("MIXEDCASE"));
    }

    @Test
    public void testGetEntityIdByAlias_ConnectionException() throws Exception {
        // Given
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.Company);
        NEntityType entityType = NEntityType.Organization;

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenThrow(new RuntimeException("Connection error"));

        // When/Then
        assertThatThrownBy(() -> 
            aliasDao.getEntityIdByAlias(TEST_ALIAS, aliasTypes, OWNER_ENTITY_ID, entityType))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Connection error");

        verify(handle).close();
    }

    @Test
    public void testGetEntityIdByAlias_SingleAliasType() throws Exception {
        // Given
        String alias = "singleType";
        List<NAliasType> aliasTypes = Collections.singletonList(NAliasType.ChargeCodeAlias);
        int ownerEntityId = 321;
        NEntityType entityType = NEntityType.Charge;
        int expectedEntityId = 654;

        setupSuccessfulQueryExecution(expectedEntityId);

        // When
        int result = aliasDao.getEntityIdByAlias(alias, aliasTypes, ownerEntityId, entityType);

        // Then
        assertThat(result).isEqualTo(expectedEntityId);
        verify(connection).prepareStatement(anyString());
        verifyResourcesClosed();
    }

    // Helper methods to reduce code duplication and improve maintainability
    private void setupDatabaseConnection() throws SQLException {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    }

    private void setupSuccessfulQueryExecution(int entityId) throws SQLException {
        setupDatabaseConnection();
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("ENTITY_ID")).thenReturn(entityId);
    }

    private void verifyResourcesClosed() throws SQLException {
        verify(resultSet).close();
        verify(preparedStatement).close();
        verify(connection).close();
        verify(handle).close();
    }
}