package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartner;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlliancePartnerJsonTypeHandlerTest {

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private AlliancePartnerJsonTypeHandler handler;

    @BeforeEach
    void setUp() {
        handler = new AlliancePartnerJsonTypeHandler();
    }

    @Test
    void setNonNullParameter_serialisesPartnerAsJson() throws SQLException {
        AlliancePartner partner = new AlliancePartner();
        partner.setId(7);
        partner.setAlliancePartnerType("Reseller");
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setInttraCompanyId(123);
        partner.setNetworkParticipant(networkParticipant);

        handler.setNonNullParameter(preparedStatement, 1, partner, null);

        org.mockito.ArgumentCaptor<String> captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(preparedStatement).setString(eq(1), captor.capture());
        String json = captor.getValue();
        assertNotNull(json);
        org.junit.jupiter.api.Assertions.assertTrue(json.contains("\"id\":7"));
        org.junit.jupiter.api.Assertions.assertTrue(json.contains("Reseller"));
    }

    @Test
    void setNonNullParameter_wrapsSerialisationFailure() throws SQLException {
        doThrow(new SQLException("boom")).when(preparedStatement).setString(anyInt(), anyString());

        AlliancePartner partner = new AlliancePartner();
        SQLException ex = assertThrows(SQLException.class,
                () -> handler.setNonNullParameter(preparedStatement, 1, partner, null));
        org.junit.jupiter.api.Assertions.assertNotNull(ex);
    }

    @Test
    void getNullableResult_byColumnName_returnsDeserialisedPartner() throws SQLException {
        when(resultSet.getString("alliancePartner")).thenReturn("{\"id\":42,\"alliancePartnerType\":\"Intermediary\"}");

        AlliancePartner partner = handler.getNullableResult(resultSet, "alliancePartner");

        assertNotNull(partner);
        assertEquals(42, partner.getId());
        assertEquals("Intermediary", partner.getAlliancePartnerType());
    }

    @Test
    void getNullableResult_byColumnIndex_returnsDeserialisedPartner() throws SQLException {
        when(resultSet.getString(2)).thenReturn("{\"id\":99}");

        AlliancePartner partner = handler.getNullableResult(resultSet, 2);

        assertNotNull(partner);
        assertEquals(99, partner.getId());
    }

    @Test
    void getNullableResult_returnsNullForBlankJson() throws SQLException {
        when(resultSet.getString("c")).thenReturn(null);
        assertNull(handler.getNullableResult(resultSet, "c"));

        when(resultSet.getString(1)).thenReturn("");
        assertNull(handler.getNullableResult(resultSet, 1));
    }

    @Test
    void getNullableResult_throwsOnInvalidJson() throws SQLException {
        when(resultSet.getString("bad")).thenReturn("{not-json");
        assertThrows(SQLException.class, () -> handler.getNullableResult(resultSet, "bad"));
    }
}
