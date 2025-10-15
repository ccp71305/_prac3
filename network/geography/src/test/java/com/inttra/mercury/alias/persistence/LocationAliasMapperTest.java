package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.persistence.LocationAliasMapper;
import com.inttra.mercury.alias.persistence.LocationAliasReadOnlyMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class LocationAliasMapperTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(LocationAliasMapper.class, LocationAliasReadOnlyMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY);

    private static LocationAliasReadOnlyMapper mapper;

    @BeforeClass
    public static void setUp() throws Exception {
        mapper = databaseRule.getInstance(LocationAliasReadOnlyMapper.class);
        TestDataMapper testDataMapper = databaseRule.getInstance(TestDataMapper.class);
        LocationAlias alias1 = new LocationAlias(OwnerEntityType.PARTICIPANT, 123, 344, "INACTIVE_ALIAS", true, false,
                false, "Kochi, India");
        LocationAlias alias2 = new LocationAlias(OwnerEntityType.PARTICIPANT, 123, 345, "ACTIVE_ALIAS", true, true,
                false, "Kochi, India");
        testDataMapper.setupAlias(alias1);
        testDataMapper.setupAlias(alias2);
    }

    @Test
    public void testActiveAliasRetrival() {
        LocationAlias alias = mapper.findByReferencedId(OwnerEntityType.PARTICIPANT, 123, 345);
        assertNotNull(alias);
        assertEquals("ACTIVE_ALIAS", alias.getAlias());
        assertTrue(alias.isActive());

        alias = mapper.findByReferencedId(OwnerEntityType.PARTICIPANT, 123, 344);
        assertNull(alias);
    }

    private interface TestDataMapper {
        @Insert({
                "INSERT INTO LocationAlias (id, ownerType, ownerId, alias, refId, prime, active, lastModifiedDate, lastModifiedBy, defaultLocation, locationName) ",
                "VALUES (#{alias.id}, #{alias.ownerType}, #{alias.ownerId}, #{alias.alias}, #{alias.refId}, #{alias.prime}, #{alias.active}, NOW(), #{alias.lastModifiedBy}, #{alias.defaultLocation}, #{alias.locationName})" })
        void setupAlias(@Param("alias") LocationAlias alias);
    }
}
