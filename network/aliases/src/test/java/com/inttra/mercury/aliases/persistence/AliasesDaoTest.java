package com.inttra.mercury.aliases.persistence;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class AliasesDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(AliasesMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.ALIASES
    );

    private static AliasesMapper persistenceLayer;
    private static TestDataMapper testDataMapper;

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(AliasesMapper.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);
    }

    @After
    public void tearDown() {
        testDataMapper.purge();
    }

    @Test
    public void shouldFindAlias() {
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", 1);
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 3, "test alias", 1);

        Alias alias = persistenceLayer.getAlias(OwnerEntityType.PARTICIPANT, 1, "test alias", ReferencedEntityType.LOCATION);
        assertThat(alias).isNotNull();
        assertThat(alias.getId()).isGreaterThan(0);
        assertThat(alias.getOwnerType()).isEqualTo(OwnerEntityType.PARTICIPANT);
        assertThat(alias.getOwnerId()).isEqualTo(1);
        assertThat(alias.getRefType()).isEqualTo(ReferencedEntityType.LOCATION);
        assertThat(alias.getRefId()).isEqualTo(3);
        assertThat(alias.isPrime()).isTrue();
        assertThat(alias.isActive()).isTrue();
    }

    @Test
    public void shouldReturnNullIfAliasNotFound() {
        Alias alias = persistenceLayer.getAlias(OwnerEntityType.PARTICIPANT, 1, "unknown alias", ReferencedEntityType.LOCATION);
        assertThat(alias).isNull();
    }

    @Test
    public void shouldSearchAliasesBetweenEntities() {
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", 0);
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "another alias", 1);

        Alias alias = persistenceLayer.queryPrimaryAliasBetween(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(alias).isNotNull();
        assertThat(alias.isPrime()).isTrue();
    }

    @Test
    public void shouldReturnNullIfNoAliasesBetweenFound() {
        Alias aliases = persistenceLayer.queryPrimaryAliasBetween(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(aliases).isNull();
    }


    interface TestDataMapper {
        @Insert({"INSERT INTO Alias (alias, ownerId, ownerType, refId, refType, prime, lastModifiedDate, lastModifiedBy)",
                "VALUES (#{alias}, #{ownerId}, #{ownerType}, #{refId}, #{refType}, #{prime}, '2017-08-01 14:15:19', 'Admin')"})
        void insert(@Param("ownerType") OwnerEntityType ownerType,
                    @Param("ownerId") int ownerId,
                    @Param("refType") ReferencedEntityType refType,
                    @Param("refId") int refId,
                    @Param("alias") String alias,
                    @Param("prime") int prime);

        @Delete("DELETE FROM Alias")
        void purge();
    }
}
