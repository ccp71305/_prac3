package com.inttra.mercury.aliases.persistence;

import com.inttra.mercury.aliases.model.Alias;
import com.inttra.mercury.aliases.model.OwnerEntityType;
import com.inttra.mercury.aliases.model.ReferencedEntityType;
import com.inttra.mercury.aliases.persistence.mapper.AliasesMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.ibatis.annotations.Delete;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class AliasesDaoTest {

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(AliasesMapper.class, TestDataMapper.class),
            Collections.emptyList(),
            ServiceName.ALIASES
    );

    private static AliasesDao aliasesDao;
    private static TestDataMapper testDataMapper;

    @BeforeClass
    public static void before() {
        aliasesDao = databaseRule.getInstance(AliasesDao.class);
        testDataMapper = databaseRule.getInstance(TestDataMapper.class);
    }

    @After
    public void tearDown() {
        testDataMapper.purge();
    }

    @Test
    public void shouldFindAlias() {
        aliasesDao.insert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", true));
        aliasesDao.insert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 3, "test alias", true));

        Optional<Alias> aliasOptional = aliasesDao.getAlias(OwnerEntityType.PARTICIPANT, 1, "test alias", ReferencedEntityType.LOCATION);

        assertThat(aliasOptional).isPresent();
        Alias alias = aliasOptional.get();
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
        Optional<Alias> alias = aliasesDao.getAlias(OwnerEntityType.PARTICIPANT, 1, "unknown alias", ReferencedEntityType.LOCATION);
        assertThat(alias).isNotPresent();
    }

    @Test
    public void shouldSearchAliasesBetweenEntities() {
        aliasesDao.insert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", false));
        aliasesDao.insert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "another alias", true));

        Optional<Alias> alias = aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(alias).isPresent();
        assertThat(alias.get().isPrime()).isTrue();
    }

    @Test
    public void shouldReturnNullIfNoAliasesBetweenFound() {
        Optional<Alias> aliases = aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(aliases).isNotPresent();
    }

    @Test
    public void shouldAddNewAlias() {
        Alias alias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "The Second", true);

        // when
        Optional<Alias> newAlias = aliasesDao.insert(alias);

        // then
        assertThat(newAlias).isPresent();
        assertThat(newAlias.get().getId()).isGreaterThan(0);
    }

    @Test
    public void shouldUpdateAlias() {
        Alias alias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Original Alias", true);
        aliasesDao.insert(alias);
        assertThat(alias.getId()).isGreaterThan(0);

        // when
        alias.setAlias("Updated Alias");
        alias.setLastModifiedBy("Admin");
        alias.setPrime(false);
        aliasesDao.update(alias);

        //then
        Optional<Alias> updatedAliasOptional = aliasesDao.getAliasById(alias.getId());
        assertThat(updatedAliasOptional).isPresent();
        Alias updatedAlias = updatedAliasOptional.get();
        assertThat(updatedAlias.isPrime()).isFalse();
        assertThat(updatedAlias.getLastModifiedBy()).isEqualTo("Admin");
        assertThat(updatedAlias.getAlias()).isEqualTo("Updated Alias");
    }

    @Test
    public void shouldDeleteAlias() {
        Alias newAlias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Original Alias", true);
        aliasesDao.insert(newAlias);

        Optional<Alias> alias = aliasesDao.getAliasById(newAlias.getId());
        assertThat(alias).isPresent();

        // when
        aliasesDao.delete(alias.get().getId());

        // then
        alias = aliasesDao.getAliasById(newAlias.getId());
        assertThat(alias).isNotPresent();
    }

    interface TestDataMapper {
        @Delete("TRUNCATE Alias")
        void purge();
    }
}
