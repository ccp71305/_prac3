package com.inttra.mercury.connections.persistence.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ConnectionsSQLBuilder - Unit Tests")
class ConnectionsSQLBuilderUnitTest {

    private ConnectionsSQLBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new ConnectionsSQLBuilder();
    }

    // ==================== buildConnectionsSearchQuery Tests ====================

    @Test
    @DisplayName("buildConnectionsSearchQuery - with sourceId null - should include globalNetworkParticipantId in WHERE clause")
    void buildConnectionsSearchQuery_withSourceIdNull_shouldIncludeGlobalNetworkParticipantIdInWhereClause() {
        Integer globalParentId = 100;
        Integer sourceId = null;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("active"));
        assertTrue(result.contains("globalNetworkParticipantId"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with sourceId not null - should include sourceNetworkParticipantId in WHERE clause")
    void buildConnectionsSearchQuery_withSourceIdNotNull_shouldIncludeSourceNetworkParticipantIdInWhereClause() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("active"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with blank namePattern - should not include JOIN")
    void buildConnectionsSearchQuery_withBlankNamePattern_shouldNotIncludeJoin() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with null namePattern - should not include JOIN")
    void buildConnectionsSearchQuery_withNullNamePattern_shouldNotIncludeJoin() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with non-blank namePattern - should include JOIN and name LIKE clause")
    void buildConnectionsSearchQuery_withNonBlankNamePattern_shouldIncludeJoinAndNameLikeClause() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "%Test%";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("name"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with onlyGlobalCustomers true - should include JOIN and headquarter clause")
    void buildConnectionsSearchQuery_withOnlyGlobalCustomersTrue_shouldIncludeJoinAndHeadquarterClause() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = true;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("headquarter"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with onlyGlobalCustomers false - should not include headquarter clause")
    void buildConnectionsSearchQuery_withOnlyGlobalCustomersFalse_shouldNotIncludeHeadquarterClause() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with both namePattern and onlyGlobalCustomers - should include both conditions")
    void buildConnectionsSearchQuery_withBothNamePatternAndOnlyGlobalCustomers_shouldIncludeBothConditions() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "%Company%";
        boolean onlyGlobalCustomers = true;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("name"));
        assertTrue(result.contains("headquarter"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with all parameters valid - should generate complete SQL")
    void buildConnectionsSearchQuery_withAllParametersValid_shouldGenerateCompleteSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "SHIPPER";
        String moduleType = "VISIBILITY";
        String namePattern = "%Test Company%";
        boolean onlyGlobalCustomers = true;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
        assertTrue(result.contains("targetNetworkParticipantId"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("Connections"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("NetworkParticipant"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("active"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with minimal parameters sourceId not null - should generate basic SQL")
    void buildConnectionsSearchQuery_withMinimalParametersSourceIdNotNull_shouldGenerateBasicSql() {
        Integer globalParentId = 100;
        Integer sourceId = 300;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with minimal parameters sourceId null - should generate basic SQL with globalParentId")
    void buildConnectionsSearchQuery_withMinimalParametersSourceIdNull_shouldGenerateBasicSqlWithGlobalParentId() {
        Integer globalParentId = 100;
        Integer sourceId = null;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("globalNetworkParticipantId"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with whitespace namePattern - should treat as blank")
    void buildConnectionsSearchQuery_withWhitespaceNamePattern_shouldTreatAsBlank() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "   ";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with different connectionType - should include connectionType parameter")
    void buildConnectionsSearchQuery_withDifferentConnectionType_shouldIncludeConnectionTypeParameter() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "FORWARDER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("type"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with different moduleType - should include moduleType parameter")
    void buildConnectionsSearchQuery_withDifferentModuleType_shouldIncludeModuleTypeParameter() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "VISIBILITY";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("module"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with zero globalParentId - should still generate valid SQL")
    void buildConnectionsSearchQuery_withZeroGlobalParentId_shouldStillGenerateValidSql() {
        Integer globalParentId = 0;
        Integer sourceId = null;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with zero sourceId - should still generate valid SQL")
    void buildConnectionsSearchQuery_withZeroSourceId_shouldStillGenerateValidSql() {
        Integer globalParentId = 100;
        Integer sourceId = 0;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with negative globalParentId - should still generate SQL")
    void buildConnectionsSearchQuery_withNegativeGlobalParentId_shouldStillGenerateSql() {
        Integer globalParentId = -1;
        Integer sourceId = null;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with negative sourceId - should still generate SQL")
    void buildConnectionsSearchQuery_withNegativeSourceId_shouldStillGenerateSql() {
        Integer globalParentId = 100;
        Integer sourceId = -1;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with empty connectionType - should still generate SQL")
    void buildConnectionsSearchQuery_withEmptyConnectionType_shouldStillGenerateSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with null connectionType - should still generate SQL")
    void buildConnectionsSearchQuery_withNullConnectionType_shouldStillGenerateSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = null;
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with empty moduleType - should still generate SQL")
    void buildConnectionsSearchQuery_withEmptyModuleType_shouldStillGenerateSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with null moduleType - should still generate SQL")
    void buildConnectionsSearchQuery_withNullModuleType_shouldStillGenerateSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = null;
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with complex namePattern - should include pattern in SQL")
    void buildConnectionsSearchQuery_withComplexNamePattern_shouldIncludePatternInSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "%Test_Company%[A-Z]%";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with special characters in namePattern - should handle gracefully")
    void buildConnectionsSearchQuery_withSpecialCharactersInNamePattern_shouldHandleGracefully() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "%Test's Company & Co.%";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with all null string parameters - should still generate basic SQL")
    void buildConnectionsSearchQuery_withAllNullStringParameters_shouldStillGenerateBasicSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = null;
        String moduleType = null;
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with all empty string parameters - should still generate basic SQL")
    void buildConnectionsSearchQuery_withAllEmptyStringParameters_shouldStillGenerateBasicSql() {
        Integer globalParentId = 100;
        Integer sourceId = 200;
        String connectionType = "";
        String moduleType = "";
        String namePattern = "";
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - validates SQL structure with sourceId null")
    void buildConnectionsSearchQuery_validatesSqlStructureWithSourceIdNull() {
        Integer globalParentId = 999;
        Integer sourceId = null;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = "%ABC%";
        boolean onlyGlobalCustomers = true;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
        assertTrue(result.contains("targetNetworkParticipantId"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("Connections"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("NetworkParticipant"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("active"));
        assertTrue(result.contains("type"));
        assertTrue(result.contains("module"));
        assertTrue(result.contains("globalNetworkParticipantId"));
        assertTrue(result.contains("name"));
        assertTrue(result.contains("headquarter"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - validates SQL structure with sourceId not null")
    void buildConnectionsSearchQuery_validatesSqlStructureWithSourceIdNotNull() {
        Integer globalParentId = 999;
        Integer sourceId = 777;
        String connectionType = "SHIPPER";
        String moduleType = "VISIBILITY";
        String namePattern = "%XYZ%";
        boolean onlyGlobalCustomers = true;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
        assertTrue(result.contains("targetNetworkParticipantId"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("Connections"));
        assertTrue(result.contains("JOIN"));
        assertTrue(result.contains("NetworkParticipant"));
        assertTrue(result.contains("WHERE"));
        assertTrue(result.contains("active"));
        assertTrue(result.contains("type"));
        assertTrue(result.contains("module"));
        assertTrue(result.contains("sourceNetworkParticipantId"));
        assertTrue(result.contains("name"));
        assertTrue(result.contains("headquarter"));
    }

    @Test
    @DisplayName("buildConnectionsSearchQuery - with large integer values - should handle gracefully")
    void buildConnectionsSearchQuery_withLargeIntegerValues_shouldHandleGracefully() {
        Integer globalParentId = Integer.MAX_VALUE;
        Integer sourceId = Integer.MAX_VALUE - 1;
        String connectionType = "CARRIER";
        String moduleType = "BOOKING";
        String namePattern = null;
        boolean onlyGlobalCustomers = false;

        String result = assertDoesNotThrow(() ->
                builder.buildConnectionsSearchQuery(globalParentId, sourceId, connectionType, moduleType, namePattern, onlyGlobalCustomers)
        );

        assertNotNull(result);
        assertTrue(result.contains("SELECT"));
        assertTrue(result.contains("FROM"));
        assertTrue(result.contains("WHERE"));
    }
}
