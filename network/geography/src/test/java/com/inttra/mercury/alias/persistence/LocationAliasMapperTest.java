package com.inttra.mercury.alias.persistence;

import com.inttra.mercury.alias.model.LocationAlias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.base.GeographyIntegrationTestBase;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class LocationAliasMapperTest extends GeographyIntegrationTestBase {

    @BeforeClass
    public static void setUp() throws Exception {
        LocationAliasMapper aliasMapper = getInstance(LocationAliasMapper.class);
        LocationAlias alias1 = new LocationAlias(OwnerEntityType.PARTICIPANT, 123, 344, "INACTIVE_ALIAS", true, false,
                false, "Kochi, India");
        LocationAlias alias2 = new LocationAlias(OwnerEntityType.PARTICIPANT, 123, 345, "ACTIVE_ALIAS", true, true,
                false, "Kochi, India");
        aliasMapper.create(alias1);
        aliasMapper.create(alias2);
    }

    @Test
    public void testActiveAliasRetrival() {
        LocationAliasReadOnlyMapper mapper = getInstance(LocationAliasReadOnlyMapper.class);
        LocationAlias alias = mapper.findByReferencedId(OwnerEntityType.PARTICIPANT, 123, 345);
        assertNotNull(alias);
        assertEquals("ACTIVE_ALIAS", alias.getAlias());
        assertTrue(alias.isActive());

        alias = mapper.findByReferencedId(OwnerEntityType.PARTICIPANT, 123, 344);
        assertNull(alias);
    }
}
