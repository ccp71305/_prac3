package com.inttra.mercury.messageregister.dao;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageRegisterDaoUnitTest {

    @Mock
    private DatabaseRepository<MessageRegister, DefaultPartitionKey<String>> repository;

    private com.inttra.mercury.messageRegister.dao.MessageRegisterDao uut;

    @BeforeEach
    void setUp() {
        uut = new com.inttra.mercury.messageRegister.dao.MessageRegisterDao(repository);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_throwsWhenRepositoryIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new com.inttra.mercury.messageRegister.dao.MessageRegisterDao(null);
        });
    }

    @Test
    void findMessageRegister_returnsListWhenFound() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(messageRegister));
        
        List<MessageRegister> result = uut.findMessageRegister("test-id");
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(messageRegister, result.get(0));
        verify(repository).findById(any(DefaultPartitionKey.class));
    }

    @Test
    void findMessageRegister_returnsEmptyListWhenNotFound() {
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());
        
        List<MessageRegister> result = uut.findMessageRegister("test-id");
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository).findById(any(DefaultPartitionKey.class));
    }

    @ParameterizedTest
    @ValueSource(strings = { "test", "valid-id" })
    void findMessageRegister_stringBranch(String val) {
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());
        
        assertDoesNotThrow(() -> {
            var result = uut.findMessageRegister(val);
        });
    }

    @Test
    void findMessageRegister_throwsWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findMessageRegister(null);
        });
    }

    @Test
    void findMessageRegister_throwsWhenIdIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findMessageRegister("");
        });
    }

    @Test
    void findOne_returnsOptionalWhenFound() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.of(messageRegister));
        
        Optional<MessageRegister> result = uut.findOne(messageRegister);
        
        assertTrue(result.isPresent());
        assertEquals(messageRegister, result.get());
        verify(repository).findById(any(DefaultPartitionKey.class));
    }

    @Test
    void findOne_returnsEmptyWhenNotFound() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.findById(any(DefaultPartitionKey.class))).thenReturn(Optional.empty());
        
        Optional<MessageRegister> result = uut.findOne(messageRegister);
        
        assertFalse(result.isPresent());
        verify(repository).findById(any(DefaultPartitionKey.class));
    }

    @Test
    void findOne_throwsWhenMessageRegisterIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findOne(null);
        });
    }

    @Test
    void findOne_throwsWhenIdIsNull() {
        MessageRegister messageRegister = new MessageRegister(null);
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findOne(messageRegister);
        });
    }

    @Test
    void saveIfNotExist_savesSuccessfully() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.saveIfNotExist(any(MessageRegister.class))).thenReturn(Optional.of(messageRegister));
        
        MessageRegister result = uut.saveIfNotExist(messageRegister);
        
        assertNotNull(result);
        assertEquals(messageRegister, result);
        verify(repository).saveIfNotExist(messageRegister);
    }

    @Test
    void saveIfNotExist_returnsNullWhenAlreadyExists() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.saveIfNotExist(any(MessageRegister.class))).thenReturn(Optional.empty());
        
        MessageRegister result = uut.saveIfNotExist(messageRegister);
        
        assertNull(result);
        verify(repository).saveIfNotExist(messageRegister);
    }

    @Test
    void saveIfNotExist_throwsWhenMessageRegisterIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.saveIfNotExist(null);
        });
    }

    @Test
    void save_savesSuccessfully() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        when(repository.save(any(MessageRegister.class))).thenReturn(messageRegister);
        
        MessageRegister result = uut.save(messageRegister);
        
        assertNotNull(result);
        assertEquals(messageRegister, result);
        verify(repository).save(messageRegister);
    }

    @Test
    void save_throwsWhenMessageRegisterIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.save(null);
        });
    }

    @Test
    void delete_deletesSuccessfully() {
        MessageRegister messageRegister = new MessageRegister("test-id");
        doNothing().when(repository).deleteById(any(DefaultPartitionKey.class));
        
        assertDoesNotThrow(() -> {
            uut.delete(messageRegister);
        });
        
        verify(repository).deleteById(any(DefaultPartitionKey.class));
    }

    @Test
    void delete_throwsWhenMessageRegisterIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.delete(null);
        });
    }

    @Test
    void delete_throwsWhenIdIsNull() {
        MessageRegister messageRegister = new MessageRegister(null);
        assertThrows(IllegalArgumentException.class, () -> {
            uut.delete(messageRegister);
        });
    }

    @Test
    void deleteAll_deletesAllRecords() {
        MessageRegister mr1 = new MessageRegister("id1");
        MessageRegister mr2 = new MessageRegister("id2");
        List<MessageRegister> allRecords = List.of(mr1, mr2);
        
        when(repository.findAll()).thenReturn(allRecords);
        doNothing().when(repository).deleteById(any(DefaultPartitionKey.class));
        
        assertDoesNotThrow(() -> {
            uut.deleteAll();
        });
        
        verify(repository).findAll();
        verify(repository, times(2)).deleteById(any(DefaultPartitionKey.class));
    }

    @Test
    void deleteAll_handlesEmptyList() {
        when(repository.findAll()).thenReturn(List.of());
        
        assertDoesNotThrow(() -> {
            uut.deleteAll();
        });
        
        verify(repository).findAll();
        verify(repository, never()).deleteById(any(DefaultPartitionKey.class));
    }

    @Test
    void deleteAll_handlesNullList() {
        when(repository.findAll()).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            uut.deleteAll();
        });
        
        verify(repository).findAll();
        verify(repository, never()).deleteById(any(DefaultPartitionKey.class));
    }
}
