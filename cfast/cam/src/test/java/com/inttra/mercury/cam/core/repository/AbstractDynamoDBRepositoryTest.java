package com.inttra.mercury.cam.core.repository;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.TestEntity;
import com.inttra.mercury.cam.core.exceptions.BatchSaveFailedException;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AbstractDynamoDBRepositoryTest {

    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private static final String TE1_ID = "#1";
    private static final String TE2_ID = "#2";
    private static final String TE3_ID = "#3";
    private static final String TE10_ID = "#10";

    private final DynamoDBMapper mapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    private final DynamoDBTableMapper<TestEntity, String, ?> tableMapper = mapper.newTableMapper(TestEntity.class);

    private static class TestEntityDAO extends AbstractDynamoDBRepository<TestEntity, String> {

        TestEntityDAO(final DynamoDBTableMapper<TestEntity, String, ?> tableMapper) {
            super(tableMapper);
        }
    }

    private TestEntityDAO dao = new TestEntityDAO(tableMapper);

    private TestEntity te1, te2, te3;

    @Before
    public void setUp() throws Exception {
        createTable();
        prepareData();
    }

    private void createTable() {
        tableMapper.deleteTableIfExists();
        tableMapper.createTable(new ProvisionedThroughput(3L, 3L));
    }

    private void prepareData() {
        te1 = new TestEntity(TE1_ID, 12, "#123");
        te2 = new TestEntity(TE2_ID, 13, "#234");
        te3 = new TestEntity(TE3_ID, 14, "#345");
        tableMapper.batchSave(ImmutableList.of(te1, te2, te3));
    }

    @Test
    public void shouldSaveItem() {
        // given
        final TestEntity entityToSave = new TestEntity("#4", 15, "#456");
        assertThat(dao.findAll()).isNotEmpty().hasSize(3).doesNotContain(entityToSave);

        // when
        final TestEntity savedEntity = dao.save(entityToSave);

        // then
        assertThat(savedEntity).isNotNull();
        assertThat(dao.findAll()).isNotEmpty().hasSize(4).contains(savedEntity);
    }

    @Test
    public void shouldFindOneById() {
        // given

        // when
        final Optional<TestEntity> result = dao.findOne(TE1_ID);

        // then
        assertThat(result).isPresent().hasValue(te1);
    }
    
    @Test
    public void shouldFindAllItems() {
        // when
        final List<TestEntity> all = dao.findAll();

        // then
        assertThat(all).isNotEmpty().hasSize(3).containsExactlyInAnyOrder(te1, te2, te3);
    }
        
    @Test
    public void shouldQueryForItems_whichMeetsQueryCriteria() {
        // when
        final DynamoDBQueryExpression<TestEntity> query = new DynamoDBQueryExpression<TestEntity>()
                .addExpressionAttributeValuesEntry(":val",new AttributeValue().withS(TE2_ID))
                .withKeyConditionExpression("id = :val");
        final List<TestEntity> all = dao.query(query);

        // then
        assertThat(all).isNotEmpty().hasSize(1).containsOnly(te2);
    }
    
    @Test
    public void shouldDeleteItem() {
        // given
        assertThat(dao.findAll()).isNotEmpty().hasSize(3).contains(te2);
        
        // when
        dao.delete(TE2_ID);

        // then
        assertThat(dao.findAll()).isNotEmpty().hasSize(2).doesNotContain(te2);
    }

    @Test
    public void shouldFailSaveBatch() {
        // given
        List<TestEntity> noHashKeyEntities = Arrays.asList(new TestEntity(), new TestEntity());

        //when/then
        assertThatThrownBy(() -> dao.saveAll(noHashKeyEntities))
                .isInstanceOf(BatchSaveFailedException.class);
    }

    @Test
    public void shouldAssignInitialVersionValue() {
        //given
        TestEntity testEntity = new TestEntity("abc", 12, "#123");

        // when
        dao.save(testEntity);

        // then
        final TestEntity testEntityFromDB = tableMapper.load(testEntity.getId());
        assertThat(testEntityFromDB.getVersion()).isEqualTo(1);
    }

    @Test
    public void shouldAssignInitialVersionValueForBatchSave() {
        //given
        TestEntity testEntity = new TestEntity("xyz", 12, "#123");

        // when
        dao.saveAll(Collections.singletonList(testEntity));

        // then
        final TestEntity testEntityFromDB = tableMapper.load(testEntity.getId());
        assertThat(testEntityFromDB.getVersion()).isEqualTo(1);
    }

    @Test
    public void shouldReturnExist() {
        //given
        final DynamoDBQueryExpression<TestEntity> query = new DynamoDBQueryExpression<TestEntity>()
                .addExpressionAttributeValuesEntry(":val",new AttributeValue().withS(TE2_ID))
                .withKeyConditionExpression("id = :val");

        // when
        final boolean exists = dao.exists(query);

        // then
        assertThat(exists).isTrue();
    }

    @Test
    public void shouldReturnNotExists() {
        //given
        final DynamoDBQueryExpression<TestEntity> query = new DynamoDBQueryExpression<TestEntity>()
                .addExpressionAttributeValuesEntry(":val",new AttributeValue().withS(TE10_ID))
                .withKeyConditionExpression("id = :val");

        // when
        final boolean exists = dao.exists(query);

        // then
        assertThat(exists).isFalse();
    }

    @Test
    public void shouldSetLimitToOne() {
        //given
        final DynamoDBQueryExpression<TestEntity> query = new DynamoDBQueryExpression<TestEntity>()
                .addExpressionAttributeValuesEntry(":val",new AttributeValue().withS(TE2_ID))
                .withKeyConditionExpression("id = :val");

        // when
        dao.exists(query);

        // then
        assertThat(query.getLimit()).isEqualTo(1);
    }
}
