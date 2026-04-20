package com.inttra.mercury.commercialentity.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.commercialentity.model.CommercialEntity;
import com.inttra.mercury.commercialentity.persistance.CommercialEntityJsonTypeHandler;

@ExtendWith(MockitoExtension.class)
class CommercialEntityJsonTypeHandlerCoverageTest {

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @Mock
    private CallableStatement callableStatement;

    private CommercialEntityJsonTypeHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CommercialEntityJsonTypeHandler();
    }

    @Test
    void setNonNullParameter_serialisesEntityToJson() throws Exception {
        CommercialEntity entity = new CommercialEntity();
        entity.setId(10);
        entity.setCompanyLegalName("ACME");

        handler.setNonNullParameter(preparedStatement, 1, entity, null);

        verify(preparedStatement).setString(org.mockito.ArgumentMatchers.eq(1),
            argThat(json -> json.contains("\"id\":10")
                && json.contains("\"companyLegalName\":\"ACME\"")));
    }

    @Test
    void setNonNullParameter_wrapsExceptionAsSQLException() throws Exception {
        CommercialEntity entity = new CommercialEntity();
        doThrow(new SQLException("db write failed")).when(preparedStatement).setString(org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyString());

        SQLException ex = assertThrows(SQLException.class,
                () -> handler.setNonNullParameter(preparedStatement, 1, entity, null));

        assertEquals("Error serialising CommercialEntity to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
    }

    @Test
    void getNullableResult_byColumnName_returnsEntityForValidJson() throws Exception {
        when(resultSet.getString("commercialEntityJson"))
                .thenReturn("{\"id\":5,\"companyLegalName\":\"Beta\"}");

        CommercialEntity result = handler.getNullableResult(resultSet, "commercialEntityJson");

        assertNotNull(result);
        assertEquals(5, result.getId());
        assertEquals("Beta", result.getCompanyLegalName());
    }

    @Test
    void getNullableResult_byColumnName_returnsNullForNullAndEmptyJson() throws Exception {
        when(resultSet.getString("commercialEntityJson")).thenReturn(null, "");

        CommercialEntity first = handler.getNullableResult(resultSet, "commercialEntityJson");
        CommercialEntity second = handler.getNullableResult(resultSet, "commercialEntityJson");

        assertNull(first);
        assertNull(second);
    }

    @Test
    void getNullableResult_byColumnIndex_returnsEntityForValidJson() throws Exception {
        when(resultSet.getString(2)).thenReturn("{\"id\":7,\"companyLegalName\":\"Gamma\"}");

        CommercialEntity result = handler.getNullableResult(resultSet, 2);

        assertNotNull(result);
        assertEquals(7, result.getId());
        assertEquals("Gamma", result.getCompanyLegalName());
    }

    @Test
    void getNullableResult_byCallableStatement_returnsEntityForValidJson() throws Exception {
        when(callableStatement.getString(3)).thenReturn("{\"id\":9,\"companyLegalName\":\"Delta\"}");

        CommercialEntity result = handler.getNullableResult(callableStatement, 3);

        assertNotNull(result);
        assertEquals(9, result.getId());
        assertEquals("Delta", result.getCompanyLegalName());
    }

    @Test
    void getNullableResult_throwsSQLExceptionForInvalidJson() throws Exception {
        when(resultSet.getString(2)).thenReturn("{invalid-json}");

        SQLException ex = assertThrows(SQLException.class,
                () -> handler.getNullableResult(resultSet, 2));

        assertEquals("Error deserialising CommercialEntity from JSON", ex.getMessage());
        assertTrue(ex.getCause() != null);
    }
}
