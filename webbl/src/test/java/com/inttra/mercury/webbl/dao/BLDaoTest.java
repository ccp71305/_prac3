package com.inttra.mercury.webbl.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.webbl.model.BLVersion;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


class BLDaoTest {

    @Test
    public void testLoadBL() {
        BLDaoWrapper wrapper = new BLDaoWrapper();
        assertThat(wrapper).isNotNull();
        assertThat(wrapper).isInstanceOf(BLDaoWrapper.class);
        List<BLVersion> versions = wrapper.load("1");
        assertThat(versions).isNotNull().isNotEmpty();
    }

    private static class BLDaoWrapper extends BLDao {

        @Mock
        static DynamoDBMapper dynamoDBMapper;

        public BLDaoWrapper() {
            super(dynamoDBMapper, DynamoDBMapperConfig.builder().build());
        }

        public BLDaoWrapper(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
            super(dynamoDBMapper, dynamoDBMapperConfig);
        }

        @Override
        protected List<BLVersion> query(String hashKey, String queryExpression) {
            return List.of(BLVersion.builder().build());
        }
    }
}