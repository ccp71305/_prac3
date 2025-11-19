package com.inttra.mercury.messageregister.dao;

import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.messageRegister.dao.MessageRegisterDao;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MessageRegisterDao Integration Tests")
@Tag("integration")
class MessageRegisterDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "message_register";

    private MessageRegisterDao dao;
    private DynamoDbTable<MessageRegister> table;

    @BeforeEach
    void setUp() {
        table = createTable(TABLE_NAME, MessageRegister.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(MessageRegister.class)
                .isFindAllUnpaginatedScanEnabled(false)
                .build();

        final EnhancedDynamoRepository<MessageRegister, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(dynamoDbClient, enhancedClient, TABLE_NAME, MessageRegister.class, repositoryConfig);

        dao = new MessageRegisterDao(repository);
    }

    @Nested
    class CrudOperations {

        @Test
        void shouldSaveAndFind() {
            final MessageRegister entry = createTestEntry("msg1");
            final MessageRegister saved = dao.save(entry);

            assertThat(saved).isNotNull();

            final List<MessageRegister> found = dao.findMessageRegister(saved.getId());
            assertThat(found).isNotEmpty();
            assertThat(found.get(0).getId()).isEqualTo(saved.getId());
        }

        @Test
        void shouldDeleteAndNotExist() {
            final MessageRegister entry = createTestEntry("toDelete");
            final MessageRegister saved = dao.save(entry);
            
            Optional<MessageRegister> found = dao.findOne(saved);
            assertThat(found).isPresent();

            dao.delete(saved);
            found = dao.findOne(saved);
            assertThat(found).isEmpty();
        }
    }

    private MessageRegister createTestEntry(final String id) {
        return new MessageRegister(id, OffsetDateTime.now(), new Date(), "test");
    }
}
