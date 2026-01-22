package com.inttra.mercury.emailservice.persistence;

import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BlacklistEmailDaoUnitTest {

    @Mock
    private DatabaseRepository<BlacklistEmail, DefaultPartitionKey<String>> repository;

    @Mock
    private EnhancedDynamoRepository<BlacklistEmail, DefaultPartitionKey<String>> enhancedRepository;

    private BlacklistEmailDao uut;

    @BeforeEach
    void setUp() {
        uut = new BlacklistEmailDao(repository);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withNullRepository_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new BlacklistEmailDao(null);
        });
    }

    @Test
    void findByEmailAddress_validEmail_returnsOptional() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        when(repository.findById(any())).thenReturn(Optional.of(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEmailAddress("test@example.com");
            assertTrue(result.isPresent());
            assertEquals("test@example.com", result.get().getEmailAddress());
        });
    }

    @Test
    void findByEmailAddress_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findByEmailAddress(null);
        });
    }

    @Test
    void findByEmailAddress_emptyEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findByEmailAddress("");
        });
    }

    @Test
    void findByEmailAddress_whitespaceEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.findByEmailAddress("   ");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "user@test.com", "admin@domain.com"})
    void findByEmailAddress_stringBranch(String val) {
        when(repository.findById(any())).thenReturn(Optional.empty());
        
        assertDoesNotThrow(() -> {
            var r = uut.findByEmailAddress(val);
            assertNotNull(r);
        });
    }

    @Test
    void findByEmailAddresses_validList_returnsList() {
        List<String> emails = Arrays.asList("test1@example.com", "test2@example.com");
        BlacklistEmail email = new BlacklistEmail();
        when(repository.findAll(anyList())).thenReturn(Arrays.asList(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEmailAddresses(emails);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void findByEmailAddresses_nullList_returnsEmptyList() {
        assertDoesNotThrow(() -> {
            var result = uut.findByEmailAddresses(null);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void findByEmailAddresses_emptyList_returnsEmptyList() {
        assertDoesNotThrow(() -> {
            var result = uut.findByEmailAddresses(Collections.emptyList());
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @Test
    void findByEmailAddresses_withNullAndEmptyElements_filtersAndReturns() {
        List<String> emails = Arrays.asList("test@example.com", null, "", "   ", "user@test.com");
        when(repository.findAll(anyList())).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.findByEmailAddresses(emails);
            assertNotNull(result);
        });
    }

    @Test
    void getByEmailAddress_validEmail_returnsEmail() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        when(repository.query(any(QuerySpec.class))).thenReturn(Arrays.asList(email));
        
        assertDoesNotThrow(() -> {
            var result = uut.getByEmailAddress("test@example.com");
            assertNotNull(result);
            assertEquals("test@example.com", result.getEmailAddress());
        });
    }

    @Test
    void getByEmailAddress_notFound_returnsNull() {
        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var result = uut.getByEmailAddress("test@example.com");
            assertNull(result);
        });
    }

    @Test
    void getByEmailAddress_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.getByEmailAddress(null);
        });
    }

    @Test
    void getByEmailAddress_emptyEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.getByEmailAddress("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "user@test.com", "admin@domain.com"})
    void getByEmailAddress_stringBranch(String val) {
        when(repository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());
        
        assertDoesNotThrow(() -> {
            var r = uut.getByEmailAddress(val);
        });
    }

    @Test
    void save_validEmail_returnsSaved() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        when(repository.save((BlacklistEmail) any())).thenReturn(email);
        
        assertDoesNotThrow(() -> {
            var result = uut.save(email);
            assertNotNull(result);
            assertEquals("test@example.com", result.getEmailAddress());
        });
    }

    @Test
    void save_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.save(null);
        });
    }

    @Test
    void deleteByEmailAddress_validEmail_deletesSuccessfully() {
        doNothing().when(repository).deleteById(any());
        
        assertDoesNotThrow(() -> {
            uut.deleteByEmailAddress("test@example.com");
            verify(repository).deleteById(any(DefaultPartitionKey.class));
        });
    }

    @Test
    void deleteByEmailAddress_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.deleteByEmailAddress(null);
        });
    }

    @Test
    void deleteByEmailAddress_emptyEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.deleteByEmailAddress("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "user@test.com", "admin@domain.com"})
    void deleteByEmailAddress_stringBranch(String val) {
        doNothing().when(repository).deleteById(any());
        
        assertDoesNotThrow(() -> {
            uut.deleteByEmailAddress(val);
        });
    }

    @Test
    void delete_validEmail_deletesSuccessfully() {
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        doNothing().when(repository).delete((BlacklistEmail) any());
        
        assertDoesNotThrow(() -> {
            uut.delete(email);
            verify(repository).delete(email);
        });
    }

    @Test
    void delete_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.delete(null);
        });
    }

    @Test
    void exists_validEmail_returnsTrue() {
        when(repository.exists(any())).thenReturn(true);
        
        assertDoesNotThrow(() -> {
            var result = uut.exists("test@example.com");
            assertTrue(result);
        });
    }

    @Test
    void exists_validEmail_returnsFalse() {
        when(repository.exists(any())).thenReturn(false);
        
        assertDoesNotThrow(() -> {
            var result = uut.exists("test@example.com");
            assertFalse(result);
        });
    }

    @Test
    void exists_nullEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.exists(null);
        });
    }

    @Test
    void exists_emptyEmail_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            uut.exists("");
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"test@example.com", "user@test.com", "admin@domain.com"})
    void exists_stringBranch(String val) {
        when(repository.exists(any())).thenReturn(false);
        
        assertDoesNotThrow(() -> {
            var r = uut.exists(val);
        });
    }

    @Test
    void scanAll_withEnhancedRepository_returnsResults() {
        uut = new BlacklistEmailDao(enhancedRepository);
        
        BlacklistEmail email = new BlacklistEmail();
        EnhancedDynamoRepository.ScanResult<BlacklistEmail> scanResult = 
            new EnhancedDynamoRepository.ScanResult<>(Arrays.asList(email), null);
        
        when(enhancedRepository.findAll(anyInt(), any(), any())).thenReturn(scanResult);
        
        assertDoesNotThrow(() -> {
            var result = uut.scanAll(10, null);
            assertNotNull(result);
            assertEquals(1, result.size());
        });
    }

    @Test
    void scanAll_withNonEnhancedRepository_throwsException() {
        assertThrows(UnsupportedOperationException.class, () -> {
            uut.scanAll(10, null);
        });
    }

    @Test
    void scanAll_withExclusiveStartKey_usesStartKey() {
        uut = new BlacklistEmailDao(enhancedRepository);
        
        EnhancedDynamoRepository.ScanResult<BlacklistEmail> scanResult = 
            new EnhancedDynamoRepository.ScanResult<>(Collections.emptyList(), null);
        
        when(enhancedRepository.findAll(anyInt(), any(), any())).thenReturn(scanResult);
        
        assertDoesNotThrow(() -> {
            var result = uut.scanAll(10, "test@example.com");
            assertNotNull(result);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 10, 100})
    void scanAll_intBranch(int val) {
        uut = new BlacklistEmailDao(enhancedRepository);
        
        EnhancedDynamoRepository.ScanResult<BlacklistEmail> scanResult = 
            new EnhancedDynamoRepository.ScanResult<>(Collections.emptyList(), null);
        
        when(enhancedRepository.findAll(anyInt(), any(), any())).thenReturn(scanResult);
        
        assertDoesNotThrow(() -> {
            var r = uut.scanAll(val, null);
            assertNotNull(r);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test", " ", "key123"})
    void scanAll_stringBranch(String val) {
        uut = new BlacklistEmailDao(enhancedRepository);
        
        EnhancedDynamoRepository.ScanResult<BlacklistEmail> scanResult = 
            new EnhancedDynamoRepository.ScanResult<>(Collections.emptyList(), null);
        
        when(enhancedRepository.findAll(anyInt(), any(), any())).thenReturn(scanResult);
        
        assertDoesNotThrow(() -> {
            var r = uut.scanAll(10, val);
            assertNotNull(r);
        });
    }
}
