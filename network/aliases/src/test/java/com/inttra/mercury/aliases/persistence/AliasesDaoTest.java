package com.inttra.mercury.aliases.persistence;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class AliasesDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(AliasesMapper.class, TestDataMapper.class),
            Collections.emptyList()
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
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias");

        Alias alias = persistenceLayer.getAlias(OwnerEntityType.PARTICIPANT, 1, "test alias");
        assertThat(alias).isNotNull();
        assertThat(alias.getOwnerType()).isEqualTo(OwnerEntityType.PARTICIPANT);
        assertThat(alias.getOwnerId()).isEqualTo(1);
        assertThat(alias.getRefType()).isEqualTo(ReferencedEntityType.LOCATION);
        assertThat(alias.getRefId()).isEqualTo(3);
        assertThat(alias.isPrimary()).isTrue();
        assertThat(alias.isActive()).isTrue();
    }

    @Test
    public void shouldReturnNullIfNotFound() {
        Alias alias = persistenceLayer.getAlias(OwnerEntityType.PARTICIPANT, 1, "unknown alias");
        assertThat(alias).isNull();
    }

    @Test
    public void shouldSearchAliases() {
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias");
        testDataMapper.insert(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "another alias");

        List<Alias> aliases = persistenceLayer.queryAliases(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(aliases).isNotNull();
        assertThat(aliases).hasSize(2);
    }

    @Test
    public void shouldReturnEmptyListWhenNotFound() {
        List<Alias> aliases = persistenceLayer.queryAliases(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(aliases).isNotNull();
        assertThat(aliases).isEmpty();
    }


    interface TestDataMapper {
        @Insert({"INSERT INTO aliases (alias, ownerId, ownerType, refId, refType, `primary`, createdDate, createdBy, lastModifiedDate, lastModifiedBy)",
                "VALUES (#{alias}, #{ownerId}, #{ownerType}, #{refId}, #{refType}, 1, '2017-08-01 14:15:14', 'Admin', '2017-08-01 14:15:19', 'Admin')"})
        void insert(@Param("ownerType") OwnerEntityType ownerType,
                    @Param("ownerId") int ownerId,
                    @Param("refType") ReferencedEntityType refType,
                    @Param("refId") int refId,
                    @Param("alias") String alias);

        @Delete("DELETE FROM aliases")
        void purge();
    }
}
