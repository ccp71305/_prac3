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
        aliasesDao.upsert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", true));
        aliasesDao.upsert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 3, "test alias", true));

        Alias alias = aliasesDao.getAlias(OwnerEntityType.PARTICIPANT, 1, "test alias", ReferencedEntityType.LOCATION);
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
        Alias alias = aliasesDao.getAlias(OwnerEntityType.PARTICIPANT, 1, "unknown alias", ReferencedEntityType.LOCATION);
        assertThat(alias).isNull();
    }

    @Test
    public void shouldSearchAliasesBetweenEntities() {
        aliasesDao.upsert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "test alias", false));
        aliasesDao.upsert(new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3, "another alias", true));

        Alias alias = aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(alias).isNotNull();
        assertThat(alias.isPrime()).isTrue();
    }

    @Test
    public void shouldReturnNullIfNoAliasesBetweenFound() {
        Alias aliases = aliasesDao.getPrimaryAlias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.LOCATION, 3);
        assertThat(aliases).isNull();
    }

    @Test
    public void shouldAddNewAlias() {
        Alias alias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "The Second", true);

        // when
        Alias newAlias = aliasesDao.upsert(alias);

        // then
        assertThat(newAlias).isNotNull();
        assertThat(newAlias.getId()).isGreaterThan(0);
    }

    @Test
    public void shouldUpdateAlias() {
        Alias alias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Original Alias", true);
        aliasesDao.upsert(alias);
        assertThat(alias.getId()).isGreaterThan(0);

        // when
        alias.setAlias("Updated Alias");
        alias.setLastModifiedBy("Admin");
        alias.setPrime(false);
        aliasesDao.upsert(alias);

        //then
        Alias updatedAlias = aliasesDao.getAliasById(alias.getId());
        assertThat(updatedAlias.isPrime()).isFalse();
        assertThat(updatedAlias.getLastModifiedBy()).isEqualTo("Admin");
        assertThat(updatedAlias.getAlias()).isEqualTo("Updated Alias");
    }

    @Test
    public void shouldDeleteAlias() {
        Alias newAlias = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Original Alias", true);
        aliasesDao.upsert(newAlias);

        Alias alias = aliasesDao.getAliasById(newAlias.getId());
        assertThat(alias).isNotNull();

        // when
        aliasesDao.delete(alias.getId());

        // then
        alias = aliasesDao.getAliasById(newAlias.getId());
        assertThat(alias).isNull();
    }

    @Test
    public void shouldGuaranteeSinglePrimeAlias() {
        Alias primeAlias1 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Alias A", true);
        aliasesDao.upsert(primeAlias1);

        Alias primeAlias2 = new Alias(OwnerEntityType.PARTICIPANT, 1, ReferencedEntityType.PARTICIPANT, 2, "Original B", true);
        aliasesDao.upsert(primeAlias2);

        Alias unprimedAlias = aliasesDao.getAliasById(primeAlias1.getId());
        assertThat(unprimedAlias.isPrime()).isFalse();

        Alias actualPrimeAlias = aliasesDao.getAliasById(primeAlias2.getId());
        assertThat(actualPrimeAlias.isPrime()).isTrue();
    }

    interface TestDataMapper {
        @Delete("TRUNCATE Alias")
        void purge();
    }
}
